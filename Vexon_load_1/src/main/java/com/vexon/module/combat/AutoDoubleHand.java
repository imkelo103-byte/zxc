package com.vexon.module.combat;

import com.vexon.module.Category;
import com.vexon.module.Module;
import com.vexon.module.setting.Setting;
import net.minecraft.class_1661;
import net.minecraft.class_1802;

public final class AutoDoubleHand extends Module {
   private final Setting<Boolean> onTotemPop = new Setting<Boolean>("On Totem Pop", true);
   private final Setting<Boolean> onHealth = new Setting<Boolean>("On Health", true);
   private final Setting<Float> healthThreshold = new Setting<Float>("Health Threshold", 6.0F, 1.0F, 20.0F);
   private final Setting<Float> cooldown = new Setting<Float>("Cooldown", 5.0F, 0.0F, 40.0F);
   private boolean hadTotemEquipped;
   private int cooldownTicks;
   private int previousSlot = -1;

   public AutoDoubleHand() {
      super("AutoDoubleHand", Category.COMBAT);
      this.addSetting(this.onTotemPop);
      this.addSetting(this.onHealth);
      this.addSetting(this.healthThreshold);
      this.addSetting(this.cooldown);
   }

   public void onEnable() {
      this.hadTotemEquipped = false;
      this.cooldownTicks = 0;
      this.previousSlot = -1;
   }

   public void onDisable() {
      this.hadTotemEquipped = false;
      this.cooldownTicks = 0;
      this.previousSlot = -1;
   }

   public void onTick() {
      if (mc.field_1724 != null && mc.field_1761 != null) {
         if (this.cooldownTicks > 0) {
            --this.cooldownTicks;
         }

         class_1661 inventory = mc.field_1724.method_31548();
         boolean hasMainTotem = mc.field_1724.method_6047().method_7909() == class_1802.field_8288;
         boolean hasOffhandTotem = mc.field_1724.method_6079().method_7909() == class_1802.field_8288;
         boolean hasTotem = hasMainTotem || hasOffhandTotem;
         boolean totemPopped = this.hadTotemEquipped && !hasTotem;
         this.hadTotemEquipped = hasTotem;
         if (this.cooldownTicks <= 0) {
            int shouldEquip = 0;
            if ((Boolean)this.onTotemPop.getValue() && totemPopped) {
               shouldEquip = 1;
            }

            if ((Boolean)this.onHealth.getValue() && mc.field_1724.method_6032() <= (Float)this.healthThreshold.getValue()) {
               shouldEquip = 1;
            }

            if (shouldEquip != 0 && !hasMainTotem) {
               int totemSlot = -1;

               for(int slot = 0; slot < 9; ++slot) {
                  if (inventory.method_5438(slot).method_31574(class_1802.field_8288)) {
                     totemSlot = slot;
                     break;
                  }
               }

               if (totemSlot >= 0 && inventory.method_67532() != totemSlot) {
                  this.previousSlot = inventory.method_67532();
                  inventory.method_61496(totemSlot);
                  this.cooldownTicks = ((Float)this.cooldown.getValue()).intValue();
               }
            }
         }
      }
   }
}
