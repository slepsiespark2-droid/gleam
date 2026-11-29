package com.gleam.client.gui;

import com.gleam.client.config.GleamConfig;
import com.gleam.client.keybind.GleamKeybindManager;
import com.gleam.client.module.combat.AimAssistModule;
import com.gleam.client.module.combat.AutoCrystalModule;
import com.gleam.client.module.combat.BacktrackModule;
import com.gleam.client.module.combat.TriggerBotModule;
import com.gleam.client.module.movement.VelocityModule;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2561;
import net.minecraft.class_304;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_3675;
import net.minecraft.class_437;
import net.minecraft.class_3675.class_307;

@Environment(EnvType.CLIENT)
public class GleamClickGui extends class_437 {
   private static final int PANEL_W = 370;
   private static final int PANEL_H = 255;
   private static final int SIDE_W = 100;
   private static final int CARD_H = 35;
   private static final int CARD_GAP = 8;
   private static final int SETTING_H = 23;
   private static final int SCROLL_SPEED = 25;
   private static final float SCROLL_SMOOTHING = 0.28F;
   private static final int C_SCREEN = 1711276032;
   private static final int C_PANEL = -14803165;
   private static final int C_SIDE = -13684426;
   private static final int C_CARD = -13684426;
   private static final int C_CARD_DARK = -14803165;
   private static final int C_LINE = -12302514;
   private static final int C_TEXT = -1;
   private static final int C_TEXT_DIM = -8354163;
   private static final int C_HOVER = 587202559;
   private static final int C_INPUT = -14803165;
   private static final int C_DANGER = -43691;
   private static final int C_ACCENT_DEFAULT = -7643914;
   private final EnumMap<ModernCategory, List<ModuleEntry>> modules = new EnumMap(ModernCategory.class);
   private final EnumMap<ModernCategory, Integer> scrolls = new EnumMap(ModernCategory.class);
   private final EnumMap<ModernCategory, Float> animatedScrolls = new EnumMap(ModernCategory.class);
   private final List<ClickRipple> ripples = new ArrayList();
   private ModernCategory currentCategory;
   private ModuleEntry selectedModule;
   private boolean firstOpen;
   private int panelX;
   private int panelY;
   private boolean draggingPanel;
   private double dragOffsetX;
   private double dragOffsetY;
   private SubRow.SliderSubRow activeSlider;
   private int activeSliderX;
   private int activeSliderW;
   private int guiScroll;
   private float animatedGuiScroll;
   private GleamKeybindManager.ManagedKeybind listeningKeybind;
   private String hexInput;
   private boolean hexInputFocused;
   private List<String> configList;
   private String configInputText;
   private boolean configInputFocus;
   private String configStatus;
   private long configStatusTime;

   public static GleamClickGui create() {
      return new GleamClickGui();
   }

   public GleamClickGui() {
      super(class_2561.method_43470("Gleam"));
      this.currentCategory = GleamClickGui.ModernCategory.COMBAT;
      this.selectedModule = null;
      this.firstOpen = true;
      this.draggingPanel = false;
      this.activeSlider = null;
      this.guiScroll = 0;
      this.animatedGuiScroll = 0.0F;
      this.listeningKeybind = null;
      this.hexInput = "8B5CF6";
      this.hexInputFocused = false;
      this.configList = new ArrayList();
      this.configInputText = "";
      this.configInputFocus = false;
      this.configStatus = "";
      this.configStatusTime = 0L;
   }

   protected void method_25426() {
      if (this.firstOpen) {
         this.panelX = this.field_22789 / 2 - 185;
         this.panelY = this.field_22790 / 2 - 127;
         this.firstOpen = false;
      }

      this.buildModules();
      this.configList = GleamConfig.listConfigs();
   }

