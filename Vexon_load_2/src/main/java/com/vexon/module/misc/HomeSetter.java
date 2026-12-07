package com.vexon.module.misc;

import com.vexon.module.Category;
import com.vexon.module.Module;
import com.vexon.module.setting.Setting;
import net.minecraft.class_2561;
import net.minecraft.class_634;

public final class HomeSetter extends Module {
   private final Setting<Boolean> chatFeedback = new Setting<Boolean>("Chat Feedback", true);
   private final Setting<Float> homeSlot = new Setting<Float>("Home Slot", 1.0F, 1.0F, 5.0F);
   private volatile boolean running;

   public HomeSetter() {
      super("HomeSetter", Category.MISC);
      this.addSetting(this.chatFeedback);
      this.addSetting(this.homeSlot);
   }

   public void onEnable() {
      super.onEnable();
      if (!this.running) {
         if (mc != null && mc.field_1724 != null && mc.field_1687 != null) {
            this.running = true;
            int slot = Math.round((Float)this.homeSlot.getValue());
            mc.execute(() -> {
               sendCommand("/delhome " + slot);
               (new Thread(() -> {
                  try {
                     Thread.sleep(750L);
                  } catch (InterruptedException var3) {
                  }

                  mc.execute(() -> {
                     sendCommand("/sethome " + slot);
                     if ((Boolean)this.chatFeedback.getValue()) {
                        try {
                           mc.field_1705.method_1743().method_1812(class_2561.method_43470("§aHome " + slot + " deleted and set successfully!"));
                        } catch (Exception var3) {
                        }
                     }

                     this.running = false;
                     this.toggle();
                  });
               }, "HomeSetter-DelayThread")).start();
            });
         } else {
            this.toggle();
         }
      }
   }

   public void onDisable() {
      super.onDisable();
      this.running = false;
   }

   private static void sendCommand(String command) {
      if (mc != null) {
         class_634 handler = null;

         try {
            if (mc.field_1724 != null) {
               handler = mc.field_1724.field_3944;
            }
         } catch (Throwable var8) {
         }

         if (handler == null) {
            try {
               handler = mc.method_1562();
            } catch (Throwable var7) {
            }
         }

         if (handler != null) {
            String trimmed = command.startsWith("/") ? command.substring(1) : command;

            try {
               handler.method_45730(trimmed);
            } catch (Throwable var6) {
               try {
                  handler.method_45729(command);
               } catch (Throwable var5) {
               }
            }

         }
      }
   }
}
