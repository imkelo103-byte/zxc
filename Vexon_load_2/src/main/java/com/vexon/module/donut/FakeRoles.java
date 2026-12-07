package com.vexon.module.donut;

import com.vexon.module.Category;
import com.vexon.module.Module;
import com.vexon.module.misc.NameProtect;
import com.vexon.module.setting.ModeSetting;
import net.minecraft.class_2561;
import net.minecraft.class_2583;
import net.minecraft.class_5250;
import net.minecraft.class_5251;

public final class FakeRoles extends Module {
   public static FakeRoles instance;
   private final ModeSetting role = new ModeSetting("Role", "None", new String[]{"None", "ADMIN", "DEV", "MEDIA"});

   public FakeRoles() {
      super("FakeRoles", Category.VISUALS);
      instance = this;
      this.addSetting(this.role);
   }

   public static boolean isActive() {
      return instance != null && instance.isEnabled() && !instance.role.is("None") && mc != null && mc.field_1724 != null;
   }

   public static String getActiveRole() {
      return isActive() ? (String)instance.role.getValue() : null;
   }

   public static String getPlayerName() {
      if (NameProtect.instance != null && NameProtect.instance.isEnabled()) {
         return NameProtect.instance.getFakeName();
      } else {
         return mc != null && mc.method_1548() != null ? mc.method_1548().method_1676() : null;
      }
   }

   public static class_2561 modifyChatText(class_2561 text) {
      if (isActive() && text != null) {
         String playerName = getPlayerName();
         if (playerName != null && !playerName.isBlank()) {
            String original = text.getString();
            if (!original.contains(playerName)) {
               return text;
            } else {
               class_2561 prefixedName = buildPrefixedName(playerName);
               int nameIndex = original.indexOf(playerName);
               class_5250 rebuilt = class_2561.method_43473();
               if (nameIndex > 0) {
                  rebuilt.method_10852(class_2561.method_43470(original.substring(0, nameIndex)));
               }

               rebuilt.method_10852(prefixedName);
               int afterName = nameIndex + playerName.length();
               if (afterName < original.length()) {
                  rebuilt.method_10852(class_2561.method_43470(original.substring(afterName)));
               }

               return rebuilt;
            }
         } else {
            return text;
         }
      } else {
         return text;
      }
   }

   public static class_2561 buildPrefixedDisplayName(String name) {
      return isActive() && name != null ? buildPrefixedName(name) : null;
   }

   public static String getPrefixedNameString() {
      if (!isActive()) {
         return null;
      } else {
         String playerName = getPlayerName();
         return playerName == null ? null : buildPrefixedName(playerName).getString();
      }
   }

   public static class_2583 getRolePrefixStyle() {
      if (!isActive()) {
         return class_2583.field_24360;
      } else {
         class_2583 var10000;
         switch ((String)instance.role.getValue()) {
            case "ADMIN" -> var10000 = coloredStyle(1634939);
            case "DEV" -> var10000 = coloredStyle(10879231);
            case "MEDIA" -> var10000 = coloredStyle(16711850);
            default -> var10000 = class_2583.field_24360;
         }

         return var10000;
      }
   }

   public static class_2583 getRoleBracketStyle() {
      return getRolePrefixStyle();
   }

   public static class_2583 getRolePrefixStyleForChar(int ch) {
      return getRolePrefixStyle();
   }

   public static class_2583 getRoleNameStyle() {
      return !isActive() ? class_2583.field_24360 : class_2583.field_24360;
   }

   public static String getRolePrefixString() {
      if (!isActive()) {
         return null;
      } else {
         String var10000;
         switch ((String)instance.role.getValue()) {
            case "ADMIN" -> var10000 = "★ ";
            case "DEV" -> var10000 = "★ ";
            case "MEDIA" -> var10000 = "\ud83d\udcf9 ";
            default -> var10000 = null;
         }

         return var10000;
      }
   }

   private static class_2561 buildPrefixedName(String name) {
      Object var10000;
      switch ((String)instance.role.getValue()) {
         case "ADMIN" -> var10000 = buildRoleName(name, "★", coloredStyle(1634939));
         case "DEV" -> var10000 = buildRoleName(name, "★", coloredStyle(10879231));
         case "MEDIA" -> var10000 = buildRoleName(name, "\ud83d\udcf9", coloredStyle(16711850));
         default -> var10000 = class_2561.method_43470(name);
      }

      return (class_2561)var10000;
   }

   private static class_2561 buildRoleName(String name, String icon, class_2583 roleStyle) {
      class_5250 text = class_2561.method_43473();
      text.method_10852(class_2561.method_43470(icon + " ").method_10862(roleStyle));
      text.method_10852(class_2561.method_43470(name).method_10862(getRoleNameStyle()));
      return text;
   }

   private static class_2583 coloredStyle(int rgb) {
      return class_2583.field_24360.method_27703(class_5251.method_27717(rgb)).method_10982(false);
   }
}
