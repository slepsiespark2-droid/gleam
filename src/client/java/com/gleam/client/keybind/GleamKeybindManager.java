package com.gleam.client.keybind;

import com.gleam.client.gui.GleamClickGui;
import com.gleam.client.module.Module;
import com.gleam.client.module.ModuleManager;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.class_304;
import net.minecraft.class_310;
import net.minecraft.class_3675.class_307;

@Environment(EnvType.CLIENT)
public final class GleamKeybindManager {
   private static final String CATEGORY = "key.categories.gleam";
   private static final List<ManagedKeybind> KEYBINDS = new ArrayList();
   private static boolean initialized = false;

   private GleamKeybindManager() {
   }

   public static void initialize() {
      if (!initialized) {
         initialized = true;
         register("Open GUI", "key.gleam.open_gui", 344, GleamKeybindManager::openClickGui);
         register("Friend (TriggerBot)", "key.gleam.toggle_friend", 71, () -> {
            if (class_310.method_1551().field_1755 == null) {
               com.gleam.client.friend.FriendHelper.toggleTargetedPlayer();
            }
         });
         for(Module module : ModuleManager.all()) {
            registerToggle(module.name(), "key.gleam.toggle_" + module.id(), module::isEnabled, module::setEnabled);
         }
      }
   }

   public static void onEndTick(class_310 mc) {
      if (initialized) {
         for(ManagedKeybind keybind : KEYBINDS) {
            while(keybind.mapping.method_1436()) {
               keybind.onPress.run();
            }
         }

      }
   }

   public static List<ManagedKeybind> getKeybinds() {
      return Collections.unmodifiableList(KEYBINDS);
   }

   public static Optional<ManagedKeybind> getKeybind(String displayName) {
      return KEYBINDS.stream().filter((keybind) -> keybind.displayName().equals(displayName)).findFirst();
   }

   private static void registerToggle(String displayName, String translationKey, Supplier<Boolean> getter, Consumer<Boolean> setter) {
      register(displayName, translationKey, -1, () -> {
         class_310 mc = class_310.method_1551();
         if (mc.field_1755 == null) {
            setter.accept(!(Boolean)getter.get());
         }
      });
   }

   private static void register(String displayName, String translationKey, int defaultKey, Runnable onPress) {
      class_304 mapping = KeyBindingHelper.registerKeyBinding(new class_304(translationKey, class_307.field_1668, defaultKey, "key.categories.gleam"));
      KEYBINDS.add(new ManagedKeybind(displayName, mapping, onPress));
   }

   private static void openClickGui() {
      class_310 mc = class_310.method_1551();
      if (mc.field_1755 == null) {
         mc.method_1507(GleamClickGui.create());
      }

   }

   @Environment(EnvType.CLIENT)
   public static record ManagedKeybind(String displayName, class_304 mapping, Runnable onPress) {
      public String keyName() {
         return this.mapping.method_16007().getString();
      }
   }
}
