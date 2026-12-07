package com.vexon.module.misc;

import com.vexon.module.ActivatableModule;
import com.vexon.module.Category;
import com.vexon.module.setting.ModeSetting;
import com.vexon.module.setting.Setting;
import net.minecraft.class_3532;
import net.minecraft.class_5498;
import org.lwjgl.glfw.GLFW;

public final class FreeLook extends ActivatableModule {
   public static FreeLook instance;
   private final ModeSetting mode = new ModeSetting("Mode", "Hold", new String[]{"Hold", "Toggle"});
   private final Setting<Float> distance = new Setting<Float>("Distance", 4.0F, 1.0F, 15.0F);
   private final Setting<Boolean> wallClip = new Setting<Boolean>("Wall Clip", true);
   private final Setting<Float> sensitivity = new Setting<Float>("Sensitivity", 1.0F, 0.1F, 3.0F);
   private final Setting<Boolean> invertY = new Setting<Boolean>("Invert Y", false);
   private boolean cameraActive;
   private class_5498 savedPerspective;
   private boolean savedChunkCulling;
   private float cameraYaw;
   private float cameraPitch;

   public FreeLook() {
      super("FreeLook", Category.MISC);
      instance = this;
      this.addSetting(this.mode);
      this.addSetting(this.distance);
      this.addSetting(this.wallClip);
      this.addSetting(this.sensitivity);
      this.addSetting(this.invertY);
   }

   public void onEnable() {
      this.cameraActive = false;
      this.savedPerspective = null;
   }

   public void onDisable() {
      this.stopCamera();
   }

   public void onTick() {
      if (mc.field_1724 != null && mc.field_1690 != null && mc.method_22683() != null) {
         if (this.isHoldMode()) {
            int key = this.getActivationKey();
            if (key != 0 && GLFW.glfwGetKey(mc.method_22683().method_4490(), key) == 1) {
               this.startCamera();
            } else {
               this.stopCamera();
            }
         } else {
            if (this.cameraActive) {
               this.maintainThirdPerson();
            }

         }
      } else {
         this.stopCamera();
      }
   }

   public void onActivationKeyPressed() {
      if (this.isEnabled() && !this.isHoldMode()) {
         if (this.cameraActive) {
            this.stopCamera();
         } else {
            this.startCamera();
         }
      }
   }

   public boolean isCameraActive() {
      return this.isEnabled() && this.cameraActive && mc.field_1724 != null;
   }

   public void consumeMouseDelta(double yawDelta, double pitchDelta) {
      if (this.isCameraActive()) {
         double invert = (Boolean)this.invertY.getValue() ? (double)-1.0F : (double)1.0F;
         double scale = 0.15 * (double)this.getSensitivity();
         this.cameraYaw = class_3532.method_15393((float)((double)this.cameraYaw + yawDelta * scale));
         this.cameraPitch = class_3532.method_15363((float)((double)this.cameraPitch + pitchDelta * scale * invert), -90.0F, 90.0F);
      }
   }

   public float getCameraYaw() {
      return this.cameraYaw;
   }

   public float getCameraPitch() {
      return this.cameraPitch;
   }

   public float getDistance() {
      return class_3532.method_15363((Float)this.distance.getValue(), 1.0F, 15.0F);
   }

   public boolean shouldWallClip() {
      return (Boolean)this.wallClip.getValue();
   }

   public float getSensitivity() {
      return class_3532.method_15363((Float)this.sensitivity.getValue(), 0.1F, 3.0F);
   }

   private boolean isHoldMode() {
      return this.mode.is("Hold");
   }

   private void startCamera() {
      if (!this.cameraActive && mc.field_1724 != null && mc.field_1690 != null) {
         this.savedPerspective = mc.field_1690.method_31044();
         this.savedChunkCulling = mc.field_1730;
         mc.field_1690.method_31043(class_5498.field_26665);
         mc.field_1730 = false;
         this.cameraYaw = mc.field_1724.method_36454();
         this.cameraPitch = mc.field_1724.method_36455();
         this.cameraActive = true;
      } else {
         this.maintainThirdPerson();
      }
   }

   private void maintainThirdPerson() {
      if (this.cameraActive && mc.field_1690 != null) {
         if (mc.field_1690.method_31044().method_31035() || mc.field_1690.method_31044().method_31034()) {
            mc.field_1690.method_31043(class_5498.field_26665);
            mc.field_1730 = false;
         }
      }
   }

   private void stopCamera() {
      if (this.cameraActive) {
         this.cameraActive = false;
         if (mc.field_1690 != null) {
            mc.field_1690.method_31043(this.savedPerspective == null ? class_5498.field_26664 : this.savedPerspective);
         }

         mc.field_1730 = this.savedChunkCulling;
      }
   }
}
