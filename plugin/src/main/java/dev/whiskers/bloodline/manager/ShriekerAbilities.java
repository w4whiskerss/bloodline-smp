package dev.whiskers.bloodline.manager;

import dev.whiskers.bloodline.BloodlinePlugin;
import dev.whiskers.bloodline.util.PassiveEffects;
import dev.whiskers.bloodline.util.ServerCompat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.IntConsumer;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.SoundCategory;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.BlockState;
import org.bukkit.block.TileState;
import org.bukkit.block.data.BlockData;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent.DamageCause;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

/**
 * Shrieker: sculk and darkness. Sound, silence and spreading sculk. It is immune to the Darkness effect (so it
 * counters Voider's Darkened) and is strongest in the dark.
 */
public final class ShriekerAbilities implements ExtraBloodlineHud {
   private static final String[] KEYS = new String[]{"shrieker.sonic_boom", "shrieker.sculk_spread", "shrieker.shriek", "shrieker.wardens_gaze", "shrieker.deep_dark"};
   private static final String[] NAMES = new String[]{"Sonic Boom", "Sculk Spread", "Shriek", "Warden's Gaze", "Deep Dark"};
   private static final String[] CONFIG_PATHS = new String[]{"sonic-boom", "sculk-spread", "shriek", "wardens-gaze", "deep-dark"};
   private static final long[] MIN_COOLDOWN_SECONDS = new long[]{25L, 30L, 90L, 60L, 180L};
   private final BloodlinePlugin plugin;
   private final BloodlineManager manager;
   private final Map<UUID, Long> silencedUntil = new ConcurrentHashMap<UUID, Long>();
   private final Map<UUID, Mark> marks = new ConcurrentHashMap<UUID, Mark>();
   private final Map<UUID, Long> deepDarkUntil = new ConcurrentHashMap<UUID, Long>();
   /** Temporary sculk placed by Sculk Spread, with what was there before. */
   private final Map<SculkBlock, BlockData> sculk = new ConcurrentHashMap<SculkBlock, BlockData>();
   private boolean abilityDamage;

   private record Mark(UUID caster, long until) {
   }

   private record SculkBlock(UUID world, int x, int y, int z) {
      static SculkBlock of(Block block) {
         return new SculkBlock(block.getWorld().getUID(), block.getX(), block.getY(), block.getZ());
      }
   }

   ShriekerAbilities(BloodlinePlugin plugin, BloodlineManager manager) {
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
      return "Deep Dark";
   }

   public long timerRemaining(Player player) {
      return Math.max(0L, this.deepDarkUntil.getOrDefault(player.getUniqueId(), 0L) - System.currentTimeMillis());
   }

   public long timerTotal(Player player) {
      return this.deepDarkSeconds(this.level(player)) * 1000L;
   }

   public static long minSeconds(int slot) {
      return MIN_COOLDOWN_SECONDS[slot];
   }

   long cooldownMillis(String key, int level) {
      for (int slot = 0; slot < KEYS.length; ++slot) {
         if (KEYS[slot].equals(key)) {
            long base = this.plugin.getConfig().getLong("bloodlines.shrieker." + CONFIG_PATHS[slot] + ".cooldown-seconds");
            long reduction = this.plugin.getConfig().getLong("bloodlines.shrieker." + CONFIG_PATHS[slot] + ".cooldown-reduction-per-level");
            return Math.max(MIN_COOLDOWN_SECONDS[slot], base - (long)Math.max(0, level - 1) * reduction) * 1000L;
         }
      }

      return 0L;
   }

   // ---------------------------------------------------------------- helpers

   private double cfg(String path, double fallback) {
      return this.plugin.getConfig().getDouble("bloodlines.shrieker." + path, fallback);
   }

   private int level(Player player) {
      return Math.max(1, this.manager.profile(player).activeLevel());
   }

   private long deepDarkSeconds(int level) {
      return (long)(this.cfg("deep-dark.duration-seconds", 12.0) + (double)Math.max(0, level - 1) * this.cfg("deep-dark.duration-seconds-per-level", 1.0));
   }

