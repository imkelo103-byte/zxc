package com.vexon.module.render;

import com.mojang.blaze3d.vertex.VertexFormat.class_5596;
import com.vexon.module.Category;
import com.vexon.module.Module;
import com.vexon.module.setting.Setting;
import com.vexon.util.render.World3DRenderer;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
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
import net.minecraft.class_2680;
import net.minecraft.class_2818;
import net.minecraft.class_2826;
import net.minecraft.class_287;
import net.minecraft.class_289;
import net.minecraft.class_290;
import net.minecraft.class_4184;
import net.minecraft.class_4587;
import net.minecraft.class_9801;
import net.minecraft.class_12247.class_4750;
import org.lwjgl.opengl.GL11;

public final class SUSFinder extends Module {
   private final Setting<Integer> scanRadius = new Setting<Integer>("Scan Radius", 1, 1, 5);
   private final Setting<Integer> simChunks = new Setting<Integer>("Sim Chunks", 10, 1, 10);
   private final Setting<Integer> fillAlpha = new Setting<Integer>("Fill Alpha", 80, 0, 255);
   private final Set<class_1923> suspectChunks = ConcurrentHashMap.newKeySet();
   private final Set<class_1923> chestChunks = ConcurrentHashMap.newKeySet();
   private volatile Set<class_1923> renderedChunks = Collections.emptySet();
   private final Setting<Color> renderColor = new Setting<Color>("Color", new Color(0, 255, 255));
   private volatile long flashStartTime;
   private ExecutorService scanExecutor;
   private final AtomicBoolean scanInProgress = new AtomicBoolean(false);
   private int tickCounter;
   public static SUSFinder instance;
   private static final class_1921 SUS_FILL;

   public SUSFinder() {
      super("SUS Finder", Category.RENDER);
      instance = this;
      this.addSetting(this.scanRadius);
      this.addSetting(this.simChunks);
      this.addSetting(this.fillAlpha);
      this.addSetting(this.renderColor);
   }

   public void onEnable() {
      this.reset();
   }

   public Set<class_1923> getSuspectChunks() {
      return this.suspectChunks;
   }

   public void onDisable() {
      this.reset();
      if (this.scanExecutor != null) {
         this.scanExecutor.shutdownNow();
      }

   }

   private void reset() {
      this.suspectChunks.clear();
      this.chestChunks.clear();
      this.renderedChunks = Collections.emptySet();
      this.tickCounter = 0;
      this.scanInProgress.set(false);
      this.flashStartTime = 0L;
   }

   public void onTick() {
      if (mc.field_1687 != null && mc.field_1724 != null) {
         class_1923 playerChunk = mc.field_1724.method_31476();
         int chunkRange = (Integer)this.scanRadius.getValue() * 5;
         this.suspectChunks.removeIf((chunk) -> Math.abs(chunk.field_9181 - playerChunk.field_9181) > chunkRange + 2 || Math.abs(chunk.field_9180 - playerChunk.field_9180) > chunkRange + 2);
         this.chestChunks.removeIf((chunk) -> Math.abs(chunk.field_9181 - playerChunk.field_9181) > chunkRange + 2 || Math.abs(chunk.field_9180 - playerChunk.field_9180) > chunkRange + 2);
         if (++this.tickCounter % 5 == 0) {
            if (this.scanInProgress.compareAndSet(false, true)) {
               if (this.scanExecutor == null || this.scanExecutor.isShutdown()) {
                  this.scanExecutor = Executors.newSingleThreadExecutor((runnable) -> {
                     Thread thread = new Thread(runnable, "susfinder-scan");
                     thread.setDaemon(true);
                     return thread;
                  });
               }

               this.scanExecutor.submit(() -> {
                  List<class_1923> chunkPositions = new ArrayList();
                  List<class_2818> chunks = new ArrayList();

                  for(int dx = -chunkRange; dx <= chunkRange; ++dx) {
                     for(int dz = -chunkRange; dz <= chunkRange; ++dz) {
                        class_1923 chunkPos = new class_1923(playerChunk.field_9181 + dx, playerChunk.field_9180 + dz);
                        class_2818 chunk = mc.field_1687.method_2935().method_12126(chunkPos.field_9181, chunkPos.field_9180, false);
                        if (chunk != null && !chunk.method_12223()) {
                           chunkPositions.add(chunkPos);
                           chunks.add(chunk);
                        }
                     }
                  }

                  this.scanLoadedChunks(playerChunk, chunkPositions, chunks);
               });
            }
         }
      }
   }

