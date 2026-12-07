package com.vexon.module.misc;

import com.vexon.module.Category;
import com.vexon.module.Module;

public final class AutoMine extends Module {
   public static AutoMine INSTANCE;

   public AutoMine() {
      super("Auto Mine", Category.MISC);
      INSTANCE = this;
   }

   public void onTick() {
      if (mc.field_1724 != null && mc.field_1690 != null) {
         mc.field_1690.field_1886.method_23481(true);
      }
   }

   public void onDisable() {
      if (mc.field_1690 != null) {
         mc.field_1690.field_1886.method_23481(false);
      }

   }
}
