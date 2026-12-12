package dev.whiskers.bloodlinehotkeys.v1_16_5;

import dev.whiskers.bloodlinehotkeys.common.CustomParticles;
import dev.whiskers.bloodlinehotkeys.common.ParticleSink;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.particle.DefaultParticleType;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleType;
import net.minecraft.util.Identifier;
import net.minecraft.util.registry.Registry;

/** Spawns the mod's effect particles in the client world (Minecraft 1.16.5). */
final class McParticles implements ParticleSink {
   private final Map<String, ParticleEffect> cache = new HashMap<String, ParticleEffect>();

   public void spawn(String names, double x, double y, double z, double vx, double vy, double vz) {
      ClientWorld world = MinecraftClient.getInstance().world;
      if (world != null) {
         ParticleEffect effect = this.resolve(names);
         if (effect != null) {
            world.addParticle(effect, x, y, z, vx, vy, vz);
         }
      }
   }

   /** The first listed particle that exists and needs no extra data. */
   private ParticleEffect resolve(String names) {
      if (!this.cache.containsKey(names)) {
         ParticleEffect found = null;

         for (String name : names.split("\\|")) {
            String[] id = CustomParticles.split(name);
            Optional<ParticleType<?>> type = Registry.PARTICLE_TYPE.getOrEmpty(new Identifier(id[0], id[1]));
            if (type.isPresent() && type.get() instanceof DefaultParticleType) {
               found = (DefaultParticleType)type.get();
               break;
            }
         }

         this.cache.put(names, found);
      }

      return this.cache.get(names);
   }
}
