package com.gleam.client.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonSyntaxException;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Environment(EnvType.CLIENT)
public class GleamConfig {
   private static final Logger LOGGER = LoggerFactory.getLogger("GleamConfig");
   private static final Path CONFIG_DIR = FabricLoader.getInstance().getGameDir().resolve("gleam_configs");
   private static final Gson GSON = (new GsonBuilder()).setPrettyPrinting().create();
   private static final Map<String, ConfigSerializable> modules = new LinkedHashMap();
   private static String currentName = "default";

   public static void register(String key, ConfigSerializable module) {
      modules.put(key, module);
   }

   public static void loadDefault() {
      Path defaultFile = CONFIG_DIR.resolve("default.json");
      if (Files.exists(defaultFile, new LinkOption[0])) {
         LoadResult result = load("default");
         if (result == GleamConfig.LoadResult.OK) {
            LOGGER.info("[GleamConfig] Auto-loaded default config.");
         } else {
            LOGGER.warn("[GleamConfig] default.json exists but failed to load: {}", result);
         }
      }

   }

   public static SaveResult save() {
      return save(currentName);
   }

   public static SaveResult save(String name) {
      String sanitised = sanitiseName(name);
      if (sanitised == null) {
         LOGGER.warn("[GleamConfig] Rejected unsafe config name: {}", name);
         return GleamConfig.SaveResult.INVALID_NAME;
      } else {
         try {
            Files.createDirectories(CONFIG_DIR);
            Path file = CONFIG_DIR.resolve(sanitised + ".json");
            JsonObject root = new JsonObject();

            for(Map.Entry<String, ConfigSerializable> e : modules.entrySet()) {
               root.add((String)e.getKey(), ((ConfigSerializable)e.getValue()).toJson());
            }

            Writer w = Files.newBufferedWriter(file);

            try {
               GSON.toJson(root, w);
            } catch (Throwable var8) {
               if (w != null) {
                  try {
                     w.close();
                  } catch (Throwable var7) {
                     var8.addSuppressed(var7);
                  }
               }

               throw var8;
            }

            if (w != null) {
               w.close();
            }

            currentName = sanitised;
            LOGGER.info("[GleamConfig] Saved config '{}'.", sanitised);
            return GleamConfig.SaveResult.OK;
         } catch (IOException ex) {
            LOGGER.error("[GleamConfig] Failed to save config '{}': {}", sanitised, ex.getMessage());
            return GleamConfig.SaveResult.IO_ERROR;
         }
      }
   }

   public static LoadResult load(String name) {
      String sanitised = sanitiseName(name);
      if (sanitised == null) {
         LOGGER.warn("[GleamConfig] Rejected unsafe config name: {}", name);
         return GleamConfig.LoadResult.INVALID_NAME;
      } else {
         Path file = CONFIG_DIR.resolve(sanitised + ".json");
         if (!Files.exists(file, new LinkOption[0])) {
            return GleamConfig.LoadResult.NOT_FOUND;
         } else {
            try {
               Reader r = Files.newBufferedReader(file);

               LoadResult var14;
               label77: {
                  LoadResult var15;
                  try {
                     JsonElement parsed = JsonParser.parseReader(r);
                     if (!parsed.isJsonObject()) {
                        LOGGER.error("[GleamConfig] Config '{}' root is not a JSON object.", sanitised);
                        var14 = GleamConfig.LoadResult.CORRUPT;
                        break label77;
                     }

                     JsonObject root = parsed.getAsJsonObject();

                     for(Map.Entry<String, ConfigSerializable> e : modules.entrySet()) {
                        JsonElement section = root.get((String)e.getKey());
                        if (section != null && section.isJsonObject()) {
                           ((ConfigSerializable)e.getValue()).fromJson(section.getAsJsonObject());
                        }
                     }

                     currentName = sanitised;
                     LOGGER.info("[GleamConfig] Loaded config '{}'.", sanitised);
                     var15 = GleamConfig.LoadResult.OK;
                  } catch (Throwable var10) {
                     if (r != null) {
                        try {
                           r.close();
                        } catch (Throwable var9) {
                           var10.addSuppressed(var9);
                        }
                     }

                     throw var10;
                  }

                  if (r != null) {
                     r.close();
                  }

                  return var15;
               }

               if (r != null) {
                  r.close();
               }

               return var14;
            } catch (JsonSyntaxException ex) {
               LOGGER.error("[GleamConfig] Malformed JSON in config '{}': {}", sanitised, ex.getMessage());
               return GleamConfig.LoadResult.CORRUPT;
            } catch (IllegalStateException ex) {
               LOGGER.error("[GleamConfig] Unexpected structure in config '{}': {}", sanitised, ex.getMessage());
               return GleamConfig.LoadResult.CORRUPT;
            } catch (IOException ex) {
               LOGGER.error("[GleamConfig] IO error reading config '{}': {}", sanitised, ex.getMessage());
               return GleamConfig.LoadResult.IO_ERROR;
            }
         }
      }
   }

