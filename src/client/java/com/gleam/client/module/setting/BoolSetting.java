package com.gleam.client.module.setting;

import com.google.gson.JsonObject;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class BoolSetting extends Setting {
   private boolean value;

   public BoolSetting(String name, boolean value) {
      super(name);
      this.value = value;
   }

   public boolean get() {
      return this.value;
   }

   public void set(boolean value) {
      this.value = value;
   }

   public void write(JsonObject json) {
      json.addProperty(this.name(), this.value);
   }

   public void read(JsonObject json) {
      if (json.has(this.name())) {
         this.value = json.get(this.name()).getAsBoolean();
      }
   }
}
