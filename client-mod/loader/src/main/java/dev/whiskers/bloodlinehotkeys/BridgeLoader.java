package dev.whiskers.bloodlinehotkeys;

import dev.whiskers.bloodlinehotkeys.common.BridgeSelector;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;

/**
 * Works out which Minecraft version is running and loads the matching version-specific bridge class.
 *
 * <p>This class (and the two entrypoints that use it) must not mention any Minecraft class: it is shared by every
 * build and, in the single combined jar, it is compiled for Java 8 so that it loads on every Minecraft version.
 */
final class BridgeLoader {
   static final Logger LOG = Logger.getLogger("bloodline_hotkeys");
   private static boolean resolved;
   private static Class<?> bridge;

   private BridgeLoader() {
   }

   /** The bridge's entry class, or null (after logging why) when this Minecraft version isn't supported. */
   static synchronized Class<?> bridgeClass() {
      if (!resolved) {
         resolved = true;
         bridge = resolve();
      }

      return bridge;
   }

   /** The running Minecraft version as Fabric reports it, e.g. "1.21.11" or "26.2". */
   static String minecraftVersion() {
      Optional<ModContainer> minecraft = FabricLoader.getInstance().getModContainer("minecraft");
      return minecraft.isPresent() ? minecraft.get().getMetadata().getVersion().getFriendlyString() : null;
   }

   private static Class<?> resolve() {
      String version = minecraftVersion();
      BridgeSelector.Bridge selected = BridgeSelector.select(version);
      if (selected == null) {
         LOG.severe("Bloodline Hotkeys does not support Minecraft " + version + ". Supported: " + BridgeSelector.supportedVersions() + ". The mod is disabled.");
         return null;
      }

      try {
         return Class.forName(selected.entryClass(), false, BridgeLoader.class.getClassLoader());
      } catch (ClassNotFoundException var3) {
         LOG.severe("This jar has no code for Minecraft " + version + " (" + selected.entryClass() + " is missing). The mod is disabled.");
      } catch (LinkageError var4) {
         LOG.log(Level.SEVERE, "Could not load the Minecraft " + version + " code of Bloodline Hotkeys. Is Fabric API installed? The mod is disabled.", var4);
      }

      return null;
   }
}
