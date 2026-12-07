package com.vexon.module.render;

import com.vexon.module.Category;
import com.vexon.module.Module;
import com.vexon.module.setting.Setting;
import com.vexon.util.render.World3DRenderer;
import java.awt.Color;
import java.util.ArrayDeque;
import java.util.Map;
import java.util.Objects;
import java.util.Queue;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import net.minecraft.class_12249;
import net.minecraft.class_1923;
import net.minecraft.class_2246;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_238;
import net.minecraft.class_243;
import net.minecraft.class_2680;
import net.minecraft.class_2818;
import net.minecraft.class_2826;
import net.minecraft.class_3532;
import net.minecraft.class_4184;
import net.minecraft.class_4587;
import net.minecraft.class_4588;
import net.minecraft.class_4597;
import net.minecraft.class_638;
import net.minecraft.class_9799;
import org.lwjgl.opengl.GL11;

public final class HoleESP extends Module {
   private final Setting<Double> fillAlpha = new Setting<Double>("Fill Alpha", (double)60.0F, (double)0.0F, (double)255.0F);
   private final Setting<Color> color = new Setting<Color>("Color", new Color(255, 100, 0));
   private final Setting<Double> range = new Setting<Double>("Range", (double)64.0F, (double)16.0F, (double)128.0F);
   private final Setting<Boolean> gradientFill = new Setting<Boolean>("Gradient Fill", true);
   private final Map<Long, ChunkScanState> chunkStates = new ConcurrentHashMap();
   private final Queue<Long> pendingChunks = new ArrayDeque();
   private final Set<Long> queuedChunkKeys = ConcurrentHashMap.newKeySet();
   private final Set<HoleEntry> holes = ConcurrentHashMap.newKeySet();
   private ExecutorService scanExecutor;
   private class_638 trackedWorld;

   public HoleESP() {
      super("Hole ESP", Category.RENDER);
      this.addSetting(this.fillAlpha);
      this.addSetting(this.color);
      this.addSetting(this.range);
      this.addSetting(this.gradientFill);
   }

   public void onEnable() {
      this.trackedWorld = mc.field_1687;
      this.ensureExecutor();
      this.resetCaches();
   }

   public void onDisable() {
      ExecutorService executor = this.scanExecutor;
      this.scanExecutor = null;
      if (executor != null) {
         executor.shutdown();

         try {
            if (!executor.awaitTermination(500L, TimeUnit.MILLISECONDS)) {
               executor.shutdownNow();
            }
         } catch (InterruptedException var3) {
            executor.shutdownNow();
            Thread.currentThread().interrupt();
         }
      }

      this.resetCaches();
      this.trackedWorld = null;
   }

