package com.vexon.module.misc;

import com.vexon.module.Category;
import com.vexon.module.Module;
import com.vexon.module.setting.Setting;
import java.util.HashMap;
import java.util.Map;
import org.lwjgl.glfw.GLFW;

public final class ChatMacro extends Module {
   private final Setting<String> macro1Text = new Setting<String>("Macro 1 Text", "");
   private final Setting<Integer> macro1Key = new Setting<Integer>("Macro 1 Key", 0, 0, 348);
   private final Setting<String> macro2Text = new Setting<String>("Macro 2 Text", "");
   private final Setting<Integer> macro2Key = new Setting<Integer>("Macro 2 Key", 0, 0, 348);
   private final Setting<String> macro3Text = new Setting<String>("Macro 3 Text", "");
   private final Setting<Integer> macro3Key = new Setting<Integer>("Macro 3 Key", 0, 0, 348);
   private final Setting<String> macro4Text = new Setting<String>("Macro 4 Text", "");
   private final Setting<Integer> macro4Key = new Setting<Integer>("Macro 4 Key", 0, 0, 348);
   private final Setting<String> macro5Text = new Setting<String>("Macro 5 Text", "");
   private final Setting<Integer> macro5Key = new Setting<Integer>("Macro 5 Key", 0, 0, 348);
   private final Map<Integer, Boolean> keyPressed = new HashMap();

   public ChatMacro() {
      super("Chat Macro", Category.MISC);
      this.addSetting(this.macro1Text);
      this.addSetting(this.macro1Key);
      this.addSetting(this.macro2Text);
      this.addSetting(this.macro2Key);
      this.addSetting(this.macro3Text);
      this.addSetting(this.macro3Key);
      this.addSetting(this.macro4Text);
      this.addSetting(this.macro4Key);
      this.addSetting(this.macro5Text);
      this.addSetting(this.macro5Key);
   }

   public void onTick() {
      if (mc.field_1724 != null && mc.field_1755 == null) {
         this.handleMacro((Integer)this.macro1Key.getValue(), this.macro1Text.getValue());
         this.handleMacro((Integer)this.macro2Key.getValue(), this.macro2Text.getValue());
         this.handleMacro((Integer)this.macro3Key.getValue(), this.macro3Text.getValue());
         this.handleMacro((Integer)this.macro4Key.getValue(), this.macro4Text.getValue());
         this.handleMacro((Integer)this.macro5Key.getValue(), this.macro5Text.getValue());
      }
   }

   private void handleMacro(int key, String text) {
      if (key > 0 && text != null && !text.isBlank()) {
         boolean pressed = isKeyPressed(key);
         boolean wasPressed = (Boolean)this.keyPressed.getOrDefault(key, false);
         if (pressed && !wasPressed) {
            sendChat(text.trim());
         }

         this.keyPressed.put(key, pressed);
      }
   }

   private static boolean isKeyPressed(int key) {
      if (mc.method_22683() == null) {
         return false;
      } else {
         try {
            return GLFW.glfwGetKey(mc.method_22683().method_4490(), key) == 1;
         } catch (Exception var2) {
            return false;
         }
      }
   }

   private static void sendChat(String message) {
      mc.execute(() -> {
         if (mc.field_1724 != null && mc.method_1562() != null) {
            if (message.startsWith("/")) {
               mc.method_1562().method_45730(message.substring(1));
            } else {
               mc.method_1562().method_45729(message);
            }

         }
      });
   }
}
