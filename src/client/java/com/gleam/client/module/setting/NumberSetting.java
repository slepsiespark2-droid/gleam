package com.gleam.client.module.setting;

import com.google.gson.JsonObject;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class NumberSetting extends Setting {
   private final float min;
   private final float max;
   private float value;

   public NumberSetting(String name, float value, float min, float max) {
      super(name);
      this.min = min;
      this.max = max;
      this.value = clamp(value);
   }

   private float clamp(float v) {
      return Math.max(this.min, Math.min(this.max, v));
   }

   public float get() {
      return this.value;
   }

   public void set(float value) {
      this.value = clamp(value);
   }

   public float min() {
      return this.min;
   }

   public float max() {
      return this.max;
   }

   public void write(JsonObject json) {
      json.addProperty(this.name(), this.value);
   }

   public void read(JsonObject json) {
      if (json.has(this.name())) {
         this.value = clamp(json.get(this.name()).getAsFloat());
      }
   }
}
