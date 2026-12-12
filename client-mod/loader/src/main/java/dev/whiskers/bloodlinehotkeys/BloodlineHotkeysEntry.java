package dev.whiskers.bloodlinehotkeys;

import java.util.logging.Level;
import net.fabricmc.api.ClientModInitializer;

/** The mod's client entrypoint. Picks the bridge for the running Minecraft version and starts it. */
public final class BloodlineHotkeysEntry implements ClientModInitializer {
   @Override
   public void onInitializeClient() {
      Class<?> bridge = BridgeLoader.bridgeClass();
      if (bridge != null) {
         try {
            ((ClientModInitializer)bridge.getDeclaredConstructor().newInstance()).onInitializeClient();
         } catch (LinkageError var3) {
            BridgeLoader.LOG.log(Level.SEVERE, "Bloodline Hotkeys could not start. Is Fabric API installed?", var3);
         } catch (ReflectiveOperationException var4) {
            BridgeLoader.LOG.log(Level.SEVERE, "Bloodline Hotkeys could not start.", var4);
         }
      }
   }
}