   private static PotionEffectType effect(String... names) {
      return ServerCompat.effect(names);
   }

   private boolean isDark(Player player) {
      return player.getLocation().getBlock().getLightLevel() <= (int)this.cfg("passive.dark-light-level", 4.0);
   }

   /**
    * Damage that ignores armour but still counts as the caster's kill. If it would kill, it is dealt as normal
    * damage instead so totems, death messages and drops all behave normally.
    */
   private void trueDamage(LivingEntity target, double amount, Player source) {
      double scaled = amount * this.markMultiplier(target, source);
      this.abilityDamage = true;

      try {
         if (target.getHealth() - scaled <= 0.5) {
            target.damage(scaled + 1000.0, source);
         } else {
            target.damage(0.01, source);
            if (!target.isDead()) {
               target.setHealth(Math.max(0.5, target.getHealth() - scaled));
            }
         }
      } finally {
         this.abilityDamage = false;
      }
   }

   private double markMultiplier(LivingEntity target, Player source) {
      Mark mark = this.marks.get(target.getUniqueId());
      return mark != null && mark.until() > System.currentTimeMillis() && mark.caster().equals(source.getUniqueId()) ? this.cfg("wardens-gaze.damage-multiplier", 1.2) : 1.0;
   }

   // ---------------------------------------------------------------- passive

   public void applyPassive(Player player) {
      if (this.isDark(player)) {
         player.addPotionEffect(new PotionEffect(effect("SPEED"), 60, 0, true, false, true));
      } else {
         PassiveEffects.remove(player, effect("SPEED"));
      }
   }

   public void removePassive(Player player) {
      PassiveEffects.remove(player, effect("SPEED"));
   }

   /** Immune to the Darkness effect. */
   public boolean blocksEffect(Player player, PotionEffectType type) {
      return type != null && type.equals(effect("DARKNESS"));
   }

   /** Melee hits: stronger in the dark, and stronger against a target marked by Warden's Gaze. */
   public void onDealDamage(Player attacker, EntityDamageByEntityEvent event) {
      if (!this.abilityDamage && event.getDamager().equals(attacker) && (event.getCause() == DamageCause.ENTITY_ATTACK || event.getCause() == DamageCause.ENTITY_SWEEP_ATTACK)) {
         double multiplier = 1.0;
         if (this.isDark(attacker)) {
            multiplier *= this.cfg("passive.dark-damage-multiplier", 1.1);
         }

         if (event.getEntity() instanceof LivingEntity victim) {
            multiplier *= this.markMultiplier(victim, attacker);
         }

         if (multiplier != 1.0) {
            event.setDamage(event.getDamage() * multiplier);
         }
      }
   }

   // ---------------------------------------------------------------- abilities

   /** Primary: the Warden's sonic boom. A short charge-up, then a line that ignores armour. */
   public void sonicBoom(Player player) {
      int windup = (int)this.cfg("sonic-boom.windup-ticks", 16.0);
      this.manager.fx().play("shrieker_sonic_charge", player.getLocation(), null, 1.0, () -> ServerCompat.spawnParticle(player.getWorld(), "SCULK_SOUL|SOUL", player.getLocation().add((double)0.0F, (double)1.0F, (double)0.0F), 20, 0.4, 0.6, 0.4, 0.02));
      player.getWorld().playSound(player.getLocation(), ServerCompat.sound("ENTITY_WARDEN_SONIC_CHARGE", "ENTITY_GUARDIAN_ATTACK"), SoundCategory.PLAYERS, 1.0F, 1.0F);
      this.plugin.getServer().getScheduler().runTaskLater(this.plugin, () -> {
         if (player.isOnline() && !player.isDead()) {
            this.fireSonicBoom(player);
         }

      }, (long)Math.max(1, windup));
   }

