package com.vexon.module.render;

import com.mojang.blaze3d.vertex.VertexFormat.class_5596;
import com.vexon.module.Category;
import com.vexon.module.Module;
import com.vexon.module.setting.Setting;
import com.vexon.util.render.World3DRenderer;
import java.awt.Color;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.class_10799;
import net.minecraft.class_12246;
import net.minecraft.class_12247;
import net.minecraft.class_1921;
import net.minecraft.class_1923;
import net.minecraft.class_1937;
import net.minecraft.class_2246;
import net.minecraft.class_2338;
import net.minecraft.class_238;
import net.minecraft.class_243;
import net.minecraft.class_2586;
import net.minecraft.class_2595;
import net.minecraft.class_2605;
import net.minecraft.class_2609;
import net.minecraft.class_2611;
import net.minecraft.class_2614;
import net.minecraft.class_2627;
import net.minecraft.class_2636;
import net.minecraft.class_2669;
import net.minecraft.class_2680;
import net.minecraft.class_2818;
import net.minecraft.class_287;
import net.minecraft.class_289;
import net.minecraft.class_290;
import net.minecraft.class_3719;
import net.minecraft.class_4184;
import net.minecraft.class_4587;
import net.minecraft.class_4588;
import net.minecraft.class_4597;
import net.minecraft.class_9801;
import net.minecraft.class_12247.class_4750;
import org.lwjgl.opengl.GL11;

public final class StorageESP extends Module {
   public static StorageESP INSTANCE;
   private final Setting<Boolean> chest = new Setting<Boolean>("Chests", true);
   private final Setting<Boolean> trappedChest = new Setting<Boolean>("Trapped Chests", true);
   private final Setting<Boolean> enderChest = new Setting<Boolean>("Ender Chests", true);
   private final Setting<Boolean> spawner = new Setting<Boolean>("Spawners", true);
   private final Setting<Boolean> shulkerBox = new Setting<Boolean>("Shulker Boxes", true);
   private final Setting<Boolean> shulkerDye = new Setting<Boolean>("Shulker Dye Colors", true);
   private final Setting<Boolean> furnace = new Setting<Boolean>("Furnaces", true);
   private final Setting<Boolean> barrel = new Setting<Boolean>("Barrels", true);
   private final Setting<Boolean> hopper = new Setting<Boolean>("Hoppers", true);
   private final Setting<Boolean> enchantTable = new Setting<Boolean>("Enchanting Tables", true);
   private final Setting<Boolean> pistons = new Setting<Boolean>("Pistons", true);
   private final Setting<Boolean> tracers = new Setting<Boolean>("Tracers", true);
   private final Setting<Double> tracerWidth = new Setting<Double>("Tracer Width", (double)1.5F, (double)0.5F, (double)5.0F);
   private final Setting<Double> renderDistance = new Setting<Double>("Render Distance", (double)255.0F, (double)16.0F, (double)512.0F);
   private final Setting<Double> opacity = new Setting<Double>("Fill Opacity", (double)90.0F, (double)10.0F, (double)255.0F);
   private final Setting<Double> outlineOpacity = new Setting<Double>("Outline Opacity", (double)220.0F, (double)0.0F, (double)255.0F);
   private final Setting<Boolean> signalMode = new Setting<Boolean>("Signal Mode", false);
   private final Setting<Boolean> signalSpawnerOnly = new Setting<Boolean>("Signal Spawner Only", false);
   private final Setting<Boolean> bypassStorageLoad = new Setting<Boolean>("Bypass Storage Load", false);
   private final Setting<Double> signalYCutoff = new Setting<Double>("Signal Y Cutoff", (double)0.0F, (double)-64.0F, (double)320.0F);
   private final Setting<Double> signalWindowSec = new Setting<Double>("Signal Window (sec)", (double)5.0F, (double)1.0F, (double)30.0F);
   private final Setting<Double> minSignals = new Setting<Double>("Min Signals", (double)4.0F, (double)1.0F, (double)20.0F);
   private static final List<class_238> CACHED_PISTON_BOXES = new ArrayList();
   private static final Map<class_1923, SignalActivity> SIGNAL_ACTIVITY = new ConcurrentHashMap();
   private static final Set<class_2338> RENDERED_POSITIONS = new HashSet();
   private static long lastPistonScanTick = Long.MIN_VALUE;
   private static final class_1921 STORAGE_FILL;
   private static final class_1921 STORAGE_LINES;

