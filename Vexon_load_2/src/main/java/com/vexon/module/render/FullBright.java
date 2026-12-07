package com.vexon.module.render;

import com.vexon.module.Category;
import com.vexon.module.Module;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import net.minecraft.class_7172;

public final class FullBright extends Module {
   private double savedGamma = (double)1.0F;
   private boolean active = false;
   private static Field gammaValueField;

   public FullBright() {
      super("FullBright", Category.RENDER);
   }

   public void onEnable() {
      if (mc.field_1690 != null) {
         this.savedGamma = (Double)mc.field_1690.method_42473().method_41753();
         setGamma((double)10.0F);
         this.active = true;
      }
   }

   public void onDisable() {
      if (this.active) {
         setGamma(this.savedGamma);
         this.active = false;
      }
   }

   public void onTick() {
      if (this.active && mc.field_1690 != null) {
         try {
            if (Math.abs((Double)mc.field_1690.method_42473().method_41753() - (double)10.0F) > 1.0E-4) {
               setGamma((double)10.0F);
            }
         } catch (Exception var2) {
         }

      }
   }

   private static void setGamma(double gamma) {
      class_7172<Double> gammaOption = mc.field_1690.method_42473();
      Field valueField = gammaValueField;
      if (valueField == null) {
         valueField = findGammaValueField(gammaOption);
         gammaValueField = valueField;
      }

      if (valueField != null) {
         try {
            valueField.set(gammaOption, gamma);
            Double current = (Double)gammaOption.method_41753();
            if (current != null && Math.abs(current - gamma) <= 1.0E-4) {
               return;
            }
         } catch (Exception var6) {
            gammaValueField = null;
         }
      }

      try {
         gammaOption.method_41748(gamma);
      } catch (Exception var5) {
      }

   }

   private static Field findGammaValueField(class_7172<Double> gammaOption) {
      for(Field field : gammaOption.getClass().getDeclaredFields()) {
         if (!Modifier.isStatic(field.getModifiers()) && field.getType() == Double.TYPE) {
            field.setAccessible(true);
            return field;
         }
      }

      return null;
   }
}
