package com.gleam.client.module;

import com.gleam.client.config.GleamConfig;
import com.gleam.client.module.impl.AimAssistModule;
import com.gleam.client.module.impl.FullbrightModule;
import com.gleam.client.module.impl.TriggerBotModule;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_310;

@Environment(EnvType.CLIENT)
public final class ModuleManager {
   private static final List<Module> MODULES = new ArrayList();

   private static Timer msTimer;

   private ModuleManager() {
   }

   /** Register every module here; this also hooks it into the config system. */
   public static void init() {
      register(new AimAssistModule());
      register(new TriggerBotModule());
      register(new FullbrightModule());
      startMsTimer();
   }

   /** 1 ms daemon timer, same approach as cyemer. An exception must not escape or the Timer dies. */
   private static void startMsTimer() {
      if (msTimer != null) {
         return;
      }
      msTimer = new Timer("Gleam-ms", true);
      msTimer.scheduleAtFixedRate(new TimerTask() {
         public void run() {
            try {
               for(Module m : MODULES) {
                  if (m.isEnabled()) {
                     m.onMs();
                  }
               }
            } catch (Throwable ignored) {
            }
         }
      }, 0L, 1L);
   }

   private static void register(Module module) {
      MODULES.add(module);
      GleamConfig.register(module.id(), module);
   }

   public static List<Module> all() {
      return Collections.unmodifiableList(MODULES);
   }

   public static void frame(class_310 mc) {
      if (mc.field_1724 == null || mc.field_1687 == null) {
         return;
      }
      for(Module m : MODULES) {
         if (m.isEnabled()) {
            m.onFrame(mc);
         }
      }
   }

   public static void tick(class_310 mc) {
      if (mc.field_1724 == null || mc.field_1687 == null) {
         return;
      }
      for(Module m : MODULES) {
         if (m.isEnabled()) {
            m.onTick(mc);
         }
      }
   }
}
