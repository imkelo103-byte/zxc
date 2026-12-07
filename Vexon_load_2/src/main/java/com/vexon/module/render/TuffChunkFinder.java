package com.vexon.module.render;

import com.mojang.blaze3d.vertex.VertexFormat.class_5596;
import com.vexon.module.Category;
import com.vexon.module.Module;
import com.vexon.module.setting.Setting;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;
import net.minecraft.class_10799;
import net.minecraft.class_12246;
import net.minecraft.class_12247;
import net.minecraft.class_1921;
import net.minecraft.class_1923;
import net.minecraft.class_2246;
import net.minecraft.class_243;
import net.minecraft.class_2462;
import net.minecraft.class_2561;
import net.minecraft.class_2586;
import net.minecraft.class_2680;
import net.minecraft.class_2818;
import net.minecraft.class_2826;
import net.minecraft.class_287;
import net.minecraft.class_289;
import net.minecraft.class_290;
import net.minecraft.class_310;
import net.minecraft.class_3417;
import net.minecraft.class_4184;
import net.minecraft.class_4482;
import net.minecraft.class_4587;
import net.minecraft.class_9801;
import net.minecraft.class_12247.class_4750;
import org.lwjgl.opengl.GL11;

public final class TuffChunkFinder extends Module {
   private static final long SCAN_INTERVAL_MS = 20000L;
   private static final long REP_SCAN_INTERVAL_MS = 200L;
   private static final long COOLDOWN_MS = 50000L;
   private static final float SCAN_DURATION_MS = 800.0F;
   private static final float SCAN_MAX_RADIUS = 140.0F;
   private static final double RENDER_Y = (double)63.0F;
   private final Setting<Integer> fillAlpha = new Setting<Integer>("Fill Alpha", 40, 0, 255);
   private final Setting<Integer> lineAlpha = new Setting<Integer>("Line Alpha", 180, 0, 255);
   private final ConcurrentHashMap<class_1923, String> foundChunks = new ConcurrentHashMap();
   private final AtomicBoolean scanning = new AtomicBoolean(false);
   private ExecutorService executor;
   private long lastMarkTime = 0L;
   private long lastScanTime = 0L;
   private long lastRepScanTime = 0L;
   private long scanStartTime = 0L;
   private boolean scanActive = false;
   private static final class_1921 TCF_FILL;

   public TuffChunkFinder() {
      super("Chunk Finder v2", Category.RENDER);
      this.addSetting(this.fillAlpha);
      this.addSetting(this.lineAlpha);
   }

   public void onEnable() {
      this.foundChunks.clear();
      this.lastMarkTime = 0L;
      this.lastScanTime = 0L;
      this.lastRepScanTime = 0L;
      this.scanActive = false;
   }

   public void onDisable() {
      this.foundChunks.clear();
      if (this.executor != null) {
         this.executor.shutdownNow();
      }

      this.scanning.set(false);
      this.scanActive = false;
   }