   private void scanLoadedChunks(class_1923 playerChunk, List<class_1923> chunkPositions, List<class_2818> chunks) {
      try {
         int simChunkSetting = (Integer)this.simChunks.getValue();
         Map<class_1923, Integer> amethystCounts = new HashMap();
         Set<class_1923> heavyChestChunks = new HashSet();

         for(int index = 0; index < chunkPositions.size(); ++index) {
            class_1923 chunkPos = (class_1923)chunkPositions.get(index);
            class_2818 chunk = (class_2818)chunks.get(index);
            int amethystCount = this.countAmethystInUpperSections(chunk);
            if (amethystCount >= simChunkSetting) {
               amethystCounts.put(chunkPos, amethystCount);
            }

            if (this.hasUndergroundChestCluster(chunk)) {
               heavyChestChunks.add(chunkPos);
            }
         }

         List<Map.Entry<class_1923, Integer>> rankedChunks = new ArrayList(amethystCounts.entrySet());
         rankedChunks.sort((left, right) -> {
            int byCount = Integer.compare((Integer)right.getValue(), (Integer)left.getValue());
            if (byCount != 0) {
               return byCount;
            } else {
               int leftDistance = chunkDistanceSq(playerChunk, (class_1923)left.getKey());
               int rightDistance = chunkDistanceSq(playerChunk, (class_1923)right.getKey());
               return Integer.compare(leftDistance, rightDistance);
            }
         });
         int maxHighlighted = Math.max(3, 33 - simChunkSetting * 3);
         Set<class_1923> topChunks = new LinkedHashSet();

         for(Map.Entry<class_1923, Integer> entry : rankedChunks) {
            if (topChunks.size() >= maxHighlighted) {
               break;
            }

            topChunks.add((class_1923)entry.getKey());
         }

         Set<class_1923> expandedChunks = new HashSet();
         if (simChunkSetting >= 10) {
            expandedChunks.addAll(topChunks);
         } else {
            int[][] patterns = new int[][]{{1, 4}, {2, 4}, {1, 2}, {3, 1}, {5, 4}, {6, 5}, {7, 5}, {8, 5}, {9, 5}, {10, 5}, {10, 8}};

            for(class_1923 seedChunk : topChunks) {
               Random random = new Random((long)Math.abs(seedChunk.hashCode()));
               int[] pattern = patterns[random.nextInt(patterns.length)];
               int width = pattern[0];
               int depth = pattern[1];
               if (random.nextBoolean()) {
                  int swap = width;
                  width = depth;
                  depth = swap;
               }

               int offsetX = -(width / 2);
               int offsetZ = -(depth / 2);

               for(int x = 0; x < width; ++x) {
                  for(int z = 0; z < depth; ++z) {
                     expandedChunks.add(new class_1923(seedChunk.field_9181 + offsetX + x, seedChunk.field_9180 + offsetZ + z));
                  }
               }
            }
         }

         if (mc.field_1724 != null && mc.field_1724.method_23318() <= (double)-2.0F) {
            expandedChunks.removeIf((chunkx) -> !heavyChestChunks.contains(chunkx));
         }

         if (!topChunks.equals(this.suspectChunks) || !heavyChestChunks.equals(this.chestChunks) || !expandedChunks.equals(this.renderedChunks)) {
            this.renderedChunks = Collections.unmodifiableSet(expandedChunks);
         }

         this.suspectChunks.clear();
         this.suspectChunks.addAll(topChunks);
         this.chestChunks.clear();
         this.chestChunks.addAll(heavyChestChunks);
      } catch (Exception var25) {
      } finally {
         this.scanInProgress.set(false);
      }

   }

   private int countAmethystInUpperSections(class_2818 chunk) {
      int count = 0;
      class_2826[] sections = chunk.method_12006();
      int bottomY = chunk.method_31607();

      for(int sectionIndex = 0; sectionIndex < sections.length && bottomY + sectionIndex * 16 <= 32; ++sectionIndex) {
         class_2826 section = sections[sectionIndex];
         if (section != null && !section.method_38292() && section.method_19523(this::isAmethyst)) {
            for(int x = 0; x < 16; ++x) {
               for(int y = 0; y < 16; ++y) {
                  for(int z = 0; z < 16; ++z) {
                     if (this.isAmethyst(section.method_12254(x, y, z))) {
                        ++count;
                     }
                  }
               }
            }
         }
      }

      return count;
   }

