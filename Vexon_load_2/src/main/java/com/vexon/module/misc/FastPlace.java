package com.vexon.module.misc;

import com.vexon.mixin.MinecraftClientAccessor;
import com.vexon.module.Category;
import com.vexon.module.Module;
import com.vexon.module.setting.Setting;
import net.minecraft.class_1747;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_1811;
import net.minecraft.class_9334;

public final class FastPlace extends Module {
   private final Setting<Boolean> onlyXp = new Setting<Boolean>("Only XP", false);
   private final Setting<Boolean> blocks = new Setting<Boolean>("Blocks", true);
   private final Setting<Boolean> items = new Setting<Boolean>("Items", true);
   private final Setting<Float> delay = new Setting<Float>("Delay", 0.0F, 0.0F, 10.0F);

   public FastPlace() {
      super("Fast Place", Category.MISC);
      this.addSetting(this.onlyXp);
      this.addSetting(this.blocks);
      this.addSetting(this.items);
      this.addSetting(this.delay);
   }

   public void onTick() {
      if (mc.field_1724 != null && mc.field_1755 == null) {
         if (mc.field_1690.field_1904.method_1434()) {
            class_1799 mainHand = mc.field_1724.method_6047();
            class_1799 offHand = mc.field_1724.method_6079();
            boolean allowFastPlace;
            if ((Boolean)this.onlyXp.getValue()) {
               allowFastPlace = mainHand.method_31574(class_1802.field_8287) || offHand.method_31574(class_1802.field_8287);
            } else {
               boolean holdingBlock = mainHand.method_7909() instanceof class_1747 || offHand.method_7909() instanceof class_1747;
               allowFastPlace = !isFood(mainHand) && !isFood(offHand) && !mainHand.method_31574(class_1802.field_23141) && !mainHand.method_31574(class_1802.field_8801) && !offHand.method_31574(class_1802.field_23141) && !offHand.method_31574(class_1802.field_8801) && !(mainHand.method_7909() instanceof class_1811) && !(offHand.method_7909() instanceof class_1811) && holdingBlock ? (Boolean)this.blocks.getValue() : (Boolean)this.items.getValue();
            }

            if (allowFastPlace) {
               int cooldown = Math.max(0, ((Float)this.delay.getValue()).intValue());
               MinecraftClientAccessor accessor = (MinecraftClientAccessor)mc;
               if (accessor.vexon$getItemUseCooldown() != cooldown) {
                  accessor.vexon$setItemUseCooldown(cooldown);
               }

            }
         }
      }
   }

   private static boolean isFood(class_1799 stack) {
      return stack.method_57353().method_57832(class_9334.field_50075);
   }
}
