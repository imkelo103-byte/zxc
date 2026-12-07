package com.vexon.module;

public abstract class ActivatableModule extends Module {
   private int activationKey;
   public boolean wasActivationKeyPressed;

   public ActivatableModule(String name, Category category) {
      super(name, category);
   }

   public void onActivationKeyPressed() {
      this.toggle();
   }

   public int getActivationKey() {
      return this.activationKey;
   }

   public void setActivationKey(int activationKey) {
      this.activationKey = activationKey;
      ModuleManager.INSTANCE.saveConfig();
   }
}
