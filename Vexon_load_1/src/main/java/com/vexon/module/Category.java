package com.vexon.module;

import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_2960;

public enum Category {
   COMBAT("Combat"),
   MISC("Misc"),
   RENDER("Render"),
   VISUALS("Visuals"),
   CLIENT("Client");

   private final String name;

   private Category(String name) {
      this.name = name;
   }

   public String getName() {
      return this.name;
   }

   public class_1799 getIcon() {
      class_1799 var10000;
      switch (this.ordinal()) {
         case 0 -> var10000 = new class_1799(class_1802.field_8301);
         case 1 -> var10000 = new class_1799(class_1802.field_17532);
         case 2 -> var10000 = new class_1799(class_1802.field_27070);
         case 3 -> var10000 = new class_1799(class_1802.field_8367);
         case 4 -> var10000 = new class_1799(class_1802.field_8705);
         default -> throw new MatchException((String)null, (Throwable)null);
      }

      return var10000;
   }

   public String getEmoji() {
      String var10000;
      switch (this.ordinal()) {
         case 0 -> var10000 = "⊚";
         case 1 -> var10000 = "⬢";
         case 2 -> var10000 = "⁞";
         case 3 -> var10000 = "❖";
         case 4 -> var10000 = ">_";
         default -> throw new MatchException((String)null, (Throwable)null);
      }

      return var10000;
   }

   public class_2960 getIconTexture() {
      class_2960 var10000;
      switch (this.ordinal()) {
         case 0 -> var10000 = class_2960.method_60655("vexon", "icons/combat.png");
         case 1 -> var10000 = class_2960.method_60655("vexon", "icons/misc.png");
         case 2 -> var10000 = class_2960.method_60655("vexon", "icons/render.png");
         case 3 -> var10000 = class_2960.method_60655("vexon", "icons/visuals.png");
         case 4 -> var10000 = class_2960.method_60655("vexon", "icons/client.png");
         default -> throw new MatchException((String)null, (Throwable)null);
      }

      return var10000;
   }

   // $FF: synthetic method
   private static Category[] $values() {
      return new Category[]{COMBAT, MISC, RENDER, VISUALS, CLIENT};
   }
}
