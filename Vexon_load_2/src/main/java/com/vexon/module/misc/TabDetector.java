package com.vexon.module.misc;

import com.vexon.module.Category;
import com.vexon.module.Module;
import com.vexon.module.setting.ModeSetting;
import com.vexon.module.setting.Setting;
import com.vexon.util.ToastNotificationManager;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Set;
import net.minecraft.class_1799;
import net.minecraft.class_2561;
import net.minecraft.class_640;

public final class TabDetector extends Module {
   private final ModeSetting detectMode = new ModeSetting("Detect", "List", new String[]{"Any", "List"});
   private final Setting<String> targetPlayers = new Setting<String>("Target Players", "");
   private final ModeSetting notificationMode = new ModeSetting("Notification Mode", "Both", new String[]{"Chat", "Toast", "Both"});
   private final Setting<Boolean> logOffline = new Setting<Boolean>("Log Offline", true);
   private final Set<String> onlineTargets = new HashSet();
   private final Set<String> previousOnlineTargets = new HashSet();

   public TabDetector() {
      super("TabDetector", Category.MISC);
      this.targetPlayers.visibleWhen(() -> this.detectMode.is("List"));
      this.addSetting(this.detectMode);
      this.addSetting(this.targetPlayers);
      this.addSetting(this.notificationMode);
      this.addSetting(this.logOffline);
   }

   public void onEnable() {
      this.onlineTargets.clear();
      this.previousOnlineTargets.clear();
      if (mc.method_1562() != null) {
         boolean detectAny = this.detectMode.is("Any");
         Set<String> targets = detectAny ? Set.of() : parseTargets(this.targetPlayers.getValue());
         if (detectAny || !targets.isEmpty()) {
            for(class_640 entry : mc.method_1562().method_2880()) {
               String name = getPlayerName(entry);
               if (!name.isEmpty() && (mc.field_1724 == null || !name.equalsIgnoreCase(mc.field_1724.method_5477().getString())) && (detectAny || matchesTarget(targets, name))) {
                  this.previousOnlineTargets.add(name);
               }
            }

         }
      }
   }

   public void onDisable() {
      this.onlineTargets.clear();
      this.previousOnlineTargets.clear();
   }

   public void onTick() {
      if (mc.field_1724 != null && mc.field_1687 != null && mc.method_1562() != null) {
         boolean detectAny = this.detectMode.is("Any");
         Set<String> targets = detectAny ? Set.of() : parseTargets(this.targetPlayers.getValue());
         if (!detectAny && targets.isEmpty()) {
            this.onlineTargets.clear();
            this.previousOnlineTargets.clear();
         } else {
            this.onlineTargets.clear();

            for(class_640 entry : mc.method_1562().method_2880()) {
               String name = getPlayerName(entry);
               if (!name.isEmpty() && (mc.field_1724 == null || !name.equalsIgnoreCase(mc.field_1724.method_5477().getString())) && (detectAny || matchesTarget(targets, name))) {
                  this.onlineTargets.add(name);
               }
            }

            Set<String> joined = new HashSet(this.onlineTargets);
            joined.removeAll(this.previousOnlineTargets);
            if (!joined.isEmpty()) {
               String joinedNames = String.join(", ", joined);
               this.notify(joined.size() == 1 ? "Target player joined: " + joinedNames : "Target players joined: " + joinedNames, joined.size() == 1 ? "Target Player Joined!" : "Target Players Joined!", -1938838);
            }

            if ((Boolean)this.logOffline.getValue()) {
               Set<String> left = new HashSet(this.previousOnlineTargets);
               left.removeAll(this.onlineTargets);
               if (!left.isEmpty()) {
                  String leftNames = String.join(", ", left);
                  this.notify(left.size() == 1 ? "Target player left: " + leftNames : "Target players left: " + leftNames, left.size() == 1 ? "Target Player Left!" : "Target Players Left!", -11152222);
               }
            }

            this.previousOnlineTargets.clear();
            this.previousOnlineTargets.addAll(this.onlineTargets);
         }
      }
   }

   private void notify(String chatMessage, String toastTitle, int color) {
      String mode = (String)this.notificationMode.getValue();
      boolean showChat = "Chat".equalsIgnoreCase(mode) || "Both".equalsIgnoreCase(mode);
      boolean showToast = "Toast".equalsIgnoreCase(mode) || "Both".equalsIgnoreCase(mode);
      if (showChat) {
         try {
            mc.field_1705.method_1743().method_1812(class_2561.method_43470("[TabDetector] " + chatMessage));
         } catch (Throwable var8) {
         }
      }

      if (showToast) {
         ToastNotificationManager.INSTANCE.push("TabDetector", toastTitle, class_1799.field_8037, color);
      }

   }

   private static String getPlayerName(class_640 entry) {
      if (entry != null && entry.method_2966() != null) {
         try {
            String name = entry.method_2966().name();
            return name == null ? "" : name;
         } catch (Throwable var2) {
            return "";
         }
      } else {
         return "";
      }
   }

   private static boolean matchesTarget(Set<String> targets, String playerName) {
      return targets.contains(playerName.toLowerCase(Locale.ROOT));
   }

   private static Set<String> parseTargets(String rawTargets) {
      if (rawTargets != null && !rawTargets.isBlank()) {
         rawTargets = rawTargets.replace('\n', ',').replace('\r', ',');
         LinkedHashSet<String> targets = new LinkedHashSet();

         for(String part : rawTargets.split(",")) {
            part = part == null ? "" : part.trim();
            if (!part.isEmpty()) {
               targets.add(part.toLowerCase(Locale.ROOT));
            }
         }

         return targets;
      } else {
         return Set.of();
      }
   }
}
