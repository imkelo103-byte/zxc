package com.vexon.module.render;

import com.mojang.authlib.GameProfile;
import com.vexon.module.Category;
import com.vexon.module.Module;
import com.vexon.module.client.ClickGUIModule;
import com.vexon.module.client.Friends;
import com.vexon.module.setting.Setting;
import com.vexon.util.render.World3DRenderer;
import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.class_1657;
import net.minecraft.class_243;
import net.minecraft.class_3532;
import net.minecraft.class_4184;
import net.minecraft.class_4587;

public final class PlayerESP extends Module {
   private final Setting<Double> alpha = new Setting<Double>("Alpha", (double)100.0F, (double)0.0F, (double)255.0F);
   private final Setting<Double> range = new Setting<Double>("Range", (double)256.0F, (double)16.0F, (double)512.0F);
   private final Setting<Boolean> tracers = new Setting<Boolean>("Tracers", false);
   private final Setting<Color> outlineColor = new Setting<Color>("Outline color", new Color(255, 0, 0));
   private final Setting<Color> fillColor = new Setting<Color>("Fill color", new Color(255, 0, 0));
   private final Setting<Color> tracerColor = new Setting<Color>("Tracer color", new Color(255, 0, 0));

   public PlayerESP() {
      super("Player ESP", Category.RENDER);
      this.addSetting(this.alpha);
      this.addSetting(this.range);
      this.addSetting(this.tracers);
      this.addSetting(this.outlineColor);
      this.addSetting(this.fillColor);
      this.addSetting(this.tracerColor);
   }

   public void onRender(class_4587 matrices, float tickDelta) {
      if (mc.field_1687 != null && mc.field_1724 != null) {
         class_4184 camera = World3DRenderer.getCamera();
         if (camera != null) {
            class_243 cameraPos = World3DRenderer.getCameraPos(camera);
            double rangeSq = (Double)this.range.getValue() * (Double)this.range.getValue();
            int alphaValue = Math.max(0, Math.min(255, (int)Math.round((Double)this.alpha.getValue())));
            boolean drawTracers = (Boolean)this.tracers.getValue();
            Color defaultOutline = applyAlpha(this.outlineColor.getValue(), alphaValue);
            Color defaultFill = applyAlpha(this.fillColor.getValue(), Math.max(0, alphaValue / 3));
            Color defaultTracer = drawTracers ? applyAlpha(this.tracerColor.getValue(), 255) : null;
            class_243 forward = World3DRenderer.getCameraForward(camera);
            class_243 tracerStart = forward.method_1021(0.3);
            List<PlayerBox> boxes = new ArrayList();

            for(class_1657 player : mc.field_1687.method_18456()) {
               if (player != mc.field_1724 && player.method_5805() && !player.method_7325() && !player.method_5756(mc.field_1724)) {
                  boolean useFriendColor = Friends.isEspColor() && Friends.isFriend(getPlayerName(player));
                  class_243 lerpedPos = getLerpedPos(player, tickDelta);
                  double relX = lerpedPos.field_1352 - cameraPos.field_1352;
                  double relY = lerpedPos.field_1351 - cameraPos.field_1351;
                  double relZ = lerpedPos.field_1350 - cameraPos.field_1350;
                  if (!(relX * relX + relY * relY + relZ * relZ > rangeSq)) {
                     Color outline;
                     Color fill;
                     Color tracer;
                     if (useFriendColor) {
                        Color friendColor = Friends.getColor();
                        outline = applyAlpha(friendColor, alphaValue);
                        fill = applyAlpha(friendColor, Math.max(0, alphaValue / 3));
                        tracer = drawTracers ? applyAlpha(friendColor, 255) : null;
                     } else {
                        outline = defaultOutline;
                        fill = defaultFill;
                        tracer = defaultTracer;
                     }

                     double halfWidth = (double)player.method_17681() / (double)2.0F;
                     double height = (double)player.method_17682();
                     double centerY = relY + height * (double)0.5F;
                     boxes.add(new PlayerBox(relX, relY, relZ, centerY, halfWidth, height, outline, fill, tracer));
                  }
               }
            }

            if (!boxes.isEmpty()) {
               matrices.method_22903();
               World3DRenderer.WorldBatch batch = World3DRenderer.beginWorldBatch(matrices);

               for(PlayerBox box : boxes) {
                  batch.renderOutlineBox(box.x - box.halfWidth, box.y, box.z - box.halfWidth, box.x + box.halfWidth, box.y + box.height, box.z + box.halfWidth, box.outline);
                  batch.renderFilledBox(box.x - box.halfWidth, box.y, box.z - box.halfWidth, box.x + box.halfWidth, box.y + box.height, box.z + box.halfWidth, box.fill);
               }

               batch.flush();
               if (drawTracers) {
                  World3DRenderer.WorldBatch tracerBatch = World3DRenderer.beginWorldBatch(matrices);

                  for(PlayerBox box : boxes) {
                     if (box.tracer != null && World3DRenderer.isWorldBoxVisible(cameraPos.field_1352 + box.x - box.halfWidth, cameraPos.field_1351 + box.y, cameraPos.field_1350 + box.z - box.halfWidth, cameraPos.field_1352 + box.x + box.halfWidth, cameraPos.field_1351 + box.y + box.height, cameraPos.field_1350 + box.z + box.halfWidth)) {
                        class_243 tracerEnd = new class_243(box.x, box.centerY, box.z);
                        tracerBatch.renderLine(box.tracer, tracerStart, tracerEnd, ClickGUIModule.tracerLineWidth());
                     }
                  }

                  tracerBatch.flush();
               }

               matrices.method_22909();
            }
         }
      }
   }