   public void onTick() {
      if (mc.field_1687 != null && mc.field_1724 != null) {
         if (mc.field_1687 != this.trackedWorld) {
            this.trackedWorld = mc.field_1687;
            this.resetCaches();
         }

         this.ensureExecutor();

         for(ChunkScanState state : this.chunkStates.values()) {
            state.inRange = false;
         }

         int chunkRadius = Math.max(1, class_3532.method_15340((int)Math.round((Double)this.range.getValue()), 16, 128) / 16);
         int playerChunkX = mc.field_1724.method_31476().field_9181;
         int playerChunkZ = mc.field_1724.method_31476().field_9180;

         for(int chunkX = playerChunkX - chunkRadius; chunkX <= playerChunkX + chunkRadius; ++chunkX) {
            for(int chunkZ = playerChunkZ - chunkRadius; chunkZ <= playerChunkZ + chunkRadius; ++chunkZ) {
               if (mc.field_1687.method_2935().method_12126(chunkX, chunkZ, false) != null) {
                  long key = class_1923.method_8331(chunkX, chunkZ);
                  ChunkScanState state = (ChunkScanState)this.chunkStates.get(key);
                  if (state != null) {
                     state.inRange = true;
                  } else if (this.queuedChunkKeys.add(key)) {
                     this.pendingChunks.add(key);
                  }
               }
            }
         }

         if (this.scanExecutor != null && mc.field_1687 != null) {
            int processed = 0;

            while(!this.pendingChunks.isEmpty() && processed < 200) {
               Long key = (Long)this.pendingChunks.poll();
               if (key != null) {
                  this.queuedChunkKeys.remove(key);
                  int chunkX = class_1923.method_8325(key);
                  int chunkZ = class_1923.method_8332(key);
                  class_2818 chunk = mc.field_1687.method_2935().method_12126(chunkX, chunkZ, false);
                  if (chunk != null) {
                     this.chunkStates.put(key, new ChunkScanState(chunkX, chunkZ));
                     this.scanExecutor.execute(() -> this.scanChunk(chunk));
                     ++processed;
                  }
               }
            }
         }

         this.chunkStates.entrySet().removeIf((entry) -> !((ChunkScanState)entry.getValue()).inRange);
         Set<Long> activeChunks = this.chunkStates.keySet();
         this.holes.removeIf((entry) -> {
            class_238 box = entry.box;
            int chunkX = (int)Math.floor(box.method_1005().field_1352) >> 4;
            int chunkZ = (int)Math.floor(box.method_1005().field_1350) >> 4;
            return !activeChunks.contains(class_1923.method_8331(chunkX, chunkZ));
         });
      }
   }

   public void onRender(class_4587 matrices, float tickDelta) {
      if (mc.field_1687 != null && mc.field_1724 != null && !this.holes.isEmpty()) {
         class_4184 camera = World3DRenderer.getCamera();
         if (camera != null) {
            class_243 cameraPos = World3DRenderer.getCameraPos(camera);
            int alpha = class_3532.method_15340((int)Math.round((Double)this.fillAlpha.getValue()), 0, 255);
            boolean gradient = (Boolean)this.gradientFill.getValue();
            class_9799 allocator = new class_9799(2097152);
            class_4597.class_4598 immediate = class_4597.method_22991(allocator);
            class_4588 consumer = immediate.method_73477(class_12249.method_76019());
            class_4587.class_4665 entry = matrices.method_23760();
            boolean drewAnything = false;

            for(HoleEntry hole : this.holes) {
               class_238 box = hole.box;
               if (World3DRenderer.isWorldBoxVisible(box.field_1323, box.field_1322, box.field_1321, box.field_1320, box.field_1325, box.field_1324)) {
                  Color baseColor = this.color.getValue();
                  Color fillColor = withAlpha(baseColor, alpha);
                  class_238 relative = new class_238(box.field_1323 - cameraPos.field_1352, box.field_1322 - cameraPos.field_1351, box.field_1321 - cameraPos.field_1350, box.field_1320 - cameraPos.field_1352, box.field_1325 - cameraPos.field_1351, box.field_1324 - cameraPos.field_1350);
                  if (gradient) {
                     drawGradientFill(consumer, entry, relative, baseColor, alpha);
                  } else {
                     int argb = colorToArgb(fillColor);
                     drawSolidQuad(consumer, entry, (float)relative.field_1323, (float)relative.field_1322, (float)relative.field_1321, (float)relative.field_1320, (float)relative.field_1322, (float)relative.field_1321, (float)relative.field_1320, (float)relative.field_1322, (float)relative.field_1324, (float)relative.field_1323, (float)relative.field_1322, (float)relative.field_1324, argb);
                     drawSolidQuad(consumer, entry, (float)relative.field_1323, (float)relative.field_1325, (float)relative.field_1321, (float)relative.field_1323, (float)relative.field_1325, (float)relative.field_1324, (float)relative.field_1320, (float)relative.field_1325, (float)relative.field_1324, (float)relative.field_1320, (float)relative.field_1325, (float)relative.field_1321, argb);
                     drawSolidQuad(consumer, entry, (float)relative.field_1323, (float)relative.field_1322, (float)relative.field_1321, (float)relative.field_1323, (float)relative.field_1325, (float)relative.field_1321, (float)relative.field_1320, (float)relative.field_1325, (float)relative.field_1321, (float)relative.field_1320, (float)relative.field_1322, (float)relative.field_1321, argb);
                     drawSolidQuad(consumer, entry, (float)relative.field_1323, (float)relative.field_1322, (float)relative.field_1324, (float)relative.field_1320, (float)relative.field_1322, (float)relative.field_1324, (float)relative.field_1320, (float)relative.field_1325, (float)relative.field_1324, (float)relative.field_1323, (float)relative.field_1325, (float)relative.field_1324, argb);
                     drawSolidQuad(consumer, entry, (float)relative.field_1323, (float)relative.field_1322, (float)relative.field_1321, (float)relative.field_1323, (float)relative.field_1322, (float)relative.field_1324, (float)relative.field_1323, (float)relative.field_1325, (float)relative.field_1324, (float)relative.field_1323, (float)relative.field_1325, (float)relative.field_1321, argb);
                     drawSolidQuad(consumer, entry, (float)relative.field_1320, (float)relative.field_1322, (float)relative.field_1321, (float)relative.field_1320, (float)relative.field_1325, (float)relative.field_1321, (float)relative.field_1320, (float)relative.field_1325, (float)relative.field_1324, (float)relative.field_1320, (float)relative.field_1322, (float)relative.field_1324, argb);
                  }

                  drewAnything = true;
               }
            }

            if (!drewAnything) {
               allocator.close();
            } else {
               boolean depthEnabled = GL11.glIsEnabled(2929);
               GL11.glDisable(2929);
               GL11.glDepthMask(false);
               immediate.method_22993();
               GL11.glDepthMask(true);
               if (depthEnabled) {
                  GL11.glEnable(2929);
               }

               allocator.close();
            }
         }
      }
   }

