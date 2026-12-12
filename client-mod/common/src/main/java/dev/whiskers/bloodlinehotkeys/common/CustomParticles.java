package dev.whiskers.bloodlinehotkeys.common;

/**
 * The mod's own particle sprites (assets/bloodlinesmp/particles and textures/particle). Effects refer to them as
 * {@code bloodlinesmp:<name>} and always list a vanilla particle after them as a fallback.
 */
public final class CustomParticles {
   public static final String NAMESPACE = "bloodlinesmp";
   public static final String[] NAMES = new String[]{"aqua_bubble_burst", "aqua_ripple", "aqua_suffocation_curse", "blood_droplet", "darkness_wisp", "earthian_consume", "earthian_obsidian_cage", "earthian_root_rune", "earthian_shard", "earthian_worldbreaker", "hera_double_jump", "hera_flight", "hera_gravity_pull", "hera_wind_control", "hera_wind_swirl", "hera_wisp", "omni_blood_orb", "omni_fusion_star", "otzi_crystal", "otzi_frost", "otzi_slippery_field", "raiju_arc", "raiju_electric_charges", "raiju_electro_dash", "raiju_spark", "sanguine_blood_lash", "sanguine_blood_pool", "sanguine_crimson_pact", "sanguine_crimson_rage", "sanguine_hemorrhage", "sculk_pulse", "shrieker_deep_dark", "shrieker_sculk_spread", "shrieker_shriek", "shrieker_sonic_wave", "shrieker_wardens_gaze", "spartan_crimson_domain", "spartan_crimson_spark", "spartan_ember", "spartan_fireball", "spartan_flaming_hands", "spartan_inferno_rush", "universal_blood_fusion", "universal_rift_dash", "verdant_bloom", "verdant_grove", "verdant_spore_cloud", "verdant_thorn_lash", "verdant_thornguard", "voider_enderman_guard", "voider_mote", "voider_rift", "voider_void_collapse", "voider_void_control", "voider_void_domain"};

   /**
    * Sprites that effects already refer to but whose textures haven't been added yet. They are not registered, so the
    * effects fall back to the vanilla particle listed after them. Move a name to NAMES when its files are added.
    */
   public static final String[] PENDING = new String[]{};

   private CustomParticles() {
   }

   public static boolean isPending(String name) {
      for (String known : PENDING) {
         if (known.equals(name)) {
            return true;
         }
      }

      return false;
   }

   public static boolean has(String name) {
      for (String known : NAMES) {
         if (known.equals(name)) {
            return true;
         }
      }

      return false;
   }

   /** Splits "ns:name" into {namespace, name}; names without a namespace belong to "minecraft". */
   public static String[] split(String particle) {
      int colon = particle.indexOf(58);
      return colon < 0 ? new String[]{"minecraft", particle.toLowerCase()} : new String[]{particle.substring(0, colon).toLowerCase(), particle.substring(colon + 1).toLowerCase()};
   }
}