   private void buildModules() {
      this.modules.clear();

      for(ModernCategory category : GleamClickGui.ModernCategory.values()) {
         this.modules.put(category, new ArrayList());
         this.scrolls.putIfAbsent(category, 0);
         this.animatedScrolls.putIfAbsent(category, 0.0F);
      }

      AimAssistModule aa = AimAssistModule.getInstance();
      TriggerBotModule tb = TriggerBotModule.getInstance();
      BacktrackModule bt = BacktrackModule.getInstance();
      VelocityModule vel = VelocityModule.getInstance();
      AutoCrystalModule ac = AutoCrystalModule.getInstance();
      Objects.requireNonNull(aa);
      Supplier var10003 = aa::isEnabled;
      Objects.requireNonNull(aa);
      ModuleEntry aaEntry = new ModuleEntry("Aim Assist", var10003, aa::setEnabled, "Aim assist combat module");
      Objects.requireNonNull(aa);
      Supplier var10002 = aa::getFov;
      Objects.requireNonNull(aa);
      aaEntry.addSlider("FOV", var10002, aa::setFov, 1.0F, 360.0F);
      Objects.requireNonNull(aa);
      var10002 = aa::getAimReach;
      Objects.requireNonNull(aa);
      aaEntry.addSlider("Reach", var10002, aa::setAimReach, 1.0F, 20.0F);
      Objects.requireNonNull(aa);
      var10002 = aa::isSmoothAim;
      Objects.requireNonNull(aa);
      aaEntry.addToggle("Smooth Aim", var10002, aa::setSmoothAim);
      Objects.requireNonNull(aa);
      var10002 = aa::getSpeedYaw;
      Objects.requireNonNull(aa);
      aaEntry.addSlider("Speed Yaw", var10002, aa::setSpeedYaw, 5.0F, 100.0F);
      Objects.requireNonNull(aa);
      var10002 = aa::getSpeedPitch;
      Objects.requireNonNull(aa);
      aaEntry.addSlider("Speed Pitch", var10002, aa::setSpeedPitch, 5.0F, 100.0F);
      Objects.requireNonNull(aa);
      var10002 = aa::isAimHorizontal;
      Objects.requireNonNull(aa);
      aaEntry.addToggle("Horizontal", var10002, aa::setAimHorizontal);
      Objects.requireNonNull(aa);
      var10002 = aa::isAimVertical;
      Objects.requireNonNull(aa);
      aaEntry.addToggle("Vertical", var10002, aa::setAimVertical);
      Objects.requireNonNull(aa);
      var10002 = aa::isTargetPlayers;
      Objects.requireNonNull(aa);
      aaEntry.addToggle("Target Players", var10002, aa::setTargetPlayers);
      Objects.requireNonNull(aa);
      var10002 = aa::isTargetMobs;
      Objects.requireNonNull(aa);
      aaEntry.addToggle("Target Mobs", var10002, aa::setTargetMobs);
      Objects.requireNonNull(aa);
      var10002 = aa::isTargetAnimals;
      Objects.requireNonNull(aa);
      aaEntry.addToggle("Target Animals", var10002, aa::setTargetAnimals);
      Objects.requireNonNull(aa);
      var10002 = aa::isPBot;
      Objects.requireNonNull(aa);
      aaEntry.addToggle("Filter Bots", var10002, aa::setPBot);
      Objects.requireNonNull(aa);
      var10002 = aa::isOnlyOnClick;
      Objects.requireNonNull(aa);
      aaEntry.addToggle("Only On Click", var10002, aa::setOnlyOnClick);
      Objects.requireNonNull(aa);
      var10002 = aa::isOnlyOnSword;
      Objects.requireNonNull(aa);
      aaEntry.addToggle("Only On Sword", var10002, aa::setOnlyOnSword);
      Objects.requireNonNull(aa);
      var10002 = aa::isIgnoreTeam;
      Objects.requireNonNull(aa);
      aaEntry.addToggle("Ignore Team", var10002, aa::setIgnoreTeam);
      ((List)this.modules.get(GleamClickGui.ModernCategory.COMBAT)).add(aaEntry);
      Objects.requireNonNull(tb);
      var10003 = tb::isEnabled;
      Objects.requireNonNull(tb);
      ModuleEntry tbEntry = new ModuleEntry("TriggerBot", var10003, tb::setEnabled, "Automatically attacks valid targets");
      tbEntry.addCycle("Target", new String[]{"All", "Player", "Mob", "Animal"}, () -> this.capitalize(tb.getTargetType().name().toLowerCase()), (v) -> tb.setTargetType(TriggerBotModule.TargetType.valueOf(v.toUpperCase())));
      tbEntry.addCycle("Mode", new String[]{"Normal", "Critical", "Sweep"}, () -> this.capitalize(tb.getAttackMode().name().toLowerCase()), (v) -> tb.setAttackMode(TriggerBotModule.AttackMode.valueOf(v.toUpperCase())));
      ((List)this.modules.get(GleamClickGui.ModernCategory.COMBAT)).add(tbEntry);
      Objects.requireNonNull(bt);
      var10003 = bt::isEnabled;
      Objects.requireNonNull(bt);
      ModuleEntry btEntry = new ModuleEntry("Backtrack", var10003, bt::setEnabled, "Latency/backtrack combat utility");
      btEntry.addCycle("Mode", new String[]{"Latency", "Smart"}, () -> this.capitalize(bt.getMode().name().toLowerCase()), (v) -> bt.setMode(BacktrackModule.Mode.valueOf(v.toUpperCase())));
      btEntry.addSlider("Latency", () -> (float)bt.getLatencyMs(), (v) -> bt.setLatencyMs(Math.round(v)), 0.0F, 500.0F);
      btEntry.addSlider("Smart Min", () -> (float)bt.getSmartMinMs(), (v) -> bt.setSmartMinMs(Math.round(v)), 0.0F, 500.0F);
      btEntry.addSlider("Smart Max", () -> (float)bt.getSmartMaxMs(), (v) -> bt.setSmartMaxMs(Math.round(v)), 0.0F, 500.0F);
      Objects.requireNonNull(bt);
      var10002 = bt::getRange;
      Objects.requireNonNull(bt);
      btEntry.addSlider("Range", var10002, bt::setRange, 1.0F, 12.0F);
      Objects.requireNonNull(bt);
      var10002 = bt::getSmartFov;
      Objects.requireNonNull(bt);
      btEntry.addSlider("Smart FOV", var10002, bt::setSmartFov, 1.0F, 120.0F);
      ((List)this.modules.get(GleamClickGui.ModernCategory.COMBAT)).add(btEntry);
      Objects.requireNonNull(vel);
      var10003 = vel::isEnabled;
      Objects.requireNonNull(vel);
      ModuleEntry velEntry = new ModuleEntry("Velocity", var10003, vel::setEnabled, "Movement velocity tweaks");
      velEntry.addCycle("Mode", new String[]{"Jump Reset"}, () -> this.capitalize(vel.getMode().name().toLowerCase().replace('_', ' ')), (v) -> vel.setMode(VelocityModule.Mode.valueOf(v.toUpperCase().replace(' ', '_'))));
      ((List)this.modules.get(GleamClickGui.ModernCategory.MOVEMENT)).add(velEntry);
      Objects.requireNonNull(ac);
      var10003 = ac::isEnabled;
      Objects.requireNonNull(ac);
      ModuleEntry acEntry = new ModuleEntry("AutoCrystal", var10003, ac::setEnabled, "Auto crystal/obsidian helper");
      acEntry.addSlider("Min CPS", () -> (float)ac.getMinCps(), (v) -> ac.setMinCps(Math.round(v)), 1.0F, 100.0F);
      acEntry.addSlider("Max CPS", () -> (float)ac.getMaxCps(), (v) -> ac.setMaxCps(Math.round(v)), 1.0F, 100.0F);
      Objects.requireNonNull(ac);
      var10002 = ac::isAutoObsidian;
      Objects.requireNonNull(ac);
      acEntry.addToggle("Auto Obsidian", var10002, ac::setAutoObsidian);
      Objects.requireNonNull(ac);
      var10002 = ac::isAutoCrystal;
      Objects.requireNonNull(ac);
      acEntry.addToggle("Auto Crystal", var10002, ac::setAutoCrystal);
      ((List)this.modules.get(GleamClickGui.ModernCategory.PLAYER)).add(acEntry);
   }

