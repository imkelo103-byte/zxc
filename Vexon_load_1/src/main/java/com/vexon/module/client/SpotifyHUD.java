package com.vexon.module.client;

import com.vexon.gui.ClickGUI;
import com.vexon.module.Category;
import com.vexon.module.Module;
import com.vexon.module.setting.Setting;
import com.vexon.util.render.Render2DUtility;
import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileWriter;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Objects;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import net.minecraft.class_1011;
import net.minecraft.class_1043;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_327;
import net.minecraft.class_332;

public final class SpotifyHUD extends Module {
   private static SpotifyHUD instance;
   private final Setting<Float> scale = new Setting<Float>("Scale", 1.0F, 0.6F, 2.0F);
   private volatile String trackTitle = "";
   private volatile String artistName = "";
   private volatile boolean playing = false;
   private volatile boolean repeatEnabled = false;
   private volatile long positionMs = 0L;
   private volatile long lastUpdateMs = 0L;
   private volatile long durationMs = 0L;
   private ScheduledExecutorService pollScheduler;
   private ExecutorService controlExecutor;
   private File pollScript;
   private File controlScript;
   private File albumArtFile;
   private static final class_2960 ALBUM_ART_TEXTURE = class_2960.method_60655("vexon", "spotify_art");
   private class_1043 albumArtTexture = null;
   private volatile long albumArtModified = 0L;
   private volatile boolean hasAlbumArt = false;
   private float fadeAlpha = 0.0F;
   private long lastFrameNanos = 0L;
   private volatile boolean hasTrackData = false;
   private final AtomicBoolean pollInProgress = new AtomicBoolean(false);
   private final AtomicInteger fastPollCount = new AtomicInteger(0);
   private volatile float titleHueOffset = 0.0F;
   private volatile String lastRenderedTitle = null;

   public SpotifyHUD() {
      super("Spotify HUD", Category.CLIENT);
      instance = this;
      this.addSetting(this.scale);
   }

   public static boolean isActive() {
      return instance != null && instance.isEnabled();
   }

   public static float getScale() {
      return instance == null ? 1.0F : (Float)instance.scale.getValue();
   }

   public static void setScale(float scale) {
      if (instance != null) {
         Float min = instance.scale.getMin();
         float minVal = min != null ? min : 0.6F;
         Float max = instance.scale.getMax();
         float maxVal = max != null ? max : 2.0F;
         instance.scale.setValue(Math.max(minVal, Math.min(maxVal, scale)));
      }
   }

   public static int getCardW() {
      return 230;
   }

   public static int getCardH() {
      return 68;
   }

   private static int scalePx(int value) {
      return value;
   }

   public void onEnable() {
      this.startPolling();
   }

   public void onTick() {
      if (this.pollScheduler == null || this.pollScheduler.isShutdown()) {
         this.startPolling();
      }

   }

   private void startPolling() {
      this.fadeAlpha = 0.0F;
      this.lastFrameNanos = 0L;
      this.hasTrackData = false;
      this.fastPollCount.set(0);
      this.writeScripts();
      this.albumArtFile = new File(System.getenv("TEMP"), "vexon_spotify_art.png");
      Thread thread = new Thread(this::pollNow, "vexon-spotify-initial");
      thread.setDaemon(true);
      thread.start();
      this.pollScheduler = Executors.newSingleThreadScheduledExecutor((runnable) -> {
         Thread worker = new Thread(runnable, "vexon-spotify");
         worker.setDaemon(true);
         return worker;
      });
      this.controlExecutor = Executors.newSingleThreadExecutor((runnable) -> {
         Thread worker = new Thread(runnable, "vexon-spotify-ctrl");
         worker.setDaemon(true);
         return worker;
      });
      this.pollScheduler.scheduleAtFixedRate(() -> {
         if (this.fastPollCount.getAndIncrement() < 10) {
            this.pollNow();
            if (!this.trackTitle.isEmpty()) {
               this.fastPollCount.set(Integer.MAX_VALUE);
            }

         }
      }, 1000L, 800L, TimeUnit.MILLISECONDS);
      this.pollScheduler.scheduleAtFixedRate(this::pollNow, 2L, 2L, TimeUnit.SECONDS);
   }

