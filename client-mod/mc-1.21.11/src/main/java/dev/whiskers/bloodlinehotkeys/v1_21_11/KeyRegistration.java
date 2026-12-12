package dev.whiskers.bloodlinehotkeys.v1_21_11;

import net.minecraft.client.KeyMapping;

/**
 * Registers a key mapping through Fabric API. The helper class was renamed between Fabric API releases
 * (KeyBindingHelper -> KeyMappingHelper), so look up whichever one exists instead of linking to one.
 */
final class KeyRegistration {
   private static final String[][] CANDIDATES = new String[][]{
      {"net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper", "registerKeyMapping"},
      {"net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper", "registerKeyBinding"}
   };

   private KeyRegistration() {
   }

   static KeyMapping register(KeyMapping mapping) {
      for(String[] candidate : CANDIDATES) {
         try {
            Object result = Class.forName(candidate[0]).getMethod(candidate[1], KeyMapping.class).invoke(null, mapping);
            return result instanceof KeyMapping ? (KeyMapping)result : mapping;
         } catch (ClassNotFoundException | NoSuchMethodException ignored) {
         } catch (ReflectiveOperationException exception) {
            throw new IllegalStateException("Could not register key mapping " + mapping.getName(), exception);
         }
      }

      throw new IllegalStateException("No Fabric key mapping API found for " + mapping.getName());
   }
}