   public void method_25394(class_332 g, int mx, int my, float partialTick) {
      class_310 mc = class_310.method_1551();
      int accent = this.accentColor();
      int totalW = 370;
      g.method_25294(0, 0, this.field_22789, this.field_22790, 1711276032);
      this.fillRound(g, this.panelX, this.panelY, totalW, 255, 12, -14803165);
      this.fillRound(g, this.panelX, this.panelY, 100, 255, 12, -13684426);
      if (this.isHover((double)mx, (double)my, this.panelX, this.panelY, totalW, 20) || this.draggingPanel) {
         this.fillRound(g, this.panelX + 2, this.panelY + 2, totalW - 4, 18, 8, 419430399);
      }

      this.renderSidebar(g, mc, mx, my, accent);
      if (this.currentCategory == GleamClickGui.ModernCategory.GUI) {
         this.renderGuiPanel(g, mc, mx, my, accent);
      } else {
         this.renderModulesPanel(g, mc, mx, my, accent);
      }

      this.ripples.removeIf(ClickRipple::dead);

      for(ClickRipple ripple : this.ripples) {
         ripple.render(g);
      }

   }

   private void renderSidebar(class_332 g, class_310 mc, int mx, int my, int accent) {
      this.fillRound(g, this.panelX + 9, this.panelY + 6, 21, 21, 5, accent);
      this.drawCentered(g, mc, "G", this.panelX + 19, this.panelY + 13, -1);
      g.method_51433(mc.field_1772, "Gleam", this.panelX + 36, this.panelY + 12, -1, false);
      g.method_51433(mc.field_1772, "1.21", this.panelX + 69, this.panelY + 14, -8354163, false);
      g.method_25294(this.panelX + 10, this.panelY + 35, this.panelX + 90, this.panelY + 36, -12302514);
      int y = this.panelY + 50;

      for(ModernCategory category : GleamClickGui.ModernCategory.values()) {
         this.renderCategoryButton(g, mc, category, this.panelX + 8, y, mx, my, accent);
         y += 30;
      }

   }

   private void renderCategoryButton(class_332 g, class_310 mc, ModernCategory category, int x, int y, int mx, int my, int accent) {
      boolean selected = this.currentCategory == category;
      boolean hover = this.isHover((double)mx, (double)my, x, y - 3, 84, 20);
      int color = selected ? -1 : (hover ? -3158060 : -8354163);
      if (selected) {
         this.fillRound(g, x - 2, y - 5, 86, 23, 6, this.applyAlpha(accent, 95));
      }

      g.method_51433(mc.field_1772, category.icon, x + 4, y + 1, color, false);
      g.method_51433(mc.field_1772, category.display, x + 27, y + 1, color, false);
   }

   private void renderModulesPanel(class_332 g, class_310 mc, int mx, int my, int accent) {
      int x = this.panelX + 100 + 10;
      int y = this.panelY + 20;
      int w = 250;
      int viewBottom = this.panelY + 255 - 10;
      g.method_51433(mc.field_1772, this.currentCategory.display, x, this.panelY + 8, -1, false);
      int max = this.maxModuleScroll();
      int targetScroll = this.clampInt((Integer)this.scrolls.getOrDefault(this.currentCategory, 0), 0, max);
      this.scrolls.put(this.currentCategory, targetScroll);
      int visualScroll = Math.round(this.smoothScroll(this.currentCategory));
      List<ModuleEntry> list = (List)this.modules.get(this.currentCategory);
      int cursorY = y - visualScroll;
      g.method_44379(x, y, x + w, viewBottom);

      for(ModuleEntry entry : list) {
         if (cursorY + 35 >= y && cursorY <= viewBottom) {
            this.renderModuleCard(g, mc, entry, x, cursorY, w, mx, my, accent);
         }

         cursorY += 35;
         if (this.selectedModule == entry) {
            int settingsY = cursorY + 6;
            int settingsH = this.inlineSettingsHeight(entry);
            if (settingsY + settingsH >= y && settingsY <= viewBottom) {
               this.renderInlineSettings(g, mc, entry, x, settingsY, w, mx, my, accent, y, viewBottom);
            }

            cursorY += settingsH + 8;
         } else {
            cursorY += 8;
         }
      }

      g.method_44380();
      if (visualScroll > 0) {
         g.method_25296(x, y, x + w, y + 9, -870441181, 1974051);
      }

      if (visualScroll < max) {
         g.method_25296(x, viewBottom - 9, x + w, viewBottom, 1974051, -870441181);
      }

   }

   private void renderModuleCard(class_332 g, class_310 mc, ModuleEntry entry, int x, int y, int w, int mx, int my, int accent) {
      boolean enabled = (Boolean)entry.enabled.get();
      boolean hover = this.isHover((double)mx, (double)my, x, y, w, 35);
      boolean selected = this.selectedModule == entry;
      this.fillRound(g, x, y, w, 35, 5, -13684426);
      this.fillRound(g, x, y, 35, 35, 5, -12302514);
      this.fillRound(g, x + 10, y + 10, 15, 15, 8, -14803165);
      if (enabled) {
         this.fillRound(g, x, y, 35, 35, 5, accent);
         this.drawCentered(g, mc, "✓", x + 17, y + 13, -1);
      }

      g.method_51433(mc.field_1772, entry.name, x + 42, y + 7, -1, false);
      String desc = (String)this.listeningText(entry).orElse(hover ? entry.description : "Right click settings • Middle click bind");
      g.method_51433(mc.field_1772, desc, x + 42, y + 20, -8354163, false);
      this.fillRound(g, x + w - 15, y, 15, 35, 5, selected ? accent : -13684426);
      g.method_51433(mc.field_1772, "⋮", x + w - 10, y + 12, -1, false);
   }

