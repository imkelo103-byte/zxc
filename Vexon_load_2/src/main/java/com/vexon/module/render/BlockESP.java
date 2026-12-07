package com.vexon.module.render;

import com.vexon.module.Category;
import com.vexon.module.Module;
import com.vexon.module.client.ClickGUIModule;
import com.vexon.module.setting.BlockSetSetting;
import com.vexon.module.setting.Setting;
import com.vexon.util.ToastNotificationManager;
import com.vexon.util.render.World3DRenderer;
import java.awt.Color;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.class_1799;
import net.minecraft.class_1923;
import net.minecraft.class_2246;
import net.minecraft.class_2248;
import net.minecraft.class_2338;
import net.minecraft.class_243;
import net.minecraft.class_2596;
import net.minecraft.class_2626;
import net.minecraft.class_2637;
import net.minecraft.class_2672;
import net.minecraft.class_2818;
import net.minecraft.class_2826;
import net.minecraft.class_2960;
import net.minecraft.class_3417;
import net.minecraft.class_3419;
import net.minecraft.class_4184;
import net.minecraft.class_4587;
import net.minecraft.class_7923;
import org.lwjgl.opengl.GL11;

public final class BlockESP extends Module {
   private final BlockSetSetting blocks;
   private final Setting<Boolean> notification;
   private final Setting<Boolean> esp;
   private final Setting<Boolean> tracers;
   private final Map<Long, Set<class_2338>> chunkPositions;
   private final Map<class_2338, class_2248> blockTypes;
   private final Map<Long, Long> lastNotifyTime;
   private final ArrayDeque<Long> scanQueue;
   private final Set<Long> queuedChunks;
   private final Object queueLock;
   private final ConcurrentHashMap<class_2248, Color> blockColors;
   private volatile Set<class_2248> selectedBlocks;
   private long blocksVersion;
   private int tickCounter;
   private boolean forceRescan;
   private class_1923 lastPlayerChunk;
   private int lastViewDistance;

   public BlockESP() {
      super("Block ESP", Category.RENDER);
      this.blocks = new BlockSetSetting("Blocks", new class_2248[]{class_2246.field_10260});
      this.notification = new Setting<Boolean>("Notification", true);
      this.esp = new Setting<Boolean>("ESP", true);
      this.tracers = new Setting<Boolean>("Tracers", false);
      this.chunkPositions = new ConcurrentHashMap();
      this.blockTypes = new ConcurrentHashMap();
      this.lastNotifyTime = new ConcurrentHashMap();
      this.scanQueue = new ArrayDeque();
      this.queuedChunks = new HashSet();
      this.queueLock = new Object();
      this.blockColors = new ConcurrentHashMap();
      this.selectedBlocks = Collections.emptySet();
      this.blocksVersion = -1L;
      this.forceRescan = true;
      this.lastViewDistance = -1;
      this.addSetting(this.blocks);
      this.addSetting(this.notification);
      this.addSetting(this.esp);
      this.addSetting(this.tracers);
   }

   public void onEnable() {
      this.clearCaches();
      this.blocksVersion = -1L;
      this.forceRescan = true;
      this.tickCounter = 0;
      this.lastPlayerChunk = null;
      this.lastViewDistance = -1;
   }

   public void onDisable() {
      this.clearCaches();
      this.lastPlayerChunk = null;
      this.lastViewDistance = -1;
   }

