package com.vexon.module.render;

import com.vexon.module.Category;
import com.vexon.module.Module;
import com.vexon.module.setting.Setting;
import com.vexon.util.render.World3DRenderer;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;
import net.minecraft.class_1923;
import net.minecraft.class_1944;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_243;
import net.minecraft.class_2818;
import net.minecraft.class_4184;
import net.minecraft.class_4587;
import org.lwjgl.opengl.GL11;

public class LightDebug extends Module {
   private static final int CHUNK_RADIUS = 10;
   private static final int MIN_Y = -64;
   private static final int MAX_Y = -35;
   private static final int MIN_LIGHT_LEVEL = 5;
   private static final long SCAN_COOLDOWN = 1000L;
   private static final long OPTIMIZATION_COOLDOWN = 1750L;
   private static final Set<class_2338> blocksToSkip = ConcurrentHashMap.newKeySet();
   private static long lastOptimizationTime = 0L;
   private final Setting<Integer> red = new Setting<Integer>("Red", 255, 0, 255);
   private final Setting<Integer> green = new Setting<Integer>("Green", 255, 0, 255);
   private final Setting<Integer> blue = new Setting<Integer>("Blue", 0, 0, 255);
   private final Setting<Integer> black = new Setting<Integer>("Black", 0, 0, 255);
   private final Setting<Integer> alpha = new Setting<Integer>("Alpha", 100, 0, 255);
   private ExecutorService executor;
   private final AtomicBoolean isScanning = new AtomicBoolean(false);
   private volatile Map<Integer, List<class_2338>> groupedLights = new HashMap();
   private volatile Set<class_2338> allLightPositions = new HashSet();
   private long lastScanTime = 0L;
   private int tickCounter = 0;

   public LightDebug() {
      super("LightDebug", Category.RENDER);
      this.addSetting(this.red);
      this.addSetting(this.green);
      this.addSetting(this.blue);
      this.addSetting(this.black);
      this.addSetting(this.alpha);
   }

   private static boolean shouldRenderBlock(class_2338 pos, Set<class_2338> allLightPositions) {
      for(class_2350 dir : class_2350.values()) {
         if (!allLightPositions.contains(pos.method_10093(dir))) {
            return true;
         }
      }

      return false;
   }

   public void onEnable() {
      blocksToSkip.clear();
      this.groupedLights = new HashMap();
      this.allLightPositions = new HashSet();
      this.lastScanTime = 0L;
      if (this.executor == null || this.executor.isShutdown()) {
         this.executor = Executors.newSingleThreadExecutor((runnable) -> {
            Thread thread = new Thread(runnable, "lightdebug-scan");
            thread.setDaemon(true);
            return thread;
         });
      }

      if (this.isScanning.compareAndSet(false, true)) {
         this.executor.submit(this::updateLights);
      }

   }

   public void onDisable() {
      this.groupedLights = new HashMap();
      this.allLightPositions = new HashSet();
      if (this.executor != null) {
         this.executor.shutdownNow();
         this.executor = null;
      }

      this.isScanning.set(false);
   }

   public void onTick() {
      if (mc.field_1687 != null && mc.field_1724 != null) {
         if (++this.tickCounter % 5 == 0) {
            long currentTime = System.currentTimeMillis();
            if (currentTime - this.lastScanTime > 1000L && this.isScanning.compareAndSet(false, true)) {
               this.lastScanTime = currentTime;
               class_1923 playerChunkPos = mc.field_1724.method_31476();
               List<class_1923> chunkPositions = new ArrayList();
               List<class_2818> chunks = new ArrayList();

               for(int dx = -10; dx <= 10; ++dx) {
                  for(int dz = -10; dz <= 10; ++dz) {
                     class_1923 chunkPos = new class_1923(playerChunkPos.field_9181 + dx, playerChunkPos.field_9180 + dz);
                     class_2818 chunk = mc.field_1687.method_2935().method_12126(chunkPos.field_9181, chunkPos.field_9180, false);
                     if (chunk != null && !chunk.method_12223()) {
                        chunkPositions.add(chunkPos);
                        chunks.add(chunk);
                     }
                  }
               }

               this.executor.submit(() -> this.updateLightsWorker(chunkPositions, chunks));
            }

         }
      }
   }

   private void updateLights() {
      if (mc.field_1687 != null && mc.field_1724 != null) {
         class_1923 playerChunkPos = mc.field_1724.method_31476();
         List<class_1923> chunkPositions = new ArrayList();
         List<class_2818> chunks = new ArrayList();

         for(int dx = -10; dx <= 10; ++dx) {
            for(int dz = -10; dz <= 10; ++dz) {
               class_1923 chunkPos = new class_1923(playerChunkPos.field_9181 + dx, playerChunkPos.field_9180 + dz);
               class_2818 chunk = mc.field_1687.method_2935().method_12126(chunkPos.field_9181, chunkPos.field_9180, false);
               if (chunk != null && !chunk.method_12223()) {
                  chunkPositions.add(chunkPos);
                  chunks.add(chunk);
               }
            }
         }

         this.updateLightsWorker(chunkPositions, chunks);
      } else {
         this.isScanning.set(false);
      }
   }

