package com.vexon.module.render;

import com.vexon.module.Category;
import com.vexon.module.Module;
import com.vexon.module.setting.Setting;
import com.vexon.util.render.World3DRenderer;
import java.awt.Color;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Random;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;
import net.minecraft.class_1923;
import net.minecraft.class_2246;
import net.minecraft.class_243;
import net.minecraft.class_2680;
import net.minecraft.class_2818;
import net.minecraft.class_2826;
import net.minecraft.class_4184;
import net.minecraft.class_4587;
import org.lwjgl.opengl.GL11;

public final class VexonDebug extends Module {
   private final Setting<Integer> scanRadius = new Setting<Integer>("Scan Radius", 1, 1, 5);
   private final Setting<Integer> simChunks = new Setting<Integer>("Sim Chunks", 30, 1, 200);
   private final Setting<Color> fillColor = new Setting<Color>("Fill Color", new Color(180, 60, 60, 40));
   private final Setting<Integer> fillAlpha = new Setting<Integer>("Fill Alpha", 40, 0, 255);
   private final Set<class_1923> highlightedChunks = ConcurrentHashMap.newKeySet();
   private final Set<class_1923> chestChunks = ConcurrentHashMap.newKeySet();
   private ExecutorService scanExecutor;
   private final AtomicBoolean scanInProgress = new AtomicBoolean(false);
   private int tickCounter;

   public VexonDebug() {
      super("VexonDebug", Category.RENDER);
      this.addSetting(this.scanRadius);
      this.addSetting(this.simChunks);
      this.addSetting(this.fillColor);
      this.addSetting(this.fillAlpha);
   }

   public void onEnable() {
      this.highlightedChunks.clear();
      this.chestChunks.clear();
      this.tickCounter = 0;
      this.scanInProgress.set(false);
   }

   public void onDisable() {
      this.highlightedChunks.clear();
      this.chestChunks.clear();
      if (this.scanExecutor != null) {
         this.scanExecutor.shutdownNow();
      }

   }

   public void onTick() {
      if (mc.field_1687 != null && mc.field_1724 != null) {
         class_1923 playerChunk = mc.field_1724.method_31476();
         int radius = (Integer)this.scanRadius.getValue() * 5;
         this.highlightedChunks.removeIf((chunkx) -> Math.abs(chunkx.field_9181 - playerChunk.field_9181) > radius + 2 || Math.abs(chunkx.field_9180 - playerChunk.field_9180) > radius + 2);
         this.chestChunks.removeIf((chunkx) -> Math.abs(chunkx.field_9181 - playerChunk.field_9181) > radius + 2 || Math.abs(chunkx.field_9180 - playerChunk.field_9180) > radius + 2);
         if (++this.tickCounter % 5 == 0) {
            if (this.scanInProgress.compareAndSet(false, true)) {
               if (this.scanExecutor == null || this.scanExecutor.isShutdown()) {
                  this.scanExecutor = Executors.newSingleThreadExecutor((runnable) -> {
                     Thread thread = new Thread(runnable, "VexonDebug-scan");
                     thread.setDaemon(true);
                     return thread;
                  });
               }

               ArrayList<class_1923> chunkPositions = new ArrayList();
               ArrayList<class_2818> chunks = new ArrayList();

               for(int dx = -radius; dx <= radius; ++dx) {
                  for(int dz = -radius; dz <= radius; ++dz) {
                     class_1923 chunkPos = new class_1923(playerChunk.field_9181 + dx, playerChunk.field_9180 + dz);
                     class_2818 chunk = mc.field_1687.method_2935().method_12126(chunkPos.field_9181, chunkPos.field_9180, false);
                     if (chunk != null && !chunk.method_12223()) {
                        chunkPositions.add(chunkPos);
                        chunks.add(chunk);
                     }
                  }
               }

               int simThreshold = (Integer)this.simChunks.getValue();
               this.scanExecutor.submit(() -> {
                  try {
                     HashSet<class_1923> amethystChunks = new HashSet();

                     for(int index = 0; index < chunkPositions.size(); ++index) {
                        class_1923 chunkPos = (class_1923)chunkPositions.get(index);
                        class_2818 chunk = (class_2818)chunks.get(index);
                        if (countAmethystBlocks(chunk) >= simThreshold) {
                           amethystChunks.add(chunkPos);
                        }

                        if (hasChestCluster(chunk)) {
                           this.chestChunks.add(chunkPos);
                        }
                     }

                     this.highlightedChunks.clear();
                     this.highlightedChunks.addAll(amethystChunks);
                  } catch (Exception var11) {
                  } finally {
                     this.scanInProgress.set(false);
                  }

               });
            }
         }
      }
   }