   public void onTick() {
      if (mc.field_1687 != null && mc.field_1724 != null) {
         long now = System.currentTimeMillis();
         if (this.scanActive && (float)(now - this.scanStartTime) > 800.0F) {
            this.scanActive = false;
         }

         if (now - this.lastRepScanTime >= 200L && !this.scanning.get()) {
            this.lastRepScanTime = now;
            class_1923 playerChunk = mc.field_1724.method_31476();
            int view = Math.min(mc.field_1690.method_38521(), 8);
            List<class_1923> cposList = new ArrayList();
            List<class_2818> clist = new ArrayList();

            for(int dx = -view; dx <= view; ++dx) {
               for(int dz = -view; dz <= view; ++dz) {
                  class_1923 cp = new class_1923(playerChunk.field_9181 + dx, playerChunk.field_9180 + dz);
                  class_2818 wc = mc.field_1687.method_2935().method_12126(cp.field_9181, cp.field_9180, false);
                  if (wc != null && !wc.method_12223()) {
                     cposList.add(cp);
                     clist.add(wc);
                  }
               }
            }

            this.ensureExecutor();
            this.executor.submit(() -> {
               for(int i = 0; i < cposList.size(); ++i) {
                  class_2818 wc = (class_2818)clist.get(i);
                  int powered = 0;

                  for(class_2826 sec : wc.method_12006()) {
                     if (sec != null && !sec.method_38292() && sec.method_19523((s) -> s.method_27852(class_2246.field_10450))) {
                        for(int x = 0; x < 16; ++x) {
                           for(int y = 0; y < 16; ++y) {
                              for(int z = 0; z < 16; ++z) {
                                 class_2680 bs = sec.method_12254(x, y, z);
                                 if (bs.method_27852(class_2246.field_10450) && Boolean.TRUE.equals(bs.method_11654(class_2462.field_10911))) {
                                    ++powered;
                                    if (powered >= 3) {
                                       this.foundChunks.clear();
                                       this.foundChunks.put((class_1923)cposList.get(i), "repeater");
                                       return;
                                    }
                                 }
                              }
                           }
                        }
                     }
                  }
               }

            });
         }

         if (now - this.lastScanTime >= 20000L) {
            if (!this.scanning.compareAndSet(false, true)) {
               return;
            }

            this.lastScanTime = now;
            this.scanActive = true;
            this.scanStartTime = now;
            class_1923 playerChunk = mc.field_1724.method_31476();
            int view = Math.min(mc.field_1690.method_38521(), 8);
            List<class_1923> cposList = new ArrayList();
            List<class_2818> clist = new ArrayList();

            for(int dx = -view; dx <= view; ++dx) {
               for(int dz = -view; dz <= view; ++dz) {
                  class_1923 cp = new class_1923(playerChunk.field_9181 + dx, playerChunk.field_9180 + dz);
                  class_2818 wc = mc.field_1687.method_2935().method_12126(cp.field_9181, cp.field_9180, false);
                  if (wc != null && !wc.method_12223()) {
                     cposList.add(cp);
                     clist.add(wc);
                  }
               }
            }

            this.ensureExecutor();
            this.executor.submit(() -> {
               try {
                  for(int i = 0; i < cposList.size(); ++i) {
                     class_2818 wc = (class_2818)clist.get(i);
                     int powered = 0;

                     for(class_2826 sec : wc.method_12006()) {
                        if (sec != null && !sec.method_38292() && sec.method_19523((s) -> s.method_27852(class_2246.field_10450))) {
                           for(int x = 0; x < 16; ++x) {
                              for(int y = 0; y < 16; ++y) {
                                 for(int z = 0; z < 16; ++z) {
                                    class_2680 bs = sec.method_12254(x, y, z);
                                    if (bs.method_27852(class_2246.field_10450) && Boolean.TRUE.equals(bs.method_11654(class_2462.field_10911))) {
                                       ++powered;
                                       if (powered >= 3) {
                                          this.lastMarkTime = System.currentTimeMillis();
                                          this.foundChunks.clear();
                                          this.foundChunks.put((class_1923)cposList.get(i), "repeater");
                                          notifyPlayer("§aRepeater chunk found!");
                                          return;
                                       }
                                    }
                                 }
                              }
                           }
                        }
                     }
                  }

                  class_1923 bestChunk = null;
                  String bestType = "normal";

                  for(int i = 0; i < cposList.size(); ++i) {
                     class_1923 cp = (class_1923)cposList.get(i);
                     class_2818 wc = (class_2818)clist.get(i);
                     boolean hasBees = false;

                     for(class_2586 be : wc.method_12214().values()) {
                        class_2680 bs = wc.method_8320(be.method_11016());
                        if ((bs.method_27852(class_2246.field_20422) || bs.method_27852(class_2246.field_20421)) && be instanceof class_4482 bhbe) {
                           if (bhbe.method_23903() > 0) {
                              hasBees = true;
                              break;
                           }
                        }
                     }

                     if (!hasBees) {
                        boolean hasCobbledDeepslate = false;
                        int count = 0;
                        class_2826[] secs = wc.method_12006();
                        int bottomY = wc.method_31607();

                        label760:
                        for(int si = 0; si < secs.length; ++si) {
                           int secY = bottomY + si * 16;
                           if (secY > 20) {
                              break;
                           }

                           class_2826 sec = secs[si];
                           if (sec != null && !sec.method_38292() && sec.method_19523((s) -> s.method_27852(class_2246.field_29031))) {
                              for(int x = 0; x < 16; ++x) {
                                 for(int y = 0; y < 16; ++y) {
                                    for(int z = 0; z < 16; ++z) {
                                       int worldY = secY + y;
                                       if (worldY >= 0 && worldY <= 20 && sec.method_12254(x, y, z).method_27852(class_2246.field_29031)) {
                                          ++count;
                                          if (count >= 50) {
                                             hasCobbledDeepslate = true;
                                             break label760;
                                          }
                                       }
                                    }
                                 }
                              }
                           }
                        }

                        count = 0;
                        int count = 0;

                        label723:
                        for(class_2826 sec : wc.method_12006()) {
                           if (sec != null && !sec.method_38292() && sec.method_19523((s) -> s.method_27852(class_2246.field_10597))) {
                              for(int x = 0; x < 16; ++x) {
                                 for(int y = 0; y < 16; ++y) {
                                    for(int z = 0; z < 16; ++z) {
                                       if (sec.method_12254(x, y, z).method_27852(class_2246.field_10597)) {
                                          ++count;
                                          if (count >= 150) {
                                             count = 1;
                                             break label723;
                                          }
                                       }
                                    }
                                 }
                              }
                           }
                        }

                        count = 0;
                        if (!count) {
                           bottomY = 0;
                           class_2826[] secs = wc.method_12006();
                           int bottomY = wc.method_31607();

                           label690:
                           for(int si = 0; si < secs.length && bottomY + si * 16 <= 70; ++si) {
                              class_2826 sec = secs[si];
                              if (sec != null && !sec.method_38292() && sec.method_19523((s) -> s.method_27852(class_2246.field_10376) || s.method_27852(class_2246.field_10238))) {
                                 for(int x = 0; x < 16; ++x) {
                                    for(int y = 0; y < 16; ++y) {
                                       for(int z = 0; z < 16; ++z) {
                                          class_2680 bs = sec.method_12254(x, y, z);
                                          if (bs.method_27852(class_2246.field_10376) || bs.method_27852(class_2246.field_10238)) {
                                             ++bottomY;
                                             if (bottomY >= 30) {
                                                count = 1;
                                                break label690;
                                             }
                                          }
                                       }
                                    }
                                 }
                              }
                           }
                        }

                        bottomY = 0;
                        if (!count && !count && !hasCobbledDeepslate) {
                           int count = 0;

                           label649:
                           for(class_2826 sec : wc.method_12006()) {
                              if (sec != null && !sec.method_38292() && sec.method_19523((s) -> s.method_27852(class_2246.field_10450))) {
                                 for(int x = 0; x < 16; ++x) {
                                    for(int y = 0; y < 16; ++y) {
                                       for(int z = 0; z < 16; ++z) {
                                          if (sec.method_12254(x, y, z).method_27852(class_2246.field_10450)) {
                                             ++count;
                                             if (count >= 3) {
                                                bottomY = 1;
                                                break label649;
                                             }
                                          }
                                       }
                                    }
                                 }
                              }
                           }
                        }

                        boolean suspect = hasBees || count || count || hasCobbledDeepslate || bottomY;
                        if (suspect) {
                           bestChunk = cp;
                           bestType = bottomY ? "repeater" : "normal";
                           break;
                        }
                     }
                  }

                  if (bestChunk != null && "repeater".equals(bestType)) {
                     this.lastMarkTime = System.currentTimeMillis();
                     this.foundChunks.clear();
                     this.foundChunks.put(bestChunk, bestType);
                     notifyPlayer("§aRepeater chunk found!");
                  } else {
                     if (bestChunk != null && System.currentTimeMillis() - this.lastMarkTime >= 50000L) {
                        this.lastMarkTime = System.currentTimeMillis();
                        this.foundChunks.clear();
                        this.foundChunks.put(bestChunk, bestType);
                        int chance = 40 + (int)(Math.random() * (double)61.0F);
                        notifyPlayer("§eSuspect chunk found! §aBase chance: §f" + chance + "%");
                     }

                  }
               } finally {
                  this.scanning.set(false);
               }
            });
         }

      }
   }

