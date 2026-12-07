package com.vexon.module.render;

import com.vexon.module.Category;
import com.vexon.module.Module;
import com.vexon.module.setting.BlockSetSetting;
import com.vexon.module.setting.Setting;
import com.vexon.util.render.World3DRenderer;
import java.awt.Color;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.class_1923;
import net.minecraft.class_2246;
import net.minecraft.class_2248;
import net.minecraft.class_2338;
import net.minecraft.class_243;
import net.minecraft.class_2561;
import net.minecraft.class_2818;
import net.minecraft.class_2826;
import net.minecraft.class_2960;
import net.minecraft.class_3417;
import net.minecraft.class_3419;
import net.minecraft.class_4184;
import net.minecraft.class_4587;
import net.minecraft.class_7923;
import org.lwjgl.opengl.GL11;

public final class BlockNotifier extends Module {
   private final BlockSetSetting blocks;
   private final Setting<Boolean> chatNotify;
   private final Setting<Boolean> sound;
   private final Setting<Boolean> esp;
   private final Setting<Boolean> tracers;
   private final Setting<Integer> scanRadius;
   private final Setting<Integer> fillAlpha;
   private final Map<Long, Set<class_2338>> chunkPositions;
   private final Map<class_2338, class_2248> blockTypes;
   private final Set<class_2338> notifiedPositions;
   private final ArrayDeque<Long> scanQueue;
   private final Set<Long> queuedChunks;
   private final Object queueLock;
   private volatile Set<class_2248> selectedBlocks;
   private long blocksVersion;
   private int tickCounter;
   private class_1923 lastPlayerChunk;
   private int lastScanRadius;
   private int lastLoadedChunkCount;
   private int lastSelectionHash;

   public BlockNotifier() {
      super("Block Notifier", Category.RENDER);
      this.blocks = new BlockSetSetting("Blocks", new class_2248[]{class_2246.field_10312});
      this.chatNotify = new Setting<Boolean>("Chat Notify", true);
      this.sound = new Setting<Boolean>("Sound", true);
      this.esp = new Setting<Boolean>("ESP", true);
      this.tracers = new Setting<Boolean>("Tracers", false);
      this.scanRadius = new Setting<Integer>("Scan Radius", 8, 1, 16);
      this.fillAlpha = new Setting<Integer>("Fill Alpha", 80, 0, 255);
      this.chunkPositions = new ConcurrentHashMap();
      this.blockTypes = new ConcurrentHashMap();
      this.notifiedPositions = ConcurrentHashMap.newKeySet();
      this.scanQueue = new ArrayDeque();
      this.queuedChunks = new HashSet();
      this.queueLock = new Object();
      this.selectedBlocks = Collections.emptySet();
      this.blocksVersion = -1L;
      this.lastScanRadius = -1;
      this.lastLoadedChunkCount = -1;
      this.addSetting(this.blocks);
      this.addSetting(this.chatNotify);
      this.addSetting(this.sound);
      this.addSetting(this.esp);
      this.addSetting(this.tracers);
      this.addSetting(this.scanRadius);
      this.addSetting(this.fillAlpha);
   }

   public void onEnable() {
      this.clearCaches();
      this.blocksVersion = -1L;
      this.tickCounter = 0;
      this.lastPlayerChunk = null;
      this.lastScanRadius = -1;
      this.lastLoadedChunkCount = -1;
      this.lastSelectionHash = 0;
      this.queueAllChunks();
   }

   public void onDisable() {
      this.clearCaches();
      this.lastPlayerChunk = null;
      this.lastScanRadius = -1;
      this.lastLoadedChunkCount = -1;
      this.lastSelectionHash = 0;
   }

   public void onTick() {
      if (mc.field_1687 != null && mc.field_1724 != null) {
         long version = this.blocks.getVersion();
         if (version != this.blocksVersion) {
            this.blocksVersion = version;
            this.selectedBlocks = Set.copyOf(this.blocks.getSelectedBlocks());
            this.clearCaches();
            if (mc.field_1687 != null && mc.field_1724 != null) {
               this.queueAllChunks();
            }
         }

         if (this.selectedBlocks.isEmpty()) {
            this.clearCaches();
         } else {
            class_1923 playerChunk = mc.field_1724.method_31476();
            int radius = Math.min((Integer)this.scanRadius.getValue(), mc.field_1690.method_38521());
            int loadedCount = countLoadedChunks(playerChunk, radius);
            int selectionHash = this.selectedBlocks.hashCode();
            boolean moved = this.lastPlayerChunk == null || !this.lastPlayerChunk.equals(playerChunk);
            boolean radiusChanged = this.lastScanRadius != radius;
            boolean loadedChanged = this.lastLoadedChunkCount != loadedCount;
            boolean selectionChanged = this.lastSelectionHash != selectionHash;
            boolean periodicRefresh = ++this.tickCounter >= 5;
            if (moved || radiusChanged || loadedChanged || selectionChanged || periodicRefresh || this.scanQueue.isEmpty()) {
               this.tickCounter = 0;
               this.rebuildScanQueue(playerChunk, radius);
               this.lastPlayerChunk = playerChunk;
               this.lastScanRadius = radius;
               this.lastLoadedChunkCount = loadedCount;
               this.lastSelectionHash = selectionHash;
            }

            for(int i = 0; i < 32; ++i) {
               Long chunkKey;
               synchronized(this.queueLock) {
                  chunkKey = (Long)this.scanQueue.pollFirst();
                  if (chunkKey != null) {
                     this.queuedChunks.remove(chunkKey);
                  }
               }

               if (chunkKey == null) {
                  break;
               }

               int chunkX = class_1923.method_8325(chunkKey);
               int chunkZ = class_1923.method_8332(chunkKey);
               class_2818 chunk = mc.field_1687.method_2935().method_12126(chunkX, chunkZ, false);
               if (chunk != null) {
                  this.scanChunk(chunk);
               }
            }

         }
      }
   }