   private static int countAmethystBlocks(class_2818 chunk) {
      int count = 0;
      class_2826[] sections = chunk.method_12006();
      int bottomY = chunk.method_31607();

      for(int sectionIndex = 0; sectionIndex < sections.length && bottomY + sectionIndex * 16 <= 32; ++sectionIndex) {
         class_2826 section = sections[sectionIndex];
         if (section != null && !section.method_38292() && section.method_19523(VexonDebug::isAmethystBlock)) {
            for(int x = 0; x < 16; ++x) {
               for(int y = 0; y < 16; ++y) {
                  for(int z = 0; z < 16; ++z) {
                     if (isAmethystBlock(section.method_12254(x, y, z))) {
                        ++count;
                     }
                  }
               }
            }
         }
      }

      return count;
   }

   private static boolean hasChestCluster(class_2818 chunk) {
      int chestCount = 0;
      class_2826[] sections = chunk.method_12006();
      int bottomY = chunk.method_31607();

      for(int sectionIndex = 0; sectionIndex < sections.length; ++sectionIndex) {
         int sectionBaseY = bottomY + sectionIndex * 16;
         if (sectionBaseY >= 0) {
            break;
         }

         class_2826 section = sections[sectionIndex];
         if (section != null && !section.method_38292() && section.method_19523((statex) -> statex.method_27852(class_2246.field_10034) || statex.method_27852(class_2246.field_10380))) {
            int maxYInSection = Math.min(15, -sectionBaseY - 1);

            for(int x = 0; x < 16; ++x) {
               for(int z = 0; z < 16; ++z) {
                  for(int y = 0; y <= maxYInSection; ++y) {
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

   private static boolean isAmethystBlock(class_2680 state) {
      return state.method_27852(class_2246.field_27161) || state.method_27852(class_2246.field_27162) || state.method_27852(class_2246.field_27163) || state.method_27852(class_2246.field_27164) || state.method_27852(class_2246.field_27160) || state.method_27852(class_2246.field_27159);
   }

   public void onRender(class_4587 matrices, float tickDelta) {
      if (mc.field_1687 != null && mc.field_1724 != null) {
         if (!this.highlightedChunks.isEmpty() || !this.chestChunks.isEmpty()) {
            class_4184 camera = World3DRenderer.getCamera();
            if (camera != null) {
               class_243 cameraPos = World3DRenderer.getCameraPos(camera);
               double minY = (double)47.0F - cameraPos.field_1351;
               double maxY = minY + 0.1;
               Color color = this.fillColor.getValue();
               color = new Color(color.getRed(), color.getGreen(), color.getBlue(), (Integer)this.fillAlpha.getValue());
               matrices.method_22903();
               GL11.glDisable(2929);
               World3DRenderer.WorldBatch batch = World3DRenderer.beginWorldBatch(matrices);
               HashSet<class_1923> renderChunks = new HashSet();

               for(class_1923 chunkPos : this.highlightedChunks) {
                  Random random = new Random((long)Math.abs(chunkPos.hashCode()));
                  double radiusX = 1.2 + random.nextDouble() * 1.8;
                  double radiusZ = 1.2 + random.nextDouble() * 1.8;
                  int extent = (int)Math.ceil(Math.max(radiusX, radiusZ));

                  for(int dx = -extent; dx <= extent; ++dx) {
                     for(int dz = -extent; dz <= extent; ++dz) {
                        if (!((double)(dx * dx) / (radiusX * radiusX) + (double)(dz * dz) / (radiusZ * radiusZ) > (double)1.0F)) {
                           double normalized = Math.sqrt((double)(dx * dx) / (radiusX * radiusX) + (double)(dz * dz) / (radiusZ * radiusZ));
                           double spawnChance = normalized > 0.65 ? ((double)1.0F - normalized) * (double)3.0F : (double)1.0F;
                           Random chunkRandom = new Random((long)(chunkPos.field_9181 * 31 + dx) * 1000L + (long)(chunkPos.field_9180 * 17 + dz));
                           if (!(chunkRandom.nextDouble() >= spawnChance)) {
                              renderChunks.add(new class_1923(chunkPos.field_9181 + dx, chunkPos.field_9180 + dz));
                           }
                        }
                     }
                  }
               }

               for(class_1923 chunkPos : renderChunks) {
                  double minX = (double)(chunkPos.field_9181 << 4) - cameraPos.field_1352;
                  double minZ = (double)(chunkPos.field_9180 << 4) - cameraPos.field_1350;
                  batch.renderFilledBox(minX, minY, minZ, minX + (double)16.0F, maxY, minZ + (double)16.0F, color);
               }

               batch.flush();
               GL11.glEnable(2929);
               matrices.method_22909();
            }
         }
      }
   }
}
