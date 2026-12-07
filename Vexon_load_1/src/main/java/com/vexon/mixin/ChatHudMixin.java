package com.vexon.mixin;

import com.vexon.module.donut.FakeRoles;
import com.vexon.module.misc.NameProtect;
import net.minecraft.class_2561;
import net.minecraft.class_310;
import net.minecraft.class_338;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin({class_338.class})
public class ChatHudMixin {
   @ModifyVariable(
      method = {"method_1812(Lnet/minecraft/class_2561;)V"},
      at = @At("HEAD"),
      ordinal = 0,
      argsOnly = true
   )
   private class_2561 modifyChatMessage(class_2561 message) {
      if (message != null && NameProtect.instance != null && NameProtect.instance.isEnabled() && class_310.method_1551().method_1548() != null) {
         String username = class_310.method_1551().method_1548().method_1676();
         if (username != null) {
            String text = message.getString();
            if (text.contains(username)) {
               message = class_2561.method_43470(text.replace(username, NameProtect.instance.getFakeName()));
            }
         }
      }

      return FakeRoles.modifyChatText(message);
   }
}
