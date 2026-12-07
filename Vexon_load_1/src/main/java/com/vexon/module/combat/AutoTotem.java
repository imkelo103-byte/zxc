package com.vexon.module.combat;

import com.vexon.module.Category;
import com.vexon.module.Module;
import com.vexon.module.setting.Setting;
import net.minecraft.class_1713;
import net.minecraft.class_1792;
import net.minecraft.class_1802;

public final class AutoTotem extends Module {
   private final Setting<Float> delay = new Setting<Float>("Delay", 1.0F, 0.0F, 5.0F);
   private int delayTicks;

   public AutoTotem() {
      super("Auto Totem", Category.COMBAT);
      this.addSetting(this.delay);
   }

   public void onTick() {
      if (mc.field_1724 != null) {
         if (mc.field_1724.method_6079().method_7909() == class_1802.field_8288) {
            this.delayTicks = ((Float)this.delay.getValue()).intValue();
         } else if (this.delayTicks > 0) {
            --this.delayTicks;
         } else {
            int totemSlot = this.findItemSlot(class_1802.field_8288);
            if (totemSlot != -1) {
               mc.field_1761.method_2906(mc.field_1724.field_7512.field_7763, totemSlot < 9 ? 36 + totemSlot : totemSlot, 40, class_1713.field_7791, mc.field_1724);
               this.delayTicks = ((Float)this.delay.getValue()).intValue();
            }
         }
      }
   }

   public int findItemSlot(class_1792 item) {
      if (mc.field_1724 == null) {
         return -1;
      } else {
         for(int slot = 0; slot < 36; ++slot) {
            if (mc.field_1724.method_31548().method_5438(slot).method_31574(item)) {
               return slot;
            }
         }

         return -1;
      }
   }
}
