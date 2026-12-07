package com.vexon.mixin;

import com.vexon.VexonClient;
import net.minecraft.class_11908;
import net.minecraft.class_309;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({class_309.class})
public class VexonMenuKeyboardMixin {
   @Inject(
      method = {"method_1466(JILnet/minecraft/class_11908;)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void vexon$toggleClickGuiFromAnyScreen(long window, int action, class_11908 input, CallbackInfo ci) {
      if (action == 1 && VexonClient.matchesMenuKey(input)) {
         VexonClient.toggleClickGui();
         ci.cancel();
      }
   }
}
