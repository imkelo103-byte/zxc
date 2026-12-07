package com.vexon.module.client;

import com.vexon.module.Category;
import com.vexon.module.Module;
import com.vexon.module.setting.ModeSetting;
import com.vexon.module.setting.Setting;
import java.awt.Color;

public final class ClickGUIModule extends Module {
   private static ClickGUIModule instance;
   private final ModeSetting themePreset = new ModeSetting("Theme", "Frozen", new String[]{"Frozen", "Pink", "Purple", "Red", "Emerald", "Rainbow", "Custom"});
   private final Setting<Color> accentColor = new Setting<Color>("Accent Color", new Color(0, 191, 255, 255));
   private final Setting<Color> backgroundColor = new Setting<Color>("Custom Background", new Color(8, 20, 38, 215));
   private final Setting<Boolean> animations = new Setting<Boolean>("Animations", true);
   private final Setting<Double> tracerWidth = new Setting<Double>("Tracer Width", (double)2.0F, (double)1.0F, (double)6.0F);
   private final ModeSetting menuSize = new ModeSetting("Menu Size", "3", new String[]{"1", "2", "3", "4", "5", "6", "7", "8", "9", "10"});
   private final Setting<Double> masterVolume = new Setting<Double>("Master Volume", (double)100.0F, (double)0.0F, (double)100.0F);
   private final Setting<Boolean> soundGuiOpenClose = new Setting<Boolean>("GUI Open/Close Sound", true);
   private final Setting<Boolean> soundHover = new Setting<Boolean>("Hover Sound", true);
   private final Setting<Boolean> soundClicksToggles = new Setting<Boolean>("Clicks & Toggles Sound", true);
   private final Setting<Boolean> soundNotifications = new Setting<Boolean>("Notifications Sound", true);

   public ClickGUIModule() {
      super("trillium.solutions", Category.CLIENT);
      instance = this;
      this.addSetting(this.themePreset);
      this.addSetting(this.accentColor);
      this.addSetting(this.backgroundColor);
      this.addSetting(this.animations);
      this.addSetting(this.tracerWidth);
      this.addSetting(this.menuSize);
      this.addSetting(this.masterVolume);
      this.addSetting(this.soundGuiOpenClose);
      this.addSetting(this.soundHover);
      this.addSetting(this.soundClicksToggles);
      this.addSetting(this.soundNotifications);
   }

   public static ClickGUIModule getInstance() {
      return instance;
   }

   public static int getAccentARGB() {
      Color color = getAccentColor();
      return color.getAlpha() << 24 | color.getRed() << 16 | color.getGreen() << 8 | color.getBlue();
   }

   public static Color getAccentColor() {
      if (instance == null) {
         return new Color(0, 191, 255, 255);
      } else {
         Color var10000;
         switch ((String)instance.themePreset.getValue()) {
            case "Pink":
               var10000 = new Color(255, 0, 200, 255);
               break;
            case "Purple":
               var10000 = new Color(180, 100, 255, 255);
               break;
            case "Red":
               var10000 = new Color(255, 70, 70, 255);
               break;
            case "Emerald":
               var10000 = new Color(70, 230, 150, 255);
               break;
            case "Rainbow":
               var10000 = Color.getHSBColor((float)(System.currentTimeMillis() % 6000L) / 6000.0F, 0.65F, 1.0F);
               break;
            case "Custom":
               Color c = instance.accentColor.getValue();
               var10000 = c != null ? c : new Color(0, 191, 255, 255);
               break;
            default:
               var10000 = new Color(0, 191, 255, 255);
         }

         return var10000;
      }
   }

   public static int getLineARGB() {
      return getAccentARGB();
   }

   public static Color getLineColor() {
      return getAccentColor();
   }

   public static int getBackgroundARGB() {
      Color color = getBackgroundColor();
      return color.getAlpha() << 24 | color.getRed() << 16 | color.getGreen() << 8 | color.getBlue();
   }

   public static Color getBackgroundColor() {
      if (instance == null) {
         return new Color(8, 20, 38, 215);
      } else if ("Custom".equals(instance.themePreset.getValue())) {
         Color color = instance.backgroundColor.getValue();
         return color == null ? new Color(8, 20, 38, 215) : color;
      } else {
         return new Color(8, 20, 38, 215);
      }
   }

   public static double getMasterVolume() {
      return instance == null ? (double)100.0F : (Double)instance.masterVolume.getValue();
   }

   public static boolean isGuiOpenCloseSoundEnabled() {
      return instance == null || (Boolean)instance.soundGuiOpenClose.getValue();
   }

   public static boolean isHoverSoundEnabled() {
      return instance == null || (Boolean)instance.soundHover.getValue();
   }

   public static boolean isClicksTogglesSoundEnabled() {
      return instance == null || (Boolean)instance.soundClicksToggles.getValue();
   }

   public static boolean isNotificationsSoundEnabled() {
      return instance == null || (Boolean)instance.soundNotifications.getValue();
   }

   public static boolean animationsEnabled() {
      return instance == null || (Boolean)instance.animations.getValue();
   }

   public static int menuSizePercent() {
      if (instance == null) {
         return 3;
      } else {
         try {
            return Integer.parseInt((String)instance.menuSize.getValue());
         } catch (Exception var1) {
            return 3;
         }
      }
   }

   public static float tracerLineWidth() {
      if (instance == null) {
         return 2.0F;
      } else {
         double width = (double)2.0F;

         try {
            width = (Double)instance.tracerWidth.getValue();
         } catch (Exception var3) {
         }

         if (Double.isNaN(width) || Double.isInfinite(width)) {
            width = (double)1.0F;
         }

         width = Math.max((double)1.0F, Math.min((double)6.0F, width));
         return (float)width;
      }
   }
}