   private Optional<String> listeningText(ModuleEntry entry) {
      Optional<GleamKeybindManager.ManagedKeybind> keybind = GleamKeybindManager.getKeybind(entry.name);
      return keybind.isPresent() && keybind.get() == this.listeningKeybind ? Optional.of("Press a key...") : keybind.map((kb) -> kb.mapping().method_1415() ? "Unbound" : "Bound: " + kb.keyName());
   }

   private void renderInlineSettings(class_332 g, class_310 mc, ModuleEntry entry, int x, int y, int w, int mx, int my, int accent, int clipTop, int clipBottom) {
      int h = this.inlineSettingsHeight(entry);
      this.fillRound(g, x + 7, y, w - 14, h, 9, -13684426);
      this.fillRound(g, x + 9, y + 2, w - 18, h - 4, 8, 1713250083);
      g.method_51433(mc.field_1772, "Settings", x + 17, y + 8, -1, false);
      g.method_51433(mc.field_1772, entry.name, x + w - mc.field_1772.method_1727(entry.name) - 18, y + 8, -8354163, false);
      g.method_25294(x + 17, y + 22, x + w - 17, y + 23, -12302514);
      int rowY = y + 29;

      for(SubRow sub : entry.subRows) {
         int rowH = this.settingHeight(sub);
         if (rowY + rowH >= clipTop && rowY <= clipBottom) {
            this.renderSetting(g, mc, sub, x + 17, rowY, w - 34, mx, my, accent);
         }

         rowY += rowH;
      }

   }

   private int inlineSettingsHeight(ModuleEntry entry) {
      int content = 36;

      for(SubRow row : entry.subRows) {
         content += this.settingHeight(row);
      }

      return Math.max(48, content + 5);
   }

   private void renderSetting(class_332 g, class_310 mc, SubRow sub, int x, int y, int w, int mx, int my, int accent) {
      boolean hover = this.isHover((double)mx, (double)my, x, y, w, this.settingHeight(sub) - 2);
      if (hover) {
         this.fillRound(g, x, y, w, this.settingHeight(sub) - 2, 5, 587202559);
      }

      if (sub instanceof SubRow.ToggleSubRow tr) {
         g.method_51433(mc.field_1772, tr.label, x + 5, y + 7, -1, false);
         this.renderPill(g, x + w - 25, y + 6, (Boolean)tr.getter.get(), accent);
      } else if (sub instanceof SubRow.SliderSubRow sr) {
         float val = (Float)sr.getter.get();
         String valStr = val == (float)((int)val) ? String.valueOf((int)val) : String.format("%.1f", val);
         g.method_51433(mc.field_1772, sr.label, x + 5, y + 2, -1, false);
         g.method_51433(mc.field_1772, valStr, x + w - mc.field_1772.method_1727(valStr) - 5, y + 2, -8354163, false);
         int tx = x + 5;
         int ty = y + 15;
         int tw = w - 10;
         this.fillRound(g, tx, ty, tw, 5, 2, -14803165);
         float pct = this.clamp((val - sr.min) / (sr.max - sr.min), 0.0F, 1.0F);
         this.fillRound(g, tx, ty, Math.max(4, (int)((float)tw * pct)), 5, 2, accent);
      } else if (sub instanceof SubRow.CycleSubRow cr) {
         g.method_51433(mc.field_1772, cr.label, x + 5, y + 7, -1, false);
         String cur = (String)cr.getter.get();
         int bw = Math.min(w - 45, mc.field_1772.method_1727(cur) + 12);
         this.fillRound(g, x + w - bw - 4, y + 5, bw, 12, 4, -14803165);
         this.drawCentered(g, mc, cur, x + w - bw / 2 - 4, y + 7, -8354163);
      }

   }

   private int settingHeight(SubRow sub) {
      return sub instanceof SubRow.SliderSubRow ? 28 : 23;
   }

