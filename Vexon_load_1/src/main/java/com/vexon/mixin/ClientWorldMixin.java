package com.vexon.mixin;

import com.vexon.module.render.NoRender;
import net.minecraft.class_638;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({class_638.class})
public class ClientWorldMixin {
   @Inject(
      method = {"method_23789()I"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void vexon$hideLightningFlash(CallbackInfoReturnable<Integer> cir) {
      if (NoRender.hideThunder()) {
         cir.setReturnValue(0);
      }

   }
}
