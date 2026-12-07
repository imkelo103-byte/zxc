package com.vexon.module.client;

import com.vexon.module.Category;
import com.vexon.module.Module;
import com.vexon.module.setting.Setting;
import java.awt.Color;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;

public final class Friends extends Module {
   private static Friends instance;
   private final Setting<String> names = new Setting<String>("Names", "");
   private final Setting<Boolean> antiTriggerbot = new Setting<Boolean>("Anti Triggerbot", true);
   private final Setting<Boolean> espColor = new Setting<Boolean>("ESP Color", true);
   private final Setting<Boolean> autoLog = new Setting<Boolean>("Auto Log", true);
   private final Setting<Boolean> spawnerProtect = new Setting<Boolean>("Spawner Protect", true);
   private final Setting<Color> friendColor = new Setting<Color>("Friend Color", new Color(0, 200, 255));

   public Friends() {
      super("Friends", Category.CLIENT);
      instance = this;
      this.addSetting(this.names);
      this.addSetting(this.antiTriggerbot);
      this.addSetting(this.espColor);
      this.addSetting(this.autoLog);
      this.addSetting(this.spawnerProtect);
      this.addSetting(this.friendColor);
   }

   public static boolean isFriend(String playerName) {
      if (instance != null && instance.isEnabled() && playerName != null && !playerName.isEmpty()) {
         String normalized = playerName.trim().toLowerCase(Locale.ROOT);

         for(String friend : parseFriendNames(instance.names.getValue())) {
            if (friend.equalsIgnoreCase(normalized)) {
               return true;
            }
         }

         return false;
      } else {
         return false;
      }
   }

   public static boolean isAntiTriggerbot() {
      return instance != null && (Boolean)instance.antiTriggerbot.getValue();
   }

   public static boolean isEspColor() {
      return instance != null && (Boolean)instance.espColor.getValue();
   }

   public static boolean isAutoLog() {
      return instance != null && (Boolean)instance.autoLog.getValue();
   }

   public static boolean isSpawnerProtect() {
      return instance != null && (Boolean)instance.spawnerProtect.getValue();
   }

   public static Color getColor() {
      if (instance == null) {
         return new Color(0, 200, 255);
      } else {
         Color color = instance.friendColor.getValue();
         if (color == null) {
            return new Color(0, 200, 255);
         } else {
            return color.getAlpha() == 0 ? new Color(color.getRed(), color.getGreen(), color.getBlue(), 255) : color;
         }
      }
   }

   public static void refreshCache() {
   }

   public static List<String> getNames() {
      return instance == null ? List.of() : parseFriendNames(instance.names.getValue());
   }

   public static void setNames(List<String> names) {
      if (instance != null) {
         if (names != null && !names.isEmpty()) {
            StringBuilder builder = new StringBuilder();

            for(String name : names) {
               String trimmed = name == null ? "" : name.trim();
               if (!trimmed.isEmpty()) {
                  if (!builder.isEmpty()) {
                     builder.append(", ");
                  }

                  builder.append(trimmed);
               }
            }

            instance.names.setValue(builder.toString());
         } else {
            instance.names.setValue("");
         }
      }
   }

   private static List<String> parseFriendNames(String rawNames) {
      if (rawNames != null && !rawNames.isBlank()) {
         rawNames = rawNames.replace('\n', ',').replace('\r', ',');
         LinkedHashSet<String> uniqueNames = new LinkedHashSet();

         for(String part : rawNames.split(",")) {
            String trimmed = part == null ? "" : part.trim();
            if (!trimmed.isEmpty()) {
               uniqueNames.add(trimmed.toLowerCase(Locale.ROOT));
            }
         }

         return new ArrayList(uniqueNames);
      } else {
         return List.of();
      }
   }
}