   public StorageESP() {
      super("Storage ESP", Category.RENDER);
      INSTANCE = this;
      this.addSetting(this.chest);
      this.addSetting(this.trappedChest);
      this.addSetting(this.enderChest);
      this.addSetting(this.spawner);
      this.addSetting(this.shulkerBox);
      this.addSetting(this.shulkerDye);
      this.addSetting(this.furnace);
      this.addSetting(this.barrel);
      this.addSetting(this.hopper);
      this.addSetting(this.enchantTable);
      this.addSetting(this.pistons);
      this.addSetting(this.tracers);
      this.addSetting(this.tracerWidth);
      this.addSetting(this.renderDistance);
      this.addSetting(this.opacity);
      this.addSetting(this.outlineOpacity);
      this.addSetting(this.signalMode);
      this.addSetting(this.signalSpawnerOnly);
      this.addSetting(this.bypassStorageLoad);
      this.addSetting(this.signalYCutoff);
      this.addSetting(this.signalWindowSec);
      this.addSetting(this.minSignals);
   }

   public void onDisable() {
      SIGNAL_ACTIVITY.clear();
      RENDERED_POSITIONS.clear();
   }

   public void onRender(class_4587 matrices, float tickDelta) {
      if (mc.field_1687 != null && mc.field_1724 != null && matrices != null) {
         class_4597 consumers = mc.method_22940().method_23000();
         if (consumers != null) {
            int alpha = Math.max(0, Math.min(255, (int)Math.round((Double)this.opacity.getValue())));
            int outAlpha = Math.max(0, Math.min(255, (int)Math.round((Double)this.outlineOpacity.getValue())));
            int defaultColor = argb(alpha, 255, 196, 51);
            boolean isSignalMode = (Boolean)this.signalMode.getValue();
            boolean isSignalSpawnerOnly = isSignalMode && (Boolean)this.signalSpawnerOnly.getValue();
            boolean isBypassStorageLoad = (Boolean)this.bypassStorageLoad.getValue();
            int cutoffY = (int)Math.round((Double)this.signalYCutoff.getValue());
            int windowSec = (int)Math.round((Double)this.signalWindowSec.getValue());
            int minSig = (int)Math.round((Double)this.minSignals.getValue());
            boolean isTracers = (Boolean)this.tracers.getValue();
            float tracerW = ((Double)this.tracerWidth.getValue()).floatValue();
            double maxDist = (Double)this.renderDistance.getValue();
            double maxDistSq = maxDist * maxDist;
            class_4184 camera = World3DRenderer.getCamera();
            if (camera != null) {
               class_243 cameraPos = World3DRenderer.getCameraPos(camera);
               class_243 forward = World3DRenderer.getCameraForward(camera);
               class_243 tracerStart = forward.method_1021(0.3);
               class_287 fillBuilder = class_289.method_1348().method_60827(class_5596.field_27382, class_290.field_1576);
               World3DRenderer.WorldBatch tracerBatch = isTracers ? World3DRenderer.beginWorldBatch(matrices) : null;
               class_2338 playerPos = mc.field_1724.method_24515();
               int chunkRadius = Math.min(32, (int)Math.ceil(maxDist / (double)16.0F));

               for(int cx = -chunkRadius; cx <= chunkRadius; ++cx) {
                  for(int cz = -chunkRadius; cz <= chunkRadius; ++cz) {
                     class_2818 chunk = mc.field_1687.method_8497((playerPos.method_10263() >> 4) + cx, (playerPos.method_10260() >> 4) + cz);
                     if (chunk != null) {
                        RENDERED_POSITIONS.clear();

                        for(class_2586 blockEntity : chunk.method_12214().values()) {
                           if (isSignalMode && blockEntity.method_11016().method_10264() <= cutoffY && (!isSignalSpawnerOnly || blockEntity instanceof class_2636)) {
                              ((SignalActivity)SIGNAL_ACTIVITY.computeIfAbsent(chunk.method_12004(), (ignored) -> new SignalActivity())).record();
                           }

                           if ((!isSignalSpawnerOnly || blockEntity instanceof class_2636) && this.shouldRender(blockEntity)) {
                              class_2338 pos = blockEntity.method_11016();
                              double relX = (double)pos.method_10263() + (double)0.5F - cameraPos.field_1352;
                              double relY = (double)pos.method_10264() + (double)0.5F - cameraPos.field_1351;
                              double relZ = (double)pos.method_10260() + (double)0.5F - cameraPos.field_1350;
                              if (!(relX * relX + relY * relY + relZ * relZ > maxDistSq)) {
                                 int fillColor = this.colorFor(blockEntity, defaultColor, alpha);
                                 int outlineColor = this.colorFor(blockEntity, defaultColor, outAlpha);
                                 double minX = (double)pos.method_10263() + 0.03 - cameraPos.field_1352;
                                 double minY = (double)pos.method_10264() + 0.01 - cameraPos.field_1351;
                                 double minZ = (double)pos.method_10260() + 0.03 - cameraPos.field_1350;
                                 double maxX = (double)pos.method_10263() + 0.97 - cameraPos.field_1352;
                                 double maxY = (double)pos.method_10264() + 0.88 - cameraPos.field_1351;
                                 double maxZ = (double)pos.method_10260() + 0.97 - cameraPos.field_1350;
                                 writeFilledBox(fillBuilder, matrices, minX, minY, minZ, maxX, maxY, maxZ, fillColor);
                                 RENDERED_POSITIONS.add(pos);
                                 if (isTracers && tracerBatch != null && World3DRenderer.isWorldBoxVisible((double)pos.method_10263(), (double)pos.method_10264(), (double)pos.method_10260(), (double)(pos.method_10263() + 1), (double)(pos.method_10264() + 1), (double)(pos.method_10260() + 1))) {
                                    Color tColor = new Color(outlineColor, true);
                                    class_243 tracerEnd = new class_243(relX, relY, relZ);
                                    tracerBatch.renderLine(tColor, tracerStart, tracerEnd, tracerW);
                                 }
                              }
                           }
                        }

                        if (isBypassStorageLoad) {
                           for(class_2338 pos : chunk.method_12021()) {
                              if (!RENDERED_POSITIONS.contains(pos)) {
                                 class_2680 state = chunk.method_8320(pos);
                                 if (this.shouldRenderState(state)) {
                                    double relX = (double)pos.method_10263() + (double)0.5F - cameraPos.field_1352;
                                    double relY = (double)pos.method_10264() + (double)0.5F - cameraPos.field_1351;
                                    double relZ = (double)pos.method_10260() + (double)0.5F - cameraPos.field_1350;
                                    if (!(relX * relX + relY * relY + relZ * relZ > maxDistSq)) {
                                       int fillColor = this.colorForState(state, defaultColor, alpha);
                                       int outlineColor = this.colorForState(state, defaultColor, outAlpha);
                                       double minX = (double)pos.method_10263() + 0.03 - cameraPos.field_1352;
                                       double minY = (double)pos.method_10264() + 0.01 - cameraPos.field_1351;
                                       double minZ = (double)pos.method_10260() + 0.03 - cameraPos.field_1350;
                                       double maxX = (double)pos.method_10263() + 0.97 - cameraPos.field_1352;
                                       double maxY = (double)pos.method_10264() + 0.88 - cameraPos.field_1351;
                                       double maxZ = (double)pos.method_10260() + 0.97 - cameraPos.field_1350;
                                       writeFilledBox(fillBuilder, matrices, minX, minY, minZ, maxX, maxY, maxZ, fillColor);
                                       if (isTracers && tracerBatch != null && World3DRenderer.isWorldBoxVisible((double)pos.method_10263(), (double)pos.method_10264(), (double)pos.method_10260(), (double)(pos.method_10263() + 1), (double)(pos.method_10264() + 1), (double)(pos.method_10260() + 1))) {
                                          Color tColor = new Color(outlineColor, true);
                                          class_243 tracerEnd = new class_243(relX, relY, relZ);
                                          tracerBatch.renderLine(tColor, tracerStart, tracerEnd, tracerW);
                                       }
                                    }
                                 }
                              }
                           }
                        }
                     }
                  }
               }

               if ((Boolean)this.pistons.getValue()) {
                  updatePistonCache(mc.field_1687, playerPos);
                  int pistonColor = argb(alpha, 0, 255, 64);

                  for(class_238 box : CACHED_PISTON_BOXES) {
                     double minX = box.field_1323 - cameraPos.field_1352;
                     double minY = box.field_1322 - cameraPos.field_1351;
                     double minZ = box.field_1321 - cameraPos.field_1350;
                     double maxX = box.field_1320 - cameraPos.field_1352;
                     double maxY = box.field_1325 - cameraPos.field_1351;
                     double maxZ = box.field_1324 - cameraPos.field_1350;
                     writeFilledBox(fillBuilder, matrices, minX, minY, minZ, maxX, maxY, maxZ, pistonColor);
                  }
               }

               if (isSignalMode) {
                  int radiusChunks = 6;
                  int playerChunkX = mc.field_1724.method_31476().field_9181;
                  int playerChunkZ = mc.field_1724.method_31476().field_9180;
                  long windowMs = Math.max(1000L, (long)windowSec * 1000L);
                  int signalColor = argb(255, 255, 255, 255);

                  for(class_1923 chunkPos : new HashSet(SIGNAL_ACTIVITY.keySet())) {
                     SignalActivity activity;
                     if (Math.abs(chunkPos.field_9181 - playerChunkX) <= radiusChunks && Math.abs(chunkPos.field_9180 - playerChunkZ) <= radiusChunks && (activity = (SignalActivity)SIGNAL_ACTIVITY.get(chunkPos)) != null && activity.count(windowMs) >= minSig) {
                        double minX = (double)chunkPos.method_8326() - cameraPos.field_1352;
                        double minY = -0.2 - cameraPos.field_1351;
                        double minZ = (double)chunkPos.method_8328() - cameraPos.field_1350;
                        double maxX = minX + (double)16.0F;
                        double maxY = 0.3 - cameraPos.field_1351;
                        double maxZ = minZ + (double)16.0F;
                        writeFilledBox(fillBuilder, matrices, minX, minY, minZ, maxX, maxY, maxZ, signalColor);
                     }
                  }
               }

               if (fillBuilder != null) {
                  class_9801 fillBuffer = fillBuilder.method_60794();
                  if (fillBuffer != null) {
                     GL11.glDisable(2929);
                     STORAGE_FILL.method_60895(fillBuffer);
                     GL11.glEnable(2929);
                     fillBuffer.close();
                  }
               }

               if (tracerBatch != null) {
                  tracerBatch.flush();
               }

            }
         }
      }
   }