   private void renderGuiPanel(class_332 g, class_310 mc, int mx, int my, int accent) {
      this.guiScroll = this.clampInt(this.guiScroll, 0, 70);
      int x = this.panelX + 100 + 10;
      int y = this.panelY + 20 - Math.round(this.smoothGuiScroll());
      int w = 250;
      g.method_51433(mc.field_1772, "GUI", x, this.panelY + 8, -1, false);
      g.method_51433(mc.field_1772, "Keybinds", x, y, -1, false);
      y += 13;

      for(GleamKeybindManager.ManagedKeybind kb : GleamKeybindManager.getKeybinds()) {
         if (y > this.panelY + 16 && y < this.panelY + 255 - 10) {
            boolean rowHover = this.isHover((double)mx, (double)my, x, y, w, 12);
            this.fillRound(g, x, y, w, 12, 4, rowHover ? 587202559 : -13684426);
            g.method_51433(mc.field_1772, kb.displayName(), x + 5, y + 3, -8354163, false);
            String key = kb == this.listeningKeybind ? "Press..." : kb.keyName();
            g.method_51433(mc.field_1772, key, x + w - mc.field_1772.method_1727(key) - 5, y + 3, kb == this.listeningKeybind ? accent : -8354163, false);
         }

         y += 14;
      }

      y += 4;
      g.method_51433(mc.field_1772, "Accent Color", x, y, -1, false);
      y += 13;
      int hexBorder = this.hexInputFocused ? accent : -12302514;
      this.fillRound(g, x, y, w - 28, 14, 5, hexBorder);
      this.fillRound(g, x + 1, y + 1, w - 30, 12, 4, -14803165);
      String var10002 = this.hexInput;
      g.method_51433(mc.field_1772, "#" + var10002 + (this.hexInputFocused ? "|" : ""), x + 5, y + 4, -1, false);
      this.fillRound(g, x + w - 22, y, 22, 14, 5, hexBorder);
      this.fillRound(g, x + w - 21, y + 1, 20, 12, 4, accent);
      y += 18;
      this.renderRainbowBar(g, x, y, w, 5);
      y += 14;
      g.method_51433(mc.field_1772, "Config Manager", x, y, -1, false);
      y += 13;
      this.fillRound(g, x, y, w, 14, 5, this.configInputFocus ? accent : -12302514);
      this.fillRound(g, x + 1, y + 1, w - 2, 12, 4, -14803165);
      String cfgDisp = this.configInputText.isEmpty() && !this.configInputFocus ? "config name..." : this.configInputText;
      g.method_51433(mc.field_1772, cfgDisp + (this.configInputFocus ? "|" : ""), x + 5, y + 4, this.configInputText.isEmpty() && !this.configInputFocus ? -8354163 : -1, false);
      y += 18;
      int btnW = (w - 6) / 2;
      this.fillRound(g, x, y, btnW, 14, 4, this.isHover((double)mx, (double)my, x, y, btnW, 14) ? this.applyAlpha(accent, 100) : -13684426);
      this.fillRound(g, x + btnW + 6, y, btnW, 14, 4, this.isHover((double)mx, (double)my, x + btnW + 6, y, btnW, 14) ? this.applyAlpha(accent, 100) : -13684426);
      this.drawCentered(g, mc, "Save", x + btnW / 2, y + 4, -1);
      this.drawCentered(g, mc, "Load", x + btnW + 6 + btnW / 2, y + 4, -1);
      y += 18;
      if (!this.configStatus.isEmpty() && System.currentTimeMillis() - this.configStatusTime < 2000L) {
         g.method_51433(mc.field_1772, this.configStatus, x + 3, y, accent, false);
      }

      y += 11;
      if (this.configList.isEmpty()) {
         g.method_51433(mc.field_1772, "No saved configs", x + 3, y, -8354163, false);
      } else {
         for(int i = 0; i < Math.min(this.configList.size(), 3); ++i) {
            String name = (String)this.configList.get(i);
            boolean current = name.equals(GleamConfig.getCurrentName());
            this.fillRound(g, x, y, w, 13, 4, -13684426);
            if (current) {
               g.method_25294(x, y + 2, x + 2, y + 11, accent);
            }

            g.method_51433(mc.field_1772, name, x + 6, y + 3, current ? -1 : -8354163, false);
            g.method_51433(mc.field_1772, "x", x + w - 11, y + 3, this.isHover((double)mx, (double)my, x + w - 16, y, 16, 13) ? -43691 : -8354163, false);
            y += 15;
         }
      }

   }

   public boolean method_25402(double mx, double my, int button) {
      if (this.listeningKeybind != null) {
         this.finishKeybindListening(class_307.field_1672.method_1447(button));
         return true;
      } else {
         this.ripples.add(new ClickRipple((int)mx, (int)my));
         this.hexInputFocused = false;
         this.configInputFocus = false;
         int totalW = 370;
         if (button == 0 && this.isHover(mx, my, this.panelX, this.panelY, totalW, 20)) {
            this.draggingPanel = true;
            this.dragOffsetX = mx - (double)this.panelX;
            this.dragOffsetY = my - (double)this.panelY;
            return true;
         } else {
            int cy = this.panelY + 50;

            for(ModernCategory category : GleamClickGui.ModernCategory.values()) {
               if (button == 0 && this.isHover(mx, my, this.panelX + 6, cy - 5, 88, 23)) {
                  this.currentCategory = category;
                  this.selectedModule = null;
                  return true;
               }

               cy += 30;
            }

            if (this.currentCategory == GleamClickGui.ModernCategory.GUI) {
               return this.handleGuiClick(mx, my, button);
            } else if (this.selectedModule != null && this.handleSettingsClick(mx, my, button)) {
               return true;
            } else {
               int x = this.panelX + 100 + 10;
               int y = this.panelY + 20;
               int w = 250;
               if (!this.isHover(mx, my, x, y, w, 225)) {
                  return super.method_25402(mx, my, button);
               } else {
                  int cursorY = y - Math.round((Float)this.animatedScrolls.getOrDefault(this.currentCategory, (float)(Integer)this.scrolls.getOrDefault(this.currentCategory, 0)));

                  for(ModuleEntry entry : (List)this.modules.get(this.currentCategory)) {
                     if (this.isHover(mx, my, x, cursorY, w, 35)) {
                        if (button == 0) {
                           entry.setEnabled.accept(!(Boolean)entry.enabled.get());
                        } else if (button == 1) {
                           this.selectedModule = this.selectedModule == entry ? null : entry;
                           this.scrolls.put(this.currentCategory, this.clampInt((Integer)this.scrolls.getOrDefault(this.currentCategory, 0), 0, this.maxModuleScroll()));
                        } else if (button == 2) {
                           this.startKeybindListening(entry);
                        }

                        return true;
                     }

                     cursorY += 35;
                     cursorY += this.selectedModule == entry ? this.inlineSettingsHeight(entry) + 8 : 8;
                  }

                  return super.method_25402(mx, my, button);
               }
            }
         }
      }
   }