   private void scanChunk(class_2818 chunk) {
      class_638 world = mc.field_1687;
      if (world != null && world == this.trackedWorld && this.isEnabled()) {
         class_2826[] sections = chunk.method_12006();
         int bottomY = world.method_31607();
         int topY = world.method_31607() + world.method_31605();
         int sectionBaseY = bottomY;

         for(class_2826 section : sections) {
            if (section != null && !section.method_38292()) {
               for(int z = 0; z < 16; ++z) {
                  for(int x = 0; x < 16; ++x) {
                     for(int y = 0; y < 16; ++y) {
                        int worldY = sectionBaseY + y;
                        if (worldY > bottomY && worldY < topY) {
                           class_2338 pos = new class_2338(chunk.method_12004().method_8326() + x, worldY, chunk.method_12004().method_8328() + z);
                           this.checkSingleHole(pos);
                           this.checkWideHoles(pos);
                        }
                     }
                  }
               }
            }

            sectionBaseY += 16;
         }

      }
   }

   private void checkSingleHole(class_2338 pos) {
      if (isSingleHole(pos) && !isSingleHole(pos.method_10084())) {
         class_2338.class_2339 floor = pos.method_25503();

         while(isSingleHole(floor)) {
            floor.method_10098(class_2350.field_11033);
         }

         int depth = pos.method_10264() - floor.method_10264();
         if (depth >= 7) {
            class_238 holeBox = new class_238((double)pos.method_10263(), (double)(floor.method_10264() + 1), (double)pos.method_10260(), (double)(pos.method_10263() + 1), (double)(pos.method_10264() + 1), (double)(pos.method_10260() + 1));
            if (!this.hasOverlappingHole(holeBox)) {
               this.holes.add(new HoleEntry(holeBox, depth, true));
            }

         }
      }
   }

