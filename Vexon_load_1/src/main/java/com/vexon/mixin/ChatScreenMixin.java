package com.vexon.mixin;

import com.vexon.module.client.SpotifyHUD;
import com.vexon.util.HUDDragManager;
import net.minecraft.class_11909;
import net.minecraft.class_332;
import net.minecraft.class_408;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({class_408.class})
public class ChatScreenMixin {
   @Inject(
      method = {"method_25402(Lnet/minecraft/class_11909;Z)Z"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void vexon$mouseClicked(class_11909 click, boolean doubled, CallbackInfoReturnable<Boolean> cir) {
      double mouseX = click.comp_4798();
      double mouseY = click.comp_4799();
      int button = click.method_74245();
      if (button == 0) {
         if (SpotifyHUD.handleClick(mouseX, mouseY)) {
            cir.setReturnValue(true);
            return;
         }

         if (HUDDragManager.INSTANCE.onMouseClick(mouseX, mouseY, button)) {
            cir.setReturnValue(true);
         }
      }

   }

   @Inject(
      method = {"method_25394(Lnet/minecraft/class_332;IIF)V"},
      at = {@At("TAIL")}
   )
   private void vexon$render(class_332 context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
      HUDDragManager.INSTANCE.render(context, mouseX, mouseY);
   }
}
