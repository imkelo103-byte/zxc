package com.vexon.module.combat;

import com.vexon.module.ActivatableModule;
import com.vexon.module.Category;
import com.vexon.module.setting.Setting;
import java.util.Random;
import net.minecraft.class_1268;
import net.minecraft.class_1294;
import net.minecraft.class_1297;
import net.minecraft.class_1511;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_2246;
import net.minecraft.class_2338;
import net.minecraft.class_238;
import net.minecraft.class_239;
import net.minecraft.class_3965;
import net.minecraft.class_3966;
import net.minecraft.class_7923;
import net.minecraft.class_239.class_240;
import org.lwjgl.glfw.GLFW;

public final class AutoCrystal extends ActivatableModule {
   private final Setting<Float> placeDelay = new Setting<Float>("Place Delay", 2.0F, 0.0F, 20.0F);
   private final Setting<Float> breakDelay = new Setting<Float>("Break Delay", 2.0F, 0.0F, 20.0F);
   private final Setting<Float> placeChance = new Setting<Float>("Place Chance", 100.0F, 0.0F, 100.0F);
   private final Setting<Float> breakChance = new Setting<Float>("Break Chance", 100.0F, 0.0F, 100.0F);
   private final Setting<Boolean> fakePunch = new Setting<Boolean>("Fake Punch", false);
   private final Setting<Boolean> antiWeakness = new Setting<Boolean>("Anti-Weakness", false);
   private final Random random = new Random();
   public boolean crystalling;
   private int placeDelayTicks;
   private int breakDelayTicks;

   public AutoCrystal() {
      super("Auto Crystal", Category.COMBAT);
      this.addSetting(this.placeDelay);
      this.addSetting(this.breakDelay);
      this.addSetting(this.placeChance);
      this.addSetting(this.breakChance);
      this.addSetting(this.fakePunch);
      this.addSetting(this.antiWeakness);
   }

   public void onEnable() {
      this.placeDelayTicks = 0;
      this.breakDelayTicks = 0;
      this.crystalling = false;
      super.onEnable();
   }

   public void onDisable() {
      this.placeDelayTicks = 0;
      this.breakDelayTicks = 0;
      this.crystalling = false;
   }

   public void onActivationKeyPressed() {
   }

   private boolean isActivationKeyHeld() {
      int activationKey = this.getActivationKey();
      if (activationKey == 0) {
         return true;
      } else if (mc.method_22683() == null) {
         return false;
      } else {
         try {
            return GLFW.glfwGetKey(mc.method_22683().method_4490(), activationKey) == 1;
         } catch (Exception var3) {
            return false;
         }
      }
   }

   public void onTick() {
      if (mc.field_1724 != null && mc.field_1687 != null && mc.field_1755 == null) {
         boolean placeOnCooldown = this.placeDelayTicks != 0;
         boolean breakOnCooldown = this.breakDelayTicks != 0;
         if (placeOnCooldown) {
            --this.placeDelayTicks;
         }

         if (breakOnCooldown) {
            --this.breakDelayTicks;
         }

         if (!mc.field_1724.method_29504()) {
            if (!this.isActivationKeyHeld()) {
               this.placeDelayTicks = 0;
               this.breakDelayTicks = 0;
               this.crystalling = false;
            } else {
               this.crystalling = true;
               if (mc.field_1724.method_6047().method_7909() == class_1802.field_8301) {
                  class_239 crosshairTarget = mc.field_1765;
                  int roll = this.random.nextInt(100) + 1;
                  if (crosshairTarget instanceof class_3965) {
                     class_3965 blockHit = (class_3965)crosshairTarget;
                     if (blockHit.method_17783() == class_240.field_1332) {
                        class_2338 basePos = blockHit.method_17777();
                        boolean isObsidian = mc.field_1687.method_8320(basePos).method_27852(class_2246.field_10540);
                        boolean isBedrock = mc.field_1687.method_8320(basePos).method_27852(class_2246.field_9987);
                        if (isObsidian || isBedrock) {
                           class_2338 crystalPos = basePos.method_10084();
                           int canPlace;
                           if (!mc.field_1687.method_22347(crystalPos)) {
                              canPlace = 0;
                           } else {
                              class_238 crystalBox = new class_238((double)crystalPos.method_10263(), (double)crystalPos.method_10264(), (double)crystalPos.method_10260(), (double)crystalPos.method_10263() + (double)1.0F, (double)crystalPos.method_10264() + (double)2.0F, (double)crystalPos.method_10260() + (double)1.0F);
                              canPlace = mc.field_1687.method_8335((class_1297)null, crystalBox).isEmpty() ? 1 : 0;
                           }

                           if (!placeOnCooldown && (float)roll <= (Float)this.placeChance.getValue()) {
                              if (canPlace != 0) {
                                 mc.field_1761.method_2896(mc.field_1724, class_1268.field_5808, blockHit);
                                 mc.field_1724.method_6104(class_1268.field_5808);
                                 this.placeDelayTicks = ((Float)this.placeDelay.getValue()).intValue();
                              }

                              if ((Boolean)this.fakePunch.getValue() && !breakOnCooldown && (float)roll <= (Float)this.breakChance.getValue()) {
                                 mc.field_1761.method_2910(basePos, blockHit.method_17780());
                                 mc.field_1724.method_6104(class_1268.field_5808);
                                 this.breakDelayTicks = ((Float)this.breakDelay.getValue()).intValue();
                              }
                           }
                        }
                     }
                  }

                  roll = this.random.nextInt(100) + 1;
                  if (crosshairTarget instanceof class_3966) {
                     class_3966 entityHit = (class_3966)crosshairTarget;
                     class_1297 previousSlot = entityHit.method_17782();
                     if (previousSlot instanceof class_1511) {
                        class_1511 crystal = (class_1511)previousSlot;
                        if (!breakOnCooldown && (float)roll <= (Float)this.breakChance.getValue()) {
                           int previousSlot = mc.field_1724.method_31548().method_67532();
                           if ((Boolean)this.antiWeakness.getValue() && mc.field_1724.method_6059(class_1294.field_5911) && (mc.field_1724.method_6059(class_1294.field_5910) ? mc.field_1724.method_6112(class_1294.field_5910).method_5578() : -1) <= mc.field_1724.method_6112(class_1294.field_5911).method_5578()) {
                              for(int slot = 0; slot < 9; ++slot) {
                                 class_1799 stack = mc.field_1724.method_31548().method_5438(slot);
                                 if (class_7923.field_41178.method_10221(stack.method_7909()).method_12832().endsWith("_sword")) {
                                    mc.field_1724.method_31548().method_61496(slot);
                                    break;
                                 }
                              }
                           }

                           mc.field_1761.method_2918(mc.field_1724, crystal);
                           mc.field_1724.method_6104(class_1268.field_5808);
                           this.breakDelayTicks = ((Float)this.breakDelay.getValue()).intValue();
                           if ((Boolean)this.antiWeakness.getValue()) {
                              mc.field_1724.method_31548().method_61496(previousSlot);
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