   private void queueAllChunks() {
      if (mc.field_1687 != null && mc.field_1724 != null) {
         class_1923 playerChunk = mc.field_1724.method_31476();
         int radius = Math.min((Integer)this.scanRadius.getValue(), mc.field_1690.method_38521());
         this.rebuildScanQueue(playerChunk, radius);
         this.lastPlayerChunk = playerChunk;
         this.lastScanRadius = radius;
         this.lastLoadedChunkCount = countLoadedChunks(playerChunk, radius);
      }
   }

   private static int countLoadedChunks(class_1923 center, int radius) {
      int count = 0;

      for(int dx = -radius; dx <= radius; ++dx) {
         for(int dz = -radius; dz <= radius; ++dz) {
            class_2818 chunk = mc.field_1687.method_2935().method_12126(center.field_9181 + dx, center.field_9180 + dz, false);
            if (chunk != null && !chunk.method_12223()) {
               ++count;
            }
         }
      }

      return count;
   }

   private void rebuildScanQueue(class_1923 center, int radius) {
      ArrayList<class_2818> chunks = new ArrayList();
      HashSet<Long> inRange = new HashSet();

      for(int dx = -radius; dx <= radius; ++dx) {
         for(int dz = -radius; dz <= radius; ++dz) {
            class_2818 chunk = mc.field_1687.method_2935().method_12126(center.field_9181 + dx, center.field_9180 + dz, false);
            if (chunk != null && !chunk.method_12223()) {
               chunks.add(chunk);
               inRange.add(chunk.method_12004().method_8324());
            }
         }
      }

      chunks.sort(Comparator.comparingInt((chunkx) -> {
         class_1923 pos = chunkx.method_12004();
         int dx = center.field_9181 - pos.field_9181;
         int dz = center.field_9180 - pos.field_9180;
         return dx * dx + dz * dz;
      }));
      synchronized(this.queueLock) {
         this.scanQueue.removeIf((keyx) -> !inRange.contains(keyx));
         this.queuedChunks.retainAll(inRange);

         for(class_2818 chunk : chunks) {
            long key = chunk.method_12004().method_8324();
            if (this.queuedChunks.add(key)) {
               this.scanQueue.addLast(key);
            }
         }
      }

      this.removeOutOfRangeChunks(center, radius);
   }

   private void scanChunk(class_2818 chunk) {
      Set<class_2248> targets = this.selectedBlocks;
      if (!targets.isEmpty() && mc.field_1687 != null) {
         class_1923 chunkPos = chunk.method_12004();
         long chunkKey = chunkPos.method_8324();
         Set<class_2338> previous = (Set)this.chunkPositions.get(chunkKey);
         HashSet<class_2338> found = new HashSet();
         int bottomSectionY = mc.field_1687.method_32891();
         class_2826[] sections = chunk.method_12006();

         for(int sectionIndex = 0; sectionIndex < sections.length; ++sectionIndex) {
            class_2826 section = sections[sectionIndex];
            int sectionBaseY = (bottomSectionY + sectionIndex) * 16;
            int sectionTopY = sectionBaseY + 15;
            if (sectionTopY >= mc.field_1687.method_31607()) {
               if (sectionBaseY > mc.field_1687.method_31600()) {
                  break;
               }

               if (section != null && !section.method_38292() && section.method_19523((state) -> targets.contains(state.method_26204()))) {
                  for(int yInSection = 0; yInSection < 16; ++yInSection) {
                     int worldY = sectionBaseY + yInSection;
                     if (worldY >= mc.field_1687.method_31607() && worldY <= mc.field_1687.method_31600()) {
                        for(int xInSection = 0; xInSection < 16; ++xInSection) {
                           for(int zInSection = 0; zInSection < 16; ++zInSection) {
                              class_2248 block = section.method_12254(xInSection, yInSection, zInSection).method_26204();
                              if (targets.contains(block)) {
                                 class_2338 pos = new class_2338(chunkPos.method_8326() + xInSection, worldY, chunkPos.method_8328() + zInSection);
                                 found.add(pos);
                                 this.blockTypes.put(pos, block);
                                 if (this.notifiedPositions.add(pos)) {
                                    String var10000 = getBlockName(block);
                                    String message = var10000 + " found (" + pos.method_10263() + ", " + pos.method_10264() + ", " + pos.method_10260() + ")";
                                    if ((Boolean)this.chatNotify.getValue() && mc.field_1705 != null) {
                                       mc.field_1705.method_1743().method_1812(class_2561.method_43470("§ §f" + message));
                                    }

                                    if ((Boolean)this.sound.getValue() && mc.field_1687 != null && mc.field_1724 != null) {
                                       mc.field_1687.method_43128(mc.field_1724, mc.field_1724.method_23317(), mc.field_1724.method_23318(), mc.field_1724.method_23321(), class_3417.field_14627, class_3419.field_15250, 0.55F, 1.1F);
                                    }
                                 }
                              }
                           }
                        }
                     }
                  }
               }
            }
         }

         if (previous != null) {
            for(class_2338 oldPos : previous) {
               if (!found.contains(oldPos)) {
                  this.blockTypes.remove(oldPos);
                  this.notifiedPositions.remove(oldPos);
               }
            }
         }

         if (found.isEmpty()) {
            this.chunkPositions.remove(chunkKey);
         } else {
            this.chunkPositions.put(chunkKey, found);
         }
      }
   }

