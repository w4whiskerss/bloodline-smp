package dev.whiskers.bloodline.manager;

import dev.whiskers.bloodline.BloodlinePlugin;
import dev.whiskers.bloodline.util.PassiveEffects;
import dev.whiskers.bloodline.util.ServerCompat;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.IntConsumer;
import org.bukkit.Location;
import org.bukkit.Sound;
import org.bukkit.SoundCategory;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent.DamageCause;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;

/**
 * Sanguine: blood. Life steal, bleeding and trading health for power. Bleed damage is normal damage (armour applies)
 * attributed to the caster, so kills still count as player kills.
 */
public final class SanguineAbilities implements ExtraBloodlineHud {
   private static final String[] KEYS = new String[]{"sanguine.blood_lash", "sanguine.crimson_pact", "sanguine.hemorrhage", "sanguine.blood_pool", "sanguine.crimson_rage"};
   private static final String[] NAMES = new String[]{"Blood Lash", "Crimson Pact", "Hemorrhage", "Blood Pool", "Crimson Rage"};
   private static final String[] CONFIG_PATHS = new String[]{"blood-lash", "crimson-pact", "hemorrhage", "blood-pool", "crimson-rage"};
   private static final long[] MIN_COOLDOWN_SECONDS = new long[]{20L, 30L, 60L, 90L, 180L};
   private final BloodlinePlugin plugin;
   private final BloodlineManager manager;
   private final Map<UUID, Long> rageUntil = new ConcurrentHashMap<UUID, Long>();
   private final Map<UUID, Long> hemorrhageUntil = new ConcurrentHashMap<UUID, Long>();
   /** True while an ability is dealing its own damage, so that damage doesn't trigger life steal or Rage again. */
   private boolean abilityDamage;

   SanguineAbilities(BloodlinePlugin plugin, BloodlineManager manager) {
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
      return "Crimson Rage";
   }

   public long timerRemaining(Player player) {
      return Math.max(0L, this.rageUntil.getOrDefault(player.getUniqueId(), 0L) - System.currentTimeMillis());
   }

   public long timerTotal(Player player) {
      return (long)this.cfg("crimson-rage.duration-seconds", 10.0) * 1000L;
   }

   public static long minSeconds(int slot) {
      return MIN_COOLDOWN_SECONDS[slot];
   }

   long cooldownMillis(String key, int level) {
      for (int slot = 0; slot < KEYS.length; ++slot) {
         if (KEYS[slot].equals(key)) {
            long base = this.plugin.getConfig().getLong("bloodlines.sanguine." + CONFIG_PATHS[slot] + ".cooldown-seconds");
            long reduction = this.plugin.getConfig().getLong("bloodlines.sanguine." + CONFIG_PATHS[slot] + ".cooldown-reduction-per-level");
            return Math.max(MIN_COOLDOWN_SECONDS[slot], base - (long)Math.max(0, level - 1) * reduction) * 1000L;
         }
      }

      return 0L;
   }

   // ---------------------------------------------------------------- helpers

   private double cfg(String path, double fallback) {
      return this.plugin.getConfig().getDouble("bloodlines.sanguine." + path, fallback);
   }

   private int level(Player player) {
      return Math.max(1, this.manager.profile(player).activeLevel());
   }

   private static PotionEffectType effect(String... names) {
      return ServerCompat.effect(names);
   }

   private void heal(Player player, double amount) {
      if (amount > 0.0 && !player.isDead()) {
         player.setHealth(Math.min(player.getMaxHealth(), player.getHealth() + amount));
      }
   }

   private boolean isRaging(Player player) {
      Long until = this.rageUntil.get(player.getUniqueId());
      return until != null && until > System.currentTimeMillis();
   }

   /** Deals normal damage attributed to {@code source}, without triggering life steal or Rage. */
   private void hurt(LivingEntity target, double amount, Player source) {
      this.abilityDamage = true;

      try {
         target.damage(amount, source);
      } finally {
         this.abilityDamage = false;
      }
   }

   // ---------------------------------------------------------------- passive

   /** Runs once a second while Sanguine is the active bloodline. */
   public void applyPassive(Player player) {
      if (player.getHealth() / player.getMaxHealth() < this.cfg("passive.speed-below-health", 0.3)) {
         player.addPotionEffect(new PotionEffect(effect("SPEED"), 60, 0, true, false, true));
      } else {
         PassiveEffects.remove(player, effect("SPEED"));
      }
   }

   public void removePassive(Player player) {
      PassiveEffects.remove(player, effect("SPEED"));
   }

