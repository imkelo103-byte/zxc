package com.vexon.mixin;

import com.vexon.module.ModuleManager;
import io.netty.channel.ChannelFutureListener;
import net.minecraft.class_2535;
import net.minecraft.class_2547;
import net.minecraft.class_2596;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({class_2535.class})
public class ClientConnectionMixin {
   @Inject(
      method = {"method_10759(Lnet/minecraft/class_2596;Lnet/minecraft/class_2547;)V"},
      at = {@At("HEAD")}
   )
   private static void onHandlePacket(class_2596<?> packet, class_2547 listener, CallbackInfo ci) {
      try {
         ModuleManager.INSTANCE.onPacketReceive(packet);
      } catch (Exception var4) {
      }

   }

   @Inject(
      method = {"method_52906(Lnet/minecraft/class_2596;Lio/netty/channel/ChannelFutureListener;Z)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void onSend(class_2596<?> packet, ChannelFutureListener listener, boolean flush, CallbackInfo ci) {
      try {
         if (ModuleManager.INSTANCE.onPacketSend(packet)) {
            ci.cancel();
         }
      } catch (Exception var6) {
      }

   }
}