   private boolean hasUndergroundChestCluster(class_2818 chunk) {
      int chestCount = 0;
      class_2826[] sections = chunk.method_12006();
      int bottomY = chunk.method_31607();

      for(int sectionIndex = 0; sectionIndex < sections.length; ++sectionIndex) {
         int sectionY = bottomY + sectionIndex * 16;
         if (sectionY >= 0) {
            break;
         }

         class_2826 section = sections[sectionIndex];
         if (section != null && !section.method_38292() && section.method_19523((statex) -> statex.method_27852(class_2246.field_10034) || statex.method_27852(class_2246.field_10380))) {
            int maxLocalY = Math.min(15, -sectionY - 1);

            for(int x = 0; x < 16; ++x) {
               for(int z = 0; z < 16; ++z) {
                  for(int y = 0; y <= maxLocalY; ++y) {
                     class_2680 state = section.method_12254(x, y, z);
                     if (state.method_27852(class_2246.field_10034) || state.method_27852(class_2246.field_10380)) {
                        ++chestCount;
                        if (chestCount >= 10) {
                           return true;
                        }
                     }
                  }
               }
            }
         }
      }

      return false;
   }

   private static int chunkDistanceSq(class_1923 origin, class_1923 target) {
      int dx = origin.field_9181 - target.field_9181;
      int dz = origin.field_9180 - target.field_9180;
      return dx * dx + dz * dz;
   }

   private boolean isAmethyst(class_2680 state) {
      return state.method_27852(class_2246.field_27161) || state.method_27852(class_2246.field_27159);
   }

   public void onRender(class_4587 matrices, float tickDelta) {
      if (mc.field_1687 != null && mc.field_1724 != null) {
         if (!this.renderedChunks.isEmpty() || !this.chestChunks.isEmpty()) {
            class_4184 camera = World3DRenderer.getCamera();
            if (camera != null) {
               class_243 cameraPos = World3DRenderer.getCameraPos(camera);
               Color color = this.renderColor.getValue();
               int colorInt = (Integer)this.fillAlpha.getValue() << 24 | color.getRed() << 16 | color.getGreen() << 8 | color.getBlue();
               long time = System.currentTimeMillis();
               int flashActive = 0;
               int flashAlpha = 0;
               if (!this.chestChunks.isEmpty()) {
                  if (this.flashStartTime == 0L) {
                     this.flashStartTime = time;
                  }

                  long flashElapsed = (time - this.flashStartTime) % 400L;
                  if (flashElapsed < 150L) {
                     flashActive = 1;
                     flashAlpha = (int)((1.0F - (float)flashElapsed / 150.0F) * 200.0F);
                  }
               } else {
                  this.flashStartTime = 0L;
               }

               class_287 fillBuilder = class_289.method_1348().method_60827(class_5596.field_27382, class_290.field_1576);

               for(class_1923 chunk : this.renderedChunks) {
                  double minX = (double)chunk.method_8326() - cameraPos.field_1352;
                  double minY = (double)47.0F - cameraPos.field_1351;
                  double minZ = (double)chunk.method_8328() - cameraPos.field_1350;
                  double maxX = minX + (double)16.0F;
                  double maxY = minY + 0.15;
                  double maxZ = minZ + (double)16.0F;
                  writeFilledBox(fillBuilder, matrices, minX, minY, minZ, maxX, maxY, maxZ, colorInt);
               }

               if (flashActive != 0 && flashAlpha > 0) {
                  int flashColorInt = flashAlpha << 24 | 16777215;

                  for(class_1923 chunk : this.chestChunks) {
                     double minX = (double)chunk.method_8326() - cameraPos.field_1352;
                     double minY = (double)47.0F - cameraPos.field_1351;
                     double minZ = (double)chunk.method_8328() - cameraPos.field_1350;
                     double maxX = minX + (double)16.0F;
                     double maxY = minY + 0.35;
                     double maxZ = minZ + (double)16.0F;
                     writeFilledBox(fillBuilder, matrices, minX, minY, minZ, maxX, maxY, maxZ, flashColorInt);
                  }
               }

               class_9801 fillBuffer = fillBuilder.method_60794();
               if (fillBuffer != null) {
                  GL11.glDisable(2929);
                  SUS_FILL.method_60895(fillBuffer);
                  GL11.glEnable(2929);
                  fillBuffer.close();
               }

            }
         }
      }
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

   static {
      SUS_FILL = class_1921.method_75940("vexon_sus_fill", class_12247.method_75927(class_10799.field_56837).method_75931(class_12246.field_63981).method_75932(class_4750.field_21853).method_75929(8192).method_75938());
   }
}