   /** Called for every melee hit by a Sanguine: Rage boosts the damage, and part of the damage heals the attacker. */
   public void onDealDamage(Player attacker, EntityDamageByEntityEvent event) {
      if (!this.abilityDamage && event.getDamager().equals(attacker) && (event.getCause() == DamageCause.ENTITY_ATTACK || event.getCause() == DamageCause.ENTITY_SWEEP_ATTACK)) {
         boolean raging = this.isRaging(attacker);
         if (raging) {
            event.setDamage(event.getDamage() * this.cfg("crimson-rage.damage-multiplier", 1.3));
         }

         double steal = raging ? this.cfg("crimson-rage.lifesteal", 0.3) : this.cfg("passive.lifesteal", 0.2);
         double cap = raging ? this.cfg("crimson-rage.lifesteal-max-per-hit", 4.0) : this.cfg("passive.lifesteal-max-per-hit", 2.0);
         this.heal(attacker, Math.min(cap, event.getFinalDamage() * steal));
      }
   }

   /** Hemorrhage stops all healing. */
   public boolean blocksRegeneration(Entity entity) {
      Long until = this.hemorrhageUntil.get(entity.getUniqueId());
      return until != null && until > System.currentTimeMillis();
   }

   // ---------------------------------------------------------------- abilities

   /** Primary: a whip on the enemy in sight. It bleeds and the caster heals. @return false if there's nobody to hit */
   public boolean bloodLash(Player player) {
      LivingEntity target = this.manager.findLivingTarget(player, this.cfg("blood-lash.range", 10.0), 1.25);
      if (target == null) {
         return false;
      } else {
         int level = this.level(player);
         this.hurt(target, this.cfg("blood-lash.damage", 5.0) + (double)(level - 1) * this.cfg("blood-lash.damage-per-level", 0.5), player);
         this.heal(player, this.cfg("blood-lash.self-heal", 2.0));
         this.bleed(target, player, (int)this.cfg("blood-lash.bleed-seconds", 5.0), this.cfg("blood-lash.bleed-damage-per-second", 1.0));
         Location where = target.getLocation();
         double distance = where.distance(player.getLocation());
         this.manager.fx().play("sanguine_blood_lash", where, where.toVector().subtract(player.getLocation().toVector()), Math.max(0.5, Math.min(5.0, distance / 6.0)), () -> ServerCompat.spawnParticle(target.getWorld(), "DAMAGE_INDICATOR|CRIT", target.getLocation().add((double)0.0F, (double)1.0F, (double)0.0F), 20, 0.3, 0.5, 0.3, 0.1));
         player.getWorld().playSound(player.getLocation(), Sound.ENTITY_PLAYER_ATTACK_SWEEP, SoundCategory.PLAYERS, 1.0F, 0.6F);
         return true;
      }
   }

   private void bleed(LivingEntity target, Player source, int seconds, double perSecond) {
      this.repeat(seconds, (tick) -> {
         if (!target.isDead()) {
            this.hurt(target, perSecond, source);
         }
      });
   }

   /** Secondary: pay health for Strength and Speed. @return false if the caster is too weak to pay */
   public boolean crimsonPact(Player player) {
      double cost = this.cfg("crimson-pact.health-cost", 4.0);
      if (player.getHealth() <= cost + 1.0) {
         return false;
      } else {
         player.setHealth(player.getHealth() - cost);
         int ticks = (int)(this.cfg("crimson-pact.duration-seconds", 10.0) * 20.0);
         player.addPotionEffect(new PotionEffect(effect("STRENGTH", "INCREASE_DAMAGE"), ticks, 1, true, true, true));
         player.addPotionEffect(new PotionEffect(effect("SPEED"), ticks, 0, true, true, true));
         this.manager.fx().play("sanguine_crimson_pact", player.getLocation(), null, 1.0, () -> ServerCompat.spawnParticle(player.getWorld(), "CRIMSON_SPORE|DAMAGE_INDICATOR", player.getLocation().add((double)0.0F, (double)1.0F, (double)0.0F), 30, 0.5, 0.8, 0.5, 0.05));
         player.getWorld().playSound(player.getLocation(), Sound.ENTITY_WITHER_HURT, SoundCategory.PLAYERS, 0.5F, 1.4F);
         return true;
      }
   }

