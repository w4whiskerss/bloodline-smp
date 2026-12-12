package dev.whiskers.bloodline.placeholder;

import dev.whiskers.bloodline.BloodlinePlugin;

/**
 * Optional PlaceholderAPI integration. This class has no direct PlaceholderAPI
 * references, so the plugin loads fine when PlaceholderAPI is not installed.
 */
public final class PlaceholderHook {
   private final BloodlinePlugin plugin;
   private Object expansion;

   public PlaceholderHook(BloodlinePlugin plugin) {
      this.plugin = plugin;
   }

   public void register() {
      if (!this.plugin.getServer().getPluginManager().isPluginEnabled("PlaceholderAPI")) {
         return;
      }
      try {
         BloodlineExpansion created = new BloodlineExpansion(this.plugin);
         if (created.register()) {
            this.expansion = created;
            this.plugin.getLogger().info("Registered PlaceholderAPI expansion (%bloodline_...%).");
         }
      } catch (Throwable ex) {
         this.plugin.getLogger().warning("Could not register PlaceholderAPI expansion: " + ex.getMessage());
      }
   }

   public void unregister() {
      if (this.expansion == null) {
         return;
      }
      try {
         ((BloodlineExpansion) this.expansion).unregister();
      } catch (Throwable ignored) {
      }
      this.expansion = null;
   }
}