   private void updateLightsWorker(List<class_1923> chunkPositions, List<class_2818> chunks) {
      try {
         long currentTime = System.currentTimeMillis();
         if (currentTime - lastOptimizationTime >= 1750L) {
            this.optimizeWeakLights(chunkPositions, chunks);
            lastOptimizationTime = currentTime;
         }

         Map<Integer, List<class_2338>> newGroupedLights = new ConcurrentHashMap();
         Set<class_2338> newAllLightPositions = ConcurrentHashMap.newKeySet();

         for(int i = 0; i < chunkPositions.size(); ++i) {
            class_2818 chunk = (class_2818)chunks.get(i);
            int startX = chunk.method_12004().method_8326();
            int startZ = chunk.method_12004().method_8328();

            for(int x = 0; x < 16; ++x) {
               for(int z = 0; z < 16; ++z) {
                  int worldX = startX + x;
                  int worldZ = startZ + z;

                  for(int y = -64; y <= -35; ++y) {
                     class_2338 pos = new class_2338(worldX, y, worldZ);
                     if (!blocksToSkip.contains(pos)) {
                        int blockLight = mc.field_1687.method_8314(class_1944.field_9282, pos);
                        if (blockLight >= 5) {
                           int skyLight = mc.field_1687.method_8314(class_1944.field_9284, pos);
                           if (blockLight > skyLight) {
                              newAllLightPositions.add(pos);
                              ((List)newGroupedLights.computeIfAbsent(blockLight, (k) -> Collections.synchronizedList(new ArrayList()))).add(pos);
                           }
                        }
                     }
                  }
               }
            }
         }

         this.groupedLights = newGroupedLights;
         this.allLightPositions = newAllLightPositions;
      } catch (Exception var22) {
      } finally {
         this.isScanning.set(false);
      }

   }

   public void onRender(class_4587 matrices, float tickDelta) {
      if (mc.field_1724 != null && mc.field_1687 != null) {
         Map<Integer, List<class_2338>> currentGroupedLights = this.groupedLights;
         Set<class_2338> currentAllLightPositions = this.allLightPositions;
         if (!currentGroupedLights.isEmpty()) {
            Map<Integer, List<class_2338>> visibleGroupedLights = new HashMap();
            boolean hasAnyVisible = false;

            for(Map.Entry<Integer, List<class_2338>> entry : currentGroupedLights.entrySet()) {
               int lightLevel = (Integer)entry.getKey();
               List<class_2338> positions = (List)entry.getValue();
               List<class_2338> visibleInLevel = new ArrayList();

               for(class_2338 blockPos : positions) {
                  if (lightLevel >= 15 || shouldRenderBlock(blockPos, currentAllLightPositions)) {
                     visibleInLevel.add(blockPos);
                     hasAnyVisible = true;
                  }
               }

               if (!visibleInLevel.isEmpty()) {
                  visibleGroupedLights.put(lightLevel, visibleInLevel);
               }
            }

            if (hasAnyVisible) {
               float baseR = (float)(Integer)this.red.getValue() / 255.0F;
               float baseG = (float)(Integer)this.green.getValue() / 255.0F;
               float baseB = (float)(Integer)this.blue.getValue() / 255.0F;
               float baseK = (float)(Integer)this.black.getValue() / 255.0F;
               float baseA = (float)(Integer)this.alpha.getValue() / 255.0F;
               class_4184 camera = World3DRenderer.getCamera();
               if (camera != null) {
                  class_243 camPos = World3DRenderer.getCameraPos(camera);
                  matrices.method_22903();
                  GL11.glDisable(2929);
                  World3DRenderer.WorldBatch batch = World3DRenderer.beginWorldBatch(matrices);
                  int renderedBoxes = 0;
                  int MAX_BOXES = 10000;
                  boolean maxReached = false;

                  label60:
                  for(Map.Entry<Integer, List<class_2338>> entry : visibleGroupedLights.entrySet()) {
                     int lightLevel = (Integer)entry.getKey();
                     float intensity = (float)lightLevel / 15.0F;
                     float r = baseR * intensity * (1.0F - baseK);
                     float g = baseG * intensity * (1.0F - baseK);
                     float b = baseB * intensity * (1.0F - baseK);
                     float a = baseA * (0.3F + 0.7F * intensity);
                     Color renderColor = new Color((int)(r * 255.0F), (int)(g * 255.0F), (int)(b * 255.0F), (int)(a * 255.0F));

                     for(class_2338 pos : (List)entry.getValue()) {
                        if (renderedBoxes >= 10000) {
                           maxReached = true;
                           break label60;
                        }

                        double x = (double)pos.method_10263() - camPos.field_1352;
                        double y = (double)pos.method_10264() - camPos.field_1351;
                        double z = (double)pos.method_10260() - camPos.field_1350;
                        batch.renderFilledBox(x, y, z, x + (double)1.0F, y + (double)1.0F, z + (double)1.0F, renderColor);
                        ++renderedBoxes;
                        if (renderedBoxes % 500 == 0) {
                           batch.flush();
                           batch = World3DRenderer.beginWorldBatch(matrices);
                        }
                     }
                  }

                  if (!maxReached || renderedBoxes % 500 != 0) {
                     batch.flush();
                  }

                  GL11.glEnable(2929);
                  matrices.method_22909();
               }
            }
         }
      }
   }