   /** Special: the target bleeds a share of its max health every second and can't heal. @return false if there's nobody to hit */
   public boolean hemorrhage(Player player) {
      LivingEntity target = this.manager.findLivingTarget(player, this.cfg("hemorrhage.range", 20.0), 1.25);
      if (target == null) {
         return false;
      } else {
         int seconds = (int)this.cfg("hemorrhage.duration-seconds", 8.0);
         this.hemorrhageUntil.put(target.getUniqueId(), System.currentTimeMillis() + (long)seconds * 1000L);
         double share = this.cfg("hemorrhage.max-health-per-second", 0.03);
         this.manager.fx().play("sanguine_hemorrhage", target.getLocation(), null, 1.0, () -> ServerCompat.spawnParticle(target.getWorld(), "DAMAGE_INDICATOR|CRIT", target.getLocation().add((double)0.0F, (double)1.0F, (double)0.0F), 30, 0.4, 0.7, 0.4, 0.05));
         this.repeat(seconds, (tick) -> {
            if (!target.isDead()) {
               target.removePotionEffect(effect("REGENERATION"));
               this.hurt(target, Math.max(1.0, target.getMaxHealth() * share), player);
            }
         });
         return true;
      }
   }

   /** Fourth: a pool on the spot that slows and hurts enemies while healing the caster. */
   public void bloodPool(Player player) {
      int level = this.level(player);
      Location center = player.getLocation().clone();
      double radius = this.cfg("blood-pool.radius", 5.0) + (double)(level - 1) * this.cfg("blood-pool.radius-per-level", 0.25);
      int seconds = (int)this.cfg("blood-pool.duration-seconds", 8.0);
      double healCap = this.cfg("blood-pool.max-heal-per-second", 3.0);
      this.manager.fx().play("sanguine_blood_pool", center, null, Math.max(0.5, radius / 5.0), null);
      this.repeat(seconds, (tick) -> {
         double healed = 0.0;

         for (LivingEntity entity : center.getNearbyLivingEntities(radius)) {
            if (!entity.equals(player) && this.manager.isEnemyTarget(player, entity)) {
               entity.addPotionEffect(new PotionEffect(effect("SLOWNESS", "SLOW"), 30, 0, true, true, true));
               this.hurt(entity, this.cfg("blood-pool.damage-per-second", 1.0), player);
               if (healed < healCap) {
                  double amount = Math.min(this.cfg("blood-pool.heal-per-enemy", 1.0), healCap - healed);
                  this.heal(player, amount);
                  healed += amount;
               }
            }
         }

         this.manager.fx().playVanillaOnly(center, () -> ServerCompat.spawnParticle(center.getWorld(), "CRIMSON_SPORE|DAMAGE_INDICATOR", center.clone().add((double)0.0F, 0.3, (double)0.0F), 40, radius / 2.0, 0.3, radius / 2.0, 0.02));
      });
   }

   /** Fifth: more damage, more life steal and Speed II, then a crash. */
   public void crimsonRage(Player player) {
      int seconds = (int)this.cfg("crimson-rage.duration-seconds", 10.0);
      this.rageUntil.put(player.getUniqueId(), System.currentTimeMillis() + (long)seconds * 1000L);
      player.addPotionEffect(new PotionEffect(effect("SPEED"), seconds * 20, 1, true, true, true));
      this.manager.fx().play("sanguine_crimson_rage", player.getLocation(), null, 1.0, () -> ServerCompat.spawnParticle(player.getWorld(), "CRIMSON_SPORE|DAMAGE_INDICATOR", player.getLocation().add((double)0.0F, (double)1.0F, (double)0.0F), 60, 0.6, 0.9, 0.6, 0.05));
      player.getWorld().playSound(player.getLocation(), Sound.ENTITY_RAVAGER_ROAR, SoundCategory.PLAYERS, 0.8F, 1.2F);
      int crashTicks = (int)(this.cfg("crimson-rage.crash-seconds", 6.0) * 20.0);
      this.plugin.getServer().getScheduler().runTaskLater(this.plugin, () -> {
         if (player.isOnline() && !player.isDead()) {
            player.addPotionEffect(new PotionEffect(effect("WEAKNESS"), crashTicks, 1, true, true, true));
            player.addPotionEffect(new PotionEffect(effect("SLOWNESS", "SLOW"), crashTicks, 0, true, true, true));
         }

      }, (long)seconds * 20L);
   }

   // ---------------------------------------------------------------- housekeeping

   public void forget(UUID uuid) {
      this.rageUntil.remove(uuid);
      this.hemorrhageUntil.remove(uuid);
   }

   /** Runs {@code action} now and then once a second, {@code seconds} times in total. */
   private void repeat(int seconds, IntConsumer action) {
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
}
