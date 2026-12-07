package com.vexon.mixin;

import com.vexon.util.text.FakeNameReplacer;
import com.vexon.util.text.NamePrefixReplacer;
import net.minecraft.class_327;
import net.minecraft.class_5348;
import net.minecraft.class_5481;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin({class_327.class})
public class TextRendererMixin {
   @ModifyVariable(
      method = {"method_71796(Ljava/lang/String;FFIZI)Lnet/minecraft/class_327$class_11465;"},
      at = @At("HEAD"),
      ordinal = 0,
      argsOnly = true
   )
   private String vexon$replacePreparedString(String text) {
      return NamePrefixReplacer.replace(FakeNameReplacer.replace(text));
   }

   @ModifyVariable(
      method = {"method_71795(Lnet/minecraft/class_5481;FFIZZI)Lnet/minecraft/class_327$class_11465;"},
      at = @At("HEAD"),
      ordinal = 0,
      argsOnly = true
   )
   private class_5481 vexon$replacePreparedOrderedText(class_5481 orderedText) {
      return NamePrefixReplacer.replace(FakeNameReplacer.replace(orderedText));
   }

   @ModifyVariable(
      method = {"method_37296(Lnet/minecraft/class_5481;FFIILorg/joml/Matrix4f;Lnet/minecraft/class_4597;I)V"},
      at = @At("HEAD"),
      ordinal = 0,
      argsOnly = true
   )
   private class_5481 vexon$replaceOutlinedOrderedText(class_5481 orderedText) {
      return NamePrefixReplacer.replace(FakeNameReplacer.replace(orderedText));
   }

   @ModifyVariable(
      method = {"method_1727(Ljava/lang/String;)I"},
      at = @At("HEAD"),
      ordinal = 0,
      argsOnly = true
   )
   private String vexon$replaceWidthString(String text) {
      return NamePrefixReplacer.replace(FakeNameReplacer.replace(text));
   }

   @ModifyVariable(
      method = {"method_27525(Lnet/minecraft/class_5348;)I"},
      at = @At("HEAD"),
      ordinal = 0,
      argsOnly = true
   )
   private class_5348 vexon$replaceWidthVisitable(class_5348 visitable) {
      return NamePrefixReplacer.replace(FakeNameReplacer.replace(visitable));
   }

   @ModifyVariable(
      method = {"method_30880(Lnet/minecraft/class_5481;)I"},
      at = @At("HEAD"),
      ordinal = 0,
      argsOnly = true
   )
   private class_5481 vexon$replaceWidthOrderedText(class_5481 orderedText) {
      return NamePrefixReplacer.replace(FakeNameReplacer.replace(orderedText));
   }
}
