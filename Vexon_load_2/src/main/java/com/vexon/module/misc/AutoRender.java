package com.vexon.module.misc;

import com.vexon.module.Category;
import com.vexon.module.Module;
import com.vexon.module.setting.Setting;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import net.minecraft.class_7172;

public final class AutoRender extends Module {
   private final Setting<Float> lowChunks = new Setting<Float>("Low Chunks", 2.0F, 2.0F, 32.0F);
   private final Setting<Float> highChunks = new Setting<Float>("High Chunks", 8.0F, 2.0F, 32.0F);
   private final Setting<Float> lowTicks = new Setting<Float>("Low Ticks", 8.0F, 1.0F, 40.0F);
   private final Setting<Float> resetUpY = new Setting<Float>("Reset Up Y", 4.0F, 1.0F, 32.0F);
   private final Setting<Float> triggerDownY = new Setting<Float>("Trigger Down Y", 3.0F, 1.0F, 32.0F);
   private int savedViewDistance = -1;
   private int lowPhaseTicksRemaining;
   private int lastAppliedDistance = -1;
   private double previousY;
   private double peakY;
   private boolean inLowPhase;
   private boolean waitingForDescent;
   private boolean descentTriggered;
   private static Field viewDistanceValueField;

   public AutoRender() {
      super("AUTO RENDER", Category.MISC);
      this.addSetting(this.lowChunks);
      this.addSetting(this.highChunks);
      this.addSetting(this.lowTicks);
      this.addSetting(this.resetUpY);
      this.addSetting(this.triggerDownY);
   }

   public void onEnable() {
      if (mc.field_1690 != null && mc.field_1724 != null) {
         this.savedViewDistance = mc.field_1690.method_38521();
         this.lastAppliedDistance = -1;
         this.peakY = this.previousY = mc.field_1724.method_23318();
         this.startLowPhase();
      }
   }

   public void onDisable() {
      if (mc.field_1690 != null) {
         if (this.savedViewDistance >= 2) {
            setViewDistance(this.savedViewDistance);
         }

         this.savedViewDistance = -1;
         this.lowPhaseTicksRemaining = 0;
         this.lastAppliedDistance = -1;
         this.inLowPhase = false;
         this.waitingForDescent = false;
         this.descentTriggered = false;
      }
   }

   public void onTick() {
      if (mc.field_1690 != null && mc.field_1687 != null && mc.field_1724 != null) {
         double y = mc.field_1724.method_23318();
         if (this.inLowPhase) {
            --this.lowPhaseTicksRemaining;
            if (this.lowPhaseTicksRemaining <= 0) {
               int low = clampRenderDistance(((Float)this.lowChunks.getValue()).intValue());
               int high = clampRenderDistance(((Float)this.highChunks.getValue()).intValue());
               if (high < low) {
                  high = low;
               }

               this.setRenderDistance(high);
               this.inLowPhase = false;
               this.waitingForDescent = true;
               this.descentTriggered = false;
               this.peakY = y;
            } else {
               this.applyLowRenderDistance();
            }

            this.previousY = y;
         } else {
            if (this.waitingForDescent) {
               if (y > this.peakY) {
                  this.peakY = y;
               }

               if (y >= this.previousY + (double)(Float)this.resetUpY.getValue()) {
                  this.descentTriggered = true;
               }

               if (this.descentTriggered && this.peakY - y >= (double)(Float)this.triggerDownY.getValue()) {
                  this.startLowPhase();
               }
            }

            this.previousY = y;
         }
      }
   }

   private void startLowPhase() {
      this.inLowPhase = true;
      this.waitingForDescent = false;
      this.descentTriggered = false;
      this.lowPhaseTicksRemaining = Math.max(1, ((Float)this.lowTicks.getValue()).intValue());
      this.applyLowRenderDistance();
   }

   private void applyLowRenderDistance() {
      this.setRenderDistance(clampRenderDistance(((Float)this.lowChunks.getValue()).intValue()));
   }

   private void setRenderDistance(int distance) {
      distance = clampRenderDistance(distance);
      if (this.lastAppliedDistance != distance || mc.field_1690.method_38521() != distance) {
         this.lastAppliedDistance = distance;
         setViewDistance(distance);
      }
   }

   private static void setViewDistance(int distance) {
      distance = clampRenderDistance(distance);
      class_7172<Integer> viewDistance = mc.field_1690.method_42503();
      Field field = viewDistanceValueField;
      if (field == null) {
         viewDistanceValueField = field = findValueField(viewDistance);
      }

      if (field != null) {
         try {
            field.set(viewDistance, distance);
            if (Integer.valueOf(distance).equals(viewDistance.method_41753())) {
               scheduleTerrainUpdate();
               return;
            }

            viewDistanceValueField = null;
         } catch (Exception var5) {
         }
      }

      try {
         viewDistance.method_41748(distance);
      } catch (Exception var4) {
      }

      scheduleTerrainUpdate();
   }

   private static void scheduleTerrainUpdate() {
      if (mc.field_1769 != null) {
         mc.field_1769.method_3292();
      }

   }

   private static Field findValueField(class_7172<?> option) {
      Object currentValue;
      try {
         currentValue = option.method_41753();
      } catch (Exception var8) {
         currentValue = null;
      }

      Field namedField = null;

      for(Field field : class_7172.class.getDeclaredFields()) {
         if (!Modifier.isStatic(field.getModifiers())) {
            if ("value".equals(field.getName())) {
               namedField = field;
            }

            field.setAccessible(true);

            try {
               Object fieldValue = field.get(option);
               if (currentValue == null) {
                  if (fieldValue != null) {
                     continue;
                  }
               } else if (!currentValue.equals(fieldValue)) {
                  continue;
               }

               return field;
            } catch (Exception var9) {
            }
         }
      }

      if (namedField != null) {
         namedField.setAccessible(true);
         return namedField;
      } else {
         return null;
      }
   }

   private static int clampRenderDistance(int distance) {
      return Math.max(2, Math.min(32, distance));
   }
}
