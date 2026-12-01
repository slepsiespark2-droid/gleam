package com.gleam.client.module;

import com.gleam.client.config.GleamConfig;
import com.gleam.client.module.setting.Setting;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_310;

/** Base class for modules. Settings added with add(...) appear in the ClickGUI and are saved in configs. */
@Environment(EnvType.CLIENT)
public abstract class Module implements GleamConfig.ConfigSerializable {
   private final String id;
   private final String name;
   private final String description;
   private final ModuleCategory category;
   private final List<Setting> settings = new ArrayList();
   private boolean enabled;

   protected Module(String id, String name, String description, ModuleCategory category) {
      this.id = id;
      this.name = name;
      this.description = description;
      this.category = category;
   }

   protected <T extends Setting> T add(T setting) {
      this.settings.add(setting);
      return setting;
   }

   public String id() {
      return this.id;
   }

   public String name() {
      return this.name;
   }

   public String description() {
      return this.description;
   }

   public ModuleCategory category() {
      return this.category;
   }

   public List<Setting> settings() {
      return Collections.unmodifiableList(this.settings);
   }

   public boolean isEnabled() {
      return this.enabled;
   }

   public void setEnabled(boolean enabled) {
      if (this.enabled != enabled) {
         this.enabled = enabled;
         class_310 mc = class_310.method_1551();
         if (enabled) {
            this.onEnable(mc);
         } else {
            this.onDisable(mc);
         }
      }
   }

   protected void onEnable(class_310 mc) {
   }

   protected void onDisable(class_310 mc) {
   }

   /** Runs every client tick (in a world) while enabled. */
   public void onTick(class_310 mc) {
   }

   /** Runs every rendered frame (main thread) while enabled and in a world; lower latency than onTick. */
   public void onFrame(class_310 mc) {
   }

   /** Runs about every 1 ms on a background timer thread (like cyemer's onMs). Keep it light; do not touch GUI state. */
   public void onMs() {
   }

   public JsonObject toJson() {
      JsonObject json = new JsonObject();
      json.addProperty("enabled", this.enabled);
      for(Setting s : this.settings) {
         s.write(json);
      }
      return json;
   }

   public void fromJson(JsonObject json) {
      if (json.has("enabled")) {
         this.setEnabled(json.get("enabled").getAsBoolean());
      }
      for(Setting s : this.settings) {
         s.read(json);
      }
   }
}