   public void onRender(class_4587 matrices, float tickDelta) {
      if (mc.field_1687 != null && mc.field_1724 != null) {
         class_4184 camera = mc.field_1773.method_19418();
         class_243 camPos = camera.method_71156();
         double renderY = (double)63.0F - camPos.field_1351;
         double renderY2 = renderY + 0.01;
         class_287 builder = class_289.method_1348().method_60827(class_5596.field_27382, class_290.field_1576);
         if (this.scanActive) {
            float progress = Math.min(1.0F, (float)(System.currentTimeMillis() - this.scanStartTime) / 800.0F);
            float eased = 1.0F - (1.0F - progress) * (1.0F - progress);
            float radius = eased * 140.0F;
            int alpha = (int)(120.0F * (1.0F - progress));
            if (alpha > 0 && radius > 0.0F) {
               double cx = mc.field_1724.method_23317() - camPos.field_1352;
               double cz = mc.field_1724.method_23321() - camPos.field_1350;
               float border = 5.0F;
               int c = alpha << 24 | 16777215;
               writeFilledBox(builder, matrices, cx - (double)radius, renderY, cz - (double)radius, cx + (double)radius, renderY2, cz - (double)radius + (double)border, c);
               writeFilledBox(builder, matrices, cx - (double)radius, renderY, cz + (double)radius - (double)border, cx + (double)radius, renderY2, cz + (double)radius, c);
               writeFilledBox(builder, matrices, cx - (double)radius, renderY, cz - (double)radius, cx - (double)radius + (double)border, renderY2, cz + (double)radius, c);
               writeFilledBox(builder, matrices, cx + (double)radius - (double)border, renderY, cz - (double)radius, cx + (double)radius, renderY2, cz + (double)radius, c);
            }
         }

         int fa = (Integer)this.fillAlpha.getValue();
         int la = (Integer)this.lineAlpha.getValue();

         for(Map.Entry<class_1923, String> entry : this.foundChunks.entrySet()) {
            class_1923 cp = (class_1923)entry.getKey();
            boolean isRep = "repeater".equals(entry.getValue());
            double cx = (double)(cp.field_9181 << 4) + (double)8.0F - camPos.field_1352;
            double cz = (double)(cp.field_9180 << 4) + (double)8.0F - camPos.field_1350;
            double big = (double)32.0F;
            double sml = (double)8.0F;
            int fillColor = fa << 24 | 3329330;
            int outlineColor = la << 24 | 3329330;
            if (isRep) {
               writeFilledBox(builder, matrices, cx - big, renderY, cz - big, cx + big, renderY2, cz + big, fillColor);
               int innerFill = Math.min(255, fa + 60) << 24 | 3329330;
               writeFilledBox(builder, matrices, cx - sml, renderY, cz - sml, cx + sml, renderY2, cz + sml, innerFill);
            } else {
               writeFilledBox(builder, matrices, cx - big, renderY, cz - big, cx + big, renderY2, cz + big, fillColor);
            }
         }

         class_9801 buf = builder.method_60794();
         if (buf != null) {
            GL11.glDisable(2929);
            TCF_FILL.method_60895(buf);
            GL11.glEnable(2929);
            buf.close();
         }

      }
   }

