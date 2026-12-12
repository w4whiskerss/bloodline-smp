package dev.whiskers.bloodlinehotkeys.v1_16_5;

import dev.whiskers.bloodlinehotkeys.common.CustomParticles;
import net.fabricmc.fabric.api.client.particle.v1.ParticleFactoryRegistry;
import net.fabricmc.fabric.api.particle.v1.FabricParticleTypes;
import net.minecraft.client.particle.EndRodParticle;
import net.minecraft.particle.DefaultParticleType;
import net.minecraft.util.Identifier;
import net.minecraft.util.registry.Registry;

/**
 * Registers the mod's own particle sprites ("bloodlinesmp:*") so effects can use them. Each one behaves like an end rod
 * (drifts, animates through its frames over its lifetime) but is drawn with our texture.
 */
final class McParticleTypes {
   private McParticleTypes() {
   }

   static void register() {
      try {
         for (String name : CustomParticles.NAMES) {
            DefaultParticleType type = FabricParticleTypes.simple();
            Registry.register(Registry.PARTICLE_TYPE, new Identifier(CustomParticles.NAMESPACE, name), type);
            ParticleFactoryRegistry.getInstance().register(type, EndRodParticle.Factory::new);
         }
      } catch (RuntimeException exception) {
         System.err.println("[bloodline_hotkeys] Could not register the custom particles; vanilla ones are used instead: " + exception);
      }
   }
}