   private boolean handleSettingsClick(double mx, double my, int button) {
      if (this.selectedModule == null) {
         return false;
      } else {
         int x = this.panelX + 100 + 10;
         int y = this.panelY + 20;
         int w = 250;
         if (!this.isHover(mx, my, x, y, w, 225)) {
            return false;
         } else {
            int cursorY = y - Math.round((Float)this.animatedScrolls.getOrDefault(this.currentCategory, (float)(Integer)this.scrolls.getOrDefault(this.currentCategory, 0)));

            for(ModuleEntry entry : (List)this.modules.get(this.currentCategory)) {
               cursorY += 35;
               if (this.selectedModule == entry) {
                  int boxY = cursorY + 6;
                  int boxH = this.inlineSettingsHeight(entry);
                  if (!this.isHover(mx, my, x + 7, boxY, w - 14, boxH)) {
                     return false;
                  }

                  int rowY = boxY + 29;

                  for(SubRow sub : entry.subRows) {
                     int rowH = this.settingHeight(sub);
                     if (this.isHover(mx, my, x + 17, rowY, w - 34, rowH)) {
                        this.handleSubRowClick(sub, mx, x + 17, rowY, w - 34);
                        return true;
                     }

                     rowY += rowH;
                  }

                  return true;
               }

               cursorY += this.selectedModule == entry ? this.inlineSettingsHeight(entry) + 8 : 8;
            }

            return false;
         }
      }
   }

   private boolean handleGuiClick(double mx, double my, int button) {
      int x = this.panelX + 100 + 10;
      int y = this.panelY + 20 - Math.round(this.animatedGuiScroll);
      int w = 250;
      y += 13;

      for(GleamKeybindManager.ManagedKeybind kb : GleamKeybindManager.getKeybinds()) {
         if (this.isHover(mx, my, x, y, w, 12) && (button == 0 || button == 2)) {
            this.listeningKeybind = kb;
            return true;
         }

         y += 14;
      }

      y += 17;
      if (this.isHover(mx, my, x, y, w - 28, 14)) {
         this.hexInputFocused = true;
         return true;
      } else {
         y += 32;
         y += 13;
         if (this.isHover(mx, my, x, y, w, 14)) {
            this.configInputFocus = true;
            return true;
         } else {
            y += 18;
            int btnW = (w - 6) / 2;
            if (this.isHover(mx, my, x, y, btnW, 14)) {
               String name = this.configInputText.isEmpty() ? GleamConfig.getCurrentName() : this.configInputText;
               GleamConfig.SaveResult r = GleamConfig.save(name);
               this.configStatus = r == GleamConfig.SaveResult.OK ? "Saved: " + name : "Save failed!";
               this.configStatusTime = System.currentTimeMillis();
               this.configList = GleamConfig.listConfigs();
               return true;
            } else if (this.isHover(mx, my, x + btnW + 6, y, btnW, 14)) {
               String name = this.configInputText.isEmpty() ? GleamConfig.getCurrentName() : this.configInputText;
               GleamConfig.LoadResult r = GleamConfig.load(name);
               this.configStatus = r == GleamConfig.LoadResult.OK ? "Loaded: " + name : "Load failed!";
               this.configStatusTime = System.currentTimeMillis();
               return true;
            } else {
               y += 29;

               for(int i = 0; i < Math.min(this.configList.size(), 3); ++i) {
                  if (this.isHover(mx, my, x, y, w, 13)) {
                     String name = (String)this.configList.get(i);
                     if (this.isHover(mx, my, x + w - 16, y, 16, 13)) {
                        GleamConfig.delete(name);
                        this.configList = GleamConfig.listConfigs();
                        if (this.configInputText.equals(name)) {
                           this.configInputText = "";
                        }

                        this.configStatus = "Deleted: " + name;
                        this.configStatusTime = System.currentTimeMillis();
                     } else {
                        this.configInputText = name;
                     }

                     return true;
                  }

                  y += 15;
               }

               return true;
            }
         }
      }
   }

   private void handleSubRowClick(SubRow sub, double mx, int x, int y, int w) {
      if (sub instanceof SubRow.ToggleSubRow tr) {
         tr.setter.accept(!(Boolean)tr.getter.get());
      } else if (sub instanceof SubRow.SliderSubRow sr) {
         int tx = x + 5;
         int tw = w - 10;
         float pct = this.clamp(((float)mx - (float)tx) / (float)tw, 0.0F, 1.0F);
         sr.setter.accept(this.roundVal(sr.min + pct * (sr.max - sr.min)));
         this.activeSlider = sr;
         this.activeSliderX = tx;
         this.activeSliderW = tw;
      } else if (sub instanceof SubRow.CycleSubRow cr) {
         String cur = (String)cr.getter.get();

         for(int i = 0; i < cr.options.length; ++i) {
            if (cr.options[i].equals(cur)) {
               cr.setter.accept(cr.options[(i + 1) % cr.options.length]);
               return;
            }
         }

         cr.setter.accept(cr.options[0]);
      }

   }

   public boolean method_25403(double mx, double my, int button, double dx, double dy) {
      if (button == 0 && this.draggingPanel) {
         this.panelX = (int)(mx - this.dragOffsetX);
         this.panelY = (int)(my - this.dragOffsetY);
         return true;
      } else if (button == 0 && this.activeSlider != null) {
         float pct = this.clamp(((float)mx - (float)this.activeSliderX) / (float)this.activeSliderW, 0.0F, 1.0F);
         this.activeSlider.setter.accept(this.roundVal(this.activeSlider.min + pct * (this.activeSlider.max - this.activeSlider.min)));
         return true;
      } else {
         return super.method_25403(mx, my, button, dx, dy);
      }
   }

   public boolean method_25406(double mx, double my, int button) {
      if (button == 0) {
         this.draggingPanel = false;
         this.activeSlider = null;
      }

      return super.method_25406(mx, my, button);
   }