   private boolean shouldRender(class_2586 be) {
      if (be instanceof class_2595) {
         return (Boolean)this.chest.getValue();
      } else if (be instanceof class_2611) {
         return (Boolean)this.enderChest.getValue();
      } else if (be instanceof class_2627) {
         return (Boolean)this.shulkerBox.getValue();
      } else if (be instanceof class_2609) {
         return (Boolean)this.furnace.getValue();
      } else if (be instanceof class_3719) {
         return (Boolean)this.barrel.getValue();
      } else if (be instanceof class_2636) {
         return (Boolean)this.spawner.getValue();
      } else if (be instanceof class_2669) {
         return (Boolean)this.pistons.getValue();
      } else if (be instanceof class_2614) {
         return (Boolean)this.hopper.getValue();
      } else {
         return be instanceof class_2605 ? (Boolean)this.enchantTable.getValue() : false;
      }
   }

   private static void drawTracer(class_4587 matrices, class_4588 consumer, class_243 from, class_243 to, int color, float lineWidth) {
      int alpha = color >>> 24 & 255;
      int red = color >>> 16 & 255;
      int green = color >>> 8 & 255;
      int blue = color & 255;
      class_4587.class_4665 entry = matrices.method_23760();
      float nx = (float)(to.field_1352 - from.field_1352);
      float ny = (float)(to.field_1351 - from.field_1351);
      float nz = (float)(to.field_1350 - from.field_1350);
      float len = (float)Math.sqrt((double)(nx * nx + ny * ny + nz * nz));
      if (len > 0.0F) {
         nx /= len;
         ny /= len;
         nz /= len;
      } else {
         ny = 1.0F;
      }

      consumer.method_56824(entry, (float)from.field_1352, (float)from.field_1351, (float)from.field_1350).method_1336(red, green, blue, alpha).method_60831(entry, nx, ny, nz).method_75298(lineWidth);
      consumer.method_56824(entry, (float)to.field_1352, (float)to.field_1351, (float)to.field_1350).method_1336(red, green, blue, alpha).method_60831(entry, nx, ny, nz).method_75298(lineWidth);
   }