   private void checkWideHoles(class_2338 pos) {
      if (isEastHole(pos) && !isEastHole(pos.method_10084())) {
         class_2338.class_2339 floor = pos.method_25503();

         while(isEastHole(floor)) {
            floor.method_10098(class_2350.field_11033);
         }

         int depth = pos.method_10264() - floor.method_10264();
         class_238 holeBox = new class_238((double)pos.method_10263(), (double)(floor.method_10264() + 1), (double)pos.method_10260(), (double)(pos.method_10263() + 3), (double)(pos.method_10264() + 1), (double)(pos.method_10260() + 1));
         if (depth >= 7 && !this.hasOverlappingHole(holeBox)) {
            this.holes.add(new HoleEntry(holeBox, depth, false));
         }
      }

      if (isSouthHole(pos) && !isSouthHole(pos.method_10084())) {
         class_2338.class_2339 floor = pos.method_25503();

         while(isSouthHole(floor)) {
            floor.method_10098(class_2350.field_11033);
         }

         int depth = pos.method_10264() - floor.method_10264();
         class_238 holeBox = new class_238((double)pos.method_10263(), (double)(floor.method_10264() + 1), (double)pos.method_10260(), (double)(pos.method_10263() + 1), (double)(pos.method_10264() + 1), (double)(pos.method_10260() + 3));
         if (depth >= 7 && !this.hasOverlappingHole(holeBox)) {
            this.holes.add(new HoleEntry(holeBox, depth, false));
         }
      }

   }

   private boolean hasOverlappingHole(class_238 box) {
      for(HoleEntry hole : this.holes) {
         if (hole.box.equals(box) || hole.box.method_994(box)) {
            return true;
         }
      }

      return false;
   }

   private static boolean isSolidForHole(class_2338 pos) {
      if (mc.field_1687 == null) {
         return false;
      } else {
         class_2680 state = mc.field_1687.method_8320(pos);
         return !state.method_26215() && state.method_26204() != class_2246.field_10503 && state.method_26204() != class_2246.field_9988 && state.method_26204() != class_2246.field_10539 && state.method_26204() != class_2246.field_10335 && state.method_26204() != class_2246.field_10098 && state.method_26204() != class_2246.field_10035 && state.method_26204() != class_2246.field_42731 && state.method_26204() != class_2246.field_37551 && state.method_26204() != class_2246.field_28673 && state.method_26204() != class_2246.field_28674 && state.method_26204() != class_2246.field_10033 && state.method_26204() != class_2246.field_10285 && state.method_26204() != class_2246.field_10597 && state.method_26204() != class_2246.field_28675 && state.method_26204() != class_2246.field_28676 && state.method_26204() != class_2246.field_22123 && state.method_26204() != class_2246.field_22124 && state.method_26204() != class_2246.field_23078 && state.method_26204() != class_2246.field_23079 && state.method_26204() != class_2246.field_28411 && state.method_26204() != class_2246.field_28686 && state.method_26204() != class_2246.field_28677 && state.method_26204() != class_2246.field_10211 && state.method_26204() != class_2246.field_10108 && state.method_26204() != class_2246.field_9993 && state.method_26204() != class_2246.field_10463 && state.method_26204() != class_2246.field_10376 && state.method_26204() != class_2246.field_10238 && state.method_26204() != class_2246.field_10479 && state.method_26204() != class_2246.field_10214 && state.method_26204() != class_2246.field_10112 && state.method_26204() != class_2246.field_10313 && state.method_26204() != class_2246.field_10424 && state.method_26204() != class_2246.field_10428 && state.method_26204() != class_2246.field_16999;
      }
   }

   private static boolean isSingleHole(class_2338 pos) {
      return isAirHoleBlock(pos) && isSolidForHole(pos.method_10095()) && isSolidForHole(pos.method_10072()) && isSolidForHole(pos.method_10078()) && isSolidForHole(pos.method_10067());
   }

   private static boolean isEastHole(class_2338 pos) {
      return isAirHoleBlock(pos) && isAirHoleBlock(pos.method_10078()) && isAirHoleBlock(pos.method_10089(2)) && isSolidForHole(pos.method_10095()) && isSolidForHole(pos.method_10072()) && isSolidForHole(pos.method_10067()) && isSolidForHole(pos.method_10089(3));
   }

