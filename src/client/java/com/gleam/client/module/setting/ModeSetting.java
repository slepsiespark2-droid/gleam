package com.gleam.client.module.setting;

import com.google.gson.JsonObject;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class ModeSetting extends Setting {
   private final String[] options;
   private int index;

   public ModeSetting(String name, String defaultOption, String... options) {
      super(name);
      this.options = options;
      this.index = 0;
      set(defaultOption);
   }

   public String[] options() {
      return this.options;
   }

   public String get() {
      return this.options[this.index];
   }

   public void set(String option) {
      for(int i = 0; i < this.options.length; ++i) {
         if (this.options[i].equalsIgnoreCase(option)) {
            this.index = i;
            return;
         }
      }
   }

   public void write(JsonObject json) {
      json.addProperty(this.name(), this.get());
   }

   public void read(JsonObject json) {
      if (json.has(this.name())) {
         set(json.get(this.name()).getAsString());
      }
   }
}
