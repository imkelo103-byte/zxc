package com.vexon.module.render;

import com.vexon.module.Category;
import com.vexon.module.Module;
import com.vexon.module.setting.Setting;
import net.minecraft.class_243;
import net.minecraft.class_3532;
import net.minecraft.class_5498;
import org.joml.Vector3d;

public class Freecam extends Module {
   public static Freecam instance;
   public final Vector3d currentPosition = new Vector3d();
   public final Vector3d previousPosition = new Vector3d();
   private final Vector3d velocity = new Vector3d();
   public float yaw;
   public float pitch;
   public float previousYaw;
   public float previousPitch;
   public final Setting<Float> speed = new Setting<Float>("Speed", 1.0F, 0.1F, 10.0F);
   public final Setting<Boolean> tracerStickToEye = new Setting<Boolean>("Stick to Eye", false);
   private boolean smoothMovement = true;
   private float lookSensitivity = 0.5F;
   private float cameraSpeed;
   private class_5498 savedPerspective;
   private boolean savedChunkCulling;
   private long lastMovementTime;
   private float savedYaw;
   private float savedPitch;

   public Freecam() {
      super("Freecam", Category.RENDER);
      instance = this;
      this.addSetting(this.speed);
      this.addSetting(this.tracerStickToEye);
   }

   public void onEnable() {
      if (mc.field_1724 != null && mc.field_1687 != null) {
         this.savedPerspective = mc.field_1690.method_31044();
         this.savedChunkCulling = mc.field_1730;
         mc.field_1730 = false;
         this.savedYaw = mc.field_1724.method_36454();
         this.savedPitch = mc.field_1724.method_36455();
         this.yaw = mc.field_1724.method_36454();
         this.pitch = mc.field_1724.method_36455();
         class_243 cameraPos = mc.field_1724.method_5836(1.0F);
         this.currentPosition.set(cameraPos.field_1352, cameraPos.field_1351, cameraPos.field_1350);
         this.previousPosition.set(cameraPos.field_1352, cameraPos.field_1351, cameraPos.field_1350);
         this.previousYaw = this.yaw;
         this.previousPitch = this.pitch;
         this.lastMovementTime = System.currentTimeMillis();
         this.velocity.set((double)0.0F, (double)0.0F, (double)0.0F);
         this.cameraSpeed = this.getConfiguredSpeed();
         mc.field_1724.method_18800((double)0.0F, mc.field_1724.method_18798().field_1351, (double)0.0F);
      } else {
         this.toggle();
      }
   }

   public void onDisable() {
      if (mc.field_1724 != null) {
         mc.field_1724.method_36456(this.savedYaw);
         mc.field_1724.method_36457(this.savedPitch);
         mc.field_1724.method_5847(this.savedYaw);
         mc.field_1724.method_5636(this.savedYaw);
      }

      if (this.savedPerspective != null) {
         mc.field_1690.method_31043(this.savedPerspective);
      } else {
         mc.field_1690.method_31043(class_5498.field_26664);
      }

      mc.field_1730 = this.savedChunkCulling;
      this.velocity.set((double)0.0F, (double)0.0F, (double)0.0F);
      this.cameraSpeed = this.getConfiguredSpeed();
   }

   public void onTick() {
      if (mc.field_1724 != null) {
         mc.field_1724.method_36456(this.savedYaw);
         mc.field_1724.method_36457(this.savedPitch);
         mc.field_1724.method_5847(this.savedYaw);
         mc.field_1724.method_5636(this.savedYaw);
      }
   }

