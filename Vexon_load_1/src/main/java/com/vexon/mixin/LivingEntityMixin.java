package com.vexon.mixin;

import com.vexon.module.misc.SwingSpeed;
import net.minecraft.class_1292;
import net.minecraft.class_1294;
import net.minecraft.class_1309;
import net.minecraft.class_310;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({class_1309.class})
public class LivingEntityMixin {
   @Inject(
      method = {"method_6028()I"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void onGetHandSwingDuration(CallbackInfoReturnable<Integer> cir) {
      SwingSpeed swingSpeed = SwingSpeed.instance;
      if (swingSpeed != null && swingSpeed.isEnabled()) {
         class_310 client = class_310.method_1551();
         if (client.field_1724 != null && (class_1309)this == client.field_1724) {
            int duration = 6;
            if (class_1292.method_5576(client.field_1724)) {
               duration -= 1 + class_1292.method_5575(client.field_1724);
            } else if (client.field_1724.method_6059(class_1294.field_5901)) {
               duration += (1 + client.field_1724.method_6112(class_1294.field_5901).method_5578()) * 2;
            }

            float speed = swingSpeed.getSwingSpeed();
            int adjustedDuration = Math.max(1, Math.round((float)duration / speed));
            cir.setReturnValue(adjustedDuration);
         }
      }
   }
}
