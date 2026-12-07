package com.vexon.mixin;

import com.vexon.module.combat.SpearSwap;
import net.minecraft.class_310;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({class_310.class})
public class MinecraftClientAttackMixin {
   @Inject(
      method = {"method_1508()V"},
      at = {@At("HEAD")},
      require = 0
   )
   private void vexon$preInput(CallbackInfo ci) {
      SpearSwap spearSwap = SpearSwap.INSTANCE;
      if (spearSwap != null && spearSwap.isEnabled()) {
         class_310 client = class_310.method_1551();
         if (client != null && client.field_1724 != null && client.field_1690 != null) {
            if (client.field_1755 == null) {
               if (client.field_1690.field_1886.method_1434()) {
                  spearSwap.preAttack();
               } else {
                  spearSwap.noAttack();
               }
            }
         }
      }
   }
}