   public void updateCameraMovement() {
      if (mc.field_1724 != null) {
         this.previousPosition.set(this.currentPosition);
         this.previousYaw = this.yaw;
         this.previousPitch = this.pitch;
         long now = System.currentTimeMillis();
         float deltaSeconds = (float)(now - this.lastMovementTime) / 1000.0F;
         this.lastMovementTime = now;
         deltaSeconds = Math.min(deltaSeconds, 0.1F);
         if (deltaSeconds < 0.001F) {
            deltaSeconds = 0.016F;
         }

         float yawRadians = (float)Math.toRadians((double)this.yaw);
         double forwardX = -Math.sin((double)yawRadians);
         double forwardZ = Math.cos((double)yawRadians);
         double strafeX = -Math.cos((double)yawRadians);
         double strafeZ = -Math.sin((double)yawRadians);
         double moveX = (double)0.0F;
         double moveY = (double)0.0F;
         double moveZ = (double)0.0F;
         double speedMultiplier = (double)this.cameraSpeed * (double)2.0F;
         if (mc.field_1690 != null && mc.field_1690.field_1867.method_1434()) {
            speedMultiplier *= (double)2.0F;
         }

         if (mc.field_1690.field_1894.method_1434()) {
            moveX += forwardX * speedMultiplier;
            moveZ += forwardZ * speedMultiplier;
         }

         if (mc.field_1690.field_1881.method_1434()) {
            moveX -= forwardX * speedMultiplier;
            moveZ -= forwardZ * speedMultiplier;
         }

         if (mc.field_1690.field_1849.method_1434()) {
            moveX += strafeX * speedMultiplier;
            moveZ += strafeZ * speedMultiplier;
         }

         if (mc.field_1690.field_1913.method_1434()) {
            moveX -= strafeX * speedMultiplier;
            moveZ -= strafeZ * speedMultiplier;
         }

         if (mc.field_1690.field_1903.method_1434()) {
            moveY += speedMultiplier;
         }

         if (mc.field_1690.field_1832.method_1434()) {
            moveY -= speedMultiplier;
         }

         if (this.smoothMovement) {
            double blend = (double)1.0F - Math.pow(0.001, (double)deltaSeconds);
            this.velocity.x = class_3532.method_16436(blend, this.velocity.x, moveX * (double)5.0F);
            this.velocity.y = class_3532.method_16436(blend, this.velocity.y, moveY * (double)5.0F);
            this.velocity.z = class_3532.method_16436(blend, this.velocity.z, moveZ * (double)5.0F);
         } else {
            this.velocity.set(moveX * (double)5.0F, moveY * (double)5.0F, moveZ * (double)5.0F);
         }

         Vector3d var10000 = this.currentPosition;
         var10000.x += this.velocity.x * (double)deltaSeconds;
         var10000 = this.currentPosition;
         var10000.y += this.velocity.y * (double)deltaSeconds;
         var10000 = this.currentPosition;
         var10000.z += this.velocity.z * (double)deltaSeconds;
      }
   }

   public void onScrollWheel(double scrollDelta) {
      float nextSpeed = this.cameraSpeed + (float)scrollDelta * 0.5F;
      this.cameraSpeed = class_3532.method_15363(nextSpeed, 0.1F, 10.0F);
   }

   public void updateRotation(double yawDelta, double pitchDelta) {
      this.yaw += (float)yawDelta;
      this.pitch += (float)pitchDelta;
      this.yaw = class_3532.method_15393(this.yaw);
      this.pitch = class_3532.method_15363(this.pitch, -90.0F, 90.0F);
   }

   public double getInterpolatedX(float tickDelta) {
      return class_3532.method_16436((double)tickDelta, this.previousPosition.x, this.currentPosition.x);
   }

   public double getInterpolatedY(float tickDelta) {
      return class_3532.method_16436((double)tickDelta, this.previousPosition.y, this.currentPosition.y);
   }

   public double getInterpolatedZ(float tickDelta) {
      return class_3532.method_16436((double)tickDelta, this.previousPosition.z, this.currentPosition.z);
   }

   public float getInterpolatedYaw(float tickDelta) {
      return class_3532.method_16439(tickDelta, this.previousYaw, this.yaw);
   }

   public float getInterpolatedPitch(float tickDelta) {
      return class_3532.method_16439(tickDelta, this.previousPitch, this.pitch);
   }

   public float getLookSensitivity() {
      return this.lookSensitivity;
   }

   public void adjustSpeed(double direction) {
      if (direction != (double)0.0F) {
         float nextSpeed = this.cameraSpeed + (float)Math.signum(direction) * 0.2F;
         this.cameraSpeed = class_3532.method_15363(nextSpeed, 0.1F, 10.0F);
      }
   }

   private float getConfiguredSpeed() {
      return class_3532.method_15363((Float)this.speed.getValue(), 0.1F, 10.0F);
   }

   public boolean shouldTracersStickToEye() {
      return (Boolean)this.tracerStickToEye.getValue();
   }

   public static class_243 resolveTracerOrigin(class_243 fallback, float tickDelta) {
      return instance != null && instance.isEnabled() && instance.shouldTracersStickToEye() && mc.field_1724 != null ? mc.field_1724.method_5836(tickDelta) : fallback;
   }
}
