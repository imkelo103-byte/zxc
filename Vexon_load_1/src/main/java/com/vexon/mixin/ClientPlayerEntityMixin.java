package com.vexon.mixin;

import com.vexon.module.render.Freecam;
import net.minecraft.class_746;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({class_746.class})
public class ClientPlayerEntityMixin {
   @Inject(
      method = {"method_6007()V"},
      at = {@At("HEAD")}
   )
   private void onTickMovement(CallbackInfo ci) {
      if (Freecam.instance != null && Freecam.instance.isEnabled()) {
         class_746 player = (class_746)this;
         player.method_5660(false);
         player.method_5728(false);
      }

   }
}