   private static void writeFilledBox(class_287 builder, class_4587 matrices, double minX, double minY, double minZ, double maxX, double maxY, double maxZ, int color) {
      int alpha = color >>> 24 & 255;
      int red = color >>> 16 & 255;
      int green = color >>> 8 & 255;
      int blue = color & 255;
      float x0 = (float)minX;
      float y0 = (float)minY;
      float z0 = (float)minZ;
      float x1 = (float)maxX;
      float y1 = (float)maxY;
      float z1 = (float)maxZ;
      class_4587.class_4665 entry = matrices.method_23760();
      builder.method_56824(entry, x0, y0, z0).method_1336(red, green, blue, alpha);
      builder.method_56824(entry, x1, y0, z0).method_1336(red, green, blue, alpha);
      builder.method_56824(entry, x1, y0, z1).method_1336(red, green, blue, alpha);
      builder.method_56824(entry, x0, y0, z1).method_1336(red, green, blue, alpha);
      builder.method_56824(entry, x0, y1, z0).method_1336(red, green, blue, alpha);
      builder.method_56824(entry, x0, y1, z1).method_1336(red, green, blue, alpha);
      builder.method_56824(entry, x1, y1, z1).method_1336(red, green, blue, alpha);
      builder.method_56824(entry, x1, y1, z0).method_1336(red, green, blue, alpha);
      builder.method_56824(entry, x0, y0, z0).method_1336(red, green, blue, alpha);
      builder.method_56824(entry, x0, y1, z0).method_1336(red, green, blue, alpha);
      builder.method_56824(entry, x1, y1, z0).method_1336(red, green, blue, alpha);
      builder.method_56824(entry, x1, y0, z0).method_1336(red, green, blue, alpha);
      builder.method_56824(entry, x0, y0, z1).method_1336(red, green, blue, alpha);
      builder.method_56824(entry, x1, y0, z1).method_1336(red, green, blue, alpha);
      builder.method_56824(entry, x1, y1, z1).method_1336(red, green, blue, alpha);
      builder.method_56824(entry, x0, y1, z1).method_1336(red, green, blue, alpha);
      builder.method_56824(entry, x0, y0, z0).method_1336(red, green, blue, alpha);
      builder.method_56824(entry, x0, y0, z1).method_1336(red, green, blue, alpha);
      builder.method_56824(entry, x0, y1, z1).method_1336(red, green, blue, alpha);
      builder.method_56824(entry, x0, y1, z0).method_1336(red, green, blue, alpha);
      builder.method_56824(entry, x1, y0, z0).method_1336(red, green, blue, alpha);
      builder.method_56824(entry, x1, y1, z0).method_1336(red, green, blue, alpha);
      builder.method_56824(entry, x1, y1, z1).method_1336(red, green, blue, alpha);
      builder.method_56824(entry, x1, y0, z1).method_1336(red, green, blue, alpha);
   }