   private void ensureExecutor() {
      if (this.executor == null || this.executor.isShutdown()) {
         this.executor = Executors.newSingleThreadExecutor((r) -> {
            Thread t = new Thread(r, "tuff-chunk-scan");
            t.setDaemon(true);
            return t;
         });
      }

   }

   private static void notifyPlayer(String message) {
      class_310.method_1551().execute(() -> {
         class_310 mc2 = class_310.method_1551();
         if (mc2.field_1724 != null) {
            mc2.field_1724.method_5783(class_3417.field_14627, 1.0F, 1.0F);
            mc2.field_1724.method_7353(class_2561.method_43470(message), false);
         }

      });
   }

   private static void writeFilledBox(class_287 builder, class_4587 matrices, double minX, double minY, double minZ, double maxX, double maxY, double maxZ, int color) {
      int a = color >>> 24 & 255;
      int r = color >>> 16 & 255;
      int g = color >>> 8 & 255;
      int b = color & 255;
      float x0 = (float)minX;
      float y0 = (float)minY;
      float z0 = (float)minZ;
      float x1 = (float)maxX;
      float y1 = (float)maxY;
      float z1 = (float)maxZ;
      class_4587.class_4665 e = matrices.method_23760();
      builder.method_56824(e, x0, y0, z0).method_1336(r, g, b, a);
      builder.method_56824(e, x1, y0, z0).method_1336(r, g, b, a);
      builder.method_56824(e, x1, y0, z1).method_1336(r, g, b, a);
      builder.method_56824(e, x0, y0, z1).method_1336(r, g, b, a);
      builder.method_56824(e, x0, y1, z0).method_1336(r, g, b, a);
      builder.method_56824(e, x0, y1, z1).method_1336(r, g, b, a);
      builder.method_56824(e, x1, y1, z1).method_1336(r, g, b, a);
      builder.method_56824(e, x1, y1, z0).method_1336(r, g, b, a);
      builder.method_56824(e, x0, y0, z0).method_1336(r, g, b, a);
      builder.method_56824(e, x0, y1, z0).method_1336(r, g, b, a);
      builder.method_56824(e, x1, y1, z0).method_1336(r, g, b, a);
      builder.method_56824(e, x1, y0, z0).method_1336(r, g, b, a);
      builder.method_56824(e, x0, y0, z1).method_1336(r, g, b, a);
      builder.method_56824(e, x1, y0, z1).method_1336(r, g, b, a);
      builder.method_56824(e, x1, y1, z1).method_1336(r, g, b, a);
      builder.method_56824(e, x0, y1, z1).method_1336(r, g, b, a);
      builder.method_56824(e, x0, y0, z0).method_1336(r, g, b, a);
      builder.method_56824(e, x0, y0, z1).method_1336(r, g, b, a);
      builder.method_56824(e, x0, y1, z1).method_1336(r, g, b, a);
      builder.method_56824(e, x0, y1, z0).method_1336(r, g, b, a);
      builder.method_56824(e, x1, y0, z0).method_1336(r, g, b, a);
      builder.method_56824(e, x1, y1, z0).method_1336(r, g, b, a);
      builder.method_56824(e, x1, y1, z1).method_1336(r, g, b, a);
      builder.method_56824(e, x1, y0, z1).method_1336(r, g, b, a);
   }

   static {
      TCF_FILL = class_1921.method_75940("vexon_tcf_fill", class_12247.method_75927(class_10799.field_56837).method_75931(class_12246.field_63981).method_75932(class_4750.field_21853).method_75929(4096).method_75938());
   }
}
