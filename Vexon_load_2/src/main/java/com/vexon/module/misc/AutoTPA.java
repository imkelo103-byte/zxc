package com.vexon.module.misc;

import com.vexon.module.Category;
import com.vexon.module.Module;
import com.vexon.module.setting.ModeSetting;
import com.vexon.module.setting.Setting;
import net.minecraft.class_1309;
import net.minecraft.class_1657;
import net.minecraft.class_2596;
import net.minecraft.class_2743;
import net.minecraft.class_634;

public final class AutoTPA extends Module {
   private final Setting<String> player = new Setting<String>("Player", "Player");
   private final ModeSetting mode = new ModeSetting("Mode", "tpahere", new String[]{"tpa", "tpahere"});
   private final Setting<Float> minDelay = new Setting<Float>("Min Delay", 10.0F, 1.0F, 100.0F);
   private final Setting<Float> maxDelay = new Setting<Float>("Max Delay", 30.0F, 1.0F, 100.0F);
   private int ticksUntilSend;
   private int combatCooldownTicks;
   private boolean inCombatCooldown;
   private int lastAttackedTime;
   private int lastAttackTime;

   public AutoTPA() {
      super("AutoTPA", Category.MISC);
      this.addSetting(this.player);
      this.addSetting(this.mode);
      this.addSetting(this.minDelay);
      this.addSetting(this.maxDelay);
   }

   public void onEnable() {
      this.ticksUntilSend = 0;
      this.combatCooldownTicks = 0;
      this.inCombatCooldown = false;
      this.lastAttackedTime = mc.field_1724 != null ? mc.field_1724.method_6117() : -1;
      this.lastAttackTime = mc.field_1724 != null ? mc.field_1724.method_6083() : -1;
   }

   public void onDisable() {
      this.ticksUntilSend = 0;
      this.combatCooldownTicks = 0;
      this.inCombatCooldown = false;
      this.lastAttackedTime = -1;
      this.lastAttackTime = -1;
   }

   public void onPacketReceive(class_2596<?> packet) {
      if (mc.field_1724 != null) {
         if (packet instanceof class_2743) {
            class_2743 velocity = (class_2743)packet;
            if (velocity.method_11818() == mc.field_1724.method_5628()) {
               this.startCombatCooldown();
            }
         }

      }
   }

   public void onTick() {
      if (mc.field_1724 != null && mc.method_1562() != null) {
         int attackedTime = mc.field_1724.method_6117();
         if (attackedTime > 0 && attackedTime != this.lastAttackedTime) {
            this.lastAttackedTime = attackedTime;
            class_1309 attacker = mc.field_1724.method_49107();
            if (attacker instanceof class_1657) {
               class_1657 playerAttacker = (class_1657)attacker;
               if (playerAttacker != mc.field_1724 && !playerAttacker.method_7325()) {
                  this.startCombatCooldown();
               }
            }
         }

         int attackTime = mc.field_1724.method_6083();
         if (attackTime > 0 && attackTime != this.lastAttackTime) {
            this.lastAttackTime = attackTime;
            this.startCombatCooldown();
         }

         if (this.inCombatCooldown) {
            if (this.combatCooldownTicks > 0) {
               --this.combatCooldownTicks;
               return;
            }

            this.inCombatCooldown = false;
            this.ticksUntilSend = 0;
         }

         if (this.ticksUntilSend > 0) {
            --this.ticksUntilSend;
         } else {
            class_634 var10000 = mc.method_1562();
            String var10001 = (String)this.mode.getValue();
            var10000.method_45730(var10001 + " " + ((String)this.player.getValue()).trim());
            int min = ((Float)this.minDelay.getValue()).intValue();
            int max = Math.max(min, ((Float)this.maxDelay.getValue()).intValue());
            this.ticksUntilSend = min + (int)(Math.random() * (double)(max - min + 1));
         }
      }
   }

   private void startCombatCooldown() {
      this.inCombatCooldown = true;
      this.combatCooldownTicks = 400;
      this.ticksUntilSend = 0;
   }
}