   private static void updatePistonCache(class_1937 world, class_2338 playerPos) {
      long tick = world.method_75260();
      if (tick != lastPistonScanTick && tick % 20L == 0L) {
         lastPistonScanTick = tick;
         CACHED_PISTON_BOXES.clear();
         int centerChunkX = playerPos.method_10263() >> 4;
         int centerChunkZ = playerPos.method_10260() >> 4;
         int minY = Math.max(playerPos.method_10264() - 16, world.method_31607());
         int maxY = Math.min(playerPos.method_10264() + 16, world.method_31600());
         class_2338.class_2339 pos = new class_2338.class_2339();

         for(int cx = -3; cx <= 3; ++cx) {
            for(int cz = -3; cz <= 3; ++cz) {
               class_2818 chunk = world.method_8497(centerChunkX + cx, centerChunkZ + cz);
               if (chunk != null) {
                  class_2338 start = chunk.method_12004().method_8323();
                  int minX = start.method_10263();
                  int minZ = start.method_10260();

                  for(int x = minX; x <= minX + 15; ++x) {
                     for(int z = minZ; z <= minZ + 15; ++z) {
                        for(int y = minY; y <= maxY; ++y) {
                           pos.method_10103(x, y, z);
                           class_2680 state = chunk.method_8320(pos);
                           if (state.method_27852(class_2246.field_10560) || state.method_27852(class_2246.field_10615)) {
                              CACHED_PISTON_BOXES.add(new class_238(pos.method_10062()));
                           }
                        }
                     }
                  }
               }
            }
         }

      }
   }

