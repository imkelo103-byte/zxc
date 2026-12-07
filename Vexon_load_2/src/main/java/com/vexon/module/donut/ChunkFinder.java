package com.vexon.module.donut;

import com.vexon.module.Category;
import com.vexon.module.Module;
import com.vexon.module.setting.Setting;
import com.vexon.util.render.World3DRenderer;
import java.awt.Color;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.class_1923;
import net.minecraft.class_2246;
import net.minecraft.class_243;
import net.minecraft.class_2680;
import net.minecraft.class_2818;
import net.minecraft.class_2826;
import net.minecraft.class_4184;
import net.minecraft.class_4587;

public final class ChunkFinder extends Module {
   private static final Color HIGHLIGHT_FILL = new Color(0, 255, 0, 80);
   private final Setting<Boolean> radiusDebug = new Setting<Boolean>("Radius Debug", false);
   private final Set<class_1923> highlightedChunks = ConcurrentHashMap.newKeySet();
   private final Map<class_1923, Integer> amethystCounts = new ConcurrentHashMap();
   private int scanIndex;
   private int tickCounter;
   private class_1923 lockedChunk;

   public ChunkFinder() {
      super("ChunkFinder", Category.VISUALS);
      this.addSetting(this.radiusDebug);
   }

   public void onEnable() {
      this.reset();
   }

   public void onDisable() {
      this.reset();
   }

   public void onTick() {
      if (mc.field_1687 != null && mc.field_1724 != null) {
         ++this.tickCounter;
         class_1923 playerChunk = mc.field_1724.method_31476();
         if (this.lockedChunk != null) {
            int dx = Math.abs(playerChunk.field_9181 - this.lockedChunk.field_9181);
            int dz = Math.abs(playerChunk.field_9180 - this.lockedChunk.field_9180);
            if (dx < 39 && dz < 39) {
               return;
            }

            this.lockedChunk = null;
            this.highlightedChunks.clear();
            this.amethystCounts.clear();
            this.scanIndex = 0;
         }

         for(int i = 0; i < 8; ++i) {
            int gridIndex = this.scanIndex % 25;
            this.scanIndex = (this.scanIndex + 1) % 25;
            int offsetX = gridIndex % 5 - 2;
            int offsetZ = gridIndex / 5 - 2;
            int chunkX = playerChunk.field_9181 + offsetX;
            int chunkZ = playerChunk.field_9180 + offsetZ;
            class_2818 chunk = mc.field_1687.method_2935().method_12126(chunkX, chunkZ, false);
            if (chunk != null && !chunk.method_12223()) {
               class_1923 chunkPos = new class_1923(chunkX, chunkZ);
               int count = this.countAmethystInChunk(chunk);
               this.amethystCounts.put(chunkPos, count);
               if (count >= 10) {
                  this.highlightedChunks.add(chunkPos);
                  this.lockedChunk = chunkPos;
                  return;
               }

               this.highlightedChunks.remove(chunkPos);
            }
         }

         this.highlightedChunks.removeIf((chunkx) -> isOutsideRadius(playerChunk, 2, chunkx));
         this.amethystCounts.keySet().removeIf((chunkx) -> isOutsideRadius(playerChunk, 2, chunkx));
      }
   }

   private boolean isAmethystBlock(class_2680 state) {
      return state.method_27852(class_2246.field_27161) || state.method_27852(class_2246.field_27162) || state.method_27852(class_2246.field_27163) || state.method_27852(class_2246.field_27164) || state.method_27852(class_2246.field_27160) || state.method_27852(class_2246.field_27159);
   }

   private int countAmethystInChunk(class_2818 chunk) {
      int count = 0;

      for(class_2826 section : chunk.method_12006()) {
         if (section != null && !section.method_38292() && section.method_19523(this::isAmethystBlock)) {
            for(int x = 0; x < 16; ++x) {
               for(int z = 0; z < 16; ++z) {
                  for(int y = 0; y < 16; ++y) {
                     if (this.isAmethystBlock(section.method_12254(x, y, z))) {
                        ++count;
                     }
                  }
               }
            }
         }
      }

      return count;
   }

   public void onRender(class_4587 matrices, float tickDelta) {
      if (mc.field_1687 != null && mc.field_1724 != null && !this.highlightedChunks.isEmpty()) {
         class_4184 camera = World3DRenderer.getCamera();
         if (camera != null) {
            class_243 cameraPos = World3DRenderer.getCameraPos(camera);
            matrices.method_22903();
            World3DRenderer.WorldBatch batch = World3DRenderer.beginWorldBatch(matrices);

            for(class_1923 chunkPos : this.highlightedChunks) {
               double minX = (double)chunkPos.method_8326() - cameraPos.field_1352;
               double minZ = (double)chunkPos.method_8328() - cameraPos.field_1350;
               double maxX = minX + (double)16.0F;
               double maxZ = minZ + (double)16.0F;
               double minY = (double)47.0F - cameraPos.field_1351;
               double maxY = minY + 0.001;
               batch.renderFilledBox(minX, minY, minZ, maxX, maxY, maxZ, HIGHLIGHT_FILL);
               if ((Boolean)this.radiusDebug.getValue()) {
               }
            }

            batch.flush();
            matrices.method_22909();
         }
      }
   }

   private static boolean isOutsideRadius(class_1923 center, int radius, class_1923 chunk) {
      return Math.abs(center.field_9181 - chunk.field_9181) > radius || Math.abs(center.field_9180 - chunk.field_9180) > radius;
   }

   private void reset() {
      this.highlightedChunks.clear();
      this.amethystCounts.clear();
      this.scanIndex = 0;
      this.tickCounter = 0;
      this.lockedChunk = null;
   }
}
