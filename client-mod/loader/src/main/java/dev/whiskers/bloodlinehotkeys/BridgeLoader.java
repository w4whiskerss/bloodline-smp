package dev.whiskers.bloodlinehotkeys;

import dev.whiskers.bloodlinehotkeys.common.BridgeSelector;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;

final class BridgeLoader {
   static final Logger LOG = Logger.getLogger("bloodline_hotkeys");
   private static boolean resolved;
   private static Class<?> bridge;

   private BridgeLoader() {
   }

   static synchronized Class<?> bridgeClass() {
      if (!resolved) {
         resolved = true;
         bridge = resolve();
      }

      return bridge;
   }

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
