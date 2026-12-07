package com.vexon.module.render;

import com.vexon.module.Category;
import com.vexon.module.Module;
import com.vexon.module.setting.Setting;
import com.vexon.util.render.World3DRenderer;
import java.awt.Color;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Iterator;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.class_1923;
import net.minecraft.class_243;
import net.minecraft.class_2561;
import net.minecraft.class_2596;
import net.minecraft.class_4184;
import net.minecraft.class_4587;
import org.lwjgl.opengl.GL11;

public final class TNTExplosionMarker extends Module {
   private final Setting<Integer> durationSeconds = new Setting<Integer>("Duration", 10, 1, 60);
   private final Setting<Integer> fillAlpha = new Setting<Integer>("Alpha", 80, 0, 255);
   private final Setting<Boolean> chatNotify = new Setting<Boolean>("Chat Notify", true);
   private final Map<class_1923, Long> markedChunks = new ConcurrentHashMap();

   public TNTExplosionMarker() {
      super("TNT Explosion Marker", Category.RENDER);
      this.addSetting(this.durationSeconds);
      this.addSetting(this.fillAlpha);
      this.addSetting(this.chatNotify);
   }

   public void onDisable() {
      this.markedChunks.clear();
   }

   public void onTick() {
      if (!this.markedChunks.isEmpty()) {
         long now = System.currentTimeMillis();
         long durationMs = (long)(Integer)this.durationSeconds.getValue() * 1000L;
         Iterator<Map.Entry<class_1923, Long>> iterator = this.markedChunks.entrySet().iterator();

         while(iterator.hasNext()) {
            Map.Entry<class_1923, Long> entry = (Map.Entry)iterator.next();
            if (now - (Long)entry.getValue() > durationMs) {
               iterator.remove();
            }
         }

      }
   }

   public void onPacketReceive(class_2596<?> packet) {
      if (mc.field_1687 != null && mc.field_1724 != null && packet != null) {
         if (packet.getClass().getName().toLowerCase().contains("explosion")) {
            class_243 center = resolveExplosionCenter(packet);
            if (center != null) {
               class_1923 chunkPos = new class_1923((int)Math.floor(center.field_1352) >> 4, (int)Math.floor(center.field_1350) >> 4);
               this.markedChunks.put(chunkPos, System.currentTimeMillis());
               if ((Boolean)this.chatNotify.getValue() && mc.field_1705 != null) {
                  mc.field_1705.method_1743().method_1812(class_2561.method_43470("§c[TNT] §fExplosion chunk marked §7(" + chunkPos.field_9181 + ", " + chunkPos.field_9180 + ")"));
               }

            }
         }
      }
   }

   public void onRender(class_4587 matrices, float tickDelta) {
      if (mc.field_1687 != null && mc.field_1724 != null && !this.markedChunks.isEmpty()) {
         class_4184 camera = World3DRenderer.getCamera();
         if (camera != null) {
            class_243 cameraPos = World3DRenderer.getCameraPos(camera);
            double floorY = Math.floor(mc.field_1724.method_23318()) - cameraPos.field_1351;
            double topY = floorY + 0.12;
            Color fillColor = new Color(255, 60, 60, (Integer)this.fillAlpha.getValue());
            Color outlineColor = new Color(255, 60, 60, 255);
            matrices.method_22903();
            GL11.glDisable(2929);
            World3DRenderer.WorldBatch batch = World3DRenderer.beginWorldBatch(matrices);
            boolean drewAnything = false;

            try {
               for(class_1923 chunkPos : this.markedChunks.keySet()) {
                  double minX = (double)(chunkPos.field_9181 << 4) - cameraPos.field_1352;
                  double minZ = (double)(chunkPos.field_9180 << 4) - cameraPos.field_1350;
                  double maxX = minX + (double)16.0F;
                  double maxZ = minZ + (double)16.0F;
                  batch.renderFilledBox(minX, floorY, minZ, maxX, topY, maxZ, fillColor);
                  batch.renderOutlineBox(minX, floorY, minZ, maxX, topY, maxZ, outlineColor);
                  drewAnything = true;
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

   private static class_243 resolveExplosionCenter(Object packet) {
      Object center = invokeNoArgMethod(packet, "center");
      if (center == null) {
         center = invokeNoArgMethod(packet, "getCenter");
      }

      if (center instanceof class_243 vec3d) {
         return vec3d;
      } else {
         Double x = readCoordinate(packet, "x", "getX");
         Double y = readCoordinate(packet, "y", "getY");
         Double z = readCoordinate(packet, "z", "getZ");
         if (x != null && y != null && z != null) {
            return new class_243(x, y, z);
         } else {
            class_243 vecField = findVec3dField(packet);
            if (vecField != null) {
               return vecField;
            } else {
               x = findNumericField(packet, "x");
               y = findNumericField(packet, "y");
               z = findNumericField(packet, "z");
               return x != null && y != null && z != null ? new class_243(x, y, z) : null;
            }
         }
      }
   }

   private static Object invokeNoArgMethod(Object target, String methodName) {
      for(Class<?> type = target.getClass(); type != null; type = type.getSuperclass()) {
         for(Method method : type.getDeclaredMethods()) {
            if (method.getName().equals(methodName) && method.getParameterCount() == 0) {
               try {
                  method.setAccessible(true);
                  return method.invoke(target);
               } catch (Throwable var8) {
               }
            }
         }
      }

      return null;
   }

   private static Double readCoordinate(Object target, String fieldName, String getterName) {
      Object value = invokeNoArgMethod(target, fieldName);
      if (!(value instanceof Number)) {
         value = invokeNoArgMethod(target, getterName);
      }

      Double var10000;
      if (value instanceof Number number) {
         var10000 = number.doubleValue();
      } else {
         var10000 = null;
      }

      return var10000;
   }

   private static class_243 findVec3dField(Object target) {
      for(Class<?> type = target.getClass(); type != null; type = type.getSuperclass()) {
         for(Field field : type.getDeclaredFields()) {
            try {
               field.setAccessible(true);
               Object value = field.get(target);
               if (value instanceof class_243 vec3d) {
                  return vec3d;
               }
            } catch (Throwable var8) {
            }
         }
      }

      return null;
   }

   private static Double findNumericField(Object target, String namePart) {
      for(Class<?> type = target.getClass(); type != null; type = type.getSuperclass()) {
         for(Field field : type.getDeclaredFields()) {
            if (field.getName().toLowerCase().contains(namePart)) {
               try {
                  field.setAccessible(true);
                  Object value = field.get(target);
                  if (value instanceof Number) {
                     Number number = (Number)value;
                     return number.doubleValue();
                  }
               } catch (Throwable var9) {
               }
            }
         }
      }

      return null;
   }
}