   private void fireSonicBoom(Player player) {
      double range = this.cfg("sonic-boom.range", 15.0);
      Location eye = player.getEyeLocation();
      Vector dir = eye.getDirection().normalize();
      int level = this.level(player);
      double damage = this.cfg("sonic-boom.damage", 8.0) + (double)(level - 1) * this.cfg("sonic-boom.damage-per-level", 0.5);
      double knockback = this.cfg("sonic-boom.knockback", 1.5);
      Location middle = eye.clone().add(dir.clone().multiply(range / 2.0));

      for (LivingEntity entity : middle.getNearbyLivingEntities(range / 2.0 + 1.5)) {
         if (!entity.equals(player) && this.manager.isEnemyTarget(player, entity)) {
            Vector toEntity = entity.getLocation().add((double)0.0F, entity.getHeight() / 2.0, (double)0.0F).toVector().subtract(eye.toVector());
            double along = toEntity.dot(dir);
            if (along >= 0.0 && along <= range && toEntity.clone().subtract(dir.clone().multiply(along)).length() <= this.cfg("sonic-boom.width", 1.3)) {
               this.trueDamage(entity, damage, player);
               entity.setVelocity(entity.getVelocity().add(dir.clone().multiply(knockback).setY(0.3)));
            }
         }
      }

      this.manager.fx().play("shrieker_sonic_boom", eye, dir, Math.max(0.5, range / 15.0), () -> {
         for (int step = 1; step <= (int)range; step += 2) {
            ServerCompat.spawnParticle(eye.getWorld(), "SONIC_BOOM|CRIT", eye.clone().add(dir.clone().multiply((double)step)), 1);
         }

      });
      player.getWorld().playSound(player.getLocation(), ServerCompat.sound("ENTITY_WARDEN_SONIC_BOOM", "ENTITY_GENERIC_EXPLODE"), SoundCategory.PLAYERS, 1.5F, 1.0F);
   }

   /** Secondary: sculk spreads over the ground. Enemies on it are slowed and the caster is fast. */
   public void sculkSpread(Player player) {
      int level = this.level(player);
      Location center = player.getLocation().clone();
      double radius = this.cfg("sculk-spread.radius", 5.0) + (double)(level - 1) * this.cfg("sculk-spread.radius-per-level", 0.25);
      int seconds = (int)this.cfg("sculk-spread.duration-seconds", 10.0);
      List<SculkBlock> placed = this.placeSculk(center, radius);
      this.manager.fx().play("shrieker_sculk_spread", center, null, Math.max(0.5, radius / 5.0), null);
      this.repeat(seconds, (tick) -> {
         for (LivingEntity entity : center.getNearbyLivingEntities(radius + 1.0)) {
            if (this.sculk.containsKey(SculkBlock.of(entity.getLocation().subtract((double)0.0F, 0.1, (double)0.0F).getBlock()))) {
               if (entity.equals(player)) {
                  entity.addPotionEffect(new PotionEffect(effect("SPEED"), 40, 1, true, false, true));
               } else if (this.manager.isEnemyTarget(player, entity)) {
                  entity.addPotionEffect(new PotionEffect(effect("SLOWNESS", "SLOW"), 40, 1, true, true, true));
               }
            }
         }

         this.manager.fx().playVanillaOnly(center, () -> ServerCompat.spawnParticle(center.getWorld(), "SCULK_SOUL|SOUL", center.clone().add((double)0.0F, 0.3, (double)0.0F), 20, radius / 2.0, 0.2, radius / 2.0, 0.01));
      });
      this.plugin.getServer().getScheduler().runTaskLater(this.plugin, () -> this.restoreSculk(placed), (long)seconds * 20L + 5L);
   }