   private void optimizeWeakLights(List<class_1923> chunkPositions, List<class_2818> chunks) {
      this.clearOldCacheEntries();
      Set<class_2338> weakLightSources = new HashSet();
      Set<class_2338> visited = new HashSet();

      for(int i = 0; i < chunkPositions.size(); ++i) {
         class_2818 chunk = (class_2818)chunks.get(i);
         int startX = chunk.method_12004().method_8326();
         int startZ = chunk.method_12004().method_8328();

         for(int x = 0; x < 16; ++x) {
            for(int z = 0; z < 16; ++z) {
               int worldX = startX + x;
               int worldZ = startZ + z;

               for(int y = -64; y <= -35; ++y) {
                  class_2338 pos = new class_2338(worldX, y, worldZ);
                  int blockLight = mc.field_1687.method_8314(class_1944.field_9282, pos);
                  int skyLight = mc.field_1687.method_8314(class_1944.field_9284, pos);
                  if ((blockLight == 6 || blockLight == 7) && blockLight > skyLight) {
                     weakLightSources.add(pos);
                  }
               }
            }
         }
      }

      for(class_2338 weakSource : weakLightSources) {
         if (!visited.contains(weakSource)) {
            int sourceLevel = mc.field_1687.method_8314(class_1944.field_9282, weakSource);
            int requiredLevel = sourceLevel + 1;
            if (!this.hasHigherLevelLightIn3x3Area(weakSource, requiredLevel)) {
               this.propagateDeletionWithLevelFilter(weakSource, visited, sourceLevel);
            }
         }
      }

   }

   private boolean hasHigherLevelLightIn3x3Area(class_2338 centerPos, int requiredLevel) {
      for(int x = centerPos.method_10263() - 1; x <= centerPos.method_10263() + 1; ++x) {
         for(int y = Math.max(-64, centerPos.method_10264() - 1); y <= Math.min(-35, centerPos.method_10264() + 1); ++y) {
            for(int z = centerPos.method_10260() - 1; z <= centerPos.method_10260() + 1; ++z) {
               if (x != centerPos.method_10263() || y != centerPos.method_10264() || z != centerPos.method_10260()) {
                  class_2338 checkPos = new class_2338(x, y, z);
                  if (this.isWithinScanArea(checkPos)) {
                     int blockLight = mc.field_1687.method_8314(class_1944.field_9282, checkPos);
                     int skyLight = mc.field_1687.method_8314(class_1944.field_9284, checkPos);
                     if (blockLight >= requiredLevel && blockLight > skyLight) {
                        return true;
                     }
                  }
               }
            }
         }
      }

      return false;
   }

   private void propagateDeletionWithLevelFilter(class_2338 startPos, Set<class_2338> visited, int maxLevel) {
      LinkedList<class_2338> queue = new LinkedList();
      queue.add(startPos);
      visited.add(startPos);

      while(!queue.isEmpty()) {
         class_2338 current = (class_2338)queue.poll();
         blocksToSkip.add(current);

         for(class_2350 dir : class_2350.values()) {
            class_2338 neighbor = current.method_10093(dir);
            if (this.isWithinScanArea(neighbor) && !visited.contains(neighbor) && !blocksToSkip.contains(neighbor)) {
               int neighborLight = mc.field_1687.method_8314(class_1944.field_9282, neighbor);
               int neighborSkyLight = mc.field_1687.method_8314(class_1944.field_9284, neighbor);
               if (neighborLight >= 5 && neighborLight > neighborSkyLight && neighborLight <= maxLevel) {
                  visited.add(neighbor);
                  queue.add(neighbor);
               }
            }
         }
      }

   }

   private void clearOldCacheEntries() {
      if (mc.field_1724 == null) {
         blocksToSkip.clear();
      } else {
         class_1923 playerChunk = mc.field_1724.method_31476();
         int limit = 11;
         blocksToSkip.removeIf((pos) -> {
            class_1923 posChunk = new class_1923(pos);
            return Math.abs(posChunk.field_9181 - playerChunk.field_9181) > limit || Math.abs(posChunk.field_9180 - playerChunk.field_9180) > limit;
         });
      }
   }

   private boolean isWithinScanArea(class_2338 pos) {
      if (mc.field_1724 == null) {
         return false;
      } else {
         class_1923 playerChunkPos = mc.field_1724.method_31476();
         int minX = (playerChunkPos.field_9181 - 10) * 16;
         int maxX = (playerChunkPos.field_9181 + 10 + 1) * 16;
         int minZ = (playerChunkPos.field_9180 - 10) * 16;
         int maxZ = (playerChunkPos.field_9180 + 10 + 1) * 16;
         return pos.method_10263() >= minX && pos.method_10263() < maxX && pos.method_10260() >= minZ && pos.method_10260() < maxZ && pos.method_10264() >= -64 && pos.method_10264() <= -35;
      }
   }
}
