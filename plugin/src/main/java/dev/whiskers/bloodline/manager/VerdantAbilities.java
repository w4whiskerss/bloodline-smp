package dev.whiskers.bloodline.manager;

import dev.whiskers.bloodline.BloodlinePlugin;
import dev.whiskers.bloodline.util.PassiveEffects;
import dev.whiskers.bloodline.util.ServerCompat;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.bukkit.Location;
import org.bukkit.Sound;
import org.bukkit.SoundCategory;
import org.bukkit.World;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityDamageEvent.DamageCause;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;

/**
 * Verdant: nature. Heals itself, poisons enemies and outlasts people. It has no ally mechanics (the plugin has no
 * concept of allies), so everything here is either about the caster or about enemies.
 */
public final class VerdantAbilities implements ExtraBloodlineHud {
   private static final String[] KEYS = new String[]{"verdant.bloom", "verdant.thorn_lash", "verdant.spore_cloud", "verdant.thornguard", "verdant.grove"};
   private static final String[] NAMES = new String[]{"Bloom", "Thorn Lash", "Spore Cloud", "Thornguard", "Verdant Grove"};
   private static final String[] CONFIG_PATHS = new String[]{"bloom", "thorn-lash", "spore-cloud", "thornguard", "grove"};
   private static final long[] MIN_COOLDOWN_SECONDS = new long[]{20L, 12L, 60L, 90L, 180L};
   private final BloodlinePlugin plugin;
   private final BloodlineManager manager;
   private final Map<UUID, Long> thornguardUntil = new ConcurrentHashMap<UUID, Long>();
   private final Map<UUID, Long> groveUntil = new ConcurrentHashMap<UUID, Long>();
   private boolean reflecting;

   VerdantAbilities(BloodlinePlugin plugin, BloodlineManager manager) {
      this.plugin = plugin;
      this.manager = manager;
   }

   // ---------------------------------------------------------------- HUD tables

   public String key(int slot) {
      return slot >= 0 && slot < KEYS.length ? KEYS[slot] : null;
   }

   public String name(int slot) {
      return slot >= 0 && slot < NAMES.length ? NAMES[slot] : "Locked";
   }

   public String timerLabel() {
      return "Verdant Grove";
   }

   public long timerRemaining(Player player) {
      return Math.max(0L, this.groveUntil.getOrDefault(player.getUniqueId(), 0L) - System.currentTimeMillis());
   }

   public long timerTotal(Player player) {
      return (this.groveSeconds(this.level(player))) * 1000L;
   }

   /** The shortest cooldown an ability can be reduced to (used both when starting a cooldown and for the HUD overlay). */
   public static long minSeconds(int slot) {
      return MIN_COOLDOWN_SECONDS[slot];
   }

   /** Total cooldown of an ability at the given level, for the HUD cooldown overlay. */
   long cooldownMillis(String key, int level) {
      for (int slot = 0; slot < KEYS.length; ++slot) {
         if (KEYS[slot].equals(key)) {
            long base = this.plugin.getConfig().getLong("bloodlines.verdant." + CONFIG_PATHS[slot] + ".cooldown-seconds");
            long reduction = this.plugin.getConfig().getLong("bloodlines.verdant." + CONFIG_PATHS[slot] + ".cooldown-reduction-per-level");
            return Math.max(MIN_COOLDOWN_SECONDS[slot], base - (long)Math.max(0, level - 1) * reduction) * 1000L;
         }
      }

      return 0L;
   }

   // ---------------------------------------------------------------- config helpers

   private double cfg(String path, double fallback) {
      return this.plugin.getConfig().getDouble("bloodlines.verdant." + path, fallback);
   }

   private int level(Player player) {
      return Math.max(1, this.manager.profile(player).activeLevel());
   }

   private long groveSeconds(int level) {
      return (long)(this.cfg("grove.duration-seconds", 12.0) + (double)Math.max(0, level - 1) * this.cfg("grove.duration-seconds-per-level", 1.0));
   }

   private static PotionEffectType effect(String... names) {
      return ServerCompat.effect(names);
   }

   private void heal(Player player, double amount) {
      player.setHealth(Math.min(player.getMaxHealth(), player.getHealth() + amount));
   }

   // ---------------------------------------------------------------- passive

   /** Runs once a second while Verdant is the active bloodline. */
   public void applyPassive(Player player) {
      player.removePotionEffect(PotionEffectType.POISON);
      if (this.isInDaylight(player)) {
         player.addPotionEffect(new PotionEffect(effect("REGENERATION"), 60, 0, true, false, true));
      } else {
         PassiveEffects.remove(player, effect("REGENERATION"));
      }
   }

