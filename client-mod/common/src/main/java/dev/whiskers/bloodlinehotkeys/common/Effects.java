package dev.whiskers.bloodlinehotkeys.common;

/**
 * The ability effects. Every effect is built from vanilla particle types, so it works on every Minecraft version;
 * names list fallbacks ("a|b") for particles that older versions don't have. Effect ids are
 * {@code <bloodline>_<ability>}, matching what the server sends in an FX message.
 */
final class Effects {
   private Effects() {
   }

   static void registerAll(FxEngine engine) {
      // ---- Raiju
      engine.register("raiju_lightning_strike", (fx, t) -> {
         if (t == 0) {
            fx.bolt("bloodlinesmp:raiju_arc|electric_spark|crit", fx.x, fx.y + 14.0, fx.z, fx.x, fx.y, fx.z, 9, 2.2 * fx.scale, 10);
            fx.ring("bloodlinesmp:raiju_spark|electric_spark|crit", fx.x, fx.y + 0.1, fx.z, 3.0 * fx.scale, 36, 0.35, 0.05);
            fx.burst("end_rod", fx.x, fx.y + 0.5, fx.z, 0.25, 18);
         }

         if (t > 0 && t < 8) {
            fx.disc("bloodlinesmp:raiju_spark|electric_spark|crit", fx.x, fx.y + 0.1, fx.z, 2.5 * fx.scale, 6, 0.08);
         }

         return t < 8;
      });
      engine.register("raiju_dash", (fx, t) -> {
         double length = 6.0 * fx.scale;
         fx.line("bloodlinesmp:raiju_arc|electric_spark|crit", fx.x - fx.dx * length, fx.y + 1.0 - fx.dy * length, fx.z - fx.dz * length, fx.x, fx.y + 1.0, fx.z, 40, 0.4);
         fx.burst("bloodlinesmp:raiju_spark|electric_spark|crit", fx.x, fx.y + 1.0, fx.z, 0.3, 14);
         return false;
      });

      engine.register("raiju_electric_shock", (fx, t) -> {
         if (t % 2 == 0) {
            double angle = fx.random.nextDouble() * Math.PI * 2.0;
            fx.bolt("bloodlinesmp:raiju_arc|electric_spark|crit", fx.x + Math.cos(angle) * 1.5 * fx.scale, fx.y + 3.0, fx.z + Math.sin(angle) * 1.5 * fx.scale, fx.x, fx.y + 0.5, fx.z, 4, 0.8, 6);
         }

         return t < 16;
      });

      // ---- Aqua
      engine.register("aqua_tidal_surge", (fx, t) -> {
         double radius = fx.scale * (1.5 + 7.0 * (double)t / 30.0);
         if (t % 2 == 0) {
            fx.ring("bloodlinesmp:aqua_ripple|splash", fx.x, fx.y + 0.2, fx.z, radius, 28, 0.12, 0.25);
            fx.ring("bloodlinesmp:aqua_bubble_burst|bubble", fx.x, fx.y + 0.6, fx.z, radius * 0.8, 14, 0.05, 0.12);
         }

         if (t % 3 == 0) {
            fx.column("bubble", fx.x, fx.z, fx.y, fx.y + 2.5, radius * 0.4, 8, 0.1);
         }

         return t < 30;
      });
      engine.register("aqua_water_dash", (fx, t) -> {
         double length = 6.0 * fx.scale;
         fx.line("bloodlinesmp:aqua_bubble_burst|splash", fx.x - fx.dx * length, fx.y + 1.0 - fx.dy * length, fx.z - fx.dz * length, fx.x, fx.y + 1.0, fx.z, 36, 0.5);
         fx.burst("bloodlinesmp:aqua_ripple|bubble", fx.x, fx.y + 1.0, fx.z, 0.2, 12);
         return false;
      });

      // ---- Spartan
      engine.register("spartan_flame_barrier", (fx, t) -> {
         double radius = 3.0 * fx.scale;
         if (t == 0) {
            fx.burst("bloodlinesmp:spartan_crimson_spark|flame", fx.x, fx.y + 1.0, fx.z, 0.2, 20);
         }

         if (t % 2 == 0) {
            for (double height = 0.1; height < 2.2; height += 0.7) {
               fx.ring("bloodlinesmp:spartan_ember|flame", fx.x, fx.y + height, fx.z, radius, 18, 0.0, 0.04);
            }
         }

         return t < 40;
      });
      engine.register("spartan_hell_domain", (fx, t) -> {
         double phase = (double)t * 0.5;
         fx.helix("bloodlinesmp:spartan_ember|flame", fx.x, fx.y, fx.z, fx.y + 4.0 * fx.scale, 2.5 * fx.scale, 2.0, 24, phase);
         fx.helix("bloodlinesmp:spartan_crimson_spark|soul_fire_flame", fx.x, fx.y, fx.z, fx.y + 4.0 * fx.scale, 1.6 * fx.scale, 2.0, 16, -phase);
         if (t % 5 == 0) {
            fx.ring("large_smoke|smoke", fx.x, fx.y + 0.1, fx.z, 3.0 * fx.scale, 16, 0.06, 0.05);
         }

         return t < 40;
      });

      // ---- Voider
      engine.register("voider_void_blink", (fx, t) -> {
         if (t == 0) {
            fx.ring("bloodlinesmp:voider_rift|reverse_portal", fx.x, fx.y + 1.0, fx.z, 1.6 * fx.scale, 30, -0.18, 0.0);
            fx.burst("bloodlinesmp:voider_mote|portal", fx.x, fx.y + 1.0, fx.z, 0.5, 30);
         }

         if (t == 2) {
            fx.burst("end_rod", fx.x, fx.y + 1.0, fx.z, 0.15, 10);
         }

         return t < 3;
      });

      engine.register("voider_darkened", (fx, t) -> {
         if (t <= 15 && t % 3 == 0) {
            fx.ring("bloodlinesmp:darkness_wisp|large_smoke|smoke", fx.x, fx.y + 1.0, fx.z, Math.max(1.0, fx.scale * 10.0 * (double)t / 15.0), 36, 0.0, 0.03);
         }

         if (t % 5 == 0) {
            fx.disc("bloodlinesmp:darkness_wisp|smoke", fx.x, fx.y + 0.2, fx.z, fx.scale * 8.0, 12, 0.02);
         }

         return t < 30;
      });

      // ---- Otzi
      engine.register("otzi_freezing_aura", (fx, t) -> {
         if (t <= 12 && t % 2 == 0) {
            fx.ring("bloodlinesmp:otzi_frost|snowflake|cloud", fx.x, fx.y + 0.3, fx.z, Math.max(1.0, fx.scale * 10.0 * (double)Math.min(12, t) / 12.0), 40, 0.0, 0.05);
         }

         if (t % 4 == 0) {
            fx.disc("bloodlinesmp:otzi_frost|snowflake|cloud", fx.x, fx.y + 0.2, fx.z, fx.scale * 8.0, 10, 0.03);
         }

         return t < 40;
      });
      engine.register("otzi_freeze", (fx, t) -> {
         if (t == 0) {
            fx.burst("bloodlinesmp:otzi_crystal|snowflake|cloud", fx.x, fx.y + 1.0, fx.z, 0.35, 40);
            fx.ring("end_rod", fx.x, fx.y + 0.1, fx.z, 1.2 * fx.scale, 20, 0.12, 0.02);
         }

         fx.column("bloodlinesmp:otzi_frost|snowflake|cloud", fx.x, fx.z, fx.y, fx.y + 2.2, 0.6 * fx.scale, 6, 0.02);
         return t < 10;
      });

      // ---- Hera
      engine.register("hera_updraft", (fx, t) -> {
         double phase = (double)t * 0.6;
         fx.helix("bloodlinesmp:hera_wind_swirl|cloud", fx.x, fx.y, fx.z, fx.y + 5.0 * fx.scale, 1.4 * fx.scale, 2.5, 20, phase);
         fx.helix("bloodlinesmp:hera_wisp|end_rod", fx.x, fx.y, fx.z, fx.y + 5.0 * fx.scale, 0.8 * fx.scale, 2.5, 8, -phase);
         return t < 24;
      });
      engine.register("hera_dash", (fx, t) -> {
         double length = 6.0 * fx.scale;
         fx.line("bloodlinesmp:hera_wisp|cloud", fx.x - fx.dx * length, fx.y + 1.0 - fx.dy * length, fx.z - fx.dz * length, fx.x, fx.y + 1.0, fx.z, 30, 0.5);
         fx.burst("bloodlinesmp:hera_wind_swirl|cloud", fx.x, fx.y + 1.0, fx.z, 0.15, 10);
         return false;
      });

      // ---- Earthian
      engine.register("earthian_ground_slam", (fx, t) -> {
         fx.ring("cloud", fx.x, fx.y + 0.15, fx.z, fx.scale * Math.min(5.0, 0.8 + (double)t * 0.9), 36, 0.05, 0.1);
         if (t == 0) {
            fx.burst("bloodlinesmp:earthian_shard|crit", fx.x, fx.y + 0.2, fx.z, 0.5, 30);
            fx.disc("bloodlinesmp:earthian_shard|ash|cloud", fx.x, fx.y + 0.2, fx.z, 2.0 * fx.scale, 20, 0.15);
         }

         return t < 6;
      });

      // ---- Universal
      engine.register("universal_ascension", (fx, t) -> {
         double phase = (double)t * 0.4;
         double height = Math.min(6.0, (double)t * 0.35) * fx.scale;
         fx.helix("bloodlinesmp:omni_fusion_star|end_rod", fx.x, fx.y, fx.z, fx.y + height, 1.2 * fx.scale, 3.0, 24, phase);
         fx.helix("bloodlinesmp:omni_blood_orb|enchant", fx.x, fx.y, fx.z, fx.y + height, 1.8 * fx.scale, 2.0, 12, -phase);
         if (t == 0) {
            fx.ring("end_rod", fx.x, fx.y + 0.1, fx.z, 2.0 * fx.scale, 30, 0.25, 0.05);
         }

         return t < 40;
      });

      // ---- Earthian (more)
      engine.register("earthian_root_trap", (fx, t) -> {
         if (t == 0) {
            fx.burst("bloodlinesmp:earthian_root_rune|happy_villager|ash", fx.x, fx.y + 0.2, fx.z, 0.15, 16);
         }

         if (t <= 15 && t % 3 == 0) {
            fx.ring("bloodlinesmp:earthian_root_rune|happy_villager|ash", fx.x, fx.y + 0.1, fx.z, fx.scale * (5.0 - (double)t * 0.25), 22, 0.0, 0.14);
         }

         return t < 18;
      });
      engine.register("earthian_worldbreaker", (fx, t) -> {
         fx.ring("bloodlinesmp:earthian_worldbreaker|ash|cloud", fx.x, fx.y + 0.15, fx.z, fx.scale * Math.min(12.0, 1.0 + (double)t * 1.2), 48, 0.04, 0.12);
         if (t == 0) {
            fx.burst("bloodlinesmp:earthian_worldbreaker|crit", fx.x, fx.y + 0.3, fx.z, 0.7, 50);
            fx.disc("ash|cloud", fx.x, fx.y + 0.2, fx.z, 3.0 * fx.scale, 30, 0.25);
         }

         if (t < 10 && t % 2 == 0) {
            fx.column("bloodlinesmp:earthian_worldbreaker|ash|cloud", fx.x, fx.z, fx.y, fx.y + 4.0, 2.5 * fx.scale, 14, 0.2);
         }

         return t < 12;
      });
      engine.register("earthian_obsidian_cage", (fx, t) -> {
         if (t == 0) {
            fx.burst("portal|reverse_portal", fx.x, fx.y + 1.0, fx.z, 0.4, 24);
         }

         if (t < 16 && t % 2 == 0) {
            for (double height = 0.2; height < 2.6; height += 0.8) {
               fx.ring("bloodlinesmp:earthian_obsidian_cage|portal|reverse_portal", fx.x, fx.y + height, fx.z, 1.7 * fx.scale, 14, 0.0, 0.02);
            }
         }

         return t < 20;
      });
      engine.register("earthian_consume", (fx, t) -> {
         if (t == 0) {
            fx.burst("bloodlinesmp:earthian_consume|happy_villager|crit", fx.x, fx.y + 1.0, fx.z, 0.3, 20);
         }

         if (t < 10) {
            fx.ring("bloodlinesmp:earthian_consume|happy_villager|crit", fx.x, fx.y + 0.2 + (double)t * 0.15, fx.z, 3.0 * fx.scale * (1.0 - (double)t / 10.0) + 0.3, 16, -0.05, 0.1);
         }

         return t < 12;
      });

      // ---- Raiju (more)
      engine.register("raiju_electric_charges", (fx, t) -> {
         fx.helix("bloodlinesmp:raiju_electric_charges|electric_spark|crit", fx.x, fx.y, fx.z, fx.y + 2.2, 1.1 * fx.scale, 2.0, 14, (double)t * 0.7);
         if (t == 0) {
            fx.ring("bloodlinesmp:raiju_electric_charges|electric_spark|crit", fx.x, fx.y + 1.0, fx.z, 1.6 * fx.scale, 20, 0.2, 0.0);
         }

         return t < 16;
      });
      engine.register("raiju_electro_dash", (fx, t) -> {
         if (t == 0) {
            double length = 9.0 * fx.scale;
            fx.line("bloodlinesmp:raiju_electro_dash|electric_spark|crit", fx.x - fx.dx * length, fx.y + 1.0 - fx.dy * length, fx.z - fx.dz * length, fx.x, fx.y + 1.0, fx.z, 60, 0.5);
            fx.burst("bloodlinesmp:raiju_electric_charges|electric_spark|crit", fx.x, fx.y + 1.0, fx.z, 0.4, 20);
         }

         fx.ring("bloodlinesmp:raiju_electro_dash|electric_spark|crit", fx.x, fx.y + 1.0, fx.z, 1.0 * fx.scale, 10, 0.2, 0.02);
         return t < 6;
      });

      // ---- Spartan (more)
      engine.register("spartan_fireball", (fx, t) -> {
         if (t == 0) {
            fx.burst("bloodlinesmp:spartan_fireball|flame|lava", fx.x, fx.y, fx.z, 0.15, 12);
            fx.ring("bloodlinesmp:spartan_fireball|flame|lava", fx.x, fx.y, fx.z, 0.6 * fx.scale, 10, 0.1, 0.02);
         }

         return t < 3;
      });
      engine.register("spartan_flaming_hands", (fx, t) -> {
         fx.helix("bloodlinesmp:spartan_flaming_hands|flame|smoke", fx.x, fx.y, fx.z, fx.y + 1.6, 0.8 * fx.scale, 1.5, 10, (double)t * 0.6);
         return t < 16;
      });
      engine.register("spartan_inferno_rush", (fx, t) -> {
         if (t == 0) {
            double length = 7.0 * fx.scale;
            fx.line("bloodlinesmp:spartan_inferno_rush|flame", fx.x - fx.dx * length, fx.y + 1.0 - fx.dy * length, fx.z - fx.dz * length, fx.x, fx.y + 1.0, fx.z, 48, 0.5);
            fx.burst("flame", fx.x, fx.y + 1.0, fx.z, 0.3, 24);
         }

         fx.disc("bloodlinesmp:spartan_inferno_rush|flame", fx.x, fx.y + 0.3, fx.z, 1.5 * fx.scale, 8, 0.05);
         return t < 8;
      });
      engine.register("spartan_crimson_domain", (fx, t) -> {
         if (t % 2 == 0) {
            fx.ring("bloodlinesmp:spartan_crimson_domain|soul_fire_flame|flame", fx.x, fx.y + 0.2, fx.z, fx.scale * Math.min(6.0, 1.0 + (double)t * 0.4), 32, 0.0, 0.05);
         }

         fx.helix("soul_fire_flame|flame", fx.x, fx.y, fx.z, fx.y + 3.0 * fx.scale, 2.0 * fx.scale, 2.0, 14, (double)t * 0.4);
         return t < 40;
      });

      // ---- Voider (more)
      engine.register("voider_void_control", (fx, t) -> {
         double length = 6.0 * fx.scale;
         fx.line("bloodlinesmp:voider_void_control|portal|reverse_portal", fx.x - fx.dx * length, fx.y + 1.0 - fx.dy * length, fx.z - fx.dz * length, fx.x, fx.y + 1.0, fx.z, 36, 0.3);
         fx.burst("bloodlinesmp:voider_void_control|portal|reverse_portal", fx.x, fx.y + 1.0, fx.z, 0.3, 16);
         return false;
      });
      engine.register("voider_enderman_guard", (fx, t) -> {
         if (t == 0) {
            fx.ring("bloodlinesmp:voider_enderman_guard|portal", fx.x, fx.y + 1.0, fx.z, 1.2 * fx.scale, 16, 0.15, 0.0);
         }

         fx.helix("bloodlinesmp:voider_enderman_guard|portal", fx.x, fx.y, fx.z, fx.y + 2.0, 1.1 * fx.scale, 2.0, 12, (double)t * 0.5);
         return t < 30;
      });
      engine.register("voider_void_collapse", (fx, t) -> {
         fx.ring("bloodlinesmp:voider_void_collapse|reverse_portal|portal", fx.x, fx.y + 1.0, fx.z, fx.scale * (8.0 * (1.0 - (double)t / 20.0) + 0.5), 36, -0.15, 0.05);
         if (t == 19) {
            fx.burst("bloodlinesmp:voider_void_collapse|portal", fx.x, fx.y + 1.0, fx.z, 0.6, 40);
         }

         return t < 20;
      });
      engine.register("voider_void_domain", (fx, t) -> {
         if (t % 2 == 0) {
            fx.ring("bloodlinesmp:voider_void_domain|portal|reverse_portal", fx.x, fx.y + 1.0, fx.z, fx.scale * Math.min(6.5, 1.0 + (double)t * 0.6), 36, 0.0, 0.03);
         }

         if (t % 5 == 0) {
            fx.disc("bloodlinesmp:voider_void_domain|portal", fx.x, fx.y + 0.2, fx.z, 5.0 * fx.scale, 14, 0.05);
         }

         return t < 40;
      });

      // ---- Hera (more)
      engine.register("hera_flight", (fx, t) -> {
         if (t == 0) {
            fx.burst("cloud", fx.x, fx.y + 1.0, fx.z, 0.25, 20);
         }

         fx.helix("bloodlinesmp:hera_flight|cloud|end_rod", fx.x, fx.y, fx.z, fx.y + 3.0 * fx.scale, 1.2 * fx.scale, 2.0, 14, (double)t * 0.6);
         return t < 20;
      });
      engine.register("hera_wind_control", (fx, t) -> {
         fx.ring("bloodlinesmp:hera_wind_control|cloud", fx.x, fx.y + 1.0, fx.z, fx.scale * (0.5 + (double)t * 0.2), 14, 0.0, 0.05);
         fx.helix("bloodlinesmp:hera_wind_control|cloud", fx.x, fx.y, fx.z, fx.y + 2.0, 0.9 * fx.scale, 1.5, 8, (double)t * 0.8);
         return t < 16;
      });
      engine.register("hera_gravity_pull", (fx, t) -> {
         fx.ring("bloodlinesmp:hera_gravity_pull|cloud|end_rod", fx.x, fx.y + 1.0, fx.z, fx.scale * 10.0 * (1.0 - (double)t / 14.0) + 0.5, 24, -0.3, 0.02);
         return t < 14;
      });
      engine.register("hera_double_jump", (fx, t) -> {
         if (t == 0) {
            fx.burst("cloud", fx.x, fx.y + 0.1, fx.z, 0.1, 8);
         }

         fx.ring("bloodlinesmp:hera_double_jump|cloud", fx.x, fx.y + 0.1, fx.z, 0.4 + (double)t * 0.35, 14, 0.12, -0.02);
         return t < 5;
      });

      // ---- Universal (more)
      engine.register("universal_rift_dash", (fx, t) -> {
         double length = 8.0 * fx.scale;
         fx.line("bloodlinesmp:universal_rift_dash|portal|end_rod", fx.x - fx.dx * length, fx.y + 1.0 - fx.dy * length, fx.z - fx.dz * length, fx.x, fx.y + 1.0, fx.z, 50, 0.4);
         fx.burst("bloodlinesmp:universal_rift_dash|portal|end_rod", fx.x, fx.y + 1.0, fx.z, 0.3, 16);
         return false;
      });
      engine.register("universal_blood_fusion", (fx, t) -> {
         fx.helix("bloodlinesmp:universal_blood_fusion|crit|enchant", fx.x, fx.y, fx.z, fx.y + 2.4, 1.0 * fx.scale, 2.5, 16, (double)t * 0.5);
         if (t % 4 == 0) {
            fx.ring("bloodlinesmp:universal_blood_fusion|crit|enchant", fx.x, fx.y + 1.0, fx.z, 1.4 * fx.scale, 16, 0.1, 0.0);
         }

         return t < 24;
      });

      // ---- Aqua / Otzi (more)
      engine.register("aqua_suffocation_curse", (fx, t) -> {
         fx.ring("bloodlinesmp:aqua_suffocation_curse|bubble|splash", fx.x, fx.y + 1.0, fx.z, 1.6 * fx.scale * (1.0 - (double)t / 12.0) + 0.3, 12, -0.06, 0.05);
         if (t % 3 == 0) {
            fx.column("bubble", fx.x, fx.z, fx.y, fx.y + 2.2, 0.5 * fx.scale, 6, 0.1);
         }

         return t < 14;
      });
      engine.register("otzi_slippery_field", (fx, t) -> {
         if (t == 0) {
            fx.ring("bloodlinesmp:otzi_slippery_field|snowflake|cloud", fx.x, fx.y + 0.1, fx.z, 8.0 * fx.scale, 36, 0.0, 0.02);
         }

         if (t % 3 == 0) {
            fx.disc("bloodlinesmp:otzi_slippery_field|snowflake|cloud", fx.x, fx.y + 0.1, fx.z, 10.0 * fx.scale, 24, 0.0);
         }

         return t < 30;
      });

      // ---- Verdant
      engine.register("verdant_bloom", (fx, t) -> {
         if (t == 0) {
            fx.ring("bloodlinesmp:verdant_bloom|happy_villager|crit", fx.x, fx.y + 0.2, fx.z, 1.5 * fx.scale, 24, 0.1, 0.15);
         }

         fx.helix("bloodlinesmp:verdant_bloom|happy_villager|crit", fx.x, fx.y, fx.z, fx.y + 2.2, 0.9 * fx.scale, 2.0, 10, (double)t * 0.6);
         return t < 14;
      });
      engine.register("verdant_thorn_lash", (fx, t) -> {
         if (t == 0) {
            double length = 6.0 * fx.scale;
            fx.line("bloodlinesmp:verdant_thorn_lash|composter|happy_villager", fx.x - fx.dx * length, fx.y + 1.0 - fx.dy * length, fx.z - fx.dz * length, fx.x, fx.y + 1.0, fx.z, 40, 0.4);
            fx.burst("bloodlinesmp:verdant_thorn_lash|composter|happy_villager", fx.x, fx.y + 1.0, fx.z, 0.3, 20);
         }

         return t < 3;
      });
      engine.register("verdant_spore_cloud", (fx, t) -> {
         if (t % 2 == 0) {
            fx.disc("bloodlinesmp:verdant_spore_cloud|spore_blossom_air|happy_villager", fx.x, fx.y + 0.5, fx.z, 4.0 * fx.scale, 10, 0.02);
         }

         if (t % 10 == 0) {
            fx.column("bloodlinesmp:verdant_spore_cloud|spore_blossom_air|happy_villager", fx.x, fx.z, fx.y, fx.y + 2.0, 3.0 * fx.scale, 8, 0.03);
         }

         return t < 160;
      });
      engine.register("verdant_thornguard", (fx, t) -> {
         if (t == 0) {
            fx.ring("bloodlinesmp:verdant_thornguard|composter|crit", fx.x, fx.y + 0.2, fx.z, 1.4 * fx.scale, 20, 0.12, 0.05);
         }

         fx.helix("bloodlinesmp:verdant_thornguard|composter|crit", fx.x, fx.y, fx.z, fx.y + 2.0, 1.0 * fx.scale, 2.0, 12, (double)t * 0.5);
         return t < 30;
      });
      engine.register("verdant_grove", (fx, t) -> {
         if (t == 0) {
            fx.burst("bloodlinesmp:verdant_grove|happy_villager|crit", fx.x, fx.y + 0.5, fx.z, 0.3, 30);
         }

         if (t % 2 == 0) {
            fx.ring("bloodlinesmp:verdant_grove|happy_villager|crit", fx.x, fx.y + 0.2, fx.z, fx.scale * Math.min(8.0, 1.0 + (double)t * 0.5), 32, 0.0, 0.05);
         }

         if (t % 4 == 0) {
            fx.column("bloodlinesmp:verdant_grove|spore_blossom_air|happy_villager", fx.x, fx.z, fx.y, fx.y + 3.0, 7.0 * fx.scale, 10, 0.04);
         }

         return t < 240;
      });

      // ---- Sanguine
      engine.register("sanguine_blood_lash", (fx, t) -> {
         if (t == 0) {
            double length = 6.0 * fx.scale;
            fx.line("bloodlinesmp:sanguine_blood_lash|bloodlinesmp:blood_droplet|damage_indicator|crit", fx.x - fx.dx * length, fx.y + 1.0 - fx.dy * length, fx.z - fx.dz * length, fx.x, fx.y + 1.0, fx.z, 40, 0.4);
            fx.burst("bloodlinesmp:blood_droplet|crimson_spore|crit", fx.x, fx.y + 1.0, fx.z, 0.3, 20);
         }

         return t < 3;
      });
      engine.register("sanguine_crimson_pact", (fx, t) -> {
         if (t < 10) {
            fx.ring("bloodlinesmp:sanguine_crimson_pact|bloodlinesmp:blood_droplet|crimson_spore|crit", fx.x, fx.y + 1.0, fx.z, 1.6 * fx.scale * (1.0 - (double)t / 10.0) + 0.2, 16, -0.08, 0.02);
         }

         fx.helix("bloodlinesmp:blood_droplet|crimson_spore|crit", fx.x, fx.y, fx.z, fx.y + 2.0, 0.8 * fx.scale, 2.0, 10, (double)t * 0.5);
         return t < 14;
      });
      engine.register("sanguine_hemorrhage", (fx, t) -> {
         if (t == 0) {
            fx.burst("bloodlinesmp:sanguine_hemorrhage|bloodlinesmp:blood_droplet|damage_indicator|crit", fx.x, fx.y + 1.0, fx.z, 0.25, 20);
         }

         fx.column("bloodlinesmp:sanguine_hemorrhage|bloodlinesmp:blood_droplet|damage_indicator|crit", fx.x, fx.z, fx.y, fx.y + 2.4, 0.6 * fx.scale, 8, -0.1);
         return t < 24;
      });
      engine.register("sanguine_blood_pool", (fx, t) -> {
         if (t == 0) {
            fx.ring("bloodlinesmp:sanguine_blood_pool|bloodlinesmp:blood_droplet|crimson_spore|crit", fx.x, fx.y + 0.1, fx.z, 5.0 * fx.scale, 36, 0.0, 0.03);
         }

         if (t % 2 == 0) {
            fx.disc("bloodlinesmp:sanguine_blood_pool|bloodlinesmp:blood_droplet|crimson_spore|crit", fx.x, fx.y + 0.1, fx.z, 5.0 * fx.scale, 10, 0.03);
         }

         return t < 160;
      });
      engine.register("sanguine_crimson_rage", (fx, t) -> {
         if (t == 0) {
            fx.burst("bloodlinesmp:sanguine_crimson_rage|bloodlinesmp:blood_droplet|crimson_spore|crit", fx.x, fx.y + 1.0, fx.z, 0.4, 40);
         }

         if (t % 4 == 0) {
            fx.ring("bloodlinesmp:sanguine_crimson_rage|bloodlinesmp:blood_droplet|crimson_spore|crit", fx.x, fx.y + 0.2, fx.z, 1.4 * fx.scale, 16, 0.1, 0.08);
         }

         fx.helix("bloodlinesmp:sanguine_crimson_rage|crimson_spore|crit", fx.x, fx.y, fx.z, fx.y + 2.2, 0.9 * fx.scale, 2.0, 8, (double)t * 0.5);
         return t < 200;
      });

      // ---- Shrieker
      engine.register("shrieker_sonic_charge", (fx, t) -> {
         fx.ring("bloodlinesmp:sculk_pulse|sculk_soul|soul", fx.x, fx.y + 1.0, fx.z, 2.0 * fx.scale * (1.0 - (double)t / 16.0) + 0.3, 14, -0.05, 0.0);
         if (t % 4 == 0) {
            fx.column("bloodlinesmp:darkness_wisp|sculk_soul|soul", fx.x, fx.z, fx.y, fx.y + 2.0, 0.6 * fx.scale, 4, 0.03);
         }

         return t < 16;
      });
      engine.register("shrieker_sonic_boom", (fx, t) -> {
         double length = 15.0 * fx.scale;
         if (t == 0) {
            fx.burst("bloodlinesmp:shrieker_sonic_wave|sonic_boom|crit", fx.x, fx.y, fx.z, 0.3, 14);
         }

         fx.line("bloodlinesmp:shrieker_sonic_wave|sonic_boom|crit", fx.x, fx.y, fx.z, fx.x + fx.dx * length, fx.y + fx.dy * length, fx.z + fx.dz * length, t == 0 ? 60 : 24, 0.0);
         return t < 4;
      });
      engine.register("shrieker_sculk_spread", (fx, t) -> {
         if (t == 0) {
            fx.ring("bloodlinesmp:shrieker_sculk_spread|sculk_soul|soul", fx.x, fx.y + 0.1, fx.z, 5.0 * fx.scale, 36, 0.0, 0.03);
         }

         if (t % 3 == 0) {
            fx.disc("bloodlinesmp:shrieker_sculk_spread|sculk_soul|soul", fx.x, fx.y + 0.1, fx.z, 5.0 * fx.scale, 12, 0.02);
         }

         return t < 200;
      });
      engine.register("shrieker_shriek", (fx, t) -> {
         if (t == 0) {
            fx.burst("bloodlinesmp:shrieker_shriek|sculk_soul|soul", fx.x, fx.y + 1.0, fx.z, 0.3, 24);
         }

         if (t % 2 == 0) {
            fx.ring("bloodlinesmp:shrieker_shriek|sculk_soul|soul", fx.x, fx.y + 1.0, fx.z, fx.scale * Math.min(12.0, 1.0 + (double)t * 1.5), 40, 0.0, 0.02);
         }

         return t < 10;
      });
      engine.register("shrieker_wardens_gaze", (fx, t) -> {
         if (t % 4 == 0) {
            fx.ring("bloodlinesmp:shrieker_wardens_gaze|sculk_soul|soul", fx.x, fx.y + 1.0, fx.z, 1.0 * fx.scale, 12, 0.0, 0.05);
         }

         fx.column("bloodlinesmp:shrieker_wardens_gaze|sculk_soul|soul", fx.x, fx.z, fx.y, fx.y + 2.4, 0.5 * fx.scale, 2, 0.04);
         return t < 160;
      });
      engine.register("shrieker_deep_dark", (fx, t) -> {
         if (t % 4 == 0) {
            fx.ring("bloodlinesmp:sculk_pulse|bloodlinesmp:darkness_wisp|sculk_soul|soul", fx.x, fx.y + 0.3, fx.z, 10.0 * fx.scale, 48, 0.0, 0.03);
         }

         if (t % 3 == 0) {
            fx.disc("bloodlinesmp:shrieker_deep_dark|bloodlinesmp:darkness_wisp|soul", fx.x, fx.y + 0.1, fx.z, 10.0 * fx.scale, 16, 0.02);
         }

         return t < 240;
      });
   }
}
