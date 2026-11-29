package com.gleam.client.command;

import com.gleam.client.module.movement.VelocityModule;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.class_2561;

@Environment(EnvType.CLIENT)
public class VelocityCommand {
   public static void register() {
      ClientCommandRegistrationCallback.EVENT.register((ClientCommandRegistrationCallback)(dispatcher, registryAccess) -> registerCommands(dispatcher));
   }

   private static void registerCommands(CommandDispatcher<FabricClientCommandSource> d) {
      VelocityModule vel = VelocityModule.getInstance();
      d.register((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)ClientCommandManager.literal("velocity").then(ClientCommandManager.literal("on").executes((ctx) -> {
         vel.setEnabled(true);
         ((FabricClientCommandSource)ctx.getSource()).sendFeedback(class_2561.method_43470("§b[Velocity] §aEnabled."));
         return 1;
      }))).then(ClientCommandManager.literal("off").executes((ctx) -> {
         vel.setEnabled(false);
         ((FabricClientCommandSource)ctx.getSource()).sendFeedback(class_2561.method_43470("§b[Velocity] §cDisabled."));
         return 1;
      }))).then(ClientCommandManager.literal("toggle").executes((ctx) -> {
         vel.setEnabled(!vel.isEnabled());
         ((FabricClientCommandSource)ctx.getSource()).sendFeedback(class_2561.method_43470("§b[Velocity] " + (vel.isEnabled() ? "§aEnabled." : "§cDisabled.")));
         return 1;
      }))).then(ClientCommandManager.literal("mode").then(ClientCommandManager.argument("name", StringArgumentType.word()).executes((ctx) -> {
         String raw = StringArgumentType.getString(ctx, "name");
         VelocityModule.Mode parsed = parseMode(raw);
         if (parsed == null) {
            ((FabricClientCommandSource)ctx.getSource()).sendFeedback(class_2561.method_43470("§c[Velocity] Unknown mode '" + raw + "'. Valid: JumpReset"));
            return 0;
         } else {
            vel.setMode(parsed);
            ((FabricClientCommandSource)ctx.getSource()).sendFeedback(class_2561.method_43470("§b[Velocity] Mode set to §e" + parsed.name() + "§r."));
            return 1;
         }
      })))).then(ClientCommandManager.literal("status").executes((ctx) -> {
         ((FabricClientCommandSource)ctx.getSource()).sendFeedback(class_2561.method_43470(vel.statusString()));
         return 1;
      }))).executes((ctx) -> {
         ((FabricClientCommandSource)ctx.getSource()).sendFeedback(class_2561.method_43470(vel.statusString()));
         return 1;
      }));
   }

   private static VelocityModule.Mode parseMode(String s) {
      for(VelocityModule.Mode m : VelocityModule.Mode.values()) {
         if (m.name().equalsIgnoreCase(s)) {
            return m;
         }
      }

      return null;
   }
}
