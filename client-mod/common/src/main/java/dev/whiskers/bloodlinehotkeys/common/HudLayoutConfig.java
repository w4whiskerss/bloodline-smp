package dev.whiskers.bloodlinehotkeys.common;

import java.nio.file.Path;
import java.util.Properties;

public final class HudLayoutConfig {
   public final Path path;
   public final SlotLayout[] slots = new SlotLayout[]{new SlotLayout(), new SlotLayout(), new SlotLayout(), new SlotLayout(), new SlotLayout()};
   public final StatusBarLayout statusBar = new StatusBarLayout();

   public HudLayoutConfig(Path path) {
      this.path = path;
   }

   public void load() {
      Properties properties = Util.loadProperties(this.path);

      for(int index = 0; index < this.slots.length; ++index) {
         SlotLayout slot = this.slots[index];
         String prefix = "hud.slot." + (index + 1) + ".";
         slot.customized = Boolean.parseBoolean(properties.getProperty(prefix + "customized", "false"));
         slot.size = Util.parseInt(properties.getProperty(prefix + "size"), 24);
         slot.nx = Util.parseFloat(properties.getProperty(prefix + "nx"), Float.NaN);
         slot.ny = Util.parseFloat(properties.getProperty(prefix + "ny"), Float.NaN);
         // configs from older versions only have absolute pixel positions; convert them once the screen size is known
         slot.legacy = slot.customized && (Float.isNaN(slot.nx) || Float.isNaN(slot.ny));
         slot.legacyX = Util.parseInt(properties.getProperty(prefix + "x"), 0);
         slot.legacyY = Util.parseInt(properties.getProperty(prefix + "y"), 0);
         if (Float.isNaN(slot.nx)) {
            slot.nx = 0.0F;
         }

         if (Float.isNaN(slot.ny)) {
            slot.ny = 0.0F;
         }
      }

      this.statusBar.customized = Boolean.parseBoolean(properties.getProperty("hud.status.customized", "false"));
      this.statusBar.width = Util.parseInt(properties.getProperty("hud.status.width"), 80);
      this.statusBar.nx = Util.parseFloat(properties.getProperty("hud.status.nx"), Float.NaN);
      this.statusBar.ny = Util.parseFloat(properties.getProperty("hud.status.ny"), Float.NaN);
      this.statusBar.legacy = this.statusBar.customized && (Float.isNaN(this.statusBar.nx) || Float.isNaN(this.statusBar.ny));
      this.statusBar.legacyX = Util.parseInt(properties.getProperty("hud.status.x"), 0);
      this.statusBar.legacyY = Util.parseInt(properties.getProperty("hud.status.y"), 0);
      if (Float.isNaN(this.statusBar.nx)) {
         this.statusBar.nx = 0.0F;
      }

      if (Float.isNaN(this.statusBar.ny)) {
         this.statusBar.ny = 0.0F;
      }
   }

   public boolean hasLegacy() {
      if (this.statusBar.legacy) {
         return true;
      }

      for(SlotLayout slot : this.slots) {
         if (slot.legacy) {
            return true;
         }
      }

      return false;
   }

   public void migrateLegacy(int width, int height) {
      if (this.hasLegacy()) {
         for(SlotLayout slot : this.slots) {
            if (slot.legacy) {
               int size = Util.clamp(slot.size, 18, 96);
               slot.nx = Util.normalizedPos(slot.legacyX, width, size);
               slot.ny = Util.normalizedPos(slot.legacyY, height, size);
               slot.legacy = false;
            }
         }

         if (this.statusBar.legacy) {
            int barWidth = Util.clamp(this.statusBar.width, 80, width);
            this.statusBar.nx = Util.normalizedPos(this.statusBar.legacyX, width, barWidth);
            this.statusBar.ny = Util.normalizedPos(this.statusBar.legacyY, height, 14);
            this.statusBar.legacy = false;
         }

         this.save();
      }
   }

   public void save() {
      Properties properties = Util.loadProperties(this.path);

      for(int index = 0; index < this.slots.length; ++index) {
         SlotLayout slot = this.slots[index];
         String prefix = "hud.slot." + (index + 1) + ".";
         properties.setProperty(prefix + "customized", Boolean.toString(slot.customized));
         properties.setProperty(prefix + "size", Integer.toString(slot.size));
         if (slot.legacy) {
            // not converted yet (never rendered): keep the old absolute values so nothing is lost
            properties.setProperty(prefix + "x", Integer.toString(slot.legacyX));
            properties.setProperty(prefix + "y", Integer.toString(slot.legacyY));
            properties.remove(prefix + "nx");
            properties.remove(prefix + "ny");
         } else {
            properties.setProperty(prefix + "nx", Float.toString(slot.nx));
            properties.setProperty(prefix + "ny", Float.toString(slot.ny));
            properties.remove(prefix + "x");
            properties.remove(prefix + "y");
         }
      }

      properties.setProperty("hud.status.customized", Boolean.toString(this.statusBar.customized));
      properties.setProperty("hud.status.width", Integer.toString(this.statusBar.width));
      if (this.statusBar.legacy) {
         properties.setProperty("hud.status.x", Integer.toString(this.statusBar.legacyX));
         properties.setProperty("hud.status.y", Integer.toString(this.statusBar.legacyY));
         properties.remove("hud.status.nx");
         properties.remove("hud.status.ny");
      } else {
         properties.setProperty("hud.status.nx", Float.toString(this.statusBar.nx));
         properties.setProperty("hud.status.ny", Float.toString(this.statusBar.ny));
         properties.remove("hud.status.x");
         properties.remove("hud.status.y");
      }
      Util.saveProperties(this.path, properties);
   }

   public SlotLayout slot(int index) {
      return this.slots[Math.max(0, Math.min(this.slots.length - 1, index))];
   }

   public StatusBarLayout statusBar() {
      return this.statusBar;
   }

   public void resetSlot(int index) {
      SlotLayout slot = this.slot(index);
      slot.customized = false;
      slot.legacy = false;
      slot.nx = 0.0F;
      slot.ny = 0.0F;
      slot.size = 24;
   }

   public void resetAll() {
      for(int index = 0; index < this.slots.length; ++index) {
         this.resetSlot(index);
      }

      this.resetStatusBar();
   }

   public void resetStatusBar() {
      this.statusBar.customized = false;
      this.statusBar.legacy = false;
      this.statusBar.nx = 0.0F;
      this.statusBar.ny = 0.0F;
      this.statusBar.width = 80;
   }
}
