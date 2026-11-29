package com.gleam.client.keybind;

import com.gleam.client.gui.GleamClickGui;
import com.gleam.client.module.combat.AimAssistModule;
import com.gleam.client.module.combat.AutoCrystalModule;
import com.gleam.client.module.combat.BacktrackModule;
import com.gleam.client.module.combat.TriggerBotModule;
import com.gleam.client.module.movement.VelocityModule;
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
         AimAssistModule var10002 = AimAssistModule.getInstance();
         Objects.requireNonNull(var10002);
         Supplier var0 = var10002::isEnabled;
         AimAssistModule var10003 = AimAssistModule.getInstance();
         Objects.requireNonNull(var10003);
         registerToggle("Aim Assist", "key.gleam.toggle_aim_assist", var0, var10003::setEnabled);
         TriggerBotModule var1 = TriggerBotModule.getInstance();
         Objects.requireNonNull(var1);
         Supplier var2 = var1::isEnabled;
         TriggerBotModule var9 = TriggerBotModule.getInstance();
         Objects.requireNonNull(var9);
         registerToggle("TriggerBot", "key.gleam.toggle_triggerbot", var2, var9::setEnabled);
         VelocityModule var3 = VelocityModule.getInstance();
         Objects.requireNonNull(var3);
         Supplier var4 = var3::isEnabled;
         VelocityModule var10 = VelocityModule.getInstance();
         Objects.requireNonNull(var10);
         registerToggle("Velocity", "key.gleam.toggle_velocity", var4, var10::setEnabled);
         AutoCrystalModule var5 = AutoCrystalModule.getInstance();
         Objects.requireNonNull(var5);
         Supplier var6 = var5::isEnabled;
         AutoCrystalModule var11 = AutoCrystalModule.getInstance();
         Objects.requireNonNull(var11);
         registerToggle("AutoCrystal", "key.gleam.toggle_autocrystal", var6, var11::setEnabled);
         BacktrackModule var7 = BacktrackModule.getInstance();
         Objects.requireNonNull(var7);
         Supplier var8 = var7::isEnabled;
         BacktrackModule var12 = BacktrackModule.getInstance();
         Objects.requireNonNull(var12);
         registerToggle("Backtrack", "key.gleam.toggle_backtrack", var8, var12::setEnabled);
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
