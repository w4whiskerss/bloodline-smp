package dev.whiskers.bloodline.data;

import dev.whiskers.bloodline.BloodlinePlugin;
import dev.whiskers.bloodline.model.BloodlineType;
import dev.whiskers.bloodline.model.PlayerProfile;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.logging.Level;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;

public final class PlayerDataManager {
   private final BloodlinePlugin plugin;
   private final File dataDirectory;
   private final Map<UUID, PlayerProfile> cache = new HashMap();

   public PlayerDataManager(BloodlinePlugin plugin) {
      this.plugin = plugin;
      this.dataDirectory = new File(plugin.getDataFolder(), "players");
      if (!this.dataDirectory.exists()) {
         this.dataDirectory.mkdirs();
      }

   }

   /** The profile if it is currently loaded, without touching the disk. */
   public PlayerProfile cached(UUID uuid) {
      return (PlayerProfile)this.cache.get(uuid);
   }

   public PlayerProfile getOrCreate(UUID uuid) {
      return (PlayerProfile)this.cache.computeIfAbsent(uuid, this::loadProfile);
   }

   public void saveAsync(PlayerProfile profile) {
      YamlConfiguration yaml = this.serialize(profile);
      File file = this.fileFor(profile.uuid());
      this.plugin.getServer().getScheduler().runTaskAsynchronously(this.plugin, () -> {
         try {
            yaml.save(file);
         } catch (IOException exception) {
            this.plugin.getLogger().log(Level.SEVERE, "Failed to save profile " + String.valueOf(profile.uuid()), exception);
         }

      });
   }

   public void saveAllSync() {
      this.cache.values().forEach(this::saveSync);
   }

   public void saveSync(PlayerProfile profile) {
      YamlConfiguration yaml = this.serialize(profile);

      try {
         yaml.save(this.fileFor(profile.uuid()));
      } catch (IOException exception) {
         this.plugin.getLogger().log(Level.SEVERE, "Failed to save profile " + String.valueOf(profile.uuid()), exception);
      }

   }

   public void unload(UUID uuid) {
      PlayerProfile profile = (PlayerProfile)this.cache.remove(uuid);
      if (profile != null) {
         this.saveSync(profile);
      }

   }

   public List<KnownPlayerRecord> knownPlayers() {
      List<KnownPlayerRecord> players = new ArrayList();
      File[] files = this.dataDirectory.listFiles((dir, namex) -> namex.endsWith(".yml"));
      if (files == null) {
         return players;
      } else {
         for(File file : files) {
            String raw = file.getName().substring(0, file.getName().length() - 4);

            try {
               UUID uuid = UUID.fromString(raw);
               OfflinePlayer offlinePlayer = Bukkit.getOfflinePlayer(uuid);
               String name = offlinePlayer.getName();
               players.add(new KnownPlayerRecord(uuid, name != null && !name.isBlank() ? name : uuid.toString()));
            } catch (IllegalArgumentException var11) {
            }
         }

         players.sort(Comparator.comparing(KnownPlayerRecord::name, String.CASE_INSENSITIVE_ORDER));
         return players;
      }
   }

   private PlayerProfile loadProfile(UUID uuid) {
      File file = this.fileFor(uuid);
      if (!file.exists()) {
         PlayerProfile created = new PlayerProfile(uuid, this.rollInitialBloodline());
         created.setLevel(created.activeBloodline(), 1);
         created.setVoidSendCharges(2);
         created.setVoidSendLastRechargeAt(System.currentTimeMillis());
         created.setFreshAssignmentPending(true);
         return created;
      } else {
         YamlConfiguration yaml = YamlConfiguration.loadConfiguration(file);
         BloodlineType active = BloodlineType.fromKey(yaml.getString("active-bloodline", BloodlineType.AQUA.key()));
         if (active == null) {
            active = BloodlineType.AQUA;
         }

         PlayerProfile profile = new PlayerProfile(uuid, active);
         ConfigurationSection levelsSection = yaml.getConfigurationSection("levels");
         if (levelsSection != null) {
            for(String key : levelsSection.getKeys(false)) {
               BloodlineType type = BloodlineType.fromKey(key);
               if (type != null) {
                  profile.setLevel(type, levelsSection.getInt(key, 0));
               }
            }
         }

         if (!profile.owns(profile.activeBloodline())) {
            profile.setLevel(profile.activeBloodline(), 1);
         }

         ConfigurationSection cooldownSection = yaml.getConfigurationSection("cooldowns");
         if (cooldownSection != null) {
            for(String key : cooldownSection.getKeys(false)) {
               profile.setCooldown(key, cooldownSection.getLong(key));
            }
         }

         profile.setSpartanFlamingHandsUntil(yaml.getLong("spartan.flaming-hands-until", 0L));
         String cursedBy = yaml.getString("spartan.cursed-by");
         profile.setCursedBySpartan(cursedBy != null && !cursedBy.isBlank() ? UUID.fromString(cursedBy) : null);
         profile.setCursedUntil(yaml.getLong("spartan.cursed-until", 0L));
         profile.setVoidSendCharges(yaml.getInt("voider.void-send-charges", 2));
         profile.setVoidSendLastRechargeAt(yaml.getLong("voider.void-send-last-recharge-at", System.currentTimeMillis()));
         profile.setVoidDailyEffect(yaml.getString("voider.daily-effect"));
         profile.setVoidDailyEffectAssignedAt(yaml.getLong("voider.daily-effect-assigned-at", 0L));
         profile.setOmniBladeSpectatorLocked(yaml.getBoolean("omni-blade.spectator-locked", false));
         return profile;
      }
   }