   public void removePassive(Player player) {
      PassiveEffects.remove(player, effect("REGENERATION"));
   }

   private boolean isInDaylight(Player player) {
      World world = player.getWorld();
      return world.getEnvironment() == World.Environment.NORMAL && world.getTime() < 12000L && !world.hasStorm() && player.getLocation().getBlock().getLightFromSky() >= 14;
   }

   /** Poison immunity: stops the effect being applied at all. */
   public boolean blocksEffect(Player player, PotionEffectType type) {
      return type != null && type.equals(PotionEffectType.POISON);
   }

   /** Verdant takes extra fire damage. */
   public void modifyIncomingDamage(Player player, double originalDamage, EntityDamageEvent event) {
      DamageCause cause = event.getCause();
      if (cause == DamageCause.FIRE || cause == DamageCause.FIRE_TICK || cause == DamageCause.LAVA || cause == DamageCause.HOT_FLOOR) {
         event.setDamage(originalDamage * this.cfg("passive.fire-damage-multiplier", 1.25));
      }
   }

   // ---------------------------------------------------------------- abilities

   /** Primary: heals the caster. */
   public void bloom(Player player) {
      int level = this.level(player);
      this.heal(player, this.cfg("bloom.heal", 8.0) + (double)(level - 1) * this.cfg("bloom.heal-per-level", 1.0));
      int regenTicks = (int)(this.cfg("bloom.regeneration-seconds", 5.0) * 20.0);
      player.addPotionEffect(new PotionEffect(effect("REGENERATION"), regenTicks, 0, true, true, true));
      this.manager.fx().play("verdant_bloom", player.getLocation(), null, 1.0, () -> ServerCompat.spawnParticle(player.getWorld(), "HAPPY_VILLAGER|VILLAGER_HAPPY", player.getLocation().add((double)0.0F, (double)1.0F, (double)0.0F), 30, 0.5, 0.7, 0.5, 0.02));
      player.getWorld().playSound(player.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, SoundCategory.PLAYERS, 1.0F, 1.5F);
   }

   /** Secondary: vine whip on the enemy in sight. @return false if there is nobody to hit */
   public boolean thornLash(Player player) {
      LivingEntity target = this.manager.findLivingTarget(player, this.cfg("thorn-lash.range", 14.0), 1.25);
      if (target == null) {
         return false;
      } else {
         int level = this.level(player);
         target.damage(this.cfg("thorn-lash.damage", 4.0) + (double)(level - 1) * this.cfg("thorn-lash.damage-per-level", 0.5), player);
         target.addPotionEffect(new PotionEffect(PotionEffectType.POISON, 100, 1, true, true, true));
         target.addPotionEffect(new PotionEffect(effect("SLOWNESS", "SLOW"), 60, 0, true, true, true));
         this.heal(player, this.cfg("thorn-lash.self-heal", 1.0));
         Location where = target.getLocation();
         double distance = where.distance(player.getLocation());
         this.manager.fx().play("verdant_thorn_lash", where, where.toVector().subtract(player.getLocation().toVector()), Math.max(0.5, Math.min(5.0, distance / 6.0)), () -> ServerCompat.spawnParticle(target.getWorld(), "COMPOSTER", target.getLocation().add((double)0.0F, (double)1.0F, (double)0.0F), 25, 0.4, 0.6, 0.4, 0.04));
         player.getWorld().playSound(player.getLocation(), Sound.ENTITY_PLAYER_ATTACK_SWEEP, SoundCategory.PLAYERS, 1.0F, 0.8F);
         return true;
      }
   }

   /** Special: a poison cloud on the spot. Enemies inside are poisoned and weakened, the caster regenerates. */
   public void sporeCloud(Player player) {
      int level = this.level(player);
      Location center = player.getLocation().clone();
      double radius = this.cfg("spore-cloud.radius", 4.0) + (double)(level - 1) * this.cfg("spore-cloud.radius-per-level", 0.25);
      int seconds = (int)(this.cfg("spore-cloud.duration-seconds", 8.0) + (double)(level - 1) * this.cfg("spore-cloud.duration-seconds-per-level", 0.0));
      this.manager.fx().play("verdant_spore_cloud", center, null, Math.max(0.5, radius / 4.0), null);
      this.repeat(seconds, (tick) -> {
         for (LivingEntity entity : center.getNearbyLivingEntities(radius)) {
            if (entity.equals(player)) {
               entity.addPotionEffect(new PotionEffect(effect("REGENERATION"), 40, 0, true, false, true));
            } else if (this.manager.isEnemyTarget(player, entity)) {
               entity.addPotionEffect(new PotionEffect(PotionEffectType.POISON, 60, 0, true, true, true));
               entity.addPotionEffect(new PotionEffect(effect("WEAKNESS"), 60, 0, true, true, true));
            }
         }

         this.manager.fx().playVanillaOnly(center, () -> ServerCompat.spawnParticle(center.getWorld(), "SPORE_BLOSSOM_AIR|HAPPY_VILLAGER|VILLAGER_HAPPY", center.clone().add((double)0.0F, 0.5, (double)0.0F), 40, radius / 2.0, 0.6, radius / 2.0, 0.01));
      });
   }