   public boolean method_25401(double mx, double my, double scrollX, double scrollY) {
      int delta = (int)(-scrollY * (double)25.0F);
      if (this.currentCategory == GleamClickGui.ModernCategory.GUI && this.isHover(mx, my, this.panelX + 100, this.panelY, 270, 255)) {
         this.guiScroll = this.clampInt(this.guiScroll + delta, 0, 70);
         return true;
      } else if (this.currentCategory != GleamClickGui.ModernCategory.GUI && this.isHover(mx, my, this.panelX + 100, this.panelY, 270, 255)) {
         int cur = (Integer)this.scrolls.getOrDefault(this.currentCategory, 0);
         this.scrolls.put(this.currentCategory, this.clampInt(cur + delta, 0, this.maxModuleScroll()));
         return true;
      } else {
         return super.method_25401(mx, my, scrollX, scrollY);
      }
   }

   public boolean method_25404(int keyCode, int scanCode, int modifiers) {
      if (this.listeningKeybind != null) {
         if (keyCode == 256) {
            this.listeningKeybind = null;
            return true;
         } else {
            if (keyCode != 259 && keyCode != 261) {
               this.finishKeybindListening(class_3675.method_15985(keyCode, scanCode));
            } else {
               this.finishKeybindListening(class_3675.field_16237);
            }

            return true;
         }
      } else {
         if (this.hexInputFocused) {
            if (keyCode == 259 && !this.hexInput.isEmpty()) {
               this.hexInput = this.hexInput.substring(0, this.hexInput.length() - 1);
               return true;
            }

            if (keyCode == 256 || keyCode == 257) {
               this.hexInputFocused = false;
               return true;
            }
         }

         if (this.configInputFocus) {
            if (keyCode == 259 && !this.configInputText.isEmpty()) {
               this.configInputText = this.configInputText.substring(0, this.configInputText.length() - 1);
               return true;
            }

            if (keyCode == 256 || keyCode == 257) {
               this.configInputFocus = false;
               return true;
            }
         }

         return super.method_25404(keyCode, scanCode, modifiers);
      }
   }

   public boolean method_25400(char c, int modifiers) {
      if (this.hexInputFocused && this.hexInput.length() < 6 && "0123456789abcdefABCDEF".indexOf(c) >= 0) {
         this.hexInput = this.hexInput + c;
         return true;
      } else if (!this.configInputFocus || this.configInputText.length() >= 32 || !Character.isLetterOrDigit(c) && c != '-' && c != '_') {
         return super.method_25400(c, modifiers);
      } else {
         this.configInputText = this.configInputText + c;
         return true;
      }
   }

   private void startKeybindListening(ModuleEntry entry) {
      GleamKeybindManager.getKeybind(entry.name).ifPresent((kb) -> {
         this.listeningKeybind = kb;
         this.hexInputFocused = false;
         this.configInputFocus = false;
      });
   }

   private void finishKeybindListening(class_3675.class_306 key) {
      this.listeningKeybind.mapping().method_1422(key);
      class_304.method_1426();
      class_310.method_1551().field_1690.method_1640();
      this.listeningKeybind = null;
   }

   private int maxModuleScroll() {
      List<ModuleEntry> list = (List)this.modules.get(this.currentCategory);
      int content = 0;
      if (list != null) {
         for(ModuleEntry entry : list) {
            content += 35;
            content += this.selectedModule == entry ? this.inlineSettingsHeight(entry) + 8 : 8;
         }
      }

      int viewport = 225;
      return Math.max(0, content - viewport);
   }

   private float smoothScroll(ModernCategory category) {
      float target = (float)(Integer)this.scrolls.getOrDefault(category, 0);
      float current = (Float)this.animatedScrolls.getOrDefault(category, target);
      float next = current + (target - current) * 0.28F;
      if (Math.abs(target - next) < 0.35F) {
         next = target;
      }

      this.animatedScrolls.put(category, next);
      return next;
   }

   private float smoothGuiScroll() {
      this.animatedGuiScroll += ((float)this.guiScroll - this.animatedGuiScroll) * 0.28F;
      if (Math.abs((float)this.guiScroll - this.animatedGuiScroll) < 0.35F) {
         this.animatedGuiScroll = (float)this.guiScroll;
      }

      return this.animatedGuiScroll;
   }

   private void renderPill(class_332 g, int x, int y, boolean on, int accent) {
      this.fillRound(g, x, y, 24, 10, 5, on ? accent : -12302514);
      this.fillRound(g, on ? x + 15 : x + 1, y + 1, 8, 8, 4, -1);
   }

   private void renderRainbowBar(class_332 g, int x, int y, int w, int h) {
      int[] stops = new int[]{-43691, -171, -11141291, -11141121, -11184641, -43521};
      this.fillRound(g, x, y, w, h, Math.max(2, h / 2), -14803165);

      for(int i = 1; i < w - 1; ++i) {
         g.method_25294(x + i, y + 1, x + i + 1, y + h - 1, stops[i * stops.length / Math.max(1, w)]);
      }

   }

