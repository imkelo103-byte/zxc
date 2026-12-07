package com.vexon.module.misc;

import com.vexon.module.Category;
import com.vexon.module.Module;
import com.vexon.module.setting.Setting;
import net.minecraft.class_2535;
import net.minecraft.class_2561;
import net.minecraft.class_412;
import net.minecraft.class_442;
import net.minecraft.class_500;
import net.minecraft.class_639;
import net.minecraft.class_642;
import net.minecraft.class_9112;

public final class AutoRelog extends Module {
   public static AutoRelog INSTANCE;
   private final Setting<Integer> yThreshold = new Setting<Integer>("Y Threshold", -6, -64, -1);
   private final Setting<Boolean> autoReconnect = new Setting<Boolean>("Auto Reconnect", true);
   private final Setting<Integer> delaySeconds = new Setting<Integer>("Delay (s)", 2, 1, 10);
   private class_642 lastServerInfo = null;
   private long reconnectTimeMs = 0L;
   private boolean isReconnecting = false;
   private boolean hasRelogged = false;

   public AutoRelog() {
      super("Auto Relog", Category.MISC);
      INSTANCE = this;
      this.addSetting(this.yThreshold);
      this.addSetting(this.autoReconnect);
      this.addSetting(this.delaySeconds);
   }

   public void onEnable() {
      this.isReconnecting = false;
      this.hasRelogged = false;
      this.reconnectTimeMs = 0L;
   }

   public void onDisable() {
      this.isReconnecting = false;
      this.hasRelogged = false;
      this.reconnectTimeMs = 0L;
   }

   public void onTick() {
      if (mc.field_1724 != null && mc.field_1687 != null) {
         if (mc.method_1558() != null) {
            this.lastServerInfo = mc.method_1558();
         }

         double playerY = mc.field_1724.method_23318();
         if (playerY > (double)(Integer)this.yThreshold.getValue() + (double)2.0F) {
            this.hasRelogged = false;
         }

         if (playerY <= (double)(Integer)this.yThreshold.getValue() && !this.hasRelogged && !this.isReconnecting) {
            this.hasRelogged = true;
            if ((Boolean)this.autoReconnect.getValue()) {
               this.isReconnecting = true;
               this.reconnectTimeMs = System.currentTimeMillis() + (long)(Integer)this.delaySeconds.getValue() * 1000L;
            }

            if (mc.method_1562() != null && mc.method_1562().method_48296() != null) {
               class_2535 var10000 = mc.method_1562().method_48296();
               String var10001 = String.format("%.1f", playerY);
               var10000.method_10747(class_2561.method_43470("[AutoRelog] Fell below Y: " + var10001 + " (Limit: " + String.valueOf(this.yThreshold.getValue()) + ")"));
            }
         }

      } else {
         if (this.isReconnecting && (Boolean)this.autoReconnect.getValue() && this.lastServerInfo != null && System.currentTimeMillis() >= this.reconnectTimeMs) {
            this.isReconnecting = false;
            class_412.method_36877(new class_500(new class_442()), mc, class_639.method_2950(this.lastServerInfo.field_3761), this.lastServerInfo, false, (class_9112)null);
         }

      }
   }
}