   private static boolean isSouthHole(class_2338 pos) {
      return isAirHoleBlock(pos) && isAirHoleBlock(pos.method_10072()) && isAirHoleBlock(pos.method_10077(2)) && isSolidForHole(pos.method_10078()) && isSolidForHole(pos.method_10067()) && isSolidForHole(pos.method_10095()) && isSolidForHole(pos.method_10077(3));
   }

   private static boolean isAirHoleBlock(class_2338 pos) {
      if (mc.field_1687 == null) {
         return false;
      } else if (!mc.field_1687.method_8320(pos).method_26215()) {
         return false;
      } else {
         class_2680 below = mc.field_1687.method_8320(pos.method_10074());
         class_2680 above = mc.field_1687.method_8320(pos.method_10084());
         return !isPlantBlock(below) && !isPlantBlock(above) && !isIgnoredBlock(below) && !isIgnoredBlock(above);
      }
   }

   private static boolean isPlantBlock(class_2680 state) {
      return state.method_26204() == class_2246.field_9993 || state.method_26204() == class_2246.field_10463 || state.method_26204() == class_2246.field_10376 || state.method_26204() == class_2246.field_10238 || state.method_26204() == class_2246.field_10597 || state.method_26204() == class_2246.field_28675 || state.method_26204() == class_2246.field_28676 || state.method_26204() == class_2246.field_22123 || state.method_26204() == class_2246.field_22124 || state.method_26204() == class_2246.field_23078 || state.method_26204() == class_2246.field_23079 || state.method_26204() == class_2246.field_28411 || state.method_26204() == class_2246.field_28686 || state.method_26204() == class_2246.field_28677;
   }

   private static boolean isIgnoredBlock(class_2680 state) {
      return state.method_26204() == class_2246.field_10167 || state.method_26204() == class_2246.field_10425 || state.method_26204() == class_2246.field_10025 || state.method_26204() == class_2246.field_10546 || state.method_26204() == class_2246.field_10620 || state.method_26204() == class_2246.field_10132 || state.method_26204() == class_2246.field_10020 || state.method_26204() == class_2246.field_10343;
   }

   private void resetCaches() {
      this.chunkStates.clear();
      this.pendingChunks.clear();
      this.queuedChunkKeys.clear();
      this.holes.clear();
   }

   private void ensureExecutor() {
      if (this.scanExecutor == null || this.scanExecutor.isShutdown()) {
         this.scanExecutor = Executors.newFixedThreadPool(2, (runnable) -> {
            Thread thread = new Thread(runnable, "vexon-hole-esp");
            thread.setDaemon(true);
            return thread;
         });
      }
   }

   private static Color withAlpha(Color color, int alpha) {
      return new Color(color.getRed(), color.getGreen(), color.getBlue(), class_3532.method_15340(alpha, 0, 255));
   }

   private static int colorToArgb(Color color) {
      return color.getAlpha() << 24 | color.getRed() << 16 | color.getGreen() << 8 | color.getBlue();
   }