   private void fillRound(class_332 g, int x, int y, int w, int h, int r, int color) {
      if (w > 0 && h > 0) {
         r = Math.max(0, Math.min(r, Math.min(w, h) / 2));
         if (r == 0) {
            g.method_25294(x, y, x + w, y + h, color);
         } else {
            g.method_25294(x + r, y, x + w - r, y + h, color);
            g.method_25294(x, y + r, x + w, y + h - r, color);
            int baseAlpha = color >>> 24 & 255;

            for(int row = 0; row < r; ++row) {
               double dy = (double)(r - row) - (double)0.5F;
               double dx = Math.sqrt(Math.max((double)0.0F, (double)(r * r) - dy * dy));
               int full = (int)Math.floor(dx);
               int inset = Math.max(0, r - full);
               g.method_25294(x + inset, y + row, x + r, y + row + 1, color);
               g.method_25294(x + w - r, y + row, x + w - inset, y + row + 1, color);
               g.method_25294(x + inset, y + h - row - 1, x + r, y + h - row, color);
               g.method_25294(x + w - r, y + h - row - 1, x + w - inset, y + h - row, color);
               int edgeInset = inset - 1;
               if (edgeInset >= 0) {
                  int edgeAlpha = (int)((double)baseAlpha * Math.min((double)1.0F, Math.max((double)0.0F, dx - (double)full)));
                  if (edgeAlpha > 0) {
                     int edgeColor = this.applyAlpha(color, edgeAlpha);
                     g.method_25294(x + edgeInset, y + row, x + edgeInset + 1, y + row + 1, edgeColor);
                     g.method_25294(x + w - edgeInset - 1, y + row, x + w - edgeInset, y + row + 1, edgeColor);
                     g.method_25294(x + edgeInset, y + h - row - 1, x + edgeInset + 1, y + h - row, edgeColor);
                     g.method_25294(x + w - edgeInset - 1, y + h - row - 1, x + w - edgeInset, y + h - row, edgeColor);
                  }
               }
            }

         }
      }
   }

   private void drawCentered(class_332 g, class_310 mc, String text, int centerX, int y, int color) {
      g.method_51433(mc.field_1772, text, centerX - mc.field_1772.method_1727(text) / 2, y, color, false);
   }

   private int accentColor() {
      return this.hexToArgb(this.hexInput);
   }

   private int hexToArgb(String hex) {
      try {
         String h = hex.replaceAll("[^0-9a-fA-F]", "");
         if (h.length() == 6) {
            return -16777216 | Integer.parseInt(h, 16);
         }

         if (h.length() == 8) {
            return (int)Long.parseLong(h, 16);
         }
      } catch (NumberFormatException var3) {
      }

      return -7643914;
   }

   private int applyAlpha(int color, int alpha) {
      return alpha << 24 | color & 16777215;
   }

   private boolean isHover(double mx, double my, int x, int y, int w, int h) {
      return mx >= (double)x && mx <= (double)(x + w) && my >= (double)y && my <= (double)(y + h);
   }

   private float clamp(float v, float min, float max) {
      return Math.max(min, Math.min(max, v));
   }

   private int clampInt(int v, int min, int max) {
      return Math.max(min, Math.min(max, v));
   }

   private float roundVal(float v) {
      return (float)Math.round(v * 10.0F) / 10.0F;
   }

   private String capitalize(String s) {
      return s.isEmpty() ? s : Character.toUpperCase(s.charAt(0)) + s.substring(1);
   }

   public boolean method_25421() {
      return false;
   }

   @Environment(EnvType.CLIENT)
   private static enum ModernCategory {
      COMBAT("Combat", "⚔"),
      MOVEMENT("Movement", "⚡"),
      PLAYER("Player", "◆"),
      GUI("GUI", "☰");

      final String display;
      final String icon;

      private ModernCategory(String display, String icon) {
         this.display = display;
         this.icon = icon;
      }

      // $FF: synthetic method
      private static ModernCategory[] $values() {
         return new ModernCategory[]{COMBAT, MOVEMENT, PLAYER, GUI};
      }
   }

   @Environment(EnvType.CLIENT)
   static class ModuleEntry {
      final String name;
      final Supplier<Boolean> enabled;
      final Consumer<Boolean> setEnabled;
      final String description;
      final List<SubRow> subRows = new ArrayList();

      ModuleEntry(String name, Supplier<Boolean> enabled, Consumer<Boolean> setEnabled, String description) {
         this.name = name;
         this.enabled = enabled;
         this.setEnabled = setEnabled;
         this.description = description;
      }

      void addToggle(String label, Supplier<Boolean> g, Consumer<Boolean> s) {
         this.subRows.add(new SubRow.ToggleSubRow(label, g, s));
      }

      void addSlider(String label, Supplier<Float> g, Consumer<Float> s, float min, float max) {
         this.subRows.add(new SubRow.SliderSubRow(label, g, s, min, max));
      }

      void addCycle(String label, String[] options, Supplier<String> g, Consumer<String> s) {
         this.subRows.add(new SubRow.CycleSubRow(label, options, g, s));
      }
   }

   @Environment(EnvType.CLIENT)
   private static class ClickRipple {
      final int x;
      final int y;
      final long start = System.currentTimeMillis();

      ClickRipple(int x, int y) {
         this.x = x;
         this.y = y;
      }

      boolean dead() {
         return System.currentTimeMillis() - this.start > 450L;
      }

      void render(class_332 g) {
         float t = Math.min(1.0F, (float)(System.currentTimeMillis() - this.start) / 450.0F);
         int radius = 2 + (int)(10.0F * t);
         int alpha = (int)(70.0F * (1.0F - t));
         int color = alpha << 24 | 16777215;
         g.method_25294(this.x - radius, this.y, this.x + radius, this.y + 1, color);
         g.method_25294(this.x, this.y - radius, this.x + 1, this.y + radius, color);
      }
   }

   @Environment(EnvType.CLIENT)
   sealed interface SubRow {
      @Environment(EnvType.CLIENT)
      public static record ToggleSubRow(String label, Supplier<Boolean> getter, Consumer<Boolean> setter) implements SubRow {
      }

      @Environment(EnvType.CLIENT)
      public static record SliderSubRow(String label, Supplier<Float> getter, Consumer<Float> setter, float min, float max) implements SubRow {
      }

      @Environment(EnvType.CLIENT)
      public static record CycleSubRow(String label, String[] options, Supplier<String> getter, Consumer<String> setter) implements SubRow {
      }
   }
}