   public static List<String> listConfigs() {
      if (!Files.exists(CONFIG_DIR, new LinkOption[0])) {
         return Collections.emptyList();
      } else {
         List<String> names = new ArrayList();

         try {
            Stream<Path> stream = Files.list(CONFIG_DIR);

            try {
               stream.forEach((p) -> {
                  String fname = p.getFileName().toString();
                  if (fname.endsWith(".json")) {
                     names.add(fname.substring(0, fname.length() - 5));
                  }

               });
            } catch (Throwable var5) {
               if (stream != null) {
                  try {
                     stream.close();
                  } catch (Throwable var4) {
                     var5.addSuppressed(var4);
                  }
               }

               throw var5;
            }

            if (stream != null) {
               stream.close();
            }
         } catch (IOException ex) {
            LOGGER.error("[GleamConfig] Failed to list configs: {}", ex.getMessage());
         }

         Collections.sort(names);
         return names;
      }
   }

   public static DeleteResult delete(String name) {
      String sanitised = sanitiseName(name);
      if (sanitised == null) {
         LOGGER.warn("[GleamConfig] Rejected unsafe config name for delete: {}", name);
         return GleamConfig.DeleteResult.INVALID_NAME;
      } else {
         Path file = CONFIG_DIR.resolve(sanitised + ".json");
         if (!Files.exists(file, new LinkOption[0])) {
            return GleamConfig.DeleteResult.NOT_FOUND;
         } else {
            try {
               Files.delete(file);
               LOGGER.info("[GleamConfig] Deleted config '{}'.", sanitised);
               if (sanitised.equals(currentName)) {
                  currentName = "default";
               }

               return GleamConfig.DeleteResult.OK;
            } catch (IOException ex) {
               LOGGER.error("[GleamConfig] Failed to delete config '{}': {}", sanitised, ex.getMessage());
               return GleamConfig.DeleteResult.IO_ERROR;
            }
         }
      }
   }

   public static String getCurrentName() {
      return currentName;
   }

   private static String sanitiseName(String name) {
      if (name != null && !name.isEmpty() && name.length() <= 64) {
         return !name.matches("[a-zA-Z0-9_\\-]+") ? null : name;
      } else {
         return null;
      }
   }

   @Environment(EnvType.CLIENT)
   public static enum SaveResult {
      OK,
      INVALID_NAME,
      IO_ERROR;

      // $FF: synthetic method
      private static SaveResult[] $values() {
         return new SaveResult[]{OK, INVALID_NAME, IO_ERROR};
      }
   }

   @Environment(EnvType.CLIENT)
   public static enum LoadResult {
      OK,
      INVALID_NAME,
      NOT_FOUND,
      CORRUPT,
      IO_ERROR;

      // $FF: synthetic method
      private static LoadResult[] $values() {
         return new LoadResult[]{OK, INVALID_NAME, NOT_FOUND, CORRUPT, IO_ERROR};
      }
   }

   @Environment(EnvType.CLIENT)
   public static enum DeleteResult {
      OK,
      INVALID_NAME,
      NOT_FOUND,
      IO_ERROR;

      // $FF: synthetic method
      private static DeleteResult[] $values() {
         return new DeleteResult[]{OK, INVALID_NAME, NOT_FOUND, IO_ERROR};
      }
   }

   @Environment(EnvType.CLIENT)
   public interface ConfigSerializable {
      JsonObject toJson();

      void fromJson(JsonObject var1);
   }
}
