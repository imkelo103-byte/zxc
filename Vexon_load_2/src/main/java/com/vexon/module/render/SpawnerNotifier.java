package com.vexon.module.render;

import com.vexon.module.Category;
import com.vexon.module.Module;
import com.vexon.module.setting.Setting;
import com.vexon.util.render.World3DRenderer;
import java.awt.Color;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import net.minecraft.class_1923;
import net.minecraft.class_2338;
import net.minecraft.class_243;
import net.minecraft.class_2561;
import net.minecraft.class_2586;
import net.minecraft.class_2636;
import net.minecraft.class_2818;
import net.minecraft.class_3417;
import net.minecraft.class_3419;
import net.minecraft.class_4184;
import net.minecraft.class_4587;
import org.lwjgl.opengl.GL11;

public final class SpawnerNotifier extends Module {
   public static SpawnerNotifier INSTANCE;
   private final Setting<Color> color = new Setting<Color>("Color", new Color(255, 80, 80));
   private final CopyOnWriteArrayList<class_2338> spawnerPositions = new CopyOnWriteArrayList();
   private final Set<class_2338> notifiedPositions = ConcurrentHashMap.newKeySet();
   private long lastSoundTime;
   private int scanTicks;

   public SpawnerNotifier() {
      super("Spawner Notifier", Category.RENDER);
      INSTANCE = this;
      this.addSetting(this.color);
   }

   public void onEnable() {
      this.spawnerPositions.clear();
      this.notifiedPositions.clear();
      this.scanTicks = 0;
   }

   public void onDisable() {
      this.spawnerPositions.clear();
      this.notifiedPositions.clear();
   }

   public void onTick() {
      if (mc.field_1687 != null && mc.field_1724 != null) {
         if (++this.scanTicks % 40 == 0) {
            this.scanTicks = 0;
            class_1923 playerChunk = mc.field_1724.method_31476();
            int viewRadius = Math.min(mc.field_1690.method_38521(), 8);
            List<class_2338> foundSpawners = new ArrayList();

            for(int dx = -viewRadius; dx <= viewRadius; ++dx) {
               for(int dz = -viewRadius; dz <= viewRadius; ++dz) {
                  class_2818 chunk = mc.field_1687.method_2935().method_12126(playerChunk.field_9181 + dx, playerChunk.field_9180 + dz, false);
                  if (chunk != null) {
                     for(class_2586 blockEntity : chunk.method_12214().values()) {
                        if (blockEntity instanceof class_2636) {
                           class_2636 spawner = (class_2636)blockEntity;
                           class_2338 pos = spawner.method_11016();
                           foundSpawners.add(pos);
                           if (!this.notifiedPositions.contains(pos)) {
                              this.notifiedPositions.add(pos);
                              long now = System.currentTimeMillis();
                              if (now - this.lastSoundTime > 5000L) {
                                 this.lastSoundTime = now;
                                 mc.field_1687.method_43128(mc.field_1724, mc.field_1724.method_23317(), mc.field_1724.method_23318(), mc.field_1724.method_23321(), class_3417.field_14627, class_3419.field_15250, 1.0F, 1.2F);
                              }

                              int var10000 = pos.method_10263();
                              String message = "§a[SpawnerNotifier] §fSpawner found at §e" + var10000 + ", " + pos.method_10264() + ", " + pos.method_10260();

                              for(int i = 0; i < 4; ++i) {
                                 mc.field_1705.method_1743().method_1812(class_2561.method_43470(message));
                              }
                           }
                        }
                     }
                  }
               }
            }

            this.notifiedPositions.retainAll(new HashSet(foundSpawners));
            this.spawnerPositions.clear();
            this.spawnerPositions.addAll(foundSpawners);
         }
      }
   }

   public void onRender(class_4587 matrices, float tickDelta) {
      if (mc.field_1687 != null && mc.field_1724 != null && !this.spawnerPositions.isEmpty()) {
         class_4184 camera = World3DRenderer.getCamera();
         if (camera != null) {
            class_243 cameraPos = World3DRenderer.getCameraPos(camera);
            Color lineColor = this.color.getValue();
            matrices.method_22903();
            GL11.glDisable(2929);

            try {
               for(class_2338 pos : this.spawnerPositions) {
                  double x = (double)pos.method_10263() + (double)0.5F - cameraPos.field_1352;
                  double y = (double)pos.method_10264() + (double)0.5F - cameraPos.field_1351;
                  double z = (double)pos.method_10260() + (double)0.5F - cameraPos.field_1350;
                  class_243 start = new class_243(x, y, z);
                  class_243 end = new class_243(x, y + (double)500.0F, z);
                  World3DRenderer.renderLine(matrices, lineColor, start, end, 8.0F);
               }
            } finally {
               GL11.glEnable(2929);
               matrices.method_22909();
            }

         }
      }
   }
}