   /** Turns the top of the ground around {@code center} into sculk, remembering the original blocks. */
   private List<SculkBlock> placeSculk(Location center, double radius) {
      List<SculkBlock> placed = new ArrayList<SculkBlock>();
      World world = center.getWorld();
      int limit = (int)this.cfg("sculk-spread.max-blocks", 90.0);
      int reach = (int)Math.ceil(radius);

      for (int x = -reach; x <= reach && placed.size() < limit; ++x) {
         for (int z = -reach; z <= reach && placed.size() < limit; ++z) {
            if ((double)(x * x + z * z) <= radius * radius) {
               Block ground = this.groundBlock(world, center.getBlockX() + x, center.getBlockY() - 1, center.getBlockZ() + z);
               if (ground != null && !this.sculk.containsKey(SculkBlock.of(ground))) {
                  SculkBlock key = SculkBlock.of(ground);
                  this.sculk.put(key, ground.getBlockData().clone());
                  ground.setType(ServerCompat.SCULK_BLOCK, false);
                  placed.add(key);
               }
            }
         }
      }

      return placed;
   }

   /** A plain solid block with open air above it, at y or one block below (for slight slopes). */
   private Block groundBlock(World world, int x, int y, int z) {
      for (int dy = 0; dy >= -1; --dy) {
         Block block = world.getBlockAt(x, y + dy, z);
         BlockState state = block.getState();
         if (block.getType().isSolid() && block.getType().isBlock() && !(state instanceof TileState) && block.getType() != Material.BEDROCK && block.getType() != ServerCompat.SCULK_BLOCK && block.getRelative(0, 1, 0).isPassable()) {
            return block;
         }
      }

      return null;
   }

   private void restoreSculk(List<SculkBlock> blocks) {
      for (SculkBlock key : blocks) {
         BlockData original = this.sculk.remove(key);
         World world = this.plugin.getServer().getWorld(key.world());
         if (original != null && world != null) {
            Block block = world.getBlockAt(key.x(), key.y(), key.z());
            if (block.getType() == ServerCompat.SCULK_BLOCK) {
               block.setBlockData(original, false);
            }
         }
      }
   }

   /** Called when the plugin stops so no temporary sculk is left behind. */
   public void restoreAll() {
      this.restoreSculk(new ArrayList<SculkBlock>(this.sculk.keySet()));
   }

   public boolean isTemporarySculk(Block block) {
      return block != null && !this.sculk.isEmpty() && this.sculk.containsKey(SculkBlock.of(block));
   }

   /** Special: nearby players can't use abilities for a few seconds. */
   public void shriek(Player player) {
      double radius = this.cfg("shriek.radius", 12.0);
      long until = System.currentTimeMillis() + (long)(this.cfg("shriek.silence-seconds", 4.0) * 1000.0);
      this.manager.fx().play("shrieker_shriek", player.getLocation(), null, Math.max(0.5, radius / 12.0), () -> ServerCompat.spawnParticle(player.getWorld(), "SCULK_SOUL|SOUL", player.getLocation().add((double)0.0F, (double)1.0F, (double)0.0F), 40, 1.0, 0.8, 1.0, 0.05));
      player.getWorld().playSound(player.getLocation(), ServerCompat.sound("ENTITY_WARDEN_AGITATED", "ENTITY_RAVAGER_ROAR"), SoundCategory.PLAYERS, 1.5F, 0.8F);

      for (Player other : player.getWorld().getPlayers()) {
         if (!other.equals(player) && other.getLocation().distanceSquared(player.getLocation()) <= radius * radius && this.manager.isEnemyTarget(player, other)) {
            this.silencedUntil.put(other.getUniqueId(), until);
            this.manager.showPopup(other, "A Shriek silences you!", NamedTextColor.DARK_AQUA);
         }
      }
   }

   /** True while a Shriek stops this player using abilities. */
   public boolean isSilenced(Player player) {
      Long until = this.silencedUntil.get(player.getUniqueId());
      return until != null && until > System.currentTimeMillis();
   }