   private static void drawGradientFill(class_4588 consumer, class_4587.class_4665 entry, class_238 box, Color color, int alpha) {
      double height = Math.max(0.001, box.field_1325 - box.field_1322);
      int slices = Math.max(1, class_3532.method_15384(height));
      int minAlpha = Math.max(6, Math.round((float)alpha * 0.18F));
      float minX = (float)box.field_1323;
      float minZ = (float)box.field_1321;
      float maxX = (float)box.field_1320;
      float maxZ = (float)box.field_1324;
      int topColor = 0;
      int bottomColor = 0;

      for(int slice = 0; slice < slices; ++slice) {
         double startT = (double)slice / (double)slices;
         double endT = (double)(slice + 1) / (double)slices;
         float sliceMinY = (float)class_3532.method_16436(startT, box.field_1322, box.field_1325);
         float sliceMaxY = (float)class_3532.method_16436(endT, box.field_1322, box.field_1325);
         float startFade = 1.0F - (float)slice / (float)Math.max(1, slices - 1);
         float endFade = 1.0F - (float)(slice + 1) / (float)Math.max(1, slices);
         int lowerArgb = colorToArgb(withAlpha(color, Math.max(minAlpha, Math.round((float)alpha * startFade))));
         int upperArgb = colorToArgb(withAlpha(color, Math.max(minAlpha, Math.round((float)alpha * endFade))));
         if (slice == 0) {
            bottomColor = lowerArgb;
         }

         if (slice == slices - 1) {
            topColor = upperArgb;
         }

         drawGradientQuad(consumer, entry, minX, sliceMinY, minZ, minX, sliceMaxY, minZ, maxX, sliceMaxY, minZ, maxX, sliceMinY, minZ, lowerArgb, upperArgb);
         drawGradientQuad(consumer, entry, minX, sliceMinY, maxZ, maxX, sliceMinY, maxZ, maxX, sliceMaxY, maxZ, minX, sliceMaxY, maxZ, lowerArgb, upperArgb);
         drawGradientQuad(consumer, entry, minX, sliceMinY, minZ, minX, sliceMinY, maxZ, minX, sliceMaxY, maxZ, minX, sliceMaxY, minZ, lowerArgb, upperArgb);
         drawGradientQuad(consumer, entry, maxX, sliceMinY, minZ, maxX, sliceMaxY, minZ, maxX, sliceMaxY, maxZ, maxX, sliceMinY, maxZ, lowerArgb, upperArgb);
      }

      drawSolidQuad(consumer, entry, minX, (float)box.field_1325, minZ, minX, (float)box.field_1325, maxZ, maxX, (float)box.field_1325, maxZ, maxX, (float)box.field_1325, minZ, topColor);
      drawSolidQuad(consumer, entry, minX, (float)box.field_1322, minZ, maxX, (float)box.field_1322, minZ, maxX, (float)box.field_1322, maxZ, minX, (float)box.field_1322, maxZ, bottomColor);
   }

   private static void drawGradientQuad(class_4588 consumer, class_4587.class_4665 entry, float x1, float y1, float z1, float x2, float y2, float z2, float x3, float y3, float z3, float x4, float y4, float z4, int color1, int color2) {
      consumer.method_56824(entry, x1, y1, z1).method_39415(color1);
      consumer.method_56824(entry, x2, y2, z2).method_39415(color2);
      consumer.method_56824(entry, x3, y3, z3).method_39415(color2);
      consumer.method_56824(entry, x4, y4, z4).method_39415(color1);
   }

   private static void drawSolidQuad(class_4588 consumer, class_4587.class_4665 entry, float x1, float y1, float z1, float x2, float y2, float z2, float x3, float y3, float z3, float x4, float y4, float z4, int color) {
      consumer.method_56824(entry, x1, y1, z1).method_39415(color);
      consumer.method_56824(entry, x2, y2, z2).method_39415(color);
      consumer.method_56824(entry, x3, y3, z3).method_39415(color);
      consumer.method_56824(entry, x4, y4, z4).method_39415(color);
   }

   private static final class HoleEntry {
      final class_238 box;
      private final int depth;
      private final boolean bedrockHole;
      private final long createdAtMs;

      HoleEntry(class_238 box, int depth, boolean bedrockHole) {
         this.box = box;
         this.depth = depth;
         this.bedrockHole = bedrockHole;
         this.createdAtMs = System.currentTimeMillis();
      }

      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else {
            boolean var10000;
            if (other instanceof HoleEntry) {
               HoleEntry hole = (HoleEntry)other;
               if (Objects.equals(this.box, hole.box)) {
                  var10000 = true;
                  return var10000;
               }
            }

            var10000 = false;
            return var10000;
         }
      }

      public int hashCode() {
         return Objects.hash(new Object[]{this.box});
      }
   }

   private static final class ChunkScanState {
      private final int chunkX;
      private final int chunkZ;
      boolean inRange;

      ChunkScanState(int chunkX, int chunkZ) {
         this.chunkX = chunkX;
         this.chunkZ = chunkZ;
         this.inRange = true;
      }
   }
}