   private YamlConfiguration serialize(PlayerProfile profile) {
      YamlConfiguration yaml = new YamlConfiguration();
      yaml.set("uuid", profile.uuid().toString());
      yaml.set("active-bloodline", profile.activeBloodline().key());

      for(Map.Entry<BloodlineType, Integer> entry : profile.levels().entrySet()) {
         yaml.set("levels." + ((BloodlineType)entry.getKey()).key(), entry.getValue());
      }

      for(Map.Entry<String, Long> entry : profile.cooldowns().entrySet()) {
         yaml.set("cooldowns." + (String)entry.getKey(), entry.getValue());
      }

      yaml.set("spartan.flaming-hands-until", profile.spartanFlamingHandsUntil());
      yaml.set("spartan.cursed-by", profile.cursedBySpartan() == null ? null : profile.cursedBySpartan().toString());
      yaml.set("spartan.cursed-until", profile.cursedUntil());
      yaml.set("voider.void-send-charges", profile.voidSendCharges());
      yaml.set("voider.void-send-last-recharge-at", profile.voidSendLastRechargeAt());
      yaml.set("voider.daily-effect", profile.voidDailyEffect());
      yaml.set("voider.daily-effect-assigned-at", profile.voidDailyEffectAssignedAt());
      yaml.set("omni-blade.spectator-locked", profile.omniBladeSpectatorLocked());
      return yaml;
   }

   private File fileFor(UUID uuid) {
      return new File(this.dataDirectory, String.valueOf(uuid) + ".yml");
   }

   public BloodlineType rollInitialBloodline() {
      if (this.plugin.getGameplaySettings().isPublicMode()) {
         return BloodlineType.randomBase();
      } else {
         double roll = Math.max((double)0.0F, Math.min((double)100.0F, Math.random() * (double)100.0F));
         return this.rollFromConfiguredChances(false);
      }
   }

   public BloodlineType rollNonVoiderBloodline() {
      return this.rollFromConfiguredChances(true);
   }

   private BloodlineType rollFromConfiguredChances(boolean excludeVoider) {
      List<BloodlineType> types = new ArrayList(List.of(BloodlineType.AQUA, BloodlineType.EARTHIAN, BloodlineType.SPARTAN, BloodlineType.RAIJU, BloodlineType.OTZI, BloodlineType.HERA, BloodlineType.VERDANT, BloodlineType.SANGUINE, BloodlineType.SHRIEKER));
      if (!excludeVoider) {
         types.add(BloodlineType.VOIDER);
      }

      double total = (double)0.0F;
      Map<BloodlineType, Double> chances = new HashMap();

      for(BloodlineType type : types) {
         double fallback = (double)100.0F / (double)types.size();
         double chance = Math.max((double)0.0F, this.plugin.getConfig().getDouble("first-join-selection.chances." + type.key(), fallback));
         chances.put(type, chance);
         total += chance;
      }

      if (total <= (double)0.0F) {
         return BloodlineType.AQUA;
      } else {
         double roll = Math.random() * total;
         double running = (double)0.0F;

         for(BloodlineType type : types) {
            running += (Double)chances.get(type);
            if (roll <= running) {
               return type;
            }
         }

         return (BloodlineType)types.get(types.size() - 1);
      }
   }

   public static record KnownPlayerRecord(UUID uuid, String name) {
   }
}