   /** Fourth: marks the nearest player. They glow and take extra damage from the caster. @return false if nobody is in range */
   public boolean wardensGaze(Player player) {
      double range = this.cfg("wardens-gaze.range", 30.0);
      Player nearest = null;
      double best = range * range;

      for (Player other : player.getWorld().getPlayers()) {
         double distance = other.getLocation().distanceSquared(player.getLocation());
         if (!other.equals(player) && distance <= best && this.manager.isEnemyTarget(player, other)) {
            best = distance;
            nearest = other;
         }
      }

      if (nearest == null) {
         return false;
      } else {
         Player target = nearest;
         int seconds = (int)this.cfg("wardens-gaze.duration-seconds", 8.0);
         this.marks.put(target.getUniqueId(), new Mark(player.getUniqueId(), System.currentTimeMillis() + (long)seconds * 1000L));
         target.addPotionEffect(new PotionEffect(effect("GLOWING"), seconds * 20, 0, true, false, false));
         this.manager.fx().play("shrieker_wardens_gaze", target.getLocation(), null, 1.0, () -> ServerCompat.spawnParticle(target.getWorld(), "SCULK_SOUL|SOUL", target.getLocation().add((double)0.0F, (double)1.0F, (double)0.0F), 30, 0.4, 0.8, 0.4, 0.03));
         player.getWorld().playSound(player.getLocation(), ServerCompat.sound("ENTITY_WARDEN_LISTENING", "ENTITY_ENDERMAN_STARE"), SoundCategory.PLAYERS, 1.0F, 1.0F);
         double speedRange = this.cfg("wardens-gaze.speed-range", 10.0);
         this.repeat(seconds, (tick) -> {
            if (player.isOnline() && target.isOnline() && target.getWorld().equals(player.getWorld()) && target.getLocation().distanceSquared(player.getLocation()) <= speedRange * speedRange) {
               player.addPotionEffect(new PotionEffect(effect("SPEED"), 40, 1, true, false, true));
            }

         });
         return true;
      }
   }

   /** Fifth: a zone of deep dark. Enemies are blinded, slowed, weakened and hurt; the caster is fast and tough. */
   public void deepDark(Player player) {
      int level = this.level(player);
      Location center = player.getLocation().clone();
      double radius = this.cfg("deep-dark.radius", 10.0);
      int seconds = (int)this.deepDarkSeconds(level);
      this.deepDarkUntil.put(player.getUniqueId(), System.currentTimeMillis() + (long)seconds * 1000L);
      this.manager.fx().play("shrieker_deep_dark", center, null, Math.max(0.5, radius / 10.0), null);
      player.getWorld().playSound(center, ServerCompat.sound("ENTITY_WARDEN_EMERGE", "ENTITY_WITHER_AMBIENT"), SoundCategory.PLAYERS, 1.5F, 0.8F);
      double pulse = this.cfg("deep-dark.pulse-damage", 3.0);
      this.repeat(seconds, (tick) -> {
         for (LivingEntity entity : center.getNearbyLivingEntities(radius)) {
            if (entity.equals(player)) {
               entity.addPotionEffect(new PotionEffect(effect("SPEED"), 40, 1, true, false, true));
               entity.addPotionEffect(new PotionEffect(effect("RESISTANCE", "DAMAGE_RESISTANCE"), 40, 0, true, false, true));
            } else if (this.manager.isEnemyTarget(player, entity)) {
               entity.addPotionEffect(new PotionEffect(effect("DARKNESS"), 60, 0, true, true, true));
               entity.addPotionEffect(new PotionEffect(effect("SLOWNESS", "SLOW"), 40, 1, true, true, true));
               entity.addPotionEffect(new PotionEffect(effect("WEAKNESS"), 40, 0, true, true, true));
               if (tick % 2 == 0) {
                  this.trueDamage(entity, pulse, player);
               }
            }
         }

         this.manager.fx().playVanillaOnly(center, () -> ServerCompat.spawnParticle(center.getWorld(), "SCULK_SOUL|SOUL", center.clone().add((double)0.0F, 0.5, (double)0.0F), 40, radius / 2.0, 0.8, radius / 2.0, 0.02));
      });
   }

   // ---------------------------------------------------------------- housekeeping

   public void forget(UUID uuid) {
      this.silencedUntil.remove(uuid);
      this.deepDarkUntil.remove(uuid);
      this.marks.remove(uuid);
   }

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