   private int colorFor(class_2586 blockEntity, int defaultColor, int alpha) {
      if (blockEntity instanceof class_2595) {
         return argb(alpha, 156, 91, 0);
      } else if (blockEntity instanceof class_2611) {
         return argb(alpha, 94, 22, 184);
      } else if (blockEntity instanceof class_2627) {
         class_2627 she = (class_2627)blockEntity;
         if ((Boolean)this.shulkerDye.getValue()) {
            int dyeColor = this.shulkerDyeColor(blockEntity, alpha);
            if (dyeColor != -1) {
               return dyeColor;
            }
         }

         return argb(alpha, 134, 0, 158);
      } else if (blockEntity instanceof class_2609) {
         return argb(alpha, 128, 128, 128);
      } else if (blockEntity instanceof class_3719) {
         return argb(alpha, 139, 69, 19);
      } else if (blockEntity instanceof class_2636) {
         return argb(255, 138, 126, 166);
      } else if (blockEntity instanceof class_2669) {
         return argb(alpha, 0, 255, 64);
      } else if (blockEntity instanceof class_2614) {
         return argb(alpha, 35, 226, 0);
      } else {
         return blockEntity instanceof class_2605 ? argb(alpha, 80, 80, 255) : defaultColor;
      }
   }

   private int shulkerDyeColor(class_2586 be, int alpha) {
      class_2680 state = be.method_11010();
      if (state.method_27852(class_2246.field_10199)) {
         return argb(alpha, 240, 240, 240);
      } else if (state.method_27852(class_2246.field_10407)) {
         return argb(alpha, 245, 120, 35);
      } else if (state.method_27852(class_2246.field_10063)) {
         return argb(alpha, 198, 77, 196);
      } else if (state.method_27852(class_2246.field_10203)) {
         return argb(alpha, 58, 175, 217);
      } else if (state.method_27852(class_2246.field_10600)) {
         return argb(alpha, 250, 214, 40);
      } else if (state.method_27852(class_2246.field_10275)) {
         return argb(alpha, 100, 189, 38);
      } else if (state.method_27852(class_2246.field_10051)) {
         return argb(alpha, 243, 139, 170);
      } else if (state.method_27852(class_2246.field_10140)) {
         return argb(alpha, 74, 74, 74);
      } else if (state.method_27852(class_2246.field_10320)) {
         return argb(alpha, 157, 157, 151);
      } else if (state.method_27852(class_2246.field_10532)) {
         return argb(alpha, 21, 137, 145);
      } else if (state.method_27852(class_2246.field_10268)) {
         return argb(alpha, 121, 42, 172);
      } else if (state.method_27852(class_2246.field_10605)) {
         return argb(alpha, 46, 51, 160);
      } else if (state.method_27852(class_2246.field_10373)) {
         return argb(alpha, 127, 85, 48);
      } else if (state.method_27852(class_2246.field_10055)) {
         return argb(alpha, 84, 109, 27);
      } else if (state.method_27852(class_2246.field_10068)) {
         return argb(alpha, 159, 34, 34);
      } else {
         return state.method_27852(class_2246.field_10371) ? argb(alpha, 28, 21, 25) : -1;
      }
   }

