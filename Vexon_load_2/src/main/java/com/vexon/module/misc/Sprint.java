package com.vexon.module.misc;

import com.vexon.module.Category;
import com.vexon.module.Module;

public final class Sprint extends Module {
   private boolean savedSprintToggled;

   public Sprint() {
      super("Sprint", Category.MISC);
   }

   public void onEnable() {
      if (mc != null && mc.field_1690 != null) {
         this.savedSprintToggled = getSprintToggled();
         setSprintToggled(false);
      }
   }

   public void onDisable() {
      if (mc != null && mc.field_1690 != null) {
         setSprintToggled(this.savedSprintToggled);

         try {
            mc.field_1690.field_1867.method_23481(false);
         } catch (Throwable var2) {
         }

      }
   }

   public void onTick() {
      if (mc != null && mc.field_1724 != null && mc.field_1690 != null) {
         setSprintToggled(false);

         try {
            mc.field_1690.field_1867.method_23481(true);
         } catch (Throwable var2) {
         }

      }
   }

   private static boolean getSprintToggled() {
      try {
         Object option = mc.field_1690.getClass().getMethod("getSprintToggled").invoke(mc.field_1690);
         if (option == null) {
            return false;
         } else {
            Object value = option.getClass().getMethod("getValue").invoke(option);
            return value instanceof Boolean && (Boolean)value;
         }
      } catch (Throwable var2) {
         return false;
      }
   }

   private static void setSprintToggled(boolean enabled) {
      try {
         Object option = mc.field_1690.getClass().getMethod("getSprintToggled").invoke(mc.field_1690);
         if (option == null) {
            return;
         }

         option.getClass().getMethod("setValue", Object.class).invoke(option, enabled);
      } catch (Throwable var2) {
      }

   }
}