   /** Fourth: for a few seconds melee attackers are hurt and poisoned, and the caster resists damage. */
   public void thornguard(Player player) {
      int seconds = (int)this.cfg("thornguard.duration-seconds", 10.0);
      this.thornguardUntil.put(player.getUniqueId(), System.currentTimeMillis() + (long)seconds * 1000L);
      player.addPotionEffect(new PotionEffect(effect("RESISTANCE", "DAMAGE_RESISTANCE"), seconds * 20, 0, true, true, true));
      this.manager.fx().play("verdant_thornguard", player.getLocation(), null, 1.0, () -> ServerCompat.spawnParticle(player.getWorld(), "COMPOSTER", player.getLocation().add((double)0.0F, (double)1.0F, (double)0.0F), 40, 0.6, 0.8, 0.6, 0.02));
      player.getWorld().playSound(player.getLocation(), Sound.BLOCK_GRASS_BREAK, SoundCategory.PLAYERS, 1.0F, 0.7F);
   }

   /** Called when a player takes damage from another entity: Thornguard hurts melee attackers. */
   public void onHit(Player victim, EntityDamageByEntityEvent event) {
      Long until = this.thornguardUntil.get(victim.getUniqueId());
      if (until != null && until > System.currentTimeMillis() && !this.reflecting && event.getDamager() instanceof LivingEntity && !event.getDamager().equals(victim)) {
         LivingEntity attacker = (LivingEntity)event.getDamager();
         this.reflecting = true;

         try {
            attacker.damage(this.cfg("thornguard.reflect-damage", 3.0), victim);
            attacker.addPotionEffect(new PotionEffect(PotionEffectType.POISON, 80, 0, true, true, true));
         } finally {
            this.reflecting = false;
         }
      }
   }

   /** Fifth: a grove around the spot that heals the caster and poisons and slows everyone else. */
   public void grove(Player player) {
      int level = this.level(player);
      Location center = player.getLocation().clone();
      double radius = this.cfg("grove.radius", 8.0);
      int seconds = (int)this.groveSeconds(level);
      this.groveUntil.put(player.getUniqueId(), System.currentTimeMillis() + (long)seconds * 1000L);
      this.manager.fx().play("verdant_grove", center, null, Math.max(0.5, radius / 8.0), null);
      double healPerSecond = this.cfg("grove.heal-per-second", 2.0);
      this.repeat(seconds, (tick) -> {
         for (LivingEntity entity : center.getNearbyLivingEntities(radius)) {
            if (entity.equals(player)) {
               this.heal(player, healPerSecond);
               entity.addPotionEffect(new PotionEffect(effect("ABSORPTION"), 60, 1, true, true, true));
            } else if (this.manager.isEnemyTarget(player, entity)) {
               entity.addPotionEffect(new PotionEffect(PotionEffectType.POISON, 60, 1, true, true, true));
               entity.addPotionEffect(new PotionEffect(effect("SLOWNESS", "SLOW"), 40, 0, true, true, true));
            }
         }

         this.manager.fx().playVanillaOnly(center, () -> ServerCompat.spawnParticle(center.getWorld(), "HAPPY_VILLAGER|VILLAGER_HAPPY", center.clone().add((double)0.0F, 0.5, (double)0.0F), 50, radius / 2.0, 0.8, radius / 2.0, 0.02));
      });
   }

   // ---------------------------------------------------------------- housekeeping

   public void forget(UUID uuid) {
      this.thornguardUntil.remove(uuid);
      this.groveUntil.remove(uuid);
   }

   /** Runs {@code action} now and then once a second, {@code seconds} times in total. */
   private void repeat(int seconds, java.util.function.IntConsumer action) {
      new BukkitRunnable() {
         private int tick;

         public void run() {
            if (this.tick >= Math.max(1, seconds)) {
               this.cancel();
            } else {
               action.accept(this.tick);
               ++this.tick;
            }
         }
      }.runTaskTimer(this.plugin, 0L, 20L);
   }

   /** Used by the damage listener to tell whether an entity is protected by Thornguard (for tests and the HUD). */
   boolean isThornguarded(Entity entity) {
      Long until = this.thornguardUntil.get(entity.getUniqueId());
      return until != null && until > System.currentTimeMillis();
   }
}