   public void onRender(class_4587 matrices, float tickDelta) {
      if (mc.field_1687 != null && mc.field_1724 != null && !this.chunkPositions.isEmpty()) {
         if ((Boolean)this.esp.getValue() || (Boolean)this.tracers.getValue()) {
            class_4184 camera = World3DRenderer.getCamera();
            if (camera != null) {
               class_243 cameraPos = World3DRenderer.getCameraPos(camera);
               World3DRenderer.WorldBatch batch = World3DRenderer.beginWorldBatch(matrices);
               boolean drewAnything = false;
               matrices.method_22903();
               GL11.glDisable(2929);

               try {
                  for(Set<class_2338> positions : this.chunkPositions.values()) {
                     for(class_2338 pos : positions) {
                        class_2248 block = (class_2248)this.blockTypes.get(pos);
                        if (block != null && this.selectedBlocks.contains(block) && mc.field_1687.method_8320(pos).method_27852(block)) {
                           Color fill = colorWithAlpha((Integer)this.fillAlpha.getValue());
                           Color outline = colorWithAlpha(255);
                           double relX = (double)pos.method_10263() - cameraPos.field_1352;
                           double relY = (double)pos.method_10264() - cameraPos.field_1351;
                           double relZ = (double)pos.method_10260() - cameraPos.field_1350;
                           if ((Boolean)this.esp.getValue()) {
                              batch.renderFilledBox(relX + 0.035, relY + 0.035, relZ + 0.035, relX + (double)1.0F - 0.035, relY + (double)1.0F - 0.035, relZ + (double)1.0F - 0.035, fill);
                              batch.renderOutlineBox(relX + 0.035, relY + 0.035, relZ + 0.035, relX + (double)1.0F - 0.035, relY + (double)1.0F - 0.035, relZ + (double)1.0F - 0.035, outline);
                           }

                           if ((Boolean)this.tracers.getValue()) {
                              batch.renderLine(outline, class_243.field_1353, new class_243(relX + (double)0.5F, relY + (double)0.5F, relZ + (double)0.5F), 1.0F);
                           }

                           drewAnything = true;
                        }
                     }
                  }

                  if (drewAnything) {
                     batch.flush();
                  }
               } finally {
                  GL11.glEnable(2929);
                  matrices.method_22909();
               }

            }
         }
      }
   }

   private void removeOutOfRangeChunks(class_1923 center, int radius) {
      ArrayList<Long> stale = new ArrayList();

      for(Long key : this.chunkPositions.keySet()) {
         class_1923 chunkPos = new class_1923(class_1923.method_8325(key), class_1923.method_8332(key));
         if (Math.abs(chunkPos.field_9181 - center.field_9181) > radius || Math.abs(chunkPos.field_9180 - center.field_9180) > radius) {
            stale.add(key);
         }
      }

      for(Long key : stale) {
         Set<class_2338> removed = (Set)this.chunkPositions.remove(key);
         if (removed != null) {
            for(class_2338 pos : removed) {
               this.blockTypes.remove(pos);
               this.notifiedPositions.remove(pos);
            }
         }
      }

   }

   private void clearCaches() {
      this.chunkPositions.clear();
      this.blockTypes.clear();
      this.notifiedPositions.clear();
      synchronized(this.queueLock) {
         this.scanQueue.clear();
         this.queuedChunks.clear();
      }
   }

   private static Color colorWithAlpha(int alpha) {
      return new Color(255, 255, 255, alpha);
   }

   private static String getBlockName(class_2248 block) {
      try {
         return block.method_9518().getString();
      } catch (Throwable var3) {
         class_2960 id = class_7923.field_41175.method_10221(block);
         return id == null ? "Block" : id.toString();
      }
   }
}
