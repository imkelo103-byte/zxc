package com.vexon.module.combat;

import com.vexon.module.Category;
import com.vexon.module.Module;
import com.vexon.module.setting.Setting;
import java.util.Random;
import net.minecraft.class_1661;
import net.minecraft.class_1713;
import net.minecraft.class_1802;
import net.minecraft.class_437;
import net.minecraft.class_490;

public final class AutoInvTotem extends Module {
   private final Setting<Float> delay = new Setting<Float>("Delay", 2.0F, 0.0F, 20.0F);
   private final Setting<Boolean> hotbar = new Setting<Boolean>("Hotbar", false);
   private final Setting<Float> totemSlot = new Setting<Float>("Totem Slot", 1.0F, 1.0F, 9.0F);
   private final Setting<Boolean> forceTotem = new Setting<Boolean>("Force Totem", false);
   private final Setting<Boolean> autoOpen = new Setting<Boolean>("Auto Open", false);
   private final Setting<Float> closeDelay = new Setting<Float>("Close Delay", 3.0F, 0.0F, 20.0F);
   private int autoOpenState;
   private int tickDelay;
   private boolean hadOffhandTotem = true;
   private final Random random = new Random();

   public AutoInvTotem() {
      super("Auto Inv Totem", Category.COMBAT);
      this.addSetting(this.delay);
      this.addSetting(this.hotbar);
      this.addSetting(this.totemSlot);
      this.addSetting(this.forceTotem);
      this.addSetting(this.autoOpen);
      this.addSetting(this.closeDelay);
   }

   public void onEnable() {
      this.autoOpenState = 0;
      this.tickDelay = 0;
      this.hadOffhandTotem = true;
      super.onEnable();
   }

   public void onDisable() {
      this.autoOpenState = 0;
      this.tickDelay = 0;
      super.onDisable();
   }

   public void onTick() {
      if (mc.field_1724 != null && mc.field_1761 != null) {
         class_1661 inventory = mc.field_1724.method_31548();
         boolean hasOffhandTotem = mc.field_1724.method_6079().method_7909() == class_1802.field_8288;
         if ((Boolean)this.autoOpen.getValue()) {
            this.runAutoOpenStateMachine(inventory, hasOffhandTotem);
            this.hadOffhandTotem = hasOffhandTotem;
         } else {
            this.hadOffhandTotem = hasOffhandTotem;
            if (!(mc.field_1755 instanceof class_490)) {
               this.tickDelay = 0;
            } else if (this.tickDelay < ((Float)this.delay.getValue()).intValue() + this.getRandomDelay()) {
               ++this.tickDelay;
            } else if (!hasOffhandTotem && swapToOffhand(inventory)) {
               this.tickDelay = 0;
            } else {
               if ((Boolean)this.hotbar.getValue()) {
                  this.swapToHotbarSlot(inventory);
               }

               this.tickDelay = 0;
            }
         }
      }
   }

   private void runAutoOpenStateMachine(class_1661 inventory, boolean hasOffhandTotem) {
      switch (this.autoOpenState) {
         case 0:
            if (this.hadOffhandTotem && !hasOffhandTotem && findTotemSlot(inventory) != -1) {
               this.autoOpenState = 1;
               this.tickDelay = ((Float)this.delay.getValue()).intValue() <= 0 ? 1 + this.random.nextInt(2) : 1 + this.random.nextInt(3);
            } else if (!hasOffhandTotem && this.autoOpenState == 0 && !(mc.field_1755 instanceof class_490) && findTotemSlot(inventory) != -1) {
               this.autoOpenState = 1;
               this.tickDelay = ((Float)this.delay.getValue()).intValue() <= 0 ? 1 + this.random.nextInt(2) : 1 + this.random.nextInt(3);
            }
            break;
         case 1:
            if (this.tickDelay > 0) {
               --this.tickDelay;
            } else {
               if (!(mc.field_1755 instanceof class_490)) {
                  mc.method_1507(new class_490(mc.field_1724));
               }

               this.autoOpenState = 2;
               this.tickDelay = ((Float)this.delay.getValue()).intValue() + this.getRandomDelay();
            }
            break;
         case 2:
            if (mc.field_1755 instanceof class_490) {
               if (this.tickDelay > 0) {
                  --this.tickDelay;
               } else {
                  boolean swappedOffhand = false;
                  if (!hasOffhandTotem) {
                     swappedOffhand = swapToOffhand(inventory);
                  }

                  boolean swappedHotbar = false;
                  if ((Boolean)this.hotbar.getValue()) {
                     swappedHotbar = this.swapToHotbarSlot(inventory);
                  }

                  this.autoOpenState = 3;
                  this.tickDelay = !swappedOffhand && !swappedHotbar && !hasOffhandTotem ? 1 : ((Float)this.closeDelay.getValue()).intValue() + this.getRandomDelay();
               }
            }
            break;
         case 3:
            if (this.tickDelay > 0) {
               --this.tickDelay;
            } else {
               if (mc.field_1755 instanceof class_490) {
                  mc.field_1724.method_7346();
                  mc.method_1507((class_437)null);
               }

               this.autoOpenState = 0;
            }
      }

   }

   private static boolean swapToOffhand(class_1661 inventory) {
      int slot = findTotemSlot(inventory);
      if (slot == -1) {
         return false;
      } else {
         slot = toScreenHandlerSlot(slot);
         mc.field_1761.method_2906(mc.field_1724.field_7512.field_7763, slot, 40, class_1713.field_7791, mc.field_1724);
         return true;
      }
   }

   private boolean swapToHotbarSlot(class_1661 inventory) {
      int hotbarSlot = ((Float)this.totemSlot.getValue()).intValue() - 1;
      if (inventory.method_5438(hotbarSlot).method_7909() == class_1802.field_8288) {
         return false;
      } else if (!inventory.method_5438(hotbarSlot).method_7960() && !(Boolean)this.forceTotem.getValue()) {
         return false;
      } else {
         int sourceSlot = findInventoryTotemSlot(inventory);
         if (sourceSlot == -1) {
            return false;
         } else {
            sourceSlot = toScreenHandlerSlot(sourceSlot);
            mc.field_1761.method_2906(mc.field_1724.field_7512.field_7763, sourceSlot, hotbarSlot, class_1713.field_7791, mc.field_1724);
            return true;
         }
      }
   }

   private static int findTotemSlot(class_1661 inventory) {
      for(int slot = 9; slot < 36; ++slot) {
         if (inventory.method_5438(slot).method_7909() == class_1802.field_8288) {
            return slot;
         }
      }

      for(int slot = 0; slot < 9; ++slot) {
         if (inventory.method_5438(slot).method_7909() == class_1802.field_8288) {
            return slot;
         }
      }

      return -1;
   }

   private static int findInventoryTotemSlot(class_1661 inventory) {
      for(int slot = 9; slot < 36; ++slot) {
         if (inventory.method_5438(slot).method_7909() == class_1802.field_8288) {
            return slot;
         }
      }

      return -1;
   }

   private static int toScreenHandlerSlot(int slot) {
      return slot < 9 ? 36 + slot : slot;
   }

   private int getRandomDelay() {
      return ((Float)this.delay.getValue()).intValue() <= 0 ? 0 : this.random.nextInt(2);
   }
}