   public void onTick() {
      if (mc.field_1687 != null && mc.field_1724 != null) {
         this.refreshSelection();
         if (this.selectedBlocks.isEmpty()) {
            this.clearCaches();
         } else {
            ++this.tickCounter;
            class_1923 playerChunk = mc.field_1724.method_31476();
            int viewDistance = getViewDistance();
            boolean fullRescan = this.forceRescan || this.tickCounter % 40 == 0;
            if (fullRescan || this.lastPlayerChunk == null || !this.lastPlayerChunk.equals(playerChunk) || this.lastViewDistance != viewDistance) {
               this.updateChunkQueue(playerChunk, viewDistance, fullRescan);
               this.forceRescan = false;
               this.lastPlayerChunk = playerChunk;
               this.lastViewDistance = viewDistance;
            }

            for(int i = 0; i < 6; ++i) {
               Long chunkKey;
               synchronized(this.queueLock) {
                  chunkKey = (Long)this.scanQueue.poll();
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

   public void onPacketReceive(class_2596<?> packet) {
      if (mc.field_1687 != null) {
         if (packet instanceof class_2672) {
            class_2672 chunkPacket = (class_2672)packet;
            this.prioritizeChunk(class_1923.method_8331(chunkPacket.method_11523(), chunkPacket.method_11524()));
         } else if (packet instanceof class_2637) {
            class_2637 deltaPacket = (class_2637)packet;
            deltaPacket.method_30621((pos, state) -> this.prioritizeChunk((new class_1923(pos)).method_8324()));
         } else {
            if (packet instanceof class_2626) {
               class_2626 blockPacket = (class_2626)packet;
               this.prioritizeChunk((new class_1923(blockPacket.method_11309())).method_8324());
            }

         }
      }
   }

   public void onRender(class_4587 matrices, float tickDelta) {
      if (mc.field_1687 != null && mc.field_1724 != null && !this.chunkPositions.isEmpty()) {
         if ((Boolean)this.esp.getValue() || (Boolean)this.tracers.getValue()) {
            Set<class_2248> targets = this.selectedBlocks;
            if (!targets.isEmpty()) {
               class_4184 camera = World3DRenderer.getCamera();
               if (camera != null) {
                  class_243 cameraPos = World3DRenderer.getCameraPos(camera);
                  class_243 cameraForward = World3DRenderer.getCameraForward(camera);
                  class_243 cameraRight = World3DRenderer.getCameraRight(camera);
                  class_243 cameraUp = World3DRenderer.getCameraUp(cameraForward, cameraRight);
                  class_243 tracerOrigin = Freecam.resolveTracerOrigin(cameraPos, tickDelta);
                  class_243 tracerStart = tracerOrigin.equals(cameraPos) ? cameraForward.method_1021((double)150.0F) : tracerOrigin.method_1020(cameraPos);
                  double maxDistance = (double)getViewDistance() * (double)16.0F + (double)16.0F;
                  double maxDistanceSq = maxDistance * maxDistance;
                  World3DRenderer.WorldBatch batch = World3DRenderer.beginWorldBatch(matrices);
                  boolean drewAnything = false;
                  GL11.glDisable(2929);

                  try {
                     for(Set<class_2338> positions : this.chunkPositions.values()) {
                        for(class_2338 pos : positions) {
                           if (!(pos.method_40081(mc.field_1724.method_23317(), mc.field_1724.method_23318(), mc.field_1724.method_23321()) > maxDistanceSq)) {
                              class_2248 block = (class_2248)this.blockTypes.get(pos);
                              if (block == null) {
                                 block = mc.field_1687.method_8320(pos).method_26204();
                              }

                              if (targets.contains(block)) {
                                 Color fillColor = this.getBlockColor(block, 110);
                                 double relX = (double)pos.method_10263() - cameraPos.field_1352;
                                 double relY = (double)pos.method_10264() - cameraPos.field_1351;
                                 double relZ = (double)pos.method_10260() - cameraPos.field_1350;
                                 Color outlineColor = new Color(fillColor.getRed(), fillColor.getGreen(), fillColor.getBlue(), 255);
                                 if ((Boolean)this.esp.getValue()) {
                                    batch.renderOutlineBox(relX + (double)0.0625F, relY + (double)0.0625F, relZ + (double)0.0625F, relX + (double)1.0F - (double)0.0625F, relY + (double)1.0F - (double)0.0625F, relZ + (double)1.0F - (double)0.0625F, outlineColor);
                                    batch.renderFilledBox(relX + (double)0.0625F, relY + (double)0.0625F, relZ + (double)0.0625F, relX + (double)1.0F - (double)0.0625F, relY + (double)1.0F - (double)0.0625F, relZ + (double)1.0F - (double)0.0625F, fillColor);
                                 }

                                 if ((Boolean)this.tracers.getValue()) {
                                    class_243 blockCenter = new class_243(relX + (double)0.5F, relY + (double)0.5F, relZ + (double)0.5F);
                                    class_243 tracerEnd = World3DRenderer.getSpreadTracerEnd(blockCenter.field_1352, blockCenter.field_1351, blockCenter.field_1350, cameraForward, cameraRight, cameraUp, (double)24.0F, (double)2.75F);
                                    batch.renderLine(outlineColor, tracerStart, tracerEnd, ClickGUIModule.tracerLineWidth());
                                 }

                                 drewAnything = true;
                              }
                           }
                        }
                     }

                     if (drewAnything) {
                        batch.flush();
                     }
                  } finally {
                     GL11.glEnable(2929);
                  }

               }
            }
         }
      }
   }

   private void refreshSelection() {
      long version = this.blocks.getVersion();
      if (version != this.blocksVersion) {
         this.blocksVersion = version;
         this.selectedBlocks = Set.copyOf(this.blocks.getSelectedBlocks());
         this.clearCaches();
         this.forceRescan = true;
      }
   }

   public boolean isSelected(class_2248 block) {
      this.refreshSelection();
      return this.blocks.contains(block);
   }

   public int getSelectedCount() {
      this.refreshSelection();
      return this.blocks.size();
   }

   public Set<class_2248> getSelectedBlocks() {
      return new LinkedHashSet(this.blocks.getSelectedBlocks());
   }

   public void setSelectedBlocks(Set<class_2248> blocks) {
      this.blocks.clear();

      for(class_2248 block : blocks) {
         this.blocks.toggle(block);
      }

      this.forceRescan = true;
   }

   public boolean isNotifyEnabled() {
      return (Boolean)this.notification.getValue();
   }

   public void setNotifyEnabled(boolean enabled) {
      this.notification.setValue(enabled);
   }

   public boolean isTracersEnabled() {
      return (Boolean)this.tracers.getValue();
   }

   public void setTracersEnabled(boolean enabled) {
      this.tracers.setValue(enabled);
   }

   public void setBlockColors(Map<class_2248, Color> colors) {
      this.blockColors.clear();
      this.blockColors.putAll(colors);
   }

   public Map<class_2248, Color> getBlockColors() {
      return new LinkedHashMap(this.blockColors);
   }

   private void prioritizeChunk(long chunkKey) {
      synchronized(this.queueLock) {
         if (this.queuedChunks.contains(chunkKey)) {
            this.scanQueue.remove(chunkKey);
            this.scanQueue.addFirst(chunkKey);
         } else if (this.queuedChunks.add(chunkKey)) {
            this.scanQueue.addFirst(chunkKey);
         }
      }
   }

   private void scanChunk(class_2818 chunk) {
      Set<class_2248> targets = this.selectedBlocks;
      if (!targets.isEmpty()) {
         int bottomY = mc.field_1687.method_31607();
         int topY = mc.field_1687.method_31607() + mc.field_1687.method_31605();
         int bottomSection = mc.field_1687.method_32891();
         class_1923 chunkPos = chunk.method_12004();
         long chunkKey = chunkPos.method_8324();
         Set<class_2338> previous = (Set)this.chunkPositions.get(chunkKey);
         HashSet<class_2338> found = new HashSet();
         class_2248 notifyBlock = null;
         class_2338 notifyPos = null;
         class_2826[] sections = chunk.method_12006();

         for(int sectionIndex = 0; sectionIndex < sections.length; ++sectionIndex) {
            class_2826 section = sections[sectionIndex];
            int sectionBaseY = (bottomSection + sectionIndex) * 16;
            if (sectionBaseY + 16 > bottomY && sectionBaseY < topY && section != null && !section.method_38292()) {
               for(int x = 0; x < 16; ++x) {
                  for(int z = 0; z < 16; ++z) {
                     for(int y = 0; y < 16; ++y) {
                        class_2248 block = section.method_12254(x, y, z).method_26204();
                        if (targets.contains(block)) {
                           class_2338 pos = new class_2338(chunkPos.method_8326() + x, sectionBaseY + y, chunkPos.method_8328() + z);
                           found.add(pos);
                           this.blockTypes.put(pos, block);
                           if (notifyBlock == null && (previous == null || !previous.contains(pos))) {
                              notifyBlock = block;
                              notifyPos = pos;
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
               }
            }
         }

         if (found.isEmpty()) {
            this.removeChunk(chunkKey);
            this.lastNotifyTime.remove(chunkKey);
         } else {
            this.chunkPositions.put(chunkKey, found);
            if (notifyBlock != null && notifyPos != null) {
               this.tryNotify(chunkKey, notifyPos, notifyBlock);
            }

         }
      }
   }

   private void tryNotify(long chunkKey, class_2338 pos, class_2248 notifyBlock) {
      if ((Boolean)this.notification.getValue() && mc.field_1724 != null) {
         long now = System.currentTimeMillis();
         long last = (Long)this.lastNotifyTime.getOrDefault(chunkKey, 0L);
         if (now - last >= 750L) {
            this.lastNotifyTime.put(chunkKey, now);
            int var10000 = pos.method_10263();
            String coords = "X " + var10000 + "  Y " + pos.method_10264() + "  Z " + pos.method_10260();
            class_1799 icon = new class_1799(notifyBlock.method_8389());
            ToastNotificationManager var11 = ToastNotificationManager.INSTANCE;
            String var10001 = getBlockName(notifyBlock);
            var11.push(var10001 + " found", coords, icon.method_7960() ? class_1799.field_8037 : icon, this.getBlockColor(notifyBlock, 255).getRGB());
            mc.field_1687.method_43128(mc.field_1724, mc.field_1724.method_23317(), mc.field_1724.method_23318(), mc.field_1724.method_23321(), class_3417.field_14627, class_3419.field_15250, 0.6F, 0.95F);
         }
      }
   }

   private static int getViewDistance() {
      return mc.field_1690.method_38521();
   }

   private void removeChunk(long chunkKey) {
      Set<class_2338> removed = (Set)this.chunkPositions.remove(chunkKey);
      if (removed != null) {
         for(class_2338 pos : removed) {
            this.blockTypes.remove(pos);
         }

      }
   }

   private Color getBlockColor(class_2248 block, int alpha) {
      Color custom = (Color)this.blockColors.get(block);
      if (custom != null) {
         return new Color(custom.getRed(), custom.getGreen(), custom.getBlue(), alpha);
      } else {
         class_2960 blockId = class_7923.field_41175.method_10221(block);
         String path = blockId == null ? "" : blockId.method_12832();
         if (block == class_2246.field_10260) {
            return new Color(138, 126, 166, alpha);
         } else if (path.contains("diamond")) {
            return new Color(0, 255, 255, alpha);
         } else if (path.contains("ancient_debris")) {
            return new Color(196, 120, 72, alpha);
         } else if (path.contains("emerald")) {
            return new Color(0, 255, 127, alpha);
         } else if (path.contains("gold")) {
            return new Color(255, 215, 0, alpha);
         } else if (path.contains("iron")) {
            return new Color(213, 213, 213, alpha);
         } else if (path.contains("redstone")) {
            return new Color(255, 70, 70, alpha);
         } else {
            return path.contains("lapis") ? new Color(70, 110, 255, alpha) : new Color(255, 255, 0, alpha);
         }
      }
   }

   private static String getBlockName(class_2248 block) {
      try {
         return block.method_9518().getString();
      } catch (Exception var3) {
         class_2960 blockId = class_7923.field_41175.method_10221(block);
         return blockId == null ? "Block" : blockId.toString();
      }
   }

   private void clearCaches() {
      this.chunkPositions.clear();
      this.blockTypes.clear();
      this.lastNotifyTime.clear();
      synchronized(this.queueLock) {
         this.scanQueue.clear();
         this.queuedChunks.clear();
      }
   }

   private void updateChunkQueue(class_1923 playerChunk, int viewDistance, boolean fullRescan) {
      if (mc.field_1687 != null && mc.field_1724 != null) {
         ArrayList<class_2818> chunks = new ArrayList();
         HashSet<Long> inRange = new HashSet();

         for(int dx = -viewDistance; dx <= viewDistance; ++dx) {
            for(int dz = -viewDistance; dz <= viewDistance; ++dz) {
               class_2818 chunk = mc.field_1687.method_2935().method_12126(playerChunk.field_9181 + dx, playerChunk.field_9180 + dz, false);
               if (chunk != null) {
                  chunks.add(chunk);
                  inRange.add(chunk.method_12004().method_8324());
               }
            }
         }

         chunks.sort(Comparator.comparingInt((chunkx) -> this.chunkDistanceSq(playerChunk, chunkx)));
         synchronized(this.queueLock) {
            this.scanQueue.removeIf((keyx) -> !inRange.contains(keyx));
            this.queuedChunks.retainAll(inRange);

            for(class_2818 chunk : chunks) {
               long key = chunk.method_12004().method_8324();
               if ((fullRescan || !this.chunkPositions.containsKey(key)) && this.queuedChunks.add(key)) {
                  this.scanQueue.addLast(key);
               }
            }
         }

         ArrayList<Long> stale = new ArrayList();

         for(Long key : this.chunkPositions.keySet()) {
            class_1923 chunkPos = new class_1923(class_1923.method_8325(key), class_1923.method_8332(key));
            if (Math.abs(chunkPos.field_9181 - playerChunk.field_9181) > viewDistance || Math.abs(chunkPos.field_9180 - playerChunk.field_9180) > viewDistance) {
               stale.add(key);
            }
         }

         for(Long key : stale) {
            this.removeChunk(key);
            this.lastNotifyTime.remove(key);
         }

      }
   }

   private int chunkDistanceSq(class_1923 playerChunk, class_2818 chunk) {
      class_1923 chunkPos = chunk.method_12004();
      int dx = chunkPos.field_9181 - playerChunk.field_9181;
      int dz = chunkPos.field_9180 - playerChunk.field_9180;
      return dx * dx + dz * dz;
   }

   private static void drawTracer(World3DRenderer.WorldBatch batch, float startX, float startY, float startZ, float endX, float endY, float endZ, Color color, float width) {
      float dx = endX - startX;
      float dy = endY - startY;
      float dz = endZ - startZ;
      float length = (float)Math.sqrt((double)(dx * dx + dy * dy + dz * dz));
      if (!(length < 1.0E-6F)) {
         dx /= length;
         dy /= length;
         dz /= length;
         float axisX;
         float axisZ;
         if (Math.abs(dx) < 0.8F) {
            axisX = 1.0F;
            axisZ = 0.0F;
         } else {
            axisX = 0.0F;
            axisZ = 1.0F;
         }

         float rightX = dy * axisZ - dz * 0.0F;
         float rightY = dz * axisX - dx * 0.0F;
         float rightZ = dx * 0.0F - dy * axisX;
         float rightLen = (float)Math.sqrt((double)(rightX * rightX + rightY * rightY + rightZ * rightZ));
         rightX /= rightLen;
         rightY /= rightLen;
         rightZ /= rightLen;
         float upX = dy * rightZ - dz * rightY;
         float upY = dz * rightX - dx * rightZ;
         float upZ = dx * rightY - dy * rightX;
         float startRadius = width * 0.5F * (float)Math.sqrt((double)(startX * startX + startY * startY + startZ * startZ));
         float endRadius = width * 0.5F * (float)Math.sqrt((double)(endX * endX + endY * endY + endZ * endZ));
         float[][] corners = new float[8][3];

         for(int i = 0; i < 4; ++i) {
            float signX = i != 1 && i != 2 ? -1.0F : 1.0F;
            float signZ = i != 2 && i != 3 ? -1.0F : 1.0F;
            corners[i][0] = startX + (signX * rightX + signZ * upX) * startRadius;
            corners[i][1] = startY + (signX * rightY + signZ * upY) * startRadius;
            corners[i][2] = startZ + (signX * rightZ + signZ * upZ) * startRadius;
            corners[i + 4][0] = endX + (signX * rightX + signZ * upX) * endRadius;
            corners[i + 4][1] = endY + (signX * rightY + signZ * upY) * endRadius;
            corners[i + 4][2] = endZ + (signX * rightZ + signZ * upZ) * endRadius;
         }

         drawTracerQuad(batch, corners[0], corners[1], corners[2], corners[3], color);
         drawTracerQuad(batch, corners[4], corners[5], corners[6], corners[7], color);
         drawTracerQuad(batch, corners[0], corners[1], corners[5], corners[4], color);
         drawTracerQuad(batch, corners[1], corners[2], corners[6], corners[5], color);
         drawTracerQuad(batch, corners[2], corners[3], corners[7], corners[6], color);
         drawTracerQuad(batch, corners[3], corners[0], corners[4], corners[7], color);
      }
   }

   private static void drawTracerQuad(World3DRenderer.WorldBatch batch, float[] c0, float[] c1, float[] c2, float[] c3, Color color) {
      batch.renderLine(color, new class_243((double)c0[0], (double)c0[1], (double)c0[2]), new class_243((double)c1[0], (double)c1[1], (double)c1[2]), 1.0F);
      batch.renderLine(color, new class_243((double)c1[0], (double)c1[1], (double)c1[2]), new class_243((double)c2[0], (double)c2[1], (double)c2[2]), 1.0F);
      batch.renderLine(color, new class_243((double)c2[0], (double)c2[1], (double)c2[2]), new class_243((double)c3[0], (double)c3[1], (double)c3[2]), 1.0F);
      batch.renderLine(color, new class_243((double)c3[0], (double)c3[1], (double)c3[2]), new class_243((double)c0[0], (double)c0[1], (double)c0[2]), 1.0F);
   }
}
