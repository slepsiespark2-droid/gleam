package com.gleam;

import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class GleamMod implements ModInitializer {
   public static final String MOD_ID = "gleam";
   public static final Logger LOGGER = LoggerFactory.getLogger("gleam");

   public void onInitialize() {
      LOGGER.info("[Gleam] Core initialized.");
   }
}
