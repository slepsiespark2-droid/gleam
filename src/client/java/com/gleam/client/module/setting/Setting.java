package com.gleam.client.module.setting;

import com.google.gson.JsonObject;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public abstract class Setting {
   private final String name;

   protected Setting(String name) {
      this.name = name;
   }

   public String name() {
      return this.name;
   }

   public abstract void write(JsonObject json);

   public abstract void read(JsonObject json);
}
