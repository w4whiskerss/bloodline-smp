package dev.whiskers.bloodlinehotkeys.common;

import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.Properties;

public final class ClientSettings {
   public final Path path;
   public boolean fxEnabled = true;
   public float fxIntensity = 1.0F;

   public ClientSettings(Path path) {
      this.path = path;
   }

   public void load() {
      if (Files.exists(this.path, new LinkOption[0])) {
         Properties properties = Util.loadProperties(this.path);
         this.fxEnabled = !"false".equalsIgnoreCase(properties.getProperty("fx_enabled", "true").trim());
         this.fxIntensity = Math.max(0.25F, Math.min(2.0F, Util.parseFloat(properties.getProperty("fx_intensity"), 1.0F)));
      }
   }

   public void save() {
      Properties properties = Util.loadProperties(this.path);
      properties.setProperty("fx_enabled", Boolean.toString(this.fxEnabled));
      properties.setProperty("fx_intensity", Float.toString(this.fxIntensity));
      Util.saveProperties(this.path, properties);
   }
}
