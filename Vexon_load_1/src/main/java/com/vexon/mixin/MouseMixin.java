package com.vexon.mixin;

import com.vexon.module.render.Freecam;
import com.vexon.util.HUDDragManager;
import net.minecraft.class_11909;
import net.minecraft.class_310;
import net.minecraft.class_312;
import net.minecraft.class_408;
import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({class_312.class})
public class MouseMixin {
   private static double toScaledX(class_310 client, double rawX) {
      if (client != null && client.method_22683() != null) {
         double windowWidth = (double)client.method_22683().method_4480();
         return windowWidth <= (double)0.0F ? rawX : rawX * ((double)client.method_22683().method_4486() / windowWidth);
      } else {
         return rawX;
      }
   }

   private static double toScaledY(class_310 client, double rawY) {
      if (client != null && client.method_22683() != null) {
         double windowHeight = (double)client.method_22683().method_4507();
         return windowHeight <= (double)0.0F ? rawY : rawY * ((double)client.method_22683().method_4502() / windowHeight);
      } else {
         return rawY;
      }
   }

   @Inject(
      method = {"method_1601(JLnet/minecraft/class_11910;I)V"},
      at = {@At("HEAD")},
      cancellable = true,
      require = 0
   )
   private void vexon$hudEditorMouseButtonClick(long window, @Coerce Object action, int mods, CallbackInfo ci) {
      class_310 client = class_310.method_1551();
      if (client != null && client.field_1755 instanceof class_408) {
         if (action instanceof class_11909) {
            class_11909 click = (class_11909)action;
            if (mods == 1) {
               if (HUDDragManager.INSTANCE.onMouseClick(click.comp_4798(), click.comp_4799(), click.method_74245())) {
                  ci.cancel();
               }
            } else if (mods == 0) {
               HUDDragManager.INSTANCE.onMouseRelease();
            }

         }
      }
   }

   @Inject(
      method = {"method_1600(JDD)V"},
      at = {@At("HEAD")},
      require = 0
   )
   private void vexon$hudEditorCursorPos(long window, double cursorX, double cursorY, CallbackInfo ci) {
      class_310 client = class_310.method_1551();
      if (client != null && client.field_1724 != null) {
         if (client.field_1755 instanceof class_408) {
            if (HUDDragManager.INSTANCE.isDragging()) {
               if (GLFW.glfwGetMouseButton(window, 0) != 1) {
                  HUDDragManager.INSTANCE.onMouseRelease();
               } else {
                  HUDDragManager.INSTANCE.onMouseDrag(toScaledX(client, cursorX), toScaledY(client, cursorY));
               }
            }
         }
      }
   }

   @Inject(
      method = {"method_1598(JDD)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void vexon$useScrollForFreecamSpeed(long window, double horizontal, double vertical, CallbackInfo ci) {
      if (Freecam.instance != null && Freecam.instance.isEnabled()) {
         if (class_310.method_1551().field_1755 == null) {
            double scrollDelta = vertical != (double)0.0F ? vertical : horizontal;
            if (scrollDelta != (double)0.0F) {
               Freecam.instance.adjustSpeed(scrollDelta);
               ci.cancel();
            }
         }
      }
   }

   @Inject(
      method = {"method_1598(JDD)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void vexon$hudEditorMouseScroll(long window, double horizontal, double vertical, CallbackInfo ci) {
      class_310 client = class_310.method_1551();
      if (client != null && client.field_1755 instanceof class_408) {
         double scrollDelta = vertical != (double)0.0F ? vertical : horizontal;
         if (scrollDelta != (double)0.0F) {
            double mouseX = toScaledX(client, client.field_1729.method_1603());
            double mouseY = toScaledY(client, client.field_1729.method_1604());
            if (HUDDragManager.INSTANCE.onMouseScroll(mouseX, mouseY, scrollDelta)) {
               ci.cancel();
            }

         }
      }
   }
}
