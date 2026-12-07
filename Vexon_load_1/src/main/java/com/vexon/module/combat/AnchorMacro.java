package com.vexon.module.combat;

import com.vexon.module.ActivatableModule;
import com.vexon.module.Category;
import com.vexon.module.setting.Setting;
import net.minecraft.class_1268;
import net.minecraft.class_1792;
import net.minecraft.class_1802;
import net.minecraft.class_1819;
import net.minecraft.class_2246;
import net.minecraft.class_239;
import net.minecraft.class_2596;
import net.minecraft.class_2680;
import net.minecraft.class_2749;
import net.minecraft.class_3965;
import net.minecraft.class_4969;
import net.minecraft.class_9334;
import net.minecraft.class_239.class_240;
import org.lwjgl.glfw.GLFW;

public final class AnchorMacro extends ActivatableModule {
   private final Setting<Float> switchDelay = new Setting<Float>("Switch Delay", 0.0F, 0.0F, 20.0F);
   private final Setting<Float> glowstoneDelay = new Setting<Float>("Glowstone Delay", 0.0F, 0.0F, 20.0F);
   private final Setting<Float> explodeDelay = new Setting<Float>("Explode Delay", 0.0F, 0.0F, 20.0F);
   private final Setting<Float> totemSlot = new Setting<Float>("Totem Slot", 1.0F, 1.0F, 9.0F);
   private final Setting<Boolean> switchBack = new Setting<Boolean>("Switch Back", false);
   private int switchDelayTicks;
   private int glowstoneDelayTicks;
   private int explodeDelayTicks;
   private boolean waitingForSwitchBack;

   public AnchorMacro() {
      super("Anchor Macro", Category.COMBAT);
      this.addSetting(this.switchDelay);
      this.addSetting(this.glowstoneDelay);
      this.addSetting(this.explodeDelay);
      this.addSetting(this.totemSlot);
      this.addSetting(this.switchBack);
   }

   public void onEnable() {
      this.resetDelayCounters();
      this.waitingForSwitchBack = false;
      super.onEnable();
   }

   public void onDisable() {
      this.resetDelayCounters();
      this.waitingForSwitchBack = false;
      super.onDisable();
   }

   public void onPacketReceive(class_2596<?> packet) {
      if ((Boolean)this.switchBack.getValue() && this.waitingForSwitchBack && packet instanceof class_2749) {
         this.waitingForSwitchBack = false;
         if (mc.field_1724 != null) {
            int anchorSlot = findHotbarSlot(class_1802.field_23141);
            if (anchorSlot != -1) {
               mc.field_1724.method_31548().method_61496(anchorSlot);
            }
         }
      }

   }

   public void onTick() {
      if (mc.field_1724 != null && mc.field_1687 != null && mc.field_1761 != null) {
         if (mc.field_1755 == null) {
            boolean eatingOrDrinking = mc.field_1724.method_6047().method_7909().method_57347().method_57832(class_9334.field_50075) || mc.field_1724.method_6079().method_7909().method_57347().method_57832(class_9334.field_50075);
            boolean holdingShield = mc.field_1724.method_6047().method_7909() instanceof class_1819 || mc.field_1724.method_6079().method_7909() instanceof class_1819;
            boolean rightMousePressed = isRightMousePressed();
            if (!eatingOrDrinking && !holdingShield || !rightMousePressed) {
               if (!rightMousePressed) {
                  this.resetDelayCounters();
               } else {
                  class_239 var5 = mc.field_1765;
                  if (var5 instanceof class_3965) {
                     class_3965 blockHit = (class_3965)var5;
                     if (blockHit.method_17783() == class_240.field_1332) {
                        class_2680 blockState = mc.field_1687.method_8320(blockHit.method_17777());
                        if (blockState.method_27852(class_2246.field_23152)) {
                           mc.field_1690.field_1904.method_23481(false);
                           if ((Integer)blockState.method_11654(class_4969.field_23153) == 0) {
                              if (!mc.field_1724.method_6047().method_31574(class_1802.field_8801)) {
                                 if (this.switchDelayTicks < ((Float)this.switchDelay.getValue()).intValue()) {
                                    ++this.switchDelayTicks;
                                    return;
                                 }

                                 this.switchDelayTicks = 0;
                                 int glowstoneSlot = findHotbarSlot(class_1802.field_8801);
                                 if (glowstoneSlot == -1) {
                                    return;
                                 }

                                 mc.field_1724.method_31548().method_61496(glowstoneSlot);
                              }

                              if (mc.field_1724.method_6047().method_31574(class_1802.field_8801)) {
                                 if (this.glowstoneDelayTicks < ((Float)this.glowstoneDelay.getValue()).intValue()) {
                                    ++this.glowstoneDelayTicks;
                                    return;
                                 }

                                 this.glowstoneDelayTicks = 0;
                                 interactWithBlock(blockHit);
                              }

                           } else {
                              int totemHotbarSlot = Math.max(0, Math.min(8, ((Float)this.totemSlot.getValue()).intValue() - 1));
                              if (mc.field_1724.method_31548().method_67532() != totemHotbarSlot) {
                                 if (this.switchDelayTicks < ((Float)this.switchDelay.getValue()).intValue()) {
                                    ++this.switchDelayTicks;
                                    return;
                                 }

                                 this.switchDelayTicks = 0;
                                 mc.field_1724.method_31548().method_61496(totemHotbarSlot);
                              }

                              if (mc.field_1724.method_31548().method_67532() == totemHotbarSlot) {
                                 if (this.explodeDelayTicks < ((Float)this.explodeDelay.getValue()).intValue()) {
                                    ++this.explodeDelayTicks;
                                    return;
                                 }

                                 this.explodeDelayTicks = 0;
                                 interactWithBlock(blockHit);
                                 if ((Boolean)this.switchBack.getValue()) {
                                    this.waitingForSwitchBack = true;
                                 }
                              }

                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   private static boolean isRightMousePressed() {
      return mc.method_22683() != null && GLFW.glfwGetMouseButton(mc.method_22683().method_4490(), 1) == 1;
   }

   private static int findHotbarSlot(class_1792 item) {
      for(int slot = 0; slot < 9; ++slot) {
         if (mc.field_1724.method_31548().method_5438(slot).method_31574(item)) {
            return slot;
         }
      }

      return -1;
   }

   private static void interactWithBlock(class_3965 hit) {
      mc.field_1761.method_2896(mc.field_1724, class_1268.field_5808, hit);
      mc.field_1724.method_6104(class_1268.field_5808);
   }

   private void resetDelayCounters() {
      this.switchDelayTicks = 0;
      this.glowstoneDelayTicks = 0;
      this.explodeDelayTicks = 0;
   }
}
