package com.vexon.module.misc;

import com.vexon.module.Category;
import com.vexon.module.Module;
import com.vexon.module.setting.Setting;

public final class SwingSpeed extends Module {
   public static SwingSpeed instance;
   private final Setting<Float> swingSpeed = new Setting<Float>("Swing Speed", 1.0F, 0.1F, 2.0F);

   public SwingSpeed() {
      super("SwingSpeed", Category.MISC);
      instance = this;
      this.addSetting(this.swingSpeed);
   }

   public float getSwingSpeed() {
      float speed = this.swingSpeed.getValue() == null ? 1.0F : (Float)this.swingSpeed.getValue();
      return Math.max(0.1F, Math.min(speed, 2.0F));
   }
}
