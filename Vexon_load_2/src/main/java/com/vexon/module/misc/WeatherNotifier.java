package com.vexon.module.misc;

import com.vexon.module.Category;
import com.vexon.module.Module;
import com.vexon.module.setting.ModeSetting;
import com.vexon.module.setting.Setting;
import com.vexon.util.ToastNotificationManager;
import net.minecraft.class_1799;
import net.minecraft.class_2561;

public final class WeatherNotifier extends Module {
   private final ModeSetting notificationMode = new ModeSetting("Notification Mode", "Both", new String[]{"Chat", "Toast", "Both"});
   private final Setting<Boolean> notifyThunder = new Setting<Boolean>("Notify Thunder", true);
   private Boolean wasRaining;
   private Boolean wasThundering;

   public WeatherNotifier() {
      super("WeatherNotifier", Category.MISC);
      this.addSetting(this.notificationMode);
      this.addSetting(this.notifyThunder);
   }

   public void onEnable() {
      this.wasRaining = null;
      this.wasThundering = null;
   }

   public void onDisable() {
      this.wasRaining = null;
      this.wasThundering = null;
   }

   public void onTick() {
      if (mc.field_1687 != null && mc.field_1724 != null) {
         boolean raining = mc.field_1687.method_8419();
         boolean thundering = mc.field_1687.method_8546();
         if (this.wasRaining == null) {
            this.wasRaining = raining;
            this.wasThundering = thundering;
         } else {
            if (raining && !this.wasRaining) {
               this.notify("The rain started.", "Rain Started", -10835482);
            } else if (!raining && this.wasRaining) {
               this.notify("The rain stopped.", "Rain Stopped", -340971);
            }

            if ((Boolean)this.notifyThunder.getValue()) {
               if (thundering && !this.wasThundering) {
                  this.notify("A thunderstorm started.", "Thunder Started", -4879105);
               } else if (!thundering && this.wasThundering) {
                  this.notify("The thunderstorm ended.", "Thunder Ended", -340971);
               }
            }

            this.wasRaining = raining;
            this.wasThundering = thundering;
         }
      }
   }

   private void notify(String chatMessage, String toastTitle, int color) {
      String mode = (String)this.notificationMode.getValue();
      boolean showChat = "Chat".equalsIgnoreCase(mode) || "Both".equalsIgnoreCase(mode);
      boolean showToast = "Toast".equalsIgnoreCase(mode) || "Both".equalsIgnoreCase(mode);
      if (showChat) {
         try {
            mc.field_1705.method_1743().method_1812(class_2561.method_43470("[WeatherNotifier] " + chatMessage));
         } catch (Throwable var8) {
         }
      }

      if (showToast) {
         ToastNotificationManager.INSTANCE.push("WeatherNotifier", toastTitle, class_1799.field_8037, color);
      }

   }
}
