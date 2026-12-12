package dev.whiskers.bloodlinehotkeys.v1_21_11;

import dev.whiskers.bloodlinehotkeys.common.CustomParticles;
import dev.whiskers.bloodlinehotkeys.common.ParticleSink;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;

/** Spawns the mod's effect particles in the client world (Minecraft 1.21.11). */
final class McParticles implements ParticleSink {
   private final Map<String, ParticleOptions> cache = new HashMap<String, ParticleOptions>();

   public void spawn(String names, double x, double y, double z, double vx, double vy, double vz) {
      ClientLevel level = Minecraft.getInstance().level;
      if (level != null) {
         ParticleOptions options = this.resolve(names);
         if (options != null) {
            level.addParticle(options, x, y, z, vx, vy, vz);
         }
      }
   }

   /** The first listed particle that exists and needs no extra data. */
   private ParticleOptions resolve(String names) {
      if (!this.cache.containsKey(names)) {
         ParticleOptions found = null;

         for (String name : names.split("\\|")) {
            String[] id = CustomParticles.split(name);
            ParticleType<?> type = BuiltInRegistries.PARTICLE_TYPE.getOptional(Identifier.fromNamespaceAndPath(id[0], id[1])).orElse(null);
            if (type instanceof SimpleParticleType) {
               found = (SimpleParticleType)type;
               break;
            }
         }

         this.cache.put(names, found);
      }

      return this.cache.get(names);
   }
}