   private boolean shouldRenderState(class_2680 state) {
      if (!state.method_27852(class_2246.field_10034) && !state.method_27852(class_2246.field_10380)) {
         if (state.method_27852(class_2246.field_10443)) {
            return (Boolean)this.enderChest.getValue();
         } else if (state.method_27852(class_2246.field_16328)) {
            return (Boolean)this.barrel.getValue();
         } else if (state.method_27852(class_2246.field_10260)) {
            return (Boolean)this.spawner.getValue();
         } else if (isShulkerState(state)) {
            return (Boolean)this.shulkerBox.getValue();
         } else if (!state.method_27852(class_2246.field_10181) && !state.method_27852(class_2246.field_16333) && !state.method_27852(class_2246.field_16334)) {
            if (!state.method_27852(class_2246.field_10560) && !state.method_27852(class_2246.field_10615)) {
               if (state.method_27852(class_2246.field_10312)) {
                  return (Boolean)this.hopper.getValue();
               } else {
                  return state.method_27852(class_2246.field_10485) ? (Boolean)this.enchantTable.getValue() : false;
               }
            } else {
               return (Boolean)this.pistons.getValue();
            }
         } else {
            return (Boolean)this.furnace.getValue();
         }
      } else {
         return (Boolean)this.chest.getValue() || (Boolean)this.trappedChest.getValue();
      }
   }

   private int colorForState(class_2680 state, int defaultColor, int alpha) {
      if (state.method_27852(class_2246.field_10034)) {
         return argb(alpha, 156, 91, 0);
      } else if (state.method_27852(class_2246.field_10380)) {
         return argb(alpha, 200, 91, 0);
      } else if (state.method_27852(class_2246.field_10443)) {
         return argb(alpha, 94, 22, 184);
      } else if (isShulkerState(state)) {
         return argb(alpha, 134, 0, 158);
      } else if (!state.method_27852(class_2246.field_10181) && !state.method_27852(class_2246.field_16333) && !state.method_27852(class_2246.field_16334)) {
         if (state.method_27852(class_2246.field_16328)) {
            return argb(alpha, 139, 69, 19);
         } else if (state.method_27852(class_2246.field_10260)) {
            return argb(255, 138, 126, 166);
         } else if (!state.method_27852(class_2246.field_10560) && !state.method_27852(class_2246.field_10615)) {
            if (state.method_27852(class_2246.field_10312)) {
               return argb(alpha, 35, 226, 0);
            } else {
               return state.method_27852(class_2246.field_10485) ? argb(alpha, 80, 80, 255) : defaultColor;
            }
         } else {
            return argb(alpha, 0, 255, 64);
         }
      } else {
         return argb(alpha, 128, 128, 128);
      }
   }

   private static boolean isShulkerState(class_2680 state) {
      return state.method_27852(class_2246.field_10603) || state.method_27852(class_2246.field_10199) || state.method_27852(class_2246.field_10407) || state.method_27852(class_2246.field_10063) || state.method_27852(class_2246.field_10203) || state.method_27852(class_2246.field_10600) || state.method_27852(class_2246.field_10275) || state.method_27852(class_2246.field_10051) || state.method_27852(class_2246.field_10140) || state.method_27852(class_2246.field_10320) || state.method_27852(class_2246.field_10532) || state.method_27852(class_2246.field_10268) || state.method_27852(class_2246.field_10605) || state.method_27852(class_2246.field_10373) || state.method_27852(class_2246.field_10055) || state.method_27852(class_2246.field_10068) || state.method_27852(class_2246.field_10371);
   }

   private static int argb(int alpha, int red, int green, int blue) {
      int a = Math.max(0, Math.min(255, alpha));
      return a << 24 | red << 16 | green << 8 | blue;
   }

   static {
      STORAGE_FILL = class_1921.method_75940("vexon_storage_fill", class_12247.method_75927(class_10799.field_56837).method_75931(class_12246.field_63981).method_75932(class_4750.field_21853).method_75929(8192).method_75938());
      STORAGE_LINES = class_1921.method_75940("vexon_storage_lines", class_12247.method_75927(class_10799.field_56833).method_75931(class_12246.field_63980).method_75932(class_4750.field_21853).method_75929(2048).method_75938());
   }

   private static final class SignalActivity {
      private final ArrayDeque<Long> hits = new ArrayDeque();

      void record() {
         this.hits.addLast(System.currentTimeMillis());
         this.trim(30000L);
      }

      int count(long windowMs) {
         this.trim(windowMs);
         return this.hits.size();
      }

      private void trim(long windowMs) {
         long cutoff = System.currentTimeMillis() - windowMs;

         while(!this.hits.isEmpty() && (Long)this.hits.peekFirst() < cutoff) {
            this.hits.removeFirst();
         }

      }
   }
}