   private static Color applyAlpha(Color color, int alpha) {
      int scaledAlpha = Math.max(0, Math.min(255, Math.round((float)color.getAlpha() / 255.0F * (float)alpha)));
      return new Color(color.getRed(), color.getGreen(), color.getBlue(), scaledAlpha);
   }

   private static class_243 getLerpedPos(class_1657 player, float tickDelta) {
      try {
         return player.method_30950(tickDelta);
      } catch (Throwable var9) {
         double x = class_3532.method_16436((double)tickDelta, player.field_6038, player.method_23317());
         double y = class_3532.method_16436((double)tickDelta, player.field_5971, player.method_23318());
         double z = class_3532.method_16436((double)tickDelta, player.field_5989, player.method_23321());
         return new class_243(x, y, z);
      }
   }

   private static String getPlayerName(class_1657 player) {
      if (player == null) {
         return "";
      } else {
         try {
            GameProfile profile = player.method_7334();
            if (profile != null) {
               try {
                  Object name = profile.getClass().getMethod("getName").invoke(profile);
                  if (name instanceof String) {
                     String string = (String)name;
                     if (!string.isBlank()) {
                        return string;
                     }
                  }
               } catch (Throwable var5) {
               }

               try {
                  Object name = profile.getClass().getMethod("name").invoke(profile);
                  if (name instanceof String) {
                     String string = (String)name;
                     if (!string.isBlank()) {
                        return string;
                     }
                  }
               } catch (Throwable var4) {
               }
            }
         } catch (Throwable var6) {
         }

         return player.method_5477().getString();
      }
   }

   private static final class PlayerBox {
      final double x;
      final double y;
      final double z;
      final double centerY;
      final double halfWidth;
      final double height;
      final Color outline;
      final Color fill;
      final Color tracer;

      PlayerBox(double x, double y, double z, double centerY, double halfWidth, double height, Color outline, Color fill, Color tracer) {
         this.x = x;
         this.y = y;
         this.z = z;
         this.centerY = centerY;
         this.halfWidth = halfWidth;
         this.height = height;
         this.outline = outline;
         this.fill = fill;
         this.tracer = tracer;
      }
   }
}
