package dev.whiskers.bloodlinehotkeys.common;

/** Spawns one particle in the world. Each Minecraft version provides its own implementation. */
public interface ParticleSink {
   /**
    * @param names one or more particle names separated by "|" (for example "electric_spark|crit");
    *              the first one that exists on this Minecraft version is used, and nothing is spawned if none do
    */
   void spawn(String names, double x, double y, double z, double vx, double vy, double vz);
}
