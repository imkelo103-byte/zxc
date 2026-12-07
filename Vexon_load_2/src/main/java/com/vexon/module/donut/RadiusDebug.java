package com.vexon.module.donut;

import com.vexon.module.Category;
import com.vexon.module.Module;
import com.vexon.module.setting.Setting;
import com.vexon.util.render.World3DRenderer;
import java.awt.Color;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.class_1923;
import net.minecraft.class_2246;
import net.minecraft.class_243;
import net.minecraft.class_2680;
import net.minecraft.class_2818;
import net.minecraft.class_2826;
import net.minecraft.class_4184;
import net.minecraft.class_4587;
import org.lwjgl.opengl.GL11;

public final class RadiusDebug extends Module {
   private final Setting<Float> scanRadius = new Setting<Float>("Scan Radius", 3.0F, 1.0F, 16.0F);
   private final Setting<Float> kolision = new Setting<Float>("KOLISION", 1.0F, 1.0F, 10.0F);
   private final Setting<Color> color = new Setting<Color>("Color", new Color(160, 50, 255, 60));
   private final Setting<Float> fillAlpha = new Setting<Float>("Fill Alpha", 60.0F, 0.0F, 255.0F);
   private final Setting<Float> lineAlpha = new Setting<Float>("Line Alpha", 180.0F, 0.0F, 255.0F);
   private final Map<class_1923, Integer> highlightedChunks = new ConcurrentHashMap();
   private int scanCursor;

   public RadiusDebug() {
      super("RadiusDebug", Category.VISUALS);
      this.addSetting(this.scanRadius);
      this.addSetting(this.kolision);
      this.addSetting(this.color);
      this.addSetting(this.fillAlpha);
      this.addSetting(this.lineAlpha);
   }

   public void onEnable() {
      this.highlightedChunks.clear();
      this.scanCursor = 0;
   }

   public void onDisable() {
      this.highlightedChunks.clear();
      this.scanCursor = 0;
   }

   public void onTick() {
      if (mc.field_1687 != null && mc.field_1724 != null) {
         class_1923 playerChunk = mc.field_1724.method_31476();
         int radius = ((Float)this.scanRadius.getValue()).intValue();
         int gridSize = radius * 2 + 1;
         int totalChunks = gridSize * gridSize;
         int threshold = ((Float)this.kolision.getValue()).intValue() * 40;
         this.highlightedChunks.keySet().removeIf((chunkx) -> Math.abs(chunkx.field_9181 - playerChunk.field_9181) > radius + 4 || Math.abs(chunkx.field_9180 - playerChunk.field_9180) > radius + 4);

         for(int i = 0; i < 8; ++i) {
            int index = this.scanCursor % totalChunks;
            this.scanCursor = (this.scanCursor + 1) % totalChunks;
            int offsetX = index % gridSize - radius;
            int offsetZ = index / gridSize - radius;
            int chunkX = playerChunk.field_9181 + offsetX;
            int chunkZ = playerChunk.field_9180 + offsetZ;
            class_2818 chunk = mc.field_1687.method_2935().method_12126(chunkX, chunkZ, false);
            if (chunk != null && !chunk.method_12223()) {
               class_1923 chunkPos = new class_1923(chunkX, chunkZ);
               int amethystCount = this.countAmethystInChunk(chunk);
               if (amethystCount >= threshold) {
                  boolean nearbyHigher = false;
                  class_1923 replaceChunk = null;

                  for(Map.Entry<class_1923, Integer> entry : this.highlightedChunks.entrySet()) {
                     if (Math.abs(((class_1923)entry.getKey()).field_9181 - chunkPos.field_9181) <= 8 && Math.abs(((class_1923)entry.getKey()).field_9180 - chunkPos.field_9180) <= 8) {
                        if (amethystCount > (Integer)entry.getValue()) {
                           replaceChunk = (class_1923)entry.getKey();
                        } else {
                           nearbyHigher = true;
                        }
                        break;
                     }
                  }

                  if (replaceChunk != null) {
                     this.highlightedChunks.remove(replaceChunk);
                     this.highlightedChunks.put(chunkPos, amethystCount);
                  } else if (!nearbyHigher) {
                     this.highlightedChunks.put(chunkPos, amethystCount);
                  }
               }
            }
         }

         this.highlightedChunks.entrySet().removeIf((entryx) -> (Integer)entryx.getValue() < threshold);
      }
   }

   private boolean isAmethystBlock(class_2680 state) {
      return state.method_27852(class_2246.field_27159) || state.method_27852(class_2246.field_27160) || state.method_27852(class_2246.field_27161) || state.method_27852(class_2246.field_27162) || state.method_27852(class_2246.field_27163) || state.method_27852(class_2246.field_27164);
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
            Color base = this.color.getValue();
            Color fill = new Color(base.getRed(), base.getGreen(), base.getBlue(), Math.min(255, Math.max(0, ((Float)this.fillAlpha.getValue()).intValue())));
            Color outline = new Color(base.getRed(), base.getGreen(), base.getBlue(), Math.min(255, Math.max(0, ((Float)this.lineAlpha.getValue()).intValue())));
            matrices.method_22903();
            GL11.glDisable(2929);
            World3DRenderer.WorldBatch batch = World3DRenderer.beginWorldBatch(matrices);

            for(class_1923 chunkPos : this.highlightedChunks.keySet()) {
               double minY = (double)49.0F - cameraPos.field_1351 - 0.05;
               double maxY = (double)49.0F - cameraPos.field_1351 + 0.05;

               for(int dx = -1; dx <= 2; ++dx) {
                  for(int dz = -1; dz <= 2; ++dz) {
                     class_1923 renderPos = new class_1923(chunkPos.field_9181 + dx, chunkPos.field_9180 + dz);
                     double minX = (double)renderPos.method_8326() - cameraPos.field_1352;
                     double minZ = (double)renderPos.method_8328() - cameraPos.field_1350;
                     double maxX = (double)renderPos.method_8327() - cameraPos.field_1352 + (double)1.0F;
                     double maxZ = (double)renderPos.method_8329() - cameraPos.field_1350 + (double)1.0F;
                     batch.renderFilledBox(minX, minY, minZ, maxX, maxY, maxZ, fill);
                     batch.renderOutlineBox(minX, minY, minZ, maxX, maxY, maxZ, outline);
                  }
               }
            }

            batch.flush();
            GL11.glEnable(2929);
            matrices.method_22909();
         }
      }
   }
}