   public void onDisable() {
      if (this.pollScheduler != null) {
         this.pollScheduler.shutdownNow();
      }

      if (this.controlExecutor != null) {
         this.controlExecutor.shutdownNow();
      }

      this.trackTitle = "";
      this.artistName = "";
      this.playing = false;
      this.positionMs = 0L;
      this.lastUpdateMs = 0L;
      this.durationMs = 0L;
      this.fadeAlpha = 0.0F;
      this.hasAlbumArt = false;
      this.lastRenderedTitle = null;
      if (this.albumArtTexture != null) {
         try {
            class_310.method_1551().method_1531().method_4615(ALBUM_ART_TEXTURE);
         } catch (Exception var2) {
         }

         this.albumArtTexture = null;
      }

   }

   private void writeScripts() {
      try {
         this.pollScript = File.createTempFile("vexon_smtc_poll_", ".ps1");
         this.pollScript.deleteOnExit();
         FileWriter writer = new FileWriter(this.pollScript, StandardCharsets.UTF_8);

         try {
            writer.write("[void][System.Reflection.Assembly]::LoadFile('C:\\Windows\\Microsoft.NET\\Framework64\\v4.0.30319\\System.Runtime.WindowsRuntime.dll')\r\n$null = [Windows.Media.Control.GlobalSystemMediaTransportControlsSessionManager,Windows.Media.Control,ContentType=WindowsRuntime]\r\n$g = ([System.WindowsRuntimeSystemExtensions].GetMethods() | Where-Object { $_.Name -eq 'AsTask' -and $_.GetParameters().Count -eq 1 -and $_.GetParameters()[0].ParameterType.Name -like 'IAsyncOperation*' })[0]\r\nfunction Aw($op,$t){$m=$g.MakeGenericMethod($t);$task=$m.Invoke($null,@($op));$task.GetAwaiter().GetResult()}\r\n$asStreamForRead = [System.IO.WindowsRuntimeStreamExtensions].GetMethods() | Where-Object { $_.Name -eq 'AsStreamForRead' -and $_.GetParameters().Count -eq 1 } | Select-Object -First 1\r\ntry {\r\n  $mgr = Aw([Windows.Media.Control.GlobalSystemMediaTransportControlsSessionManager]::RequestAsync()) ([Windows.Media.Control.GlobalSystemMediaTransportControlsSessionManager])\r\n  $s = $mgr.GetCurrentSession()\r\n  if ($s) {\r\n $p = Aw($s.TryGetMediaPropertiesAsync()) ([Windows.Media.Control.GlobalSystemMediaTransportControlsSessionMediaProperties])\r\n $tl = $s.GetTimelineProperties()\r\n $pb = $s.GetPlaybackInfo()\r\n if ($p.Title) {\r\n if ($p.Thumbnail -and $asStreamForRead) {\r\n try {\r\n $stream = Aw($p.Thumbnail.OpenReadAsync()) ([Windows.Storage.Streams.IRandomAccessStreamWithContentType])\r\n $netStream = $asStreamForRead.Invoke($null, @($stream))\r\n $outPath = Join-Path $env:TEMP 'vexon_spotify_art.png'\r\n $fs = [System.IO.File]::Create($outPath)\r\n $netStream.CopyTo($fs)\r\n $fs.Close()\r\n $netStream.Close()\r\n } catch {}\r\n }\r\n Write-Output ($p.Artist + '|||' + $p.Title + '|||' + [long]$tl.Position.TotalMilliseconds + '|||' + [long]$tl.EndTime.TotalMilliseconds + '|||' + ($pb.PlaybackStatus.ToString() -eq 'Playing'))\r\n }\r\n  }\r\n} catch {}\r\n");
         } catch (Throwable var7) {
            try {
               writer.close();
            } catch (Throwable var5) {
               var7.addSuppressed(var5);
            }

            throw var7;
         }

         writer.close();
         this.controlScript = File.createTempFile("vexon_smtc_ctrl_", ".ps1");
         this.controlScript.deleteOnExit();
         writer = new FileWriter(this.controlScript, StandardCharsets.UTF_8);

         try {
            writer.write("param([string]$action)\r\n[void][System.Reflection.Assembly]::LoadFile('C:\\Windows\\Microsoft.NET\\Framework64\\v4.0.30319\\System.Runtime.WindowsRuntime.dll')\r\n$null = [Windows.Media.Control.GlobalSystemMediaTransportControlsSessionManager,Windows.Media.Control,ContentType=WindowsRuntime]\r\n$g = ([System.WindowsRuntimeSystemExtensions].GetMethods() | Where-Object { $_.Name -eq 'AsTask' -and $_.GetParameters().Count -eq 1 -and $_.GetParameters()[0].ParameterType.Name -like 'IAsyncOperation*' })[0]\r\nfunction Aw($op,$t){$m=$g.MakeGenericMethod($t);$task=$m.Invoke($null,@($op));$task.GetAwaiter().GetResult()}\r\ntry {\r\n  $mgr = Aw([Windows.Media.Control.GlobalSystemMediaTransportControlsSessionManager]::RequestAsync()) ([Windows.Media.Control.GlobalSystemMediaTransportControlsSessionManager])\r\n  $s = $mgr.GetCurrentSession()\r\n  if ($s) {\r\n switch ($action) {\r\n 'next' { Aw($s.TrySkipNextAsync()) ([bool]) | Out-Null }\r\n 'prev' { Aw($s.TrySkipPreviousAsync()) ([bool]) | Out-Null }\r\n 'toggle'  { Aw($s.TryTogglePlayPauseAsync()) ([bool]) | Out-Null }\r\n 'repeat'  { try { $pb2 = $s.GetPlaybackInfo(); $cur = $pb2.AutoRepeatMode; $next = if($cur -eq [Windows.Media.MediaPlaybackAutoRepeatMode]::None){'Track'} elseif($cur -eq [Windows.Media.MediaPlaybackAutoRepeatMode]::Track){'List'} else{'None'}; Aw($s.TryChangeAutoRepeatModeAsync([Windows.Media.MediaPlaybackAutoRepeatMode]::$next)) ([bool]) | Out-Null } catch {} }\r\n }\r\n  }\r\n} catch {}\r\n");
         } catch (Throwable var6) {
            try {
               writer.close();
            } catch (Throwable var4) {
               var6.addSuppressed(var4);
            }

            throw var6;
         }

         writer.close();
      } catch (Exception var8) {
         this.pollScript = null;
         this.controlScript = null;
      }

   }

