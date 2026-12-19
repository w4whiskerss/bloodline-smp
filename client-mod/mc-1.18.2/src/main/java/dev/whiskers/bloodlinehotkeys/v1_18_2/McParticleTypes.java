package dev.whiskers.bloodlinehotkeys.v1_18_2;

import dev.whiskers.bloodlinehotkeys.common.CustomParticles;
import net.fabricmc.fabric.api.client.particle.v1.ParticleFactoryRegistry;
import net.fabricmc.fabric.api.particle.v1.FabricParticleTypes;
import net.minecraft.client.particle.EndRodParticle;
import net.minecraft.particle.DefaultParticleType;
import net.minecraft.util.Identifier;
import net.minecraft.util.registry.Registry;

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
