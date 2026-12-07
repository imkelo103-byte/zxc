package com.vexon.module.misc;

import com.vexon.module.Category;
import com.vexon.module.Module;
import com.vexon.module.setting.Setting;

public class NameProtect extends Module {
   public static NameProtect instance;
   public final Setting<String> fakeName = new Setting<String>("FakeName", "Player");

   public NameProtect() {
      super("NameProtect", Category.MISC);
      instance = this;
      this.addSetting(this.fakeName);
   }

   public String getFakeName() {
      return this.fakeName.getValue();
   }
}
