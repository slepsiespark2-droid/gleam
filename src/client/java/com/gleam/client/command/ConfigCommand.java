package com.gleam.client.command;

import com.gleam.client.config.GleamConfig;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.class_2561;
import net.minecraft.class_7157;

@Environment(EnvType.CLIENT)
public class ConfigCommand {
   public static void register() {
      ClientCommandRegistrationCallback.EVENT.register(ConfigCommand::registerCommands);
   }

   private static void registerCommands(CommandDispatcher<FabricClientCommandSource> dispatcher, class_7157 ctx) {
      dispatcher.register((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)ClientCommandManager.literal("config").then(((LiteralArgumentBuilder)ClientCommandManager.literal("save").executes((c) -> {
         GleamConfig.SaveResult result = GleamConfig.save();
         return handleSaveResult((FabricClientCommandSource)c.getSource(), result, GleamConfig.getCurrentName());
      })).then(ClientCommandManager.argument("name", StringArgumentType.word()).executes((c) -> {
         String name = StringArgumentType.getString(c, "name");
         GleamConfig.SaveResult result = GleamConfig.save(name);
         return handleSaveResult((FabricClientCommandSource)c.getSource(), result, name);
      })))).then(ClientCommandManager.literal("load").then(ClientCommandManager.argument("name", StringArgumentType.word()).executes((c) -> {
         String name = StringArgumentType.getString(c, "name");
         GleamConfig.LoadResult result = GleamConfig.load(name);
         return handleLoadResult((FabricClientCommandSource)c.getSource(), result, name);
      })))).then(ClientCommandManager.literal("list").executes((c) -> {
         List<String> names = GleamConfig.listConfigs();
         if (names.isEmpty()) {
            send((FabricClientCommandSource)c.getSource(), "No configs saved yet. Use §e/config save <name>§r.");
         } else {
            FabricClientCommandSource var10000 = (FabricClientCommandSource)c.getSource();
            int var10001 = names.size();
            send(var10000, "Saved configs (" + var10001 + "): §e" + String.join("§r, §e", names) + "§r");
         }

         return 1;
      }))).then(ClientCommandManager.literal("current").executes((c) -> {
         send((FabricClientCommandSource)c.getSource(), "Active config: §e" + GleamConfig.getCurrentName() + "§r.");
         return 1;
      })));
   }

   private static int handleSaveResult(FabricClientCommandSource src, GleamConfig.SaveResult result, String name) {
      switch (result) {
         case OK -> send(src, "§aConfig saved as §e" + name + "§a.");
         case INVALID_NAME -> send(src, "§cInvalid name §e" + name + "§c. Use only letters, numbers, - and _.");
         case IO_ERROR -> send(src, "§cFailed to write config §e" + name + "§c. Check logs.");
      }

      return result == GleamConfig.SaveResult.OK ? 1 : 0;
   }

   private static int handleLoadResult(FabricClientCommandSource src, GleamConfig.LoadResult result, String name) {
      switch (result) {
         case OK -> send(src, "§aConfig §e" + name + "§a loaded successfully.");
         case INVALID_NAME -> send(src, "§cInvalid name §e" + name + "§c. Use only letters, numbers, - and _.");
         case NOT_FOUND -> send(src, "§cConfig §e" + name + "§c not found in gleam_configs/.");
         case CORRUPT -> send(src, "§cConfig §e" + name + "§c is corrupt or malformed. Check logs.");
         case IO_ERROR -> send(src, "§cFailed to read config §e" + name + "§c. Check logs.");
      }

      return result == GleamConfig.LoadResult.OK ? 1 : 0;
   }

   private static void send(FabricClientCommandSource src, String msg) {
      src.sendFeedback(class_2561.method_43470("§6[Gleam]§r " + msg));
   }
}
