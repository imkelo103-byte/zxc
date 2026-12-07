package com.vexon.module.render;

import com.vexon.module.Category;
import com.vexon.module.Module;
import com.vexon.module.setting.Setting;
import net.minecraft.class_1959;
import net.minecraft.class_3414;
import net.minecraft.class_3417;
import net.minecraft.class_1959.class_1963;

public final class NoRender extends Module {
   public static NoRender instance;
   private final Setting<Boolean> rain = new Setting<Boolean>("Rain", true);
   private final Setting<Boolean> snow = new Setting<Boolean>("Snow", true);
   private final Setting<Boolean> thunder = new Setting<Boolean>("Thunder", true);

   public NoRender() {
      super("NoRender", Category.RENDER);
      instance = this;
      this.addSetting(this.rain);
      this.addSetting(this.snow);
      this.addSetting(this.thunder);
   }

   public static boolean isActive() {
      return instance != null && instance.isEnabled() && mc != null && mc.field_1687 != null;
   }

   public static boolean hideRain() {
      return isActive() && (Boolean)instance.rain.getValue();
   }

   public static boolean hideSnow() {
      return isActive() && (Boolean)instance.snow.getValue();
   }

   public static boolean hideThunder() {
      return isActive() && (Boolean)instance.thunder.getValue();
   }

   public static boolean hideAllPrecipitation() {
      return hideRain() && hideSnow();
   }

   public static boolean hideRainGradient() {
      return hideAllPrecipitation();
   }

   public static class_1959.class_1963 filterPrecipitation(class_1959.class_1963 precipitation) {
      if (isActive() && precipitation != null) {
         if (precipitation == class_1963.field_9382 && hideRain()) {
            return class_1963.field_9384;
         } else {
            return precipitation == class_1963.field_9383 && hideSnow() ? class_1963.field_9384 : precipitation;
         }
      } else {
         return precipitation;
      }
   }

   public static boolean shouldCancelWeatherSound(class_3414 sound) {
      if (isActive() && sound != null) {
         if (!hideRain() || sound != class_3417.field_14946 && sound != class_3417.field_15020) {
            return hideThunder() && (sound == class_3417.field_14865 || sound == class_3417.field_14956);
         } else {
            return true;
         }
      } else {
         return false;
      }
   }
}
