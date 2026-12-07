package com.vexon.module.misc;

import com.vexon.module.Category;
import com.vexon.module.Module;
import java.util.function.Predicate;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1820;
import net.minecraft.class_2202;
import net.minecraft.class_2211;
import net.minecraft.class_2338;
import net.minecraft.class_239;
import net.minecraft.class_2397;
import net.minecraft.class_2680;
import net.minecraft.class_3481;
import net.minecraft.class_3965;
import net.minecraft.class_3966;
import net.minecraft.class_7923;
import net.minecraft.class_9285;
import net.minecraft.class_9334;
import net.minecraft.class_239.class_240;

public final class AutoTool extends Module {
   public AutoTool() {
      super("Auto Tool", Category.MISC);
   }

   public void onTick() {
      if (mc.field_1724 != null && mc.field_1687 != null && mc.field_1761 != null) {
         if (mc.field_1690.field_1886.method_1434() && mc.field_1765 != null) {
            class_239 target = mc.field_1765;
            if (target.method_17783() == class_240.field_1331 && target instanceof class_3966) {
               selectBestWeaponSlot();
            } else {
               if (target.method_17783() == class_240.field_1332 && target instanceof class_3965) {
                  class_3965 blockHit = (class_3965)target;
                  selectBestToolSlot(blockHit.method_17777());
               }

            }
         }
      }
   }

   private static void selectBestWeaponSlot() {
      int bestSlot = -1;
      double bestDamage = Double.NEGATIVE_INFINITY;

      for(int slot = 0; slot < 9; ++slot) {
         class_1799 stack = mc.field_1724.method_31548().method_5438(slot);
         if (!stack.method_7960()) {
            double damage = getAttackDamage(stack);
            if (damage > bestDamage) {
               bestDamage = damage;
               bestSlot = slot;
            }
         }
      }

      if (bestSlot != -1) {
         selectHotbarSlot(bestSlot);
      }

   }

   private static void selectBestToolSlot(class_2338 blockPos) {
      class_2680 blockState = mc.field_1687.method_8320(blockPos);
      class_1799 mainHand = mc.field_1724.method_6047();
      int bestSlot = -1;
      double bestEfficiency = (double)-1.0F;

      for(int slot = 0; slot < 9; ++slot) {
         double efficiency = calculateToolEfficiency(mc.field_1724.method_31548().method_5438(slot), blockState, (stack) -> true);
         if (efficiency > bestEfficiency) {
            bestEfficiency = efficiency;
            bestSlot = slot;
         }
      }

      double mainHandEfficiency = calculateToolEfficiency(mainHand, blockState, (stack) -> true);
      if (bestSlot != -1 && (bestEfficiency > mainHandEfficiency || !isToolItemStack(mainHand))) {
         selectHotbarSlot(bestSlot);
      }

   }

   private static double getAttackDamage(class_1799 stack) {
      class_9285 modifiers = (class_9285)stack.method_58694(class_9334.field_49636);
      double damage = (double)0.0F;
      if (modifiers != null) {
         for(class_9285.class_9287 entry : modifiers.comp_2393()) {
            if (entry.comp_2395().toString().contains("attack_damage")) {
               damage += entry.comp_2396().comp_2449();
            }
         }
      }

      if (damage > (double)0.0F) {
         return damage;
      } else {
         String path = class_7923.field_41178.method_10221(stack.method_7909()).method_12832();
         if (path.endsWith("_sword")) {
            return (double)10.0F + materialBonus(path);
         } else {
            return path.endsWith("_axe") ? (double)5.0F + materialBonus(path) : (double)0.0F;
         }
      }
   }

   private static void selectHotbarSlot(int slot) {
      if (slot >= 0 && slot <= 8) {
         if (mc.field_1724.method_31548().method_67532() != slot) {
            mc.field_1724.method_31548().method_61496(slot);
         }

      }
   }

   public static double calculateToolEfficiency(class_1799 stack, class_2680 blockState, Predicate<class_1799> predicate) {
      if (predicate.test(stack) && isToolItemStack(stack)) {
         boolean isSword = class_7923.field_41178.method_10221(stack.method_7909()).method_12832().endsWith("_sword");
         return !stack.method_7951(blockState) && (!isSword || !(blockState.method_26204() instanceof class_2211) && !(blockState.method_26204() instanceof class_2202)) && (!(stack.method_7909() instanceof class_1820) || !(blockState.method_26204() instanceof class_2397)) && !blockState.method_26164(class_3481.field_15481) ? (double)-1.0F : (double)(stack.method_7924(blockState) * 1000.0F);
      } else {
         return (double)-1.0F;
      }
   }

   public static boolean isToolItemStack(class_1799 stack) {
      return isToolItem(stack.method_7909());
   }

   public static boolean isToolItem(class_1792 item) {
      if (item instanceof class_1820) {
         return true;
      } else {
         String path = class_7923.field_41178.method_10221(item).method_12832();
         return path.endsWith("_pickaxe") || path.endsWith("_axe") || path.endsWith("_shovel") || path.endsWith("_hoe") || path.endsWith("_sword");
      }
   }

   private static double materialBonus(String path) {
      if (path.startsWith("netherite_")) {
         return (double)6.0F;
      } else if (path.startsWith("diamond_")) {
         return (double)5.0F;
      } else if (path.startsWith("iron_")) {
         return (double)4.0F;
      } else if (path.startsWith("golden_")) {
         return (double)3.0F;
      } else if (path.startsWith("stone_")) {
         return (double)2.0F;
      } else {
         return path.startsWith("wooden_") ? (double)1.0F : (double)0.0F;
      }
   }
}
