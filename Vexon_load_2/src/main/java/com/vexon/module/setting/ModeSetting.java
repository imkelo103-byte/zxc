package com.vexon.module.setting;

import java.util.List;

public final class ModeSetting extends Setting<String> {
   private final List<String> modes;
   private final List<String> aliases;

   public ModeSetting(String name, String defaultMode, String... modes) {
      this(name, defaultMode, new String[0], modes);
   }

   public ModeSetting(String name, String defaultMode, String[] aliases, String... modes) {
      super(name, defaultMode);
      if (modes != null && modes.length != 0) {
         this.modes = List.of(modes);
         this.aliases = aliases == null ? List.of() : List.of(aliases);
         this.setValue(defaultMode);
      } else {
         throw new IllegalArgumentException("ModeSetting requires at least one mode");
      }
   }

   public List<String> getModes() {
      return this.modes;
   }

   public void cycleNext() {
      this.setValue(this.cycleBy(1));
   }

   public void cyclePrevious() {
      this.setValue(this.cycleBy(-1));
   }

   public boolean is(String mode) {
      return normalize(mode).equalsIgnoreCase((String)this.getValue());
   }

   public void setValue(String value) {
      String normalized = normalize(value);

      for(String mode : this.modes) {
         if (mode.equalsIgnoreCase(normalized)) {
            super.setValue(mode);
            return;
         }
      }

      super.setValue((String)this.modes.getFirst());
   }

   public boolean matchesName(String name) {
      if (super.matchesName(name)) {
         return true;
      } else {
         String normalized = normalize(name);

         for(String alias : this.aliases) {
            if (alias.equalsIgnoreCase(normalized)) {
               return true;
            }
         }

         return false;
      }
   }

   private String cycleBy(int direction) {
      if (this.modes.isEmpty()) {
         return "";
      } else {
         String current = (String)this.getValue();

         for(int index = 0; index < this.modes.size(); ++index) {
            if (((String)this.modes.get(index)).equalsIgnoreCase(current)) {
               int next = Math.floorMod(index + direction, this.modes.size());
               return (String)this.modes.get(next);
            }
         }

         return (String)this.modes.getFirst();
      }
   }

   private static String normalize(String value) {
      return value == null ? "" : value.trim();
   }
}
