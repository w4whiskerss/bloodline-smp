package dev.whiskers.bloodlinehotkeys.common;

import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Properties;

public final class ClientSettings {
   public static final List<String> BUILTIN_AUTO_HANDSHAKE_SERVERS = Arrays.asList("195.1.18.60:15517", "voldsrud.chickenkiller.com:15517", "10.20.0.138:15517");
   public final Path path;
   public final List<String> handshakeServerAddresses = new ArrayList<String>();
   /** Draw the mod's own ability effects. Off = the server's vanilla particles are used instead. */
   public boolean fxEnabled = true;
   /** Multiplier for how many particles the mod's effects use (0.25 to 2.0). */
   public float fxIntensity = 1.0F;

   public ClientSettings(Path path) {
      this.path = path;
   }

   public void load() {
      this.handshakeServerAddresses.clear();
      if (Files.exists(this.path, new LinkOption[0])) {
         Properties properties = Util.loadProperties(this.path);
         this.fxEnabled = !"false".equalsIgnoreCase(properties.getProperty("fx_enabled", "true").trim());
         this.fxIntensity = Math.max(0.25F, Math.min(2.0F, Util.parseFloat(properties.getProperty("fx_intensity"), 1.0F)));
         String raw = properties.getProperty("auto_handshake_servers", "").trim();
         if (!Util.blank(raw)) {
            for(String value : raw.split(",")) {
               String normalized = Util.normalizeServerAddress(value);
               if (!Util.blank(normalized) && !this.handshakeServerAddresses.contains(normalized)) {
                  this.handshakeServerAddresses.add(normalized);
               }
            }
         }

      }
   }

   public void save() {
      Properties properties = Util.loadProperties(this.path);
      properties.setProperty("auto_handshake_servers", String.join(",", this.handshakeServerAddresses));
      properties.setProperty("fx_enabled", Boolean.toString(this.fxEnabled));
      properties.setProperty("fx_intensity", Float.toString(this.fxIntensity));
      Util.saveProperties(this.path, properties);
   }

   public boolean matches(String currentAddress) {
      if (BUILTIN_AUTO_HANDSHAKE_SERVERS.contains(currentAddress)) {
         return true;
      } else {
         for(String savedAddress : this.handshakeServerAddresses) {
            if (savedAddress.equals(currentAddress)) {
               return true;
            }
         }

         return false;
      }
   }

   public boolean addServer(String value) {
      String normalized = Util.normalizeServerAddress(value);
      if (!Util.blank(normalized) && !this.handshakeServerAddresses.contains(normalized)) {
         this.handshakeServerAddresses.add(normalized);
         return true;
      } else {
         return false;
      }
   }

   public void removeServer(String value) {
      this.handshakeServerAddresses.remove(Util.normalizeServerAddress(value));
   }
}