   private void pollNow() {
      if (this.pollScript == null || !this.pollScript.exists()) {
         this.writeScripts();
      }

      if (this.pollScript == null) {
         this.hasTrackData = true;
      } else if (this.pollInProgress.compareAndSet(false, true)) {
         try {
            long pollStartMs = System.currentTimeMillis();
            Process process = (new ProcessBuilder(new String[]{"powershell", "-NoProfile", "-NonInteractive", "-ExecutionPolicy", "Bypass", "-File", this.pollScript.getAbsolutePath()})).redirectErrorStream(true).start();
            String outputLine = null;
            BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream(), StandardCharsets.UTF_8));

            String line;
            try {
               while((line = reader.readLine()) != null) {
                  line = line.trim();
                  if (line.contains("|||")) {
                     outputLine = line;
                     break;
                  }
               }
            } catch (Throwable var28) {
               try {
                  reader.close();
               } catch (Throwable var27) {
                  var28.addSuppressed(var27);
               }

               throw var28;
            }

            reader.close();
            process.waitFor(8L, TimeUnit.SECONDS);
            long pollEndMs = System.currentTimeMillis();
            long pollMidMs = (pollStartMs + pollEndMs) / 2L;
            if (outputLine != null) {
               String[] parts = outputLine.split("\\|\\|\\|", -1);
               if (parts.length >= 2 && !parts[1].trim().isEmpty()) {
                  String title = parts[1].trim();
                  String artist = parts[0].trim();
                  long reportedPosition = parts.length > 2 ? parseLongSafe(parts[2]) : 0L;
                  long reportedDuration = parts.length > 3 ? parseLongSafe(parts[3]) : 0L;
                  boolean nowPlaying = parts.length > 4 && parts[4].trim().equalsIgnoreCase("True");
                  boolean titleChanged = !title.equals(this.trackTitle);
                  boolean playStateChanged = nowPlaying != this.playing;
                  long estimatedPosition = this.playing ? this.positionMs + Math.max(0L, pollMidMs - this.lastUpdateMs) : this.positionMs;
                  boolean positionDrifted = Math.abs(reportedPosition - estimatedPosition) > 4000L;
                  this.trackTitle = title;
                  this.artistName = artist;
                  this.durationMs = reportedDuration;
                  this.playing = nowPlaying;
                  if (titleChanged || playStateChanged || positionDrifted || this.lastUpdateMs == 0L) {
                     this.positionMs = reportedPosition;
                     this.lastUpdateMs = pollMidMs;
                  }
               }
            }
         } catch (Exception var29) {
         } finally {
            this.hasTrackData = true;
            this.pollInProgress.set(false);
         }

      }
   }

   private static long parseLongSafe(String value) {
      try {
         return Long.parseLong(value.trim());
      } catch (Exception var2) {
         return 0L;
      }
   }

   public static boolean handleClick(double mouseX, double mouseY) {
      return false;
   }

   public static void runAction(String action) {
      if (instance != null && instance.controlExecutor != null && instance.controlScript != null) {
         long nowMs = System.currentTimeMillis();
         if ("repeat".equals(action)) {
            instance.repeatEnabled = !instance.repeatEnabled;
         }

         if ("toggle".equals(action)) {
            if (instance.playing) {
               SpotifyHUD var10000 = instance;
               var10000.positionMs += Math.max(0L, nowMs - instance.lastUpdateMs);
               instance.lastUpdateMs = nowMs;
               instance.playing = false;
            } else {
               instance.lastUpdateMs = nowMs;
               instance.playing = true;
            }
         }

         instance.controlExecutor.submit(() -> {
            try {
               (new ProcessBuilder(new String[]{"powershell", "-NoProfile", "-NonInteractive", "-ExecutionPolicy", "Bypass", "-File", instance.controlScript.getAbsolutePath(), "-action", action})).redirectErrorStream(true).start().waitFor(5L, TimeUnit.SECONDS);
               if (instance.pollScheduler != null && !instance.pollScheduler.isShutdown()) {
                  ScheduledExecutorService var10000 = instance.pollScheduler;
                  SpotifyHUD var10001 = instance;
                  Objects.requireNonNull(var10001);
                  var10000.submit(var10001::pollNow);
               }
            } catch (Exception var2) {
            }

         });
      }
   }

   public static void renderHud(class_332 drawContext) {
      if (instance != null && instance.isEnabled()) {
         class_310 client = class_310.method_1551();
         if (client != null && client.field_1724 != null) {
            if (!(client.field_1755 instanceof ClickGUI)) {
               if (!client.method_53526().method_53536()) {
                  long nowNanos = System.nanoTime();
                  float delta = instance.lastFrameNanos == 0L ? 0.016F : Math.min(0.1F, (float)(nowNanos - instance.lastFrameNanos) / 1.0E9F);
                  instance.lastFrameNanos = nowNanos;
                  SpotifyHUD var10000 = instance;
                  var10000.fadeAlpha += (1.0F - instance.fadeAlpha) * (1.0F - (float)Math.exp((double)(-12.0F * delta)));
                  float fade = instance.fadeAlpha;
                  if (!(fade < 0.01F)) {
                     if (instance.albumArtFile != null && instance.albumArtFile.exists() && instance.albumArtFile.length() >= 200L) {
                        long modified = instance.albumArtFile.lastModified();
                        if (modified != instance.albumArtModified || instance.albumArtTexture == null) {
                           try {
                              byte[] bytes = Files.readAllBytes(instance.albumArtFile.toPath());
                              InputStream inputStream = new ByteArrayInputStream(bytes);

                              try {
                                 class_1011 image = class_1011.method_4309(inputStream);
                                 if (instance.albumArtTexture != null) {
                                    try {
                                       class_310.method_1551().method_1531().method_4615(ALBUM_ART_TEXTURE);
                                    } catch (Exception var44) {
                                    }
                                 }

                                 instance.albumArtTexture = new class_1043(() -> "spotify_art", image);
                                 class_310.method_1551().method_1531().method_4616(ALBUM_ART_TEXTURE, instance.albumArtTexture);
                                 instance.albumArtModified = modified;
                                 instance.hasAlbumArt = true;
                              } catch (Throwable var45) {
                                 try {
                                    inputStream.close();
                                 } catch (Throwable var43) {
                                    var45.addSuppressed(var43);
                                 }

                                 throw var45;
                              }

                              inputStream.close();
                           } catch (Exception var46) {
                           }
                        }
                     }

                     if (!Objects.equals(instance.lastRenderedTitle, instance.trackTitle)) {
                        String title = instance.trackTitle;
                        instance.titleHueOffset = title == null ? 0.0F : (float)(title.hashCode() % 1000) / 1000.0F;
                        instance.lastRenderedTitle = instance.trackTitle;
                     }

                     int cardW = getCardW();
                     int cardH = getCardH();
                     int padding = 8;
                     int posX = HUD.getElementPos(HUD.HudElement.SPOTIFY_HUD)[0];
                     posX = Math.max(0, Math.min(posX, client.method_22683().method_4486() - Math.round((float)cardW * getScale())));
                     int posY = HUD.getElementPos(HUD.HudElement.SPOTIFY_HUD)[1];
                     posY = Math.max(0, Math.min(posY, client.method_22683().method_4502() - Math.round((float)cardH * getScale())));
                     drawContext.method_51448().pushMatrix();
                     drawContext.method_51448().translate((float)posX, (float)posY);
                     drawContext.method_51448().scale(getScale(), getScale());
                     int localX = 0;
                     int localY = 0;
                     class_327 textRenderer = client.field_1772;
                     int accent = ClickGUIModule.getAccentARGB();
                     Render2DUtility.drawRoundedRect(drawContext, (float)localX, (float)localY, (float)cardW, (float)cardH, 12.0F, argb(1184794, (int)(225.0F * fade)), false);
                     Render2DUtility.drawOutline(drawContext, (float)localX + 0.5F, (float)localY + 0.5F, (float)cardW - 1.0F, (float)cardH - 1.0F, 11.5F, 1.2F, argb(accent & 16777215, (int)(200.0F * fade)), false);
                     int artSize = 36;
                     int artX = localX + 10;
                     int artY = localY + 10;
                     if (instance.hasAlbumArt) {
                        int artColor = Math.max(0, Math.min(255, (int)(255.0F * fade))) << 24 | 16777215;
                        Render2DUtility.drawTexture(drawContext, (float)artX, (float)artY, (float)artSize, ALBUM_ART_TEXTURE, artColor, 6.0F, false);
                     } else {
                        Render2DUtility.drawRoundedRect(drawContext, (float)artX, (float)artY, (float)artSize, (float)artSize, 6.0F, argb(16777215, (int)(20.0F * fade)), false);
                        String note = "♫";
                        int noteWidth = textRenderer.method_1727(note);
                        drawContext.method_51433(textRenderer, note, artX + (artSize - noteWidth) / 2, artY + (artSize - 9) / 2, argb(accent & 16777215, (int)(240.0F * fade)), false);
                     }

                     int textX = artX + artSize + 10;
                     int textWidth = cardW - (textX - localX) - 24;
                     drawContext.method_51433(textRenderer, "now playing", textX, localY + 9, argb(11184810, (int)(190.0F * fade)), false);
                     float iconCX = (float)(localX + cardW) - 16.0F;
                     float iconCY = (float)localY + 14.0F;
                     float iconR = 8.0F;
                     int logoGreen = argb(1947988, (int)(255.0F * fade));
                     int logoDark = argb(1184274, (int)(240.0F * fade));
                     Render2DUtility.drawArc(drawContext, iconCX - iconR, iconCY - iconR, iconR * 2.0F, iconR * 2.0F, 360.0F, 0.0F, logoGreen, false);
                     Render2DUtility.drawRoundedRect(drawContext, iconCX - 4.5F, iconCY - 3.5F, 9.0F, 1.8F, 0.9F, logoDark, false);
                     Render2DUtility.drawRoundedRect(drawContext, iconCX - 3.5F, iconCY - 0.5F, 7.0F, 1.6F, 0.8F, logoDark, false);
                     Render2DUtility.drawRoundedRect(drawContext, iconCX - 2.5F, iconCY + 2.2F, 5.0F, 1.4F, 0.7F, logoDark, false);
                     long nowMs = System.currentTimeMillis();
                     long position;
                     if (instance.playing && instance.lastUpdateMs > 0L) {
                        position = instance.positionMs + Math.max(0L, nowMs - instance.lastUpdateMs);
                        if (instance.durationMs > 0L) {
                           position = Math.min(instance.durationMs, position);
                        }
                     } else {
                        position = instance.positionMs;
                     }

                     float progress = instance.durationMs > 0L ? Math.min(1.0F, (float)position / (float)instance.durationMs) : 0.0F;
                     String titleText = !instance.hasTrackData ? "Loading..." : (instance.trackTitle.isEmpty() ? "No track playing" : instance.trackTitle);
                     String artistText = instance.artistName.isEmpty() ? "Spotify" : instance.artistName;
                     drawContext.method_51433(textRenderer, textRenderer.method_27523(titleText, textWidth), textX, localY + 21, argb(16777215, (int)(255.0F * fade)), false);
                     drawContext.method_51433(textRenderer, textRenderer.method_27523(artistText, textWidth), textX, localY + 33, argb(8947848, (int)(200.0F * fade)), false);
                     int barY = localY + 52;
                     String elapsed = formatTime(position);
                     long remainingMs = instance.durationMs > 0L ? instance.durationMs - position : 0L;
                     String totalOrRemaining = instance.durationMs > 0L ? "-" + formatTime(remainingMs) : "--:--";
                     drawContext.method_51433(textRenderer, elapsed, localX + 10, barY, argb(14540253, (int)(220.0F * fade)), false);
                     int timeW1 = textRenderer.method_1727(elapsed);
                     int timeW2 = textRenderer.method_1727(totalOrRemaining);
                     int pBarX = localX + 10 + timeW1 + 6;
                     int pBarW = cardW - 20 - timeW1 - timeW2 - 12;
                     int pBarH = 4;
                     Render2DUtility.drawRoundedRect(drawContext, (float)pBarX, (float)(barY + 2), (float)pBarW, (float)pBarH, 2.0F, argb(16777215, (int)(35.0F * fade)), false);
                     int filledWidth = Math.max(0, Math.round((float)pBarW * progress));
                     if (filledWidth > 0) {
                        Render2DUtility.drawRoundedRect(drawContext, (float)pBarX, (float)(barY + 2), (float)filledWidth, (float)pBarH, 2.0F, argb(accent & 16777215, (int)(240.0F * fade)), false);
                     }

                     drawContext.method_51433(textRenderer, totalOrRemaining, pBarX + pBarW + 6, barY, argb(11184810, (int)(200.0F * fade)), false);
                     drawContext.method_51448().popMatrix();
                  }
               }
            }
         }
      }
   }

   private static String formatTime(long millis) {
      long seconds = millis / 1000L;
      return seconds / 60L + ":" + String.format("%02d", seconds % 60L);
   }

   private static int argb(int rgb, int alpha) {
      return Math.max(0, Math.min(255, alpha)) << 24 | rgb & 16777215;
   }
}
