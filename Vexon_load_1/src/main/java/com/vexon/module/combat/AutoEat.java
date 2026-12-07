package com.vexon.module.combat;

import com.vexon.module.Category;
import com.vexon.module.Module;
import com.vexon.module.setting.Setting;
import net.minecraft.class_1799;
import net.minecraft.class_4174;
import net.minecraft.class_9334;

public final class AutoEat extends Module {
   public static AutoEat INSTANCE;
   private final Setting<Integer> hungerThreshold = new Setting<Integer>("Hunger Threshold", 14, 1, 19);
   private final Setting<Double> healthThreshold = new Setting<Double>("Health Threshold", (double)14.0F, (double)1.0F, (double)20.0F);
   private int previousSlot = -1;
   private boolean isEating = false;

   public AutoEat() {
      super("Auto Eat", Category.COMBAT);
      INSTANCE = this;
      this.addSetting(this.hungerThreshold);
      this.addSetting(this.healthThreshold);
   }

   public void onDisable() {
      this.stopEating();
   }

   public void onTick() {
      if (mc.field_1724 != null && mc.field_1687 != null) {
         int currentHunger = mc.field_1724.method_7344().method_7586();
         float currentHealth = mc.field_1724.method_6032();
         boolean needsFood = currentHunger <= (Integer)this.hungerThreshold.getValue() || (double)currentHealth <= (Double)this.healthThreshold.getValue();
         if (!needsFood) {
            this.stopEating();
         } else {
            int foodSlot = this.findFoodSlot();
            if (foodSlot == -1) {
               this.stopEating();
            } else {
               if (!this.isEating) {
                  this.previousSlot = mc.field_1724.method_31548().method_67532();
                  mc.field_1724.method_31548().method_61496(foodSlot);
                  this.isEating = true;
               }

               mc.field_1690.field_1904.method_23481(true);
            }
         }
      } else {
         this.stopEating();
      }
   }

   private void stopEating() {
      if (this.isEating && mc.field_1724 != null) {
         if (this.previousSlot != -1) {
            mc.field_1724.method_31548().method_61496(this.previousSlot);
            this.previousSlot = -1;
         }

         if (mc.field_1690 != null) {
            mc.field_1690.field_1904.method_23481(false);
         }

         this.isEating = false;
      }

   }

   private int findFoodSlot() {
      if (mc.field_1724 == null) {
         return -1;
      } else {
         int bestSlot = -1;
         int maxNutrition = -1;

         for(int i = 0; i < 9; ++i) {
            class_1799 stack = mc.field_1724.method_31548().method_5438(i);
            if (stack != null && !stack.method_7960()) {
               class_4174 food = (class_4174)stack.method_58694(class_9334.field_50075);
               if (food != null) {
                  int nutrition = food.comp_2491();
                  if (nutrition > maxNutrition) {
                     maxNutrition = nutrition;
                     bestSlot = i;
                  }
               }
            }
         }

         return bestSlot;
      }
   }
}
