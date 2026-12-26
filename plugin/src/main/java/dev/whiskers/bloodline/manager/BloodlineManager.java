package dev.whiskers.bloodline.manager;

import dev.whiskers.bloodline.BloodlinePlugin;
import dev.whiskers.bloodline.ability.Bloodline;
import dev.whiskers.bloodline.ability.impl.AquaBloodline;
import dev.whiskers.bloodline.ability.impl.EarthianBloodline;
import dev.whiskers.bloodline.ability.impl.HeraBloodline;
import dev.whiskers.bloodline.ability.impl.OtziBloodline;
import dev.whiskers.bloodline.ability.impl.RaijuBloodline;
import dev.whiskers.bloodline.ability.impl.SpartanBloodline;
import dev.whiskers.bloodline.ability.impl.SanguineBloodline;
import dev.whiskers.bloodline.ability.impl.ShriekerBloodline;
import dev.whiskers.bloodline.ability.impl.UniversalBloodline;
import dev.whiskers.bloodline.ability.impl.VerdantBloodline;
import dev.whiskers.bloodline.ability.impl.VoiderBloodline;
import dev.whiskers.bloodline.config.GameplayMode;
import dev.whiskers.bloodline.model.BloodlineType;
import dev.whiskers.bloodline.model.PlayerProfile;
import dev.whiskers.bloodline.util.PassiveEffects;
import dev.whiskers.bloodline.util.ServerCompat;
import dev.whiskers.bloodline.util.TimeUtil;
import java.io.File;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpRequest.BodyPublishers;
import java.net.http.HttpResponse.BodyHandlers;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ThreadLocalRandom;
import java.util.logging.Logger;
import java.util.stream.Stream;
import net.kyori.adventure.bossbar.BossBar;
import net.kyori.adventure.bossbar.BossBar.Color;
import net.kyori.adventure.bossbar.BossBar.Overlay;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.title.Title;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Keyed;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Sound;
import org.bukkit.SoundCategory;
import org.bukkit.FluidCollisionMode;
import org.bukkit.World;
import org.bukkit.World.Environment;
import org.bukkit.block.Block;
import org.bukkit.block.BlockState;
import org.bukkit.block.data.BlockData;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Enderman;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Fireball;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Mob;
import org.bukkit.entity.Player;
import org.bukkit.entity.TNTPrimed;
import org.bukkit.entity.Tameable;
import org.bukkit.entity.Vehicle;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.entity.EntityDamageEvent.DamageCause;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.Recipe;
import org.bukkit.inventory.ShapedRecipe;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.util.RayTraceResult;
import org.bukkit.util.Vector;

public final class BloodlineManager {
   private final BloodlinePlugin plugin;
   private final Map<BloodlineType, Bloodline> bloodlines = new EnumMap(BloodlineType.class);
   private final FxService fxService = new FxService(this);
   private final Map<BloodlineType, ExtraBloodlineHud> extraHud = new EnumMap(BloodlineType.class);
   private VerdantAbilities verdant;
   private SanguineAbilities sanguine;
   private ShriekerAbilities shrieker;
   private final Map<UUID, Long> inputDebounce = new ConcurrentHashMap();
   private final Map<UUID, GroundSlamState> groundSlams = new ConcurrentHashMap();
   private final Map<UUID, AquaCurseState> aquaCurses = new ConcurrentHashMap();
   private final Map<UUID, Long> aquaDashCooldown = new ConcurrentHashMap();
   private final Map<UUID, TidalSurgeState> tidalSurges = new ConcurrentHashMap();
   private final Map<UUID, HeldFireballState> heldFireballs = new ConcurrentHashMap();
   private final Map<UUID, HellDominionState> spartanHellDominions = new ConcurrentHashMap();
   private final Map<UUID, EarthianWorldbreakerState> earthianWorldbreakers = new ConcurrentHashMap();
   private final Map<UUID, Long> voidBlinkHits = new ConcurrentHashMap();
   private final Map<UUID, Long> universalBloodFusionUntil = new ConcurrentHashMap();
   private final DropGuard dropGuard = new DropGuard();
   private final Map<UUID, UUID> endermanGuards = new ConcurrentHashMap();
   private final Set<UUID> meleeHitsInProgress = ConcurrentHashMap.newKeySet();
   private final List<List<TemporaryTerrainBlock>> pendingCages = new CopyOnWriteArrayList();
   private final Map<UUID, Long> universalAscensionUntil = new ConcurrentHashMap();
   private final Map<UUID, Long> universalRiftDashUntil = new ConcurrentHashMap();
   private final Map<UUID, RaijuChargeState> raijuCharges = new ConcurrentHashMap();
   private final Map<UUID, Long> raijuElectroDashUntil = new ConcurrentHashMap();
   private final Map<UUID, OtziFreezeState> otziFrozenPlayers = new ConcurrentHashMap();
   private final Map<UUID, OtziSlipperyFieldState> otziSlipperyFields = new ConcurrentHashMap();
   private final Map<UUID, Long> heraFlightUntil = new ConcurrentHashMap();
   private final Map<UUID, HeraDoubleJumpState> heraDoubleJumps = new ConcurrentHashMap();
   private final Map<UUID, HeraControlState> heraControls = new ConcurrentHashMap();
   private final Map<UUID, BloodMaceFreezeState> bloodMaceFrozenTargets = new ConcurrentHashMap();
   private final Map<UUID, BloodMaceDrainState> bloodMaceDrains = new ConcurrentHashMap();
   private final Map<UUID, DomainSelection> domainSelections = new ConcurrentHashMap();
   private final Map<UUID, ItemStack> storedChestplates = new ConcurrentHashMap();
   private final Map<UUID, Long> voidFlightEndsAt = new ConcurrentHashMap();
   private final Map<UUID, BossBar> voidFlightBossBars = new ConcurrentHashMap();
   private final Map<UUID, Location> lastBlocks = new ConcurrentHashMap();
   private final Map<UUID, Long> stillSince = new ConcurrentHashMap();
   private final Set<UUID> dirtyProfiles = ConcurrentHashMap.newKeySet();
   private final Set<UUID> clientHudPlayers = ConcurrentHashMap.newKeySet();
   private final Set<UUID> clientHotkeyPlayers = ConcurrentHashMap.newKeySet();
   private final Set<UUID> zeroCooldownPlayers = ConcurrentHashMap.newKeySet();
   private final Map<UUID, Long> pendingClientHandshake = new ConcurrentHashMap();
   private final Map<UUID, String> clientSecrets = new ConcurrentHashMap<>();
   private final Set<BlockKey> protectedCageBlocks = ConcurrentHashMap.newKeySet();
   private final Set<BlockKey> protectedHellDomainBlocks = ConcurrentHashMap.newKeySet();
   private final Set<BlockKey> temporarySurgeWater = ConcurrentHashMap.newKeySet();
   private final List<PotionEffectType> voidEffects = List.of(ServerCompat.effect("SPEED"), ServerCompat.effect("STRENGTH", "INCREASE_DAMAGE"), ServerCompat.effect("NIGHT_VISION"), ServerCompat.effect("JUMP_BOOST", "JUMP"), ServerCompat.effect("WATER_BREATHING"), ServerCompat.effect("FIRE_RESISTANCE"));
   private final NamespacedKey universalRecipeKey;
   private final NamespacedKey abilityNullifierRecipeKey;
   private final NamespacedKey upgradePotionRecipeKey;
   private final Map<BloodlineType, Material> craftableTraitSpecials = new EnumMap(BloodlineType.class);
   private boolean craftableTraitBaseIsUpgradePotion = true;
   private Material craftableTraitBaseMaterial = Material.POTION;
   private int craftableTraitLevel = 1;
   private boolean craftableUpgradePotion;
   private final HttpClient httpClient = HttpClient.newHttpClient();
   private final NamespacedKey domainWandKey;
   private final NamespacedKey abilityNullifierKey;
   private final File bloodMaceStateFile;
   private final File disabledAreasFile;
   private final File domainTemplatesDirectory;
   private final Map<UUID, Location> abilityNullifierSelections = new ConcurrentHashMap();
   private final List<AbilityDisabledArea> abilityDisabledAreas = new CopyOnWriteArrayList();
   private int craftedBloodMaces;

   public BloodlineManager(BloodlinePlugin plugin) {
      this.plugin = plugin;
      this.universalRecipeKey = new NamespacedKey(plugin, "universal_bloodline");
      this.abilityNullifierRecipeKey = new NamespacedKey(plugin, "ability_nullifier");
      this.upgradePotionRecipeKey = new NamespacedKey(plugin, "bloodline_upgrade_potion");
      this.domainWandKey = new NamespacedKey(plugin, "domain_wand");
      this.abilityNullifierKey = new NamespacedKey(plugin, "ability_nullifier");
      this.bloodMaceStateFile = new File(plugin.getDataFolder(), "blood-mace-state.yml");
      this.disabledAreasFile = new File(plugin.getDataFolder(), "ability-disabled-areas.yml");
      this.domainTemplatesDirectory = new File(plugin.getDataFolder(), "domain-templates");
      this.bloodlines.put(BloodlineType.AQUA, new AquaBloodline(plugin));
      this.bloodlines.put(BloodlineType.SPARTAN, new SpartanBloodline(plugin));
      this.bloodlines.put(BloodlineType.EARTHIAN, new EarthianBloodline(plugin));
      this.bloodlines.put(BloodlineType.RAIJU, new RaijuBloodline(plugin));
      this.bloodlines.put(BloodlineType.OTZI, new OtziBloodline(plugin));
      this.bloodlines.put(BloodlineType.HERA, new HeraBloodline(plugin));
      this.bloodlines.put(BloodlineType.VOIDER, new VoiderBloodline(plugin, BloodlineType.VOIDER));
      this.bloodlines.put(BloodlineType.UNIVERSAL, new UniversalBloodline(plugin));
      this.verdant = new VerdantAbilities(plugin, this);
      this.extraHud.put(BloodlineType.VERDANT, this.verdant);
      this.bloodlines.put(BloodlineType.VERDANT, new VerdantBloodline(plugin));
      this.sanguine = new SanguineAbilities(plugin, this);
      this.extraHud.put(BloodlineType.SANGUINE, this.sanguine);
      this.bloodlines.put(BloodlineType.SANGUINE, new SanguineBloodline(plugin));
      this.shrieker = new ShriekerAbilities(plugin, this);
      this.extraHud.put(BloodlineType.SHRIEKER, this.shrieker);
      this.bloodlines.put(BloodlineType.SHRIEKER, new ShriekerBloodline(plugin));
      this.loadBloodMaceState();
      this.loadAbilityDisabledAreas();
   }

   public void startSchedulers() {
      this.plugin.getServer().getScheduler().runTaskTimer(this.plugin, this::tickPlayers, 20L, 20L);
      this.plugin.getServer().getScheduler().runTaskTimer(this.plugin, () -> this.flushDirtyProfiles(false), 200L, 200L);
   }

   public void shutdown() {
      this.shrieker.restoreAll();

      for(UUID guardOwner : Set.copyOf(this.endermanGuards.values())) {
         this.removeEndermanGuards(guardOwner);
      }

      for(UUID owner : new ArrayList<UUID>(this.earthianWorldbreakers.keySet())) {
         EarthianWorldbreakerState worldbreaker = (EarthianWorldbreakerState)this.earthianWorldbreakers.remove(owner);
         if (worldbreaker != null) {
            this.restoreTemporaryTerrain(worldbreaker);
         }
      }

      for(UUID owner : new ArrayList<UUID>(this.spartanHellDominions.keySet())) {
         HellDominionState dominion = (HellDominionState)this.spartanHellDominions.remove(owner);
         if (dominion != null) {
            this.endHellDominion(Bukkit.getPlayer(owner), dominion, true);
         }
      }

      for(UUID owner : new ArrayList<UUID>(this.otziSlipperyFields.keySet())) {
         OtziSlipperyFieldState slipperyField = (OtziSlipperyFieldState)this.otziSlipperyFields.remove(owner);
         if (slipperyField != null) {
            this.restoreTemporaryBlockStates(slipperyField.changedBlocks());
         }
      }

      for(List<TemporaryTerrainBlock> cage : new ArrayList<List<TemporaryTerrainBlock>>(this.pendingCages)) {
         if (this.pendingCages.remove(cage)) {
            this.restoreTemporaryTerrain(new EarthianWorldbreakerState(0L, (Location)null, (double)0.0F, cage));
         }
      }

      for(UUID surgeOwner : new ArrayList<UUID>(this.tidalSurges.keySet())) {
         TidalSurgeState surge = this.tidalSurges.remove(surgeOwner);
         if (surge != null) {
            this.endAquaTidalSurge(Bukkit.getPlayer(surgeOwner), surge, true);
         }
      }

      for(Player player : Bukkit.getOnlinePlayers()) {
         this.endVoidFlight(player, true);
         this.endHeraFlight(player, true);
      }

      this.flushDirtyProfiles(true);
      this.saveBloodMaceState();
      this.saveAbilityDisabledAreas();
   }

   public void registerRecipes() {
      Bukkit.removeRecipe(this.universalRecipeKey);
      ShapedRecipe recipe = new ShapedRecipe(this.universalRecipeKey, this.plugin.getCustomItems().createUniversalCore());
      recipe.shape(new String[]{"NAN", "EDV", "NSN"});
      recipe.setIngredient('N', Material.NETHER_STAR);
      recipe.setIngredient('D', Material.DRAGON_EGG);
      recipe.setIngredient('A', Material.DISC_FRAGMENT_5);
      recipe.setIngredient('S', Material.DISC_FRAGMENT_5);
      recipe.setIngredient('E', Material.DISC_FRAGMENT_5);
      recipe.setIngredient('V', Material.DISC_FRAGMENT_5);
      Bukkit.addRecipe(recipe);
      Bukkit.removeRecipe(new NamespacedKey(this.plugin, "omni_blade"));
      Bukkit.removeRecipe(this.abilityNullifierRecipeKey);
      ShapedRecipe nullifierRecipe = new ShapedRecipe(this.abilityNullifierRecipeKey, this.createAbilityNullifierTool());
      nullifierRecipe.shape(new String[]{" S ", " E ", " S "});
      nullifierRecipe.setIngredient('S', Material.STICK);
      nullifierRecipe.setIngredient('E', Material.ENDER_EYE);
      Bukkit.addRecipe(nullifierRecipe);
      this.registerCraftablePotionRecipes();
   }

   private NamespacedKey traitPotionRecipeKey(BloodlineType type) {
      return new NamespacedKey(this.plugin, "bloodline_" + type.key() + "_trait_potion");
   }

   private Material defaultTraitSpecialIngredient(BloodlineType type) {
      Material material;
      switch (type) {
         case AQUA -> material = Material.WATER_BUCKET;
         case EARTHIAN -> material = Material.DIRT;
         case HERA -> {
            material = Material.matchMaterial("BREEZE_ROD");
            if (material == null) {
               material = Material.FEATHER;
            }
         }
         case OTZI -> material = Material.BLUE_ICE;
         case VERDANT -> material = Material.FLOWERING_AZALEA;
         case SANGUINE -> material = Material.REDSTONE_BLOCK;
         case SHRIEKER -> material = Material.SCULK;
         case RAIJU -> material = Material.RABBIT_FOOT;
         case SPARTAN -> material = Material.BLAZE_POWDER;
         case VOIDER -> material = Material.ENDER_PEARL;
         default -> material = null;
      }

      return material;
   }

   private Material configuredMaterial(String path, Material fallback) {
      String configured = this.plugin.getConfig().getString(path);
      if (configured == null || configured.isBlank()) {
         return fallback;
      }

      Material material = Material.matchMaterial(configured.trim());
      if (material != null && !material.isAir() && material.isItem()) {
         return material;
      }

      this.plugin.getLogger().warning("Invalid material '" + configured + "' at " + path + " in config.yml; using " + fallback + ".");
      return fallback;
   }

   private void registerCraftablePotionRecipes() {
      for(BloodlineType type : BloodlineType.values()) {
         Bukkit.removeRecipe(this.traitPotionRecipeKey(type));
      }

      Bukkit.removeRecipe(this.upgradePotionRecipeKey);
      this.craftableTraitSpecials.clear();
      this.craftableUpgradePotion = false;
      if (this.plugin.getConfig().getBoolean("crafting.enabled", true)) {
         if (this.plugin.getConfig().getBoolean("crafting.trait-potion.enabled", true)) {
            String baseSetting = this.plugin.getConfig().getString("crafting.trait-potion.base-ingredient", "upgrade_potion");
            this.craftableTraitBaseIsUpgradePotion = baseSetting == null || baseSetting.isBlank() || baseSetting.trim().equalsIgnoreCase("upgrade_potion");
            this.craftableTraitBaseMaterial = this.craftableTraitBaseIsUpgradePotion ? Material.POTION : this.configuredMaterial("crafting.trait-potion.base-ingredient", Material.POTION);
            this.craftableTraitLevel = Math.max(1, Math.min(5, this.plugin.getConfig().getInt("crafting.trait-potion.result-level", 1)));
            Set<Material> usedSpecials = EnumSet.noneOf(Material.class);

            for(BloodlineType type : BloodlineType.values()) {
               Material fallback = this.defaultTraitSpecialIngredient(type);
               if (fallback == null) {
                  continue;
               }

               Material special = this.configuredMaterial("crafting.trait-potion.ingredients." + type.key(), fallback);
               if (!usedSpecials.add(special)) {
                  this.plugin.getLogger().warning("Trait potion recipe for " + type.displayName() + " skipped: " + special + " is already used by another bloodline's recipe.");
                  continue;
               }

               ShapedRecipe recipe = new ShapedRecipe(this.traitPotionRecipeKey(type), this.plugin.getCustomItems().createTraitPotion(type, this.craftableTraitLevel, "Crafted from an Upgrade Potion."));
               recipe.shape(new String[]{"aba", "cdc", "eae"});
               recipe.setIngredient('a', Material.DIAMOND);
               recipe.setIngredient('b', Material.BLAZE_ROD);
               recipe.setIngredient('c', this.craftableTraitBaseMaterial);
               recipe.setIngredient('d', Material.ENDER_EYE);
               recipe.setIngredient('e', special);
               ServerCompat.setMiscCategory(recipe);
               if (this.addRecipeSafely(recipe)) {
                  this.craftableTraitSpecials.put(type, special);
               }
            }
         }

         if (this.plugin.getConfig().getBoolean("crafting.upgrade-potion.enabled", true)) {
            ShapedRecipe recipe = new ShapedRecipe(this.upgradePotionRecipeKey, this.plugin.getCustomItems().createUpgradePotion());
            recipe.shape(new String[]{"aba", "bcb", "aba"});
            recipe.setIngredient('a', Material.EXPERIENCE_BOTTLE);
            recipe.setIngredient('b', Material.LAPIS_LAZULI);
            recipe.setIngredient('c', Material.ENDER_EYE);
            ServerCompat.setMiscCategory(recipe);
            this.craftableUpgradePotion = this.addRecipeSafely(recipe);
         }

      }
   }

   private boolean addRecipeSafely(ShapedRecipe recipe) {
      try {
         Bukkit.addRecipe(recipe);
         return true;
      } catch (RuntimeException exception) {
         this.plugin.getLogger().warning("Could not register recipe " + recipe.getKey() + ": " + exception.getMessage());
         return false;
      }
   }

   private boolean isPlainMaterial(ItemStack item, Material material) {
      return item != null && item.getType() == material && this.plugin.getCustomItems().getItemType(item) == null;
   }

   private boolean isTraitBaseIngredient(ItemStack item) {
      if (item == null) {
         return false;
      } else if (this.craftableTraitBaseIsUpgradePotion) {
         return item.getType() == Material.POTION && "upgrade_potion".equals(this.plugin.getCustomItems().getItemType(item));
      } else {
         return this.isPlainMaterial(item, this.craftableTraitBaseMaterial);
      }
   }

   private BloodlineType resolveTraitPotionCraft(ItemStack[] matrix) {
      if (!this.craftableTraitSpecials.isEmpty() && matrix != null && matrix.length >= 9) {
         if (this.isPlainMaterial(matrix[0], Material.DIAMOND) && this.isPlainMaterial(matrix[1], Material.BLAZE_ROD) && this.isPlainMaterial(matrix[2], Material.DIAMOND) && this.isTraitBaseIngredient(matrix[3]) && this.isPlainMaterial(matrix[4], Material.ENDER_EYE) && this.isTraitBaseIngredient(matrix[5]) && this.isPlainMaterial(matrix[7], Material.DIAMOND)) {
            for(Map.Entry<BloodlineType, Material> entry : this.craftableTraitSpecials.entrySet()) {
               if (this.isPlainMaterial(matrix[6], entry.getValue()) && this.isPlainMaterial(matrix[8], entry.getValue())) {
                  return entry.getKey();
               }
            }

         }
      }

      return null;
   }

   private boolean matchesUpgradePotionRecipe(ItemStack[] matrix) {
      if (this.craftableUpgradePotion && matrix != null && matrix.length >= 9) {
         for(int index = 0; index < 9; ++index) {
            Material expected;
            if (index == 4) {
               expected = Material.ENDER_EYE;
            } else if (index % 2 == 0) {
               expected = Material.EXPERIENCE_BOTTLE;
            } else {
               expected = Material.LAPIS_LAZULI;
            }

            if (!this.isPlainMaterial(matrix[index], expected)) {
               return false;
            }
         }

         return true;
      } else {
         return false;
      }
   }

   public PlayerProfile profile(Player player) {
      return this.plugin.getPlayerDataManager().getOrCreate(player.getUniqueId());
   }

   public Bloodline getBloodline(BloodlineType type) {
      return (Bloodline)this.bloodlines.get(type);
   }

   public void handleJoin(Player player) {
      this.dropGuard.joined(player.getUniqueId(), System.currentTimeMillis());
      this.fxService.forget(player.getUniqueId());
      this.clientHudPlayers.remove(player.getUniqueId());
      this.clientHotkeyPlayers.remove(player.getUniqueId());
      this.zeroCooldownPlayers.remove(player.getUniqueId());
      PlayerProfile profile = this.profile(player);
      if (profile.activeBloodline() == BloodlineType.VOIDER && !this.canUseVoider(player)) {
         profile.setSingleBloodline(this.rollEligibleInitialBloodline(player), 1);
         this.markDirty(player);
      }

      if (!profile.owns(profile.activeBloodline())) {
         profile.setLevel(profile.activeBloodline(), 1);
      }

      this.stillSince.put(player.getUniqueId(), System.currentTimeMillis());
      this.lastBlocks.put(player.getUniqueId(), player.getLocation().getBlock().getLocation());
      this.clientSecrets.remove(player.getUniqueId());
      this.beginClientHandshake(player);
      this.scheduleRecipeBookOverride(player, this.plugin.getGameplaySettings().recipeBookJoinDelayTicks());
      if (this.isBloodlineGameplayDisabled(player)) {
         this.removeAllPassives(player);
         this.endVoidFlight(player, true);
         this.showPopup(player, "Bloodline gameplay is disabled in this world.", NamedTextColor.RED);
         this.pushClientState(player, true);
      } else {
         this.getBloodline(profile.activeBloodline()).applyPassive(player);
         this.updateFlightAvailability(player);
         if (profile.omniBladeSpectatorLocked()) {
            player.setGameMode(GameMode.SPECTATOR);
            this.showPopup(player, "The OmniBlade has bound you to spectator mode.", NamedTextColor.LIGHT_PURPLE);
         }

         this.markDirty(player);
         if (profile.freshAssignmentPending()) {
            this.runFirstJoinSelectionAnimation(player, profile.activeBloodline());
            profile.setFreshAssignmentPending(false);
            this.markDirty(player);
         } else {
            this.showPopup(player, "Bloodline loaded: " + profile.activeBloodline().displayName(), profile.activeBloodline().color());
         }

         this.pushClientState(player, true);
      }
   }

   public void refreshRecipeBookOverrideForOnlinePlayers() {
      if (this.plugin.getGameplaySettings().forceDiscoverAllRecipes()) {
         long delayTicks = this.plugin.getGameplaySettings().recipeBookReloadDelayTicks();

         for(Player player : Bukkit.getOnlinePlayers()) {
            this.scheduleRecipeBookOverride(player, delayTicks);
         }

      }
   }

   private void scheduleRecipeBookOverride(Player player, long delayTicks) {
      if (this.plugin.getGameplaySettings().forceDiscoverAllRecipes()) {
         UUID playerId = player.getUniqueId();
         this.plugin.getServer().getScheduler().runTaskLater(this.plugin, () -> {
            Player online = Bukkit.getPlayer(playerId);
            if (online != null && online.isOnline()) {
               this.forceDiscoverRegisteredRecipes(online);
            }

         }, Math.max(0L, delayTicks));
      }
   }

   private void forceDiscoverRegisteredRecipes(Player player) {
      Set<NamespacedKey> recipeKeys = new HashSet();
      Iterator<Recipe> recipes = Bukkit.recipeIterator();

      while(recipes.hasNext()) {
         Recipe recipe = (Recipe)recipes.next();
         if (recipe instanceof Keyed keyed) {
            recipeKeys.add(keyed.getKey());
         }
      }

      if (!recipeKeys.isEmpty()) {
         player.discoverRecipes(recipeKeys);
      }

   }

   public void handleQuit(Player player) {
      this.dropGuard.left(player.getUniqueId());
      this.removeEndermanGuards(player.getUniqueId());
      this.endVoidFlight(player, true);
      this.removeAllPassives(player);
      this.plugin.getPlayerDataManager().unload(player.getUniqueId());
      this.lastBlocks.remove(player.getUniqueId());
      this.stillSince.remove(player.getUniqueId());
      this.groundSlams.remove(player.getUniqueId());
      this.aquaCurses.remove(player.getUniqueId());
      this.aquaDashCooldown.remove(player.getUniqueId());
      TidalSurgeState surge = (TidalSurgeState)this.tidalSurges.remove(player.getUniqueId());
      if (surge != null) {
         this.endAquaTidalSurge(player, surge, true);
      }

      this.heldFireballs.remove(player.getUniqueId());
      HellDominionState dominion = (HellDominionState)this.spartanHellDominions.remove(player.getUniqueId());
      if (dominion != null) {
         this.endHellDominion(player, dominion, true);
      }

      EarthianWorldbreakerState worldbreaker = (EarthianWorldbreakerState)this.earthianWorldbreakers.remove(player.getUniqueId());
      if (worldbreaker != null) {
         this.restoreTemporaryTerrain(worldbreaker);
      }

      this.bloodMaceDrains.remove(player.getUniqueId());
      this.clearBloodMaceFreeze(player.getUniqueId());
      this.voidBlinkHits.remove(player.getUniqueId());
      this.universalBloodFusionUntil.remove(player.getUniqueId());
      this.universalRiftDashUntil.remove(player.getUniqueId());
      this.universalAscensionUntil.remove(player.getUniqueId());
      this.raijuCharges.remove(player.getUniqueId());
      this.raijuElectroDashUntil.remove(player.getUniqueId());
      this.otziFrozenPlayers.remove(player.getUniqueId());
      OtziSlipperyFieldState slipperyField = (OtziSlipperyFieldState)this.otziSlipperyFields.remove(player.getUniqueId());
      if (slipperyField != null) {
         this.restoreTemporaryBlockStates(slipperyField.changedBlocks());
      }

      this.endHeraFlight(player, true);
      this.heraDoubleJumps.remove(player.getUniqueId());
      this.heraControls.remove(player.getUniqueId());
      this.abilityNullifierSelections.remove(player.getUniqueId());
      this.domainSelections.remove(player.getUniqueId());
      this.verdant.forget(player.getUniqueId());
      this.sanguine.forget(player.getUniqueId());
      this.shrieker.forget(player.getUniqueId());
      this.fxService.forget(player.getUniqueId());
      this.clientHotkeyPlayers.remove(player.getUniqueId());
      this.clientHudPlayers.remove(player.getUniqueId());
      this.zeroCooldownPlayers.remove(player.getUniqueId());
      this.pendingClientHandshake.remove(player.getUniqueId());
      this.clientSecrets.remove(player.getUniqueId());
      this.inputDebounce.remove(player.getUniqueId());
      this.dirtyProfiles.remove(player.getUniqueId());
      BossBar bossBar = (BossBar)this.voidFlightBossBars.remove(player.getUniqueId());
      if (bossBar != null) {
         player.hideBossBar(bossBar);
      }

   }

   public void handleMove(Player player, Location from, Location to) {
      if (to != null) {
         boolean wasDisabled = from != null && this.isGameplayDisabledAt(from);
         boolean isDisabled = this.isGameplayDisabledAt(to);
         if (wasDisabled != isDisabled) {
            this.enforceWorldState(player, isDisabled);
         }

         if (!isDisabled) {
            if (this.changedBlock(from, to)) {
               this.lastBlocks.put(player.getUniqueId(), to.getBlock().getLocation());
               this.stillSince.put(player.getUniqueId(), System.currentTimeMillis());
               if ((Long)this.raijuElectroDashUntil.getOrDefault(player.getUniqueId(), 0L) > System.currentTimeMillis()) {
                  this.strikeCosmeticLightning(player, to);
               }
            }

            GroundSlamState slam = (GroundSlamState)this.groundSlams.get(player.getUniqueId());
            if (slam != null) {
               if (!this.isOnSolidGround(player)) {
                  this.groundSlams.put(player.getUniqueId(), slam.withLeftGround(true));
               } else if (slam.leftGround()) {
                  this.triggerGroundSlam(player, slam.universal());
               }
            }

            BloodlineType active = this.profile(player).activeBloodline();
            if (active == BloodlineType.AQUA || active == BloodlineType.UNIVERSAL) {
               this.getBloodline(active).applyPassive(player);
            }

            this.updateFlightAvailability(player);
         }
      }
   }

   public void handleSneakToggle(Player player) {
      if (!this.isBloodlineGameplayDisabled(player)) {
         this.updateFlightAvailability(player);
      }
   }

   public void triggerPrimary(Player player) {
      if (!this.denyIfGameplayDisabled(player)) {
         if (this.profile(player).activeLevel() < 1) {
            this.showPopup(player, "Primary ability locked.", NamedTextColor.RED);
         } else if (this.allowInput(player, "primary")) {
            this.getBloodline(this.profile(player).activeBloodline()).handlePrimaryAbility(player);
            this.markDirty(player);
         }
      }
   }

   public void triggerSecondary(Player player) {
      if (!this.denyIfGameplayDisabled(player)) {
         if (this.profile(player).activeLevel() < 2) {
            this.showPopup(player, "Secondary ability locked.", NamedTextColor.RED);
         } else if (this.allowInput(player, "secondary")) {
            this.getBloodline(this.profile(player).activeBloodline()).handleSecondaryAbility(player);
            this.markDirty(player);
         }
      }
   }

   public void triggerSpecial(Player player) {
      if (!this.denyIfGameplayDisabled(player)) {
         if (this.profile(player).activeLevel() < 3) {
            this.showPopup(player, "Special ability locked.", NamedTextColor.RED);
         } else if (this.allowInput(player, "special")) {
            Bloodline bloodline = this.getBloodline(this.profile(player).activeBloodline());
            if (bloodline.supportsSpecialAbility()) {
               bloodline.handleSpecialAbility(player);
               this.markDirty(player);
            }

         }
      }
   }

   public void triggerFourth(Player player) {
      if (!this.denyIfGameplayDisabled(player)) {
         if (!this.getBloodline(this.profile(player).activeBloodline()).supportsFourthAbility()) {
            return;
         }

         if (this.profile(player).activeLevel() < 4) {
            this.showPopup(player, "Fourth ability locked.", NamedTextColor.RED);
         } else if (this.allowInput(player, "fourth")) {
            Bloodline bloodline = this.getBloodline(this.profile(player).activeBloodline());
            if (bloodline.supportsFourthAbility()) {
               bloodline.handleFourthAbility(player);
               this.markDirty(player);
            }

         }
      }
   }

   public void triggerFifth(Player player) {
      if (!this.denyIfGameplayDisabled(player)) {
         if (!this.getBloodline(this.profile(player).activeBloodline()).supportsFifthAbility()) {
            return;
         }

         if (this.profile(player).activeLevel() < 5) {
            this.showPopup(player, "Fifth ability locked.", NamedTextColor.RED);
         } else if (this.allowInput(player, "fifth")) {
            Bloodline bloodline = this.getBloodline(this.profile(player).activeBloodline());
            if (bloodline.supportsFifthAbility()) {
               bloodline.handleFifthAbility(player);
               this.markDirty(player);
            }

         }
      }
   }

   public boolean triggerBloodMacePrimary(Player player) {
      if (this.denyIfGameplayDisabled(player)) {
         return false;
      } else {
         ItemStack item = player.getInventory().getItemInMainHand();
         if (!this.plugin.getCustomItems().isBloodMace(item)) {
            return false;
         } else if (!this.startCooldown(player, "blood_mace.stasis_strike", 60L, 0L, 60L)) {
            this.showPopup(player, "Blood Mace primary is cooling down: " + this.formatCooldown(this.profile(player), "blood_mace.stasis_strike"), NamedTextColor.RED);
            return true;
         } else {
            LivingEntity target = this.findLivingTarget(player, (double)24.0F, (double)1.25F);
            if (target == null) {
               this.profile(player).clearCooldown("blood_mace.stasis_strike");
               this.markDirty(player);
               this.showPopup(player, "No target in sight.", NamedTextColor.RED);
               return true;
            } else {
               long endsAt;
               boolean var10000;
               label26: {
                  endsAt = System.currentTimeMillis() + 8000L;
                  if (target instanceof Mob) {
                     Mob mob = (Mob)target;
                     if (!mob.isAware()) {
                        var10000 = false;
                        break label26;
                     }
                  }

                  var10000 = true;
               }

               boolean aware = var10000;
               this.bloodMaceFrozenTargets.put(target.getUniqueId(), new BloodMaceFreezeState(player.getUniqueId(), endsAt, aware));
               if (target instanceof Mob) {
                  Mob mob = (Mob)target;
                  mob.setAware(false);
               }

               target.addPotionEffect(new PotionEffect(ServerCompat.effect("SLOWNESS", "SLOW"), 180, 7, true, true, true));
               target.addPotionEffect(new PotionEffect(ServerCompat.effect("MINING_FATIGUE", "SLOW_DIGGING"), 180, 4, true, true, true));
               target.addPotionEffect(new PotionEffect(ServerCompat.effect("WEAKNESS"), 180, 1, true, true, true));
               ServerCompat.spawnParticle(target.getWorld(), "ENCHANT|ENCHANTMENT_TABLE", target.getLocation().add((double)0.0F, (double)1.0F, (double)0.0F), 22, 0.35, 0.45, 0.35, 0.01);
               target.getWorld().playSound(target.getLocation(), Sound.BLOCK_RESPAWN_ANCHOR_SET_SPAWN, SoundCategory.PLAYERS, 0.8F, 0.6F);
               this.showPopup(player, "Stasis Strike locked onto " + target.getName() + ".", NamedTextColor.RED);
               return true;
            }
         }
      }
   }

   public boolean triggerBloodMaceSecondary(Player player) {
      if (this.denyIfGameplayDisabled(player)) {
         return false;
      } else {
         ItemStack item = player.getInventory().getItemInMainHand();
         if (!this.plugin.getCustomItems().isBloodMace(item)) {
            return false;
         } else if (player.getHealth() > Math.max((double)8.0F, player.getMaxHealth() * 0.45)) {
            this.showPopup(player, "Bloodlust only awakens while you are low.", NamedTextColor.RED);
            return true;
         } else if (!this.startCooldown(player, "blood_mace.bloodlust", 120L, 0L, 120L)) {
            this.showPopup(player, "Bloodlust is cooling down: " + this.formatCooldown(this.profile(player), "blood_mace.bloodlust"), NamedTextColor.RED);
            return true;
         } else {
            LivingEntity target = this.nearestLivingTarget(player, (double)18.0F);
            if (target == null) {
               this.profile(player).clearCooldown("blood_mace.bloodlust");
               this.markDirty(player);
               this.showPopup(player, "No nearby target to drain.", NamedTextColor.RED);
               return true;
            } else {
               this.bloodMaceDrains.put(player.getUniqueId(), new BloodMaceDrainState(target.getUniqueId(), System.currentTimeMillis() + 45000L));
               ServerCompat.spawnParticle(target.getWorld(), "TRIAL_SPAWNER_DETECTION_OMINOUS|ENCHANT|ENCHANTMENT_TABLE", target.getLocation().add((double)0.0F, (double)1.0F, (double)0.0F), 16, 0.3, 0.4, 0.3, (double)0.0F);
               this.showPopup(player, "Bloodlust tethered to " + target.getName() + ".", NamedTextColor.DARK_RED);
               return true;
            }
         }
      }
   }

   public void markClientHud(Player player) {
      this.clientHudPlayers.add(player.getUniqueId());
      this.pendingClientHandshake.remove(player.getUniqueId());
      this.sendPayload(player, this.buildPacket("HELLO_ACK"));
      this.pushClientState(player, true);
   }

   public void markClientHotkeys(Player player) {
      this.markClientHud(player);
      boolean firstHandshake = this.clientHotkeyPlayers.add(player.getUniqueId());
      if (firstHandshake) {
         this.debugClientMod(player, "Client mod handshake confirmed.");
      }

      this.sendPayload(player, this.buildPacket("HOTKEYS_ACK"));
      this.pushClientState(player, true);
   }

   public boolean hasClientHud(Player player) {
      return this.clientHudPlayers.contains(player.getUniqueId());
   }

   public boolean usesClientHotkeys(Player player) {
      return this.clientHotkeyPlayers.contains(player.getUniqueId());
   }

   public ItemStack createDomainWand() {
      ItemStack item = new ItemStack(Material.BLAZE_ROD);
      ItemMeta meta = item.getItemMeta();
      meta.displayName(Component.text("Blood Domain Wand", NamedTextColor.RED));
      ServerCompat.lore(meta, List.of(Component.text("Left click a block for Pos 1.", NamedTextColor.GRAY), Component.text("Right click a block for Pos 2.", NamedTextColor.GRAY), Component.text("Use /blooddomainwand save <bloodline> to bind the build.", NamedTextColor.DARK_GRAY)));
      meta.getPersistentDataContainer().set(this.domainWandKey, PersistentDataType.BYTE, (byte)1);
      item.setItemMeta(meta);
      return item;
   }

   public boolean isDomainWand(ItemStack item) {
      return item != null && item.hasItemMeta() && ServerCompat.hasFlag(item.getItemMeta().getPersistentDataContainer(), this.domainWandKey);
   }

   public ItemStack createAbilityNullifierTool() {
      ItemStack item = new ItemStack(Material.BLAZE_ROD);
      ItemMeta meta = item.getItemMeta();
      meta.displayName(Component.text("Ability Nullifier Marker", NamedTextColor.DARK_PURPLE));
      ServerCompat.lore(meta, List.of(Component.text("Right click block 1, then block 2.", NamedTextColor.GRAY), Component.text("Creates an area where no bloodline abilities work.", NamedTextColor.GRAY), Component.text("Max area: 50 x 50. Consumed on use.", NamedTextColor.DARK_GRAY)));
      meta.getPersistentDataContainer().set(this.abilityNullifierKey, PersistentDataType.BYTE, (byte)1);
      item.setItemMeta(meta);
      return item;
   }

   public boolean isAbilityNullifierTool(ItemStack item) {
      return item != null && item.hasItemMeta() && ServerCompat.hasFlag(item.getItemMeta().getPersistentDataContainer(), this.abilityNullifierKey);
   }

   public void selectAbilityNullifierPoint(Player player, Location location, ItemStack item) {
      if (player != null && location != null && item != null) {
         Location blockLocation = location.getBlock().getLocation();
         Location first = (Location)this.abilityNullifierSelections.remove(player.getUniqueId());
         if (first == null) {
            this.abilityNullifierSelections.put(player.getUniqueId(), blockLocation);
            this.showPopup(player, "Nullifier point 1 set.", NamedTextColor.YELLOW);
         } else if (first.getWorld() != null && blockLocation.getWorld() != null && first.getWorld().getUID().equals(blockLocation.getWorld().getUID())) {
            int sizeX = Math.abs(first.getBlockX() - blockLocation.getBlockX()) + 1;
            int sizeZ = Math.abs(first.getBlockZ() - blockLocation.getBlockZ()) + 1;
            if (sizeX <= 50 && sizeZ <= 50) {
               AbilityDisabledArea area = BloodlineManager.AbilityDisabledArea.from(player.getUniqueId(), first, blockLocation);
               this.abilityDisabledAreas.add(area);
               this.saveAbilityDisabledAreas();
               item.setAmount(item.getAmount() - 1);
               this.showPopup(player, "No-abilities area created.", NamedTextColor.LIGHT_PURPLE);
            } else {
               this.showPopup(player, "Area too large. Max is 50 x 50.", NamedTextColor.RED);
            }
         } else {
            this.showPopup(player, "Both points must be in the same world.", NamedTextColor.RED);
         }
      }
   }

   public boolean removeOwnedAbilityArea(Player player) {
      if (player == null) {
         return false;
      } else {
         Location location = player.getLocation();

         for(AbilityDisabledArea area : this.abilityDisabledAreas) {
            if (area.owner().equals(player.getUniqueId()) && area.contains(location)) {
               this.abilityDisabledAreas.remove(area);
               this.saveAbilityDisabledAreas();
               this.enforceWorldState(player, false);
               this.showPopup(player, "No-abilities area removed.", NamedTextColor.GREEN);
               return true;
            }
         }

         this.showPopup(player, "Stand inside one of your no-abilities areas.", NamedTextColor.RED);
         return false;
      }
   }

   public void selectDomainPoint(Player player, Location location, boolean first) {
      if (player != null && location != null) {
         DomainSelection current = (DomainSelection)this.domainSelections.getOrDefault(player.getUniqueId(), new DomainSelection((Location)null, (Location)null));
         Location blockLocation = location.getBlock().getLocation();
         this.domainSelections.put(player.getUniqueId(), first ? new DomainSelection(blockLocation, current.second()) : new DomainSelection(current.first(), blockLocation));
         this.showPopup(player, first ? "Domain pos 1 set." : "Domain pos 2 set.", NamedTextColor.YELLOW);
      }
   }

   public boolean saveSelectedDomain(Player player, BloodlineType type) {
      if (player != null && type != null) {
         DomainSelection selection = (DomainSelection)this.domainSelections.get(player.getUniqueId());
         if (selection != null && selection.first() != null && selection.second() != null) {
            return selection.first().getWorld() != null && selection.second().getWorld() != null && selection.first().getWorld().getUID().equals(selection.second().getWorld().getUID()) ? this.saveDomainTemplate(type, selection.first(), selection.second()) : false;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   public boolean clearCustomDomain(BloodlineType type) {
      if (type == null) {
         return false;
      } else {
         File file = this.domainTemplateFile(type);
         return !file.exists() ? false : file.delete();
      }
   }

   public int craftedBloodMaces() {
      return this.craftedBloodMaces;
   }

   public int bloodMaceLimit() {
      return 10;
   }

   public boolean canDropBlood() {
      return this.craftedBloodMaces < this.bloodMaceLimit();
   }

   public boolean isBloodMaceFrozen(Entity entity) {
      if (entity == null) {
         return false;
      } else {
         BloodMaceFreezeState state = (BloodMaceFreezeState)this.bloodMaceFrozenTargets.get(entity.getUniqueId());
         return state != null && state.endsAt() > System.currentTimeMillis();
      }
   }

   public boolean isOtziFrozen(Player player) {
      if (player == null) {
         return false;
      } else {
         OtziFreezeState state = (OtziFreezeState)this.otziFrozenPlayers.get(player.getUniqueId());
         return state != null && state.endsAt() > System.currentTimeMillis();
      }
   }

   public void holdOtziFrozenPlayer(Player player) {
      OtziFreezeState state = (OtziFreezeState)this.otziFrozenPlayers.get(player.getUniqueId());
      if (state != null) {
         player.teleport(state.location());
      }
   }

   public void amplifyBloodMaceFrozenDamage(EntityDamageEvent event) {
      if (event != null && !event.isCancelled() && this.isBloodMaceFrozen(event.getEntity())) {
         event.setDamage(event.getDamage() * (double)2.0F);
      }
   }

   public boolean isTemporarySurgeWater(Location location) {
      return location != null && !this.temporarySurgeWater.isEmpty() && this.temporarySurgeWater.contains(BloodlineManager.BlockKey.of(location));
   }

   public boolean isProtectedBloodlineBlock(Block block) {
      if (block == null) {
         return false;
      } else {
         BlockKey key = BloodlineManager.BlockKey.of(block.getLocation());
         return this.protectedCageBlocks.contains(key) || this.protectedHellDomainBlocks.contains(key) || this.shrieker.isTemporarySculk(block);
      }
   }

   public boolean isInsideProtectedHellDomain(Location location) {
      if (location == null) {
         return false;
      } else {
         for(HellDominionState state : this.spartanHellDominions.values()) {
            if (state.contains(location)) {
               return true;
            }
         }

         return false;
      }
   }

   public boolean withdrawBloodlineToBottle(Player player, ItemStack glassBottle) {
      if (this.denyIfGameplayDisabled(player)) {
         return false;
      } else {
         PlayerProfile profile = this.profile(player);
         BloodlineType type = profile.activeBloodline();
         int level = Math.max(1, profile.activeLevel());
         if (type == BloodlineType.UNIVERSAL) {
            this.showPopup(player, "Omni cannot be bottled.", NamedTextColor.RED);
            return false;
         } else if (glassBottle != null && glassBottle.getAmount() > 0) {
            glassBottle.setAmount(glassBottle.getAmount() - 1);
            player.getInventory().addItem(new ItemStack[]{this.plugin.getCustomItems().createTraitPotion(type, level)});
            profile.resetActiveBloodlineLevel();
            this.clearBloodlineState(profile);
            this.getBloodline(type).applyPassive(player);
            this.markDirty(player);
            this.showPopup(player, "Bloodline withdrawn into a bottle.", NamedTextColor.GOLD);
            this.pushClientState(player, true);
            return true;
         } else {
            return false;
         }
      }
   }

   public boolean startCooldown(Player player, String key, long baseSeconds, long reductionPerLevel, long minSeconds) {
      PlayerProfile profile = this.profile(player);
      long now = System.currentTimeMillis();
      if (this.zeroCooldownPlayers.contains(player.getUniqueId())) {
         profile.clearCooldown(key);
         this.markDirty(player);
         this.pushClientState(player, false);
         return true;
      } else if (profile.getCooldown(key) > now) {
         return false;
      } else {
         int level = Math.max(1, profile.activeLevel());
         long cooldownSeconds = Math.max(minSeconds, baseSeconds - ((long)level - 1L) * reductionPerLevel);
         profile.setCooldown(key, now + cooldownSeconds * 1000L);
         this.markDirty(player);
         this.pushClientState(player, false);
         return true;
      }
   }

   public long remainingCooldown(PlayerProfile profile, String key) {
      return Math.max(0L, profile.getCooldown(key) - System.currentTimeMillis());
   }

   public String formatCooldown(PlayerProfile profile, String key) {
      return TimeUtil.formatMillis(this.remainingCooldown(profile, key));
   }

   public String cooldownLine(Player player, String slot) {
      PlayerProfile profile = this.profile(player);
      String var10000;
      switch (slot) {
         case "primary" -> var10000 = this.labelForKey(profile, this.primaryKey(profile.activeBloodline()));
         case "secondary" -> var10000 = this.labelForKey(profile, this.secondaryKey(profile.activeBloodline()));
         case "special" -> var10000 = this.labelForKey(profile, this.specialKey(profile.activeBloodline()));
         default -> var10000 = "READY";
      }

      return var10000;
   }

   public void armGroundSlam(Player player) {
      this.groundSlams.put(player.getUniqueId(), new GroundSlamState(System.currentTimeMillis(), false, this.profile(player).activeBloodline() == BloodlineType.UNIVERSAL, player.getLocation().getY()));
   }

   public void startUniversalRiftDash(Player player) {
      int level = this.profile(player).activeLevel();
      long durationMillis = 1500L + (long)Math.max(0, level - 1) * 300L;
      this.universalRiftDashUntil.put(player.getUniqueId(), System.currentTimeMillis() + durationMillis);
      double strength = 1.8 + (double)Math.max(0, level - 1) * 0.12;
      Vector direction = player.getEyeLocation().getDirection().normalize().multiply(strength);
      direction.setY(Math.max(0.12, direction.getY() * 0.15));
      player.setVelocity(direction);
      this.startDashSweep(player, "universal.rift-dash", (int)(durationMillis / 50L), "WITCH|SPELL_WITCH");
      this.fxService.play("universal_rift_dash", player.getLocation(), player.getEyeLocation().getDirection(), 1.0, () -> ServerCompat.spawnParticle(player.getWorld(), "WITCH|SPELL_WITCH", player.getLocation().add((double)0.0F, (double)1.0F, (double)0.0F), 40, 0.4, (double)0.5F, 0.4, 0.04));
   }

   public void startUniversalBloodFusion(Player player) {
      int level = this.profile(player).activeLevel();
      long durationSeconds = 8L + (long)Math.max(0, level - 1);
      this.universalBloodFusionUntil.put(player.getUniqueId(), System.currentTimeMillis() + durationSeconds * 1000L);
      player.addPotionEffect(new PotionEffect(ServerCompat.effect("SPEED"), (int)(durationSeconds * 20L), level >= 4 ? 1 : 0, true, true, true));
      player.addPotionEffect(new PotionEffect(ServerCompat.effect("RESISTANCE", "DAMAGE_RESISTANCE"), (int)(durationSeconds * 20L), level >= 5 ? 1 : 0, true, true, true));
      this.fxService.play("universal_blood_fusion", player.getLocation(), null, 1.0, () -> ServerCompat.spawnParticle(player.getWorld(), "ENCHANT|ENCHANTMENT_TABLE", player.getLocation().add((double)0.0F, (double)1.0F, (double)0.0F), 55, 0.45, 0.7, 0.45, 0.4));
   }

   public void startUniversalAscension(Player player) {
      int level = this.profile(player).activeLevel();
      long durationSeconds = 10L + (long)Math.max(0, level - 1);
      this.universalAscensionUntil.put(player.getUniqueId(), System.currentTimeMillis() + durationSeconds * 1000L);
      player.addPotionEffect(new PotionEffect(ServerCompat.effect("STRENGTH", "INCREASE_DAMAGE"), (int)(durationSeconds * 20L), level >= 5 ? 1 : 0, true, true, true));
      player.addPotionEffect(new PotionEffect(ServerCompat.effect("REGENERATION"), (int)(durationSeconds * 20L), 0, true, true, true));
      player.setGlowing(true);
      player.setAllowFlight(true);
      this.fxService.play("universal_ascension", player.getLocation(), null, 1.0, () -> ServerCompat.spawnParticle(player.getWorld(), "END_ROD", player.getLocation().add((double)0.0F, (double)1.0F, (double)0.0F), 70, 0.55, 0.8, 0.55, 0.03));
   }

   public void startDashSweep(Player player, String configKey, int durationTicks, String particles) {
      FileConfiguration config = this.plugin.getConfig();
      String base = "bloodlines." + configKey + ".";
      int level = Math.max(1, this.profile(player).activeLevel());
      double damage = config.getDouble(base + "hit-damage", (double)4.0F) + (double)(level - 1) * config.getDouble(base + "hit-damage-per-level", (double)0.5F);
      double radius = config.getDouble(base + "hit-radius", 1.6);
      double knockback = config.getDouble(base + "hit-knockback", 0.8);
      if (!(damage <= (double)0.0F) && durationTicks > 0) {
         Set<UUID> alreadyHit = ConcurrentHashMap.newKeySet();
         long endsAt = System.currentTimeMillis() + (long)durationTicks * 50L;
         this.plugin.getServer().getScheduler().runTaskTimer(this.plugin, (task) -> {
            if (player.isOnline() && !player.isDead() && System.currentTimeMillis() <= endsAt && !this.isBloodlineGameplayDisabled(player)) {
               for(LivingEntity target : player.getLocation().add((double)0.0F, (double)1.0F, (double)0.0F).getNearbyLivingEntities(radius, (entity) -> this.isEnemyTarget(player, entity))) {
                  if (alreadyHit.add(target.getUniqueId())) {
                     boolean marked = this.meleeHitsInProgress.add(player.getUniqueId());

                     try {
                        target.damage(damage, player);
                     } finally {
                        if (marked) {
                           this.meleeHitsInProgress.remove(player.getUniqueId());
                        }

                     }

                     Vector push = target.getLocation().toVector().subtract(player.getLocation().toVector()).setY(0);
                     if (push.lengthSquared() > 1.0E-4) {
                        target.setVelocity(target.getVelocity().add(push.normalize().multiply(knockback).setY(0.25)));
                     }

                     ServerCompat.spawnParticle(target.getWorld(), particles, target.getLocation().add((double)0.0F, (double)1.0F, (double)0.0F), 14, 0.3, 0.5, 0.3, 0.05);
                  }
               }

            } else {
               task.cancel();
            }
         }, 1L, 1L);
      }
   }

   public boolean hasRaijuLightningTarget(Player player) {
      double radius = this.plugin.getConfig().getDouble("bloodlines.raiju.lightning-strike.radius", (double)10.0F);
      return !player.getLocation().getNearbyLivingEntities(radius, (target) -> this.isEnemyTarget(player, target)).isEmpty();
   }

   public void raijuLightningStrike(Player player) {
      double radius = this.plugin.getConfig().getDouble("bloodlines.raiju.lightning-strike.radius", (double)10.0F);
      double damage = this.plugin.getConfig().getDouble("bloodlines.raiju.lightning-strike.damage", (double)5.0F) + (double)Math.max(0, this.profile(player).activeLevel() - 1) * this.plugin.getConfig().getDouble("bloodlines.raiju.lightning-strike.damage-per-level", (double)0.75F);

      for(LivingEntity entity : player.getLocation().getNearbyLivingEntities(radius, (target) -> this.isEnemyTarget(player, target))) {
         entity.getWorld().strikeLightningEffect(entity.getLocation());
         entity.damage(damage, player);
         entity.addPotionEffect(new PotionEffect(ServerCompat.effect("SLOWNESS", "SLOW"), 40, 1, true, true, true));
      }

      this.fxService.play("raiju_lightning_strike", player.getLocation(), null, Math.max(0.7, Math.min(2.0, radius / 8.0)), () -> ServerCompat.spawnParticle(player.getWorld(), "ELECTRIC_SPARK", player.getLocation().add((double)0.0F, (double)1.0F, (double)0.0F), 80, radius / (double)2.0F, 0.7, radius / (double)2.0F, 0.08));
      player.getWorld().playSound(player.getLocation(), Sound.ENTITY_LIGHTNING_BOLT_THUNDER, SoundCategory.PLAYERS, 0.8F, 1.25F);
   }

   public boolean raijuElectricShock(Player player) {
      LivingEntity target = this.findLivingTarget(player, this.plugin.getConfig().getDouble("bloodlines.raiju.electric-shock.range", (double)18.0F), (double)1.25F);
      if (target == null) {
         return false;
      } else {
         int ticks = this.plugin.getConfig().getInt("bloodlines.raiju.electric-shock.duration-ticks", 80);
         double damage = this.plugin.getConfig().getDouble("bloodlines.raiju.electric-shock.damage", (double)4.0F) + (double)Math.max(0, this.profile(player).activeLevel() - 1) * this.plugin.getConfig().getDouble("bloodlines.raiju.electric-shock.damage-per-level", (double)0.5F);
         target.damage(damage, player);
         target.addPotionEffect(new PotionEffect(ServerCompat.effect("SLOWNESS", "SLOW"), ticks, 4, true, true, true));
         target.addPotionEffect(new PotionEffect(ServerCompat.effect("WEAKNESS"), ticks, 1, true, true, true));
         this.fxService.play("raiju_electric_shock", target.getLocation(), null, 1.0, () -> ServerCompat.spawnParticle(target.getWorld(), "ELECTRIC_SPARK", target.getLocation().add((double)0.0F, (double)1.0F, (double)0.0F), 45, 0.4, 0.65, 0.4, 0.1));
         target.getWorld().playSound(target.getLocation(), Sound.BLOCK_RESPAWN_ANCHOR_CHARGE, SoundCategory.PLAYERS, 0.9F, 1.9F);
         return true;
      }
   }

   public boolean startRaijuElectricCharges(Player player, String key) {
      PlayerProfile profile = this.profile(player);
      boolean noCooldowns = this.zeroCooldownPlayers.contains(player.getUniqueId());
      if (!noCooldowns && profile.getCooldown(key) > System.currentTimeMillis()) {
         return false;
      } else {
         if (noCooldowns) {
            profile.clearCooldown(key);
         }

         this.raijuCharges.put(player.getUniqueId(), new RaijuChargeState(10, System.currentTimeMillis()));
         this.pushClientState(player, false);
         this.fxService.play("raiju_electric_charges", player.getLocation(), null, 1.0, null);
         return true;
      }
   }

   public void startRaijuElectroDash(Player player) {
      long durationSeconds = this.plugin.getConfig().getLong("bloodlines.raiju.electro-dash.duration-seconds", 12L);
      this.raijuElectroDashUntil.put(player.getUniqueId(), System.currentTimeMillis() + durationSeconds * 1000L);
      player.addPotionEffect(new PotionEffect(ServerCompat.effect("SPEED"), (int)(durationSeconds * 20L), 4, true, true, true));
      Vector velocity = player.getEyeLocation().getDirection().normalize().multiply(this.plugin.getConfig().getDouble("bloodlines.raiju.electro-dash.strength", 2.1));
      velocity.setY(Math.max(0.15, velocity.getY() * 0.2));
      player.setVelocity(velocity);
      this.startDashSweep(player, "raiju.electro-dash", (int)(durationSeconds * 20L), "ELECTRIC_SPARK");
      this.fxService.play("raiju_electro_dash", player.getLocation(), player.getEyeLocation().getDirection(), 1.0, () -> ServerCompat.spawnParticle(player.getWorld(), "ELECTRIC_SPARK", player.getLocation().add((double)0.0F, (double)1.0F, (double)0.0F), 65, (double)0.5F, (double)0.5F, (double)0.5F, 0.12));
   }

   public boolean otziFreezeTarget(Player player) {
      LivingEntity target = this.findLivingTarget(player, this.plugin.getConfig().getDouble("bloodlines.otzi.freeze.range", (double)18.0F), (double)1.25F);
      if (target == null) {
         return false;
      } else {
         long endsAt = System.currentTimeMillis() + this.plugin.getConfig().getLong("bloodlines.otzi.freeze.duration-seconds", 5L) * 1000L;
         this.otziFrozenPlayers.put(target.getUniqueId(), new OtziFreezeState(player.getUniqueId(), endsAt, target.getLocation()));
         target.addPotionEffect(new PotionEffect(ServerCompat.effect("SLOWNESS", "SLOW"), 120, this.plugin.getConfig().getInt("bloodlines.otzi.freeze.slowness-amplifier", 4), true, true, true));
         target.setFreezeTicks(target.getMaxFreezeTicks());
         this.fxService.play("otzi_freeze", target.getLocation(), null, 1.0, () -> ServerCompat.spawnParticle(target.getWorld(), "SNOWFLAKE", target.getLocation().add((double)0.0F, (double)1.0F, (double)0.0F), 60, 0.45, 0.8, 0.45, 0.03));
         target.getWorld().playSound(target.getLocation(), Sound.BLOCK_GLASS_BREAK, SoundCategory.PLAYERS, 0.8F, 0.65F);
         return true;
      }
   }

   public void otziFreezingAura(Player player) {
      double radius = this.plugin.getConfig().getDouble("bloodlines.otzi.freezing-aura.radius", (double)10.0F);
      int ticks = this.plugin.getConfig().getInt("bloodlines.otzi.freezing-aura.duration-seconds", 15) * 20;

      List<Location> frozenAt = new ArrayList<Location>();

      for(LivingEntity entity : player.getLocation().getNearbyLivingEntities(radius, (target) -> this.isEnemyTarget(player, target))) {
         entity.addPotionEffect(new PotionEffect(ServerCompat.effect("SLOWNESS", "SLOW"), ticks, 2, true, true, true));
         entity.addPotionEffect(new PotionEffect(ServerCompat.effect("MINING_FATIGUE", "SLOW_DIGGING"), ticks, 1, true, true, true));
         frozenAt.add(entity.getLocation());
      }

      this.fxService.play("otzi_freezing_aura", player.getLocation(), null, Math.max(0.5, radius / 10.0), () -> {
         for(Location where : frozenAt) {
            ServerCompat.spawnParticle(where.getWorld(), "SNOWFLAKE", where.clone().add((double)0.0F, (double)1.0F, (double)0.0F), 14, (double)0.25F, 0.45, (double)0.25F, 0.02);
         }

      });

      player.getWorld().playSound(player.getLocation(), Sound.BLOCK_POWDER_SNOW_BREAK, SoundCategory.PLAYERS, 1.0F, 0.8F);
   }

   public void startOtziSlipperyField(Player player) {
      long durationSeconds = this.plugin.getConfig().getLong("bloodlines.otzi.slippery-field.duration-seconds", 10L);
      double radius = this.plugin.getConfig().getDouble("bloodlines.otzi.slippery-field.radius", (double)10.0F);
      OtziSlipperyFieldState oldState = (OtziSlipperyFieldState)this.otziSlipperyFields.remove(player.getUniqueId());
      if (oldState != null) {
         this.restoreTemporaryBlockStates(oldState.changedBlocks());
      }

      List<TemporaryBlockState> changedBlocks = this.freezeSlipperyFieldFloor(player.getLocation(), radius);
      this.otziSlipperyFields.put(player.getUniqueId(), new OtziSlipperyFieldState(player.getLocation().clone(), radius, System.currentTimeMillis() + durationSeconds * 1000L, changedBlocks));
      this.fxService.play("otzi_slippery_field", player.getLocation(), null, Math.max(0.5, radius / 10.0), () -> ServerCompat.spawnParticle(player.getWorld(), "SNOWFLAKE", player.getLocation().add((double)0.0F, 0.2, (double)0.0F), 90, radius / (double)2.0F, 0.2, radius / (double)2.0F, 0.04));
      player.getWorld().playSound(player.getLocation(), Sound.BLOCK_GLASS_PLACE, SoundCategory.PLAYERS, 0.9F, 0.75F);
   }

   private List<TemporaryBlockState> freezeSlipperyFieldFloor(Location center, double radius) {
      List<TemporaryBlockState> changedBlocks = new ArrayList();
      if (center.getWorld() == null) {
         return changedBlocks;
      } else {
         int blockY = center.getBlockY() - 1;
         int wholeRadius = (int)Math.ceil(radius);
         double radiusSquared = radius * radius;

         for(int x = -wholeRadius; x <= wholeRadius; ++x) {
            for(int z = -wholeRadius; z <= wholeRadius; ++z) {
               if (!((double)(x * x + z * z) > radiusSquared)) {
                  Block block = center.getWorld().getBlockAt(center.getBlockX() + x, blockY, center.getBlockZ() + z);
                  if (this.canFreezeSlipperyFieldBlock(block)) {
                     changedBlocks.add(new TemporaryBlockState(block.getLocation(), block.getState()));
                     block.setType(Material.ICE, false);
                  }
               }
            }
         }

         return changedBlocks;
      }
   }

   private boolean canFreezeSlipperyFieldBlock(Block block) {
      Material type = block.getType();
      return type != Material.AIR && type != Material.CAVE_AIR && type != Material.VOID_AIR && type != Material.BEDROCK && type != Material.BARRIER && type != Material.ICE;
   }

   private void restoreTemporaryBlockStates(List<TemporaryBlockState> states) {
      for(TemporaryBlockState state : states) {
         state.originalState().update(true, false);
      }

   }

   public void enableHeraDoubleJump(Player player) {
      if (player.getGameMode() != GameMode.CREATIVE && player.getGameMode() != GameMode.SPECTATOR) {
         player.setAllowFlight(true);
      }

   }

   public void disableHeraDoubleJump(Player player) {
      if (this.profile(player).activeBloodline() != BloodlineType.HERA && (Long)this.heraFlightUntil.getOrDefault(player.getUniqueId(), 0L) <= System.currentTimeMillis() && player.getGameMode() != GameMode.CREATIVE && player.getGameMode() != GameMode.SPECTATOR) {
         player.setAllowFlight(false);
      }

   }

   public void handleHeraDoubleJump(Player player) {
      if (!this.isBloodlineGameplayDisabled(player) && this.profile(player).activeBloodline() == BloodlineType.HERA) {
         if ((Long)this.heraFlightUntil.getOrDefault(player.getUniqueId(), 0L) <= System.currentTimeMillis()) {
            long now = System.currentTimeMillis();
            int maxUses = Math.max(1, this.plugin.getConfig().getInt("bloodlines.hera.double-jump.max-per-minute", 3));
            long windowMillis = Math.max(1L, this.plugin.getConfig().getLong("bloodlines.hera.double-jump.window-seconds", 60L)) * 1000L;
            HeraDoubleJumpState state = (HeraDoubleJumpState)this.heraDoubleJumps.get(player.getUniqueId());
            if (state == null || now - state.windowStartAt() >= windowMillis) {
               state = new HeraDoubleJumpState(0, now);
            }

            if (state.count() >= maxUses) {
               this.showPopup(player, "Double jumps exhausted. Wait to recharge.", NamedTextColor.RED);
            } else {
               this.heraDoubleJumps.put(player.getUniqueId(), new HeraDoubleJumpState(state.count() + 1, state.windowStartAt()));
               player.setFlying(false);
               Vector direction = player.getEyeLocation().getDirection().normalize().multiply(0.65);
               direction.setY(0.78);
               player.setVelocity(direction);
               this.fxService.play("hera_double_jump", player.getLocation(), null, 1.0, () -> ServerCompat.spawnParticle(player.getWorld(), "CLOUD", player.getLocation(), 28, 0.35, 0.2, 0.35, 0.05));
               player.getWorld().playSound(player.getLocation(), Sound.ENTITY_PHANTOM_FLAP, SoundCategory.PLAYERS, 0.75F, 1.45F);
            }
         }
      }
   }

   public void heraUpdraft(Player player) {
      double radius = this.plugin.getConfig().getDouble("bloodlines.hera.updraft.radius", (double)10.0F);
      double power = this.plugin.getConfig().getDouble("bloodlines.hera.updraft.power", (double)1.5F);

      for(LivingEntity entity : player.getLocation().getNearbyLivingEntities(radius, (target) -> this.isEnemyTarget(player, target))) {
         Vector velocity = entity.getVelocity();
         velocity.setY(Math.max(velocity.getY(), power));
         entity.setVelocity(velocity);
      }

      this.fxService.play("hera_updraft", player.getLocation(), null, 1.0, () -> ServerCompat.spawnParticle(player.getWorld(), "CLOUD", player.getLocation().add((double)0.0F, 0.2, (double)0.0F), 75, radius / (double)2.0F, 0.35, radius / (double)2.0F, 0.08));
      player.getWorld().playSound(player.getLocation(), Sound.ENTITY_PHANTOM_FLAP, SoundCategory.PLAYERS, 0.9F, 0.9F);
   }

   public void startHeraFlight(Player player) {
      long durationSeconds = this.plugin.getConfig().getLong("bloodlines.hera.flight.duration-seconds", 30L);
      this.heraFlightUntil.put(player.getUniqueId(), System.currentTimeMillis() + durationSeconds * 1000L);
      player.setAllowFlight(true);
      player.setFlying(true);
      this.fxService.play("hera_flight", player.getLocation(), null, 1.0, () -> ServerCompat.spawnParticle(player.getWorld(), "CLOUD", player.getLocation().add((double)0.0F, (double)1.0F, (double)0.0F), 60, 0.55, 0.45, 0.55, 0.05));
   }

   public boolean hasActiveHeraFlight(Player player) {
      return (Long)this.heraFlightUntil.getOrDefault(player.getUniqueId(), 0L) > System.currentTimeMillis();
   }

   public boolean startHeraControl(Player player) {
      LivingEntity target = this.findLivingTarget(player, this.plugin.getConfig().getDouble("bloodlines.hera.control.range", (double)18.0F), (double)1.25F);
      if (target == null) {
         return false;
      } else {
         long endsAt = System.currentTimeMillis() + this.plugin.getConfig().getLong("bloodlines.hera.control.duration-seconds", 5L) * 1000L;
         this.heraControls.put(target.getUniqueId(), new HeraControlState(player.getUniqueId(), endsAt));
         target.addPotionEffect(new PotionEffect(ServerCompat.effect("SLOWNESS", "SLOW"), 120, 4, true, true, true));
         this.fxService.play("hera_wind_control", target.getLocation(), null, 1.0, null);
         return true;
      }
   }

   public void heraAttract(Player player) {
      double radius = this.plugin.getConfig().getDouble("bloodlines.hera.attract.radius", (double)10.0F);
      Vector center = player.getLocation().toVector();

      for(LivingEntity entity : player.getLocation().getNearbyLivingEntities(radius, (target) -> this.isEnemyTarget(player, target))) {
         Vector pull = center.clone().subtract(entity.getLocation().toVector());
         if (pull.lengthSquared() > 0.01) {
            pull.normalize().multiply(0.7);
            pull.setY(Math.max((double)0.0F, pull.getY() * 0.2));
            entity.setVelocity(pull);
         }

         entity.addPotionEffect(new PotionEffect(ServerCompat.effect("SLOWNESS", "SLOW"), 100, 2, true, true, true));
         entity.addPotionEffect(new PotionEffect(ServerCompat.effect("MINING_FATIGUE", "SLOW_DIGGING"), 100, 2, true, true, true));
      }

      this.fxService.play("hera_gravity_pull", player.getLocation(), null, Math.max(0.5, radius / 10.0), () -> ServerCompat.spawnParticle(player.getWorld(), "CLOUD", player.getLocation().add((double)0.0F, (double)1.0F, (double)0.0F), 70, radius / (double)2.0F, 0.6, radius / (double)2.0F, 0.04));
   }

   public void prepareSpartanFireball(Player player) {
      this.heldFireballs.remove(player.getUniqueId());
      long holdMillis = this.plugin.getConfig().getLong("bloodlines.spartan.fireball.hold-seconds", 15L) * 1000L;
      this.heldFireballs.put(player.getUniqueId(), new HeldFireballState(System.currentTimeMillis() + holdMillis));
      this.showPopup(player, "Fireball primed. Left click to launch.", NamedTextColor.GOLD);
   }

   public void launchSpartanFireball(Player player) {
      if (!this.isBloodlineGameplayDisabled(player)) {
         int level = this.profile(player).activeLevel();
         double speed = this.plugin.getConfig().getDouble("bloodlines.spartan.fireball.speed", (double)1.5F) + (double)Math.max(0, level - 1) * this.plugin.getConfig().getDouble("bloodlines.spartan.fireball.speed-per-level", 0.1);
         Vector direction = player.getEyeLocation().getDirection().normalize();
         Fireball fireball = (Fireball)player.getWorld().spawn(player.getEyeLocation().add(direction.multiply(0.9)), Fireball.class, (spawned) -> {
            spawned.setGravity(false);
            spawned.setDirection(direction);
            spawned.setVelocity(direction.multiply(speed));
            ServerCompat.setFireballAcceleration(spawned, direction.multiply(0.12));
            spawned.setYield((float)(this.plugin.getConfig().getDouble("bloodlines.spartan.fireball.explosion-power", 1.8) + (double)Math.max(0, level - 1) * this.plugin.getConfig().getDouble("bloodlines.spartan.fireball.explosion-power-per-level", 0.35)));
            spawned.setIsIncendiary(true);
            spawned.setShooter(player);
         });
         this.heldFireballs.remove(player.getUniqueId());
         player.getWorld().playSound(player.getLocation(), Sound.ITEM_FIRECHARGE_USE, SoundCategory.PLAYERS, 1.0F, 0.9F);
         ServerCompat.spawnParticle(player.getWorld(), "FLAME", fireball.getLocation(), 20, 0.18, 0.18, 0.18, 0.02);
      }
   }

   public boolean tryLaunchHeldSpartanFireball(Player player) {
      if (this.isBloodlineGameplayDisabled(player)) {
         return false;
      } else {
         HeldFireballState state = (HeldFireballState)this.heldFireballs.get(player.getUniqueId());
         if (state != null && state.expiresAt() > System.currentTimeMillis()) {
            this.launchSpartanFireball(player);
            return true;
         } else {
            this.heldFireballs.remove(player.getUniqueId());
            return false;
         }
      }
   }

   public void startVoidFlight(Player player, boolean universal) {
      int level = this.profile(player).activeLevel();
      long durationSeconds = this.plugin.getConfig().getLong("bloodlines.voider.void-flight.duration-seconds", 300L) + (long)Math.max(0, level - 1) * this.plugin.getConfig().getLong("bloodlines.voider.void-flight.duration-seconds-per-level", 30L);
      if (universal) {
         durationSeconds = Math.round((double)durationSeconds * (double)0.75F);
      }

      this.removeVoidFlightElytra(player);
      ItemStack currentChestplate = player.getInventory().getChestplate();
      if (!this.storedChestplates.containsKey(player.getUniqueId())) {
         this.storedChestplates.put(player.getUniqueId(), currentChestplate == null ? new ItemStack(Material.AIR) : currentChestplate.clone());
      }

      ItemStack elytra = this.plugin.getCustomItems().createVoidFlightElytra();
      player.getInventory().setChestplate(elytra);
      player.setAllowFlight(false);
      player.setFlying(false);
      player.setGliding(true);
      player.setVelocity(player.getVelocity().add(new Vector((double)0.0F, 0.8, (double)0.0F)));
      int speedAmplifier = Math.min(2, Math.max(0, (level - 1) / 2));
      player.addPotionEffect(new PotionEffect(ServerCompat.effect("SPEED"), (int)(durationSeconds * 20L), speedAmplifier, true, true, true));
      player.addPotionEffect(new PotionEffect(ServerCompat.effect("RESISTANCE", "DAMAGE_RESISTANCE"), (int)(durationSeconds * 20L), level >= 5 ? 1 : 0, true, true, true));
      long endsAt = System.currentTimeMillis() + durationSeconds * 1000L;
      this.voidFlightEndsAt.put(player.getUniqueId(), endsAt);
      BossBar bossBar = BossBar.bossBar(Component.text("Void Flight: " + TimeUtil.formatMillis(durationSeconds * 1000L), NamedTextColor.DARK_PURPLE), 1.0F, Color.PURPLE, Overlay.PROGRESS);
      BossBar previousBar = (BossBar)this.voidFlightBossBars.put(player.getUniqueId(), bossBar);
      if (previousBar != null) {
         player.hideBossBar(previousBar);
      }

      player.showBossBar(bossBar);
      this.markDirty(player);
   }

   public boolean startVoidBlink(Player player, boolean universal) {
      int level = this.profile(player).activeLevel();
      double maxDistance = this.plugin.getConfig().getDouble("bloodlines.voider.void-blink.distance", (double)8.0F) + (double)Math.max(0, level - 1) * this.plugin.getConfig().getDouble("bloodlines.voider.void-blink.distance-per-level", (double)0.5F);
      if (universal) {
         maxDistance *= 0.8;
      }

      Location target = this.findSafeBlinkDestination(player, maxDistance);
      if (target == null) {
         return false;
      } else {
         Location from = player.getLocation().clone();
         player.teleport(target);
         player.setFallDistance(0.0F);
         Location leftFrom = from.clone();
         this.fxService.play("voider_void_blink", leftFrom, null, 1.0, () -> ServerCompat.spawnParticle(leftFrom.getWorld(), "REVERSE_PORTAL", leftFrom.clone().add((double)0.0F, (double)1.0F, (double)0.0F), 25, (double)0.25F, 0.4, (double)0.25F, 0.03));
         this.fxService.play("voider_void_blink", player.getLocation(), null, 1.0, () -> ServerCompat.spawnParticle(player.getWorld(), "PORTAL", player.getLocation().add((double)0.0F, (double)1.0F, (double)0.0F), 35, 0.35, 0.45, 0.35, 0.05));
         long buffMillis = this.plugin.getConfig().getLong("bloodlines.voider.void-blink.follow-up-window-seconds", 3L) * 1000L;
         this.voidBlinkHits.put(player.getUniqueId(), System.currentTimeMillis() + buffMillis);
         return true;
      }
   }

   public void runAquaWaterDash(Player player) {
      UUID uuid = player.getUniqueId();
      long now = System.currentTimeMillis();
      long last = (Long)this.aquaDashCooldown.getOrDefault(uuid, 0L);
      if (now - last >= 400L) {
         this.aquaDashCooldown.put(uuid, now);
         int level = this.profile(player).activeLevel();
         double radius = this.plugin.getConfig().getDouble("bloodlines.aqua.water-dash.hit-radius", (double)1.5F) + (double)Math.max(0, level - 1) * this.plugin.getConfig().getDouble("bloodlines.aqua.water-dash.hit-radius-per-level", 0.1);
         double damage = this.plugin.getConfig().getDouble("bloodlines.aqua.water-dash.damage", (double)4.0F) + (double)Math.max(0, level - 1) * this.plugin.getConfig().getDouble("bloodlines.aqua.water-dash.damage-per-level", 0.8);
         double knockback = this.plugin.getConfig().getDouble("bloodlines.aqua.water-dash.knockback", 1.15) + (double)Math.max(0, level - 1) * this.plugin.getConfig().getDouble("bloodlines.aqua.water-dash.knockback-per-level", 0.08);
         Set<UUID> hit = ConcurrentHashMap.newKeySet();

         for(int step = 1; step <= 6; ++step) {
            Location point = player.getLocation().clone().add(player.getLocation().getDirection().normalize().multiply((double)step * (double)0.75F));

            for(LivingEntity nearby : point.getNearbyLivingEntities(radius, (entity) -> this.isEnemyTarget(player, entity))) {
               if (hit.add(nearby.getUniqueId())) {
                  nearby.damage(damage, player);
                  Vector push = nearby.getLocation().toVector().subtract(player.getLocation().toVector()).normalize().multiply(knockback);
                  push.setY(0.3);
                  nearby.setVelocity(push);
                  ServerCompat.spawnParticle(nearby.getWorld(), "SPLASH|WATER_SPLASH", nearby.getLocation().add((double)0.0F, (double)1.0F, (double)0.0F), 20, 0.3, (double)0.25F, 0.3, 0.08);
               }
            }
         }

      }
   }

   public boolean applyAquaSuffocationCurse(Player player) {
      int level = this.profile(player).activeLevel();
      double range = this.plugin.getConfig().getDouble("bloodlines.aqua.suffocation-curse.range", (double)24.0F) + (double)Math.max(0, level - 1) * this.plugin.getConfig().getDouble("bloodlines.aqua.suffocation-curse.range-per-level", (double)1.5F);
      LivingEntity target = this.findLivingTarget(player, range, 1.2);
      if (target == null) {
         return false;
      } else {
         long durationTicks = this.plugin.getConfig().getLong("bloodlines.aqua.suffocation-curse.duration-seconds", 10L) * 20L;
         long durationExtra = (long)Math.max(0, level - 1) * this.plugin.getConfig().getLong("bloodlines.aqua.suffocation-curse.duration-seconds-per-level", 1L) * 20L;
         if (target instanceof Player) {
            Player targetPlayer = (Player)target;
            this.aquaCurses.put(targetPlayer.getUniqueId(), new AquaCurseState(player.getUniqueId(), System.currentTimeMillis() + (durationTicks + durationExtra) * 50L, level));
         } else {
            this.startAquaEntityCurse(player, target, level, durationTicks + durationExtra);
         }

         this.fxService.play("aqua_suffocation_curse", target.getLocation(), null, 1.0, () -> ServerCompat.spawnParticle(target.getWorld(), "BUBBLE_COLUMN_UP", target.getLocation().add((double)0.0F, (double)1.0F, (double)0.0F), 28, 0.35, 0.45, 0.35, 0.04));
         target.getWorld().playSound(target.getLocation(), Sound.BLOCK_BUBBLE_COLUMN_WHIRLPOOL_INSIDE, SoundCategory.PLAYERS, 0.85F, 0.85F);
         return true;
      }
   }

   public void startAquaTidalSurge(Player player) {
      UUID uuid = player.getUniqueId();
      TidalSurgeState old = (TidalSurgeState)this.tidalSurges.remove(uuid);
      if (old != null) {
         this.endAquaTidalSurge(player, old, true);
      }

      int level = this.profile(player).activeLevel();
      long durationSeconds = this.plugin.getConfig().getLong("bloodlines.aqua.tidal-surge.duration-seconds", 10L) + (long)Math.max(0, level - 1) * this.plugin.getConfig().getLong("bloodlines.aqua.tidal-surge.duration-seconds-per-level", 1L);
      long endAt = System.currentTimeMillis() + durationSeconds * 1000L;
      int strengthAmplifier = Math.min(this.plugin.getConfig().getInt("bloodlines.aqua.tidal-surge.strength-amplifier-at-level-5", 2), level >= 5 ? 2 : Math.max(0, (level - 1) / 2));
      int speedAmplifier = Math.min(this.plugin.getConfig().getInt("bloodlines.aqua.tidal-surge.speed-amplifier-at-level-5", 1), level >= 4 ? 1 : 0);
      int dolphinsAmplifier = Math.min(this.plugin.getConfig().getInt("bloodlines.aqua.tidal-surge.dolphins-grace-amplifier-at-level-5", 1), level >= 5 ? 1 : 0);
      double radius = this.plugin.getConfig().getDouble("bloodlines.aqua.tidal-surge.radius", (double)5.0F) + (double)Math.max(0, level - 1) * this.plugin.getConfig().getDouble("bloodlines.aqua.tidal-surge.radius-per-level", 0.35);
      double damage = this.plugin.getConfig().getDouble("bloodlines.aqua.tidal-surge.damage", (double)3.0F) + (double)Math.max(0, level - 1) * this.plugin.getConfig().getDouble("bloodlines.aqua.tidal-surge.damage-per-level", (double)0.75F);
      double knockback = this.plugin.getConfig().getDouble("bloodlines.aqua.tidal-surge.knockback", 1.2) + (double)Math.max(0, level - 1) * this.plugin.getConfig().getDouble("bloodlines.aqua.tidal-surge.knockback-per-level", 0.08);

      for(LivingEntity nearby : player.getLocation().getNearbyLivingEntities(radius, (entity) -> this.isEnemyTarget(player, entity))) {
         nearby.damage(damage, player);
         Vector push = nearby.getLocation().toVector().subtract(player.getLocation().toVector()).normalize().multiply(knockback);
         push.setY(0.35);
         nearby.setVelocity(push);
      }

      Location returnLocation = player.getLocation().clone();
      boolean teleported = false;
      if (this.plugin.getConfig().getBoolean("bloodlines.aqua.tidal-surge.teleport-water-world.enabled", false)) {
         World waterWorld = Bukkit.getWorld(this.plugin.getConfig().getString("bloodlines.aqua.tidal-surge.teleport-water-world.world-name", "bloodline_aqua_realm"));
         if (waterWorld != null) {
            Location target = new Location(waterWorld, (double)0.5F, (double)this.plugin.getConfig().getInt("bloodlines.aqua.tidal-surge.teleport-water-world.spawn-y", 65), (double)0.5F, player.getLocation().getYaw(), player.getLocation().getPitch());
            player.teleport(target);
            teleported = true;
         }
      }

      Location surgeCenter = player.getLocation().clone();
      int sweepRadius = Math.max(1, (int)Math.floor(radius)) + 3;
      Set<BlockKey> preexistingWater = this.snapshotWater(surgeCenter, sweepRadius);
      List<TemporaryWaterBlock> changedBlocks = this.createTemporaryWaterArea(player.getLocation(), radius);
      this.tidalSurges.put(uuid, new TidalSurgeState(endAt, changedBlocks, returnLocation, teleported, surgeCenter, sweepRadius, preexistingWater));
      player.addPotionEffect(new PotionEffect(ServerCompat.effect("STRENGTH", "INCREASE_DAMAGE"), (int)(durationSeconds * 20L), strengthAmplifier, true, true, true));
      player.addPotionEffect(new PotionEffect(ServerCompat.effect("SPEED"), (int)(durationSeconds * 20L), speedAmplifier, true, true, true));
      player.addPotionEffect(new PotionEffect(ServerCompat.effect("DOLPHINS_GRACE"), (int)(durationSeconds * 20L), dolphinsAmplifier, true, true, true));
   }

   public boolean startSpartanHellDominion(Player player) {
      DomainTemplate customDomain = this.loadDomainTemplate(BloodlineType.SPARTAN);
      if (customDomain != null) {
         return this.startCustomSpartanDomain(player, customDomain);
      } else {
         Location center = player.getLocation().getBlock().getLocation();
         int halfSize = 4;
         int height = 4;
         if (!this.hasHellDomainSpace(center, halfSize, height)) {
            return false;
         } else {
            HellDominionState old = (HellDominionState)this.spartanHellDominions.remove(player.getUniqueId());
            if (old != null) {
               this.endHellDominion(player, old, true);
            }

            List<TemporaryTerrainBlock> changed = new ArrayList();
            Set<BlockKey> protectedBlocks = ConcurrentHashMap.newKeySet();
            World world = player.getWorld();
            int floorY = center.getBlockY() - 1;

            for(int x = -halfSize; x <= halfSize; ++x) {
               for(int z = -halfSize; z <= halfSize; ++z) {
                  Block floor = world.getBlockAt(center.getBlockX() + x, floorY, center.getBlockZ() + z);
                  changed.add(new TemporaryTerrainBlock(floor.getLocation(), floor.getState()));
                  if (Math.abs(x) == halfSize && Math.abs(z) == halfSize) {
                     floor.setType(Material.LAVA, false);
                  } else if ((Math.abs(x) + Math.abs(z)) % 3 == 0) {
                     floor.setType(Material.MAGMA_BLOCK, false);
                  } else {
                     floor.setType(Material.NETHERRACK, false);
                  }

                  protectedBlocks.add(BloodlineManager.BlockKey.of(floor.getLocation()));
                  if (Math.abs(x) == halfSize || Math.abs(z) == halfSize) {
                     Block wall = world.getBlockAt(center.getBlockX() + x, floorY + 1, center.getBlockZ() + z);
                     if (wall.getType().isAir()) {
                        changed.add(new TemporaryTerrainBlock(wall.getLocation(), wall.getState()));
                        wall.setType(Material.NETHER_BRICKS, false);
                        protectedBlocks.add(BloodlineManager.BlockKey.of(wall.getLocation()));
                     }
                  }
               }
            }

            int level = this.profile(player).activeLevel();
            long durationMillis = (this.plugin.getConfig().getLong("bloodlines.spartan.hell-dominion.duration-seconds", 8L) + (long)Math.max(0, level - 1) * this.plugin.getConfig().getLong("bloodlines.spartan.hell-dominion.duration-seconds-per-level", 1L)) * 1000L;
            HellDominionState state = new HellDominionState(System.currentTimeMillis() + durationMillis, world.getName(), center.clone(), halfSize, height, changed, center.getBlockX() - halfSize, center.getBlockX() + halfSize, floorY, floorY + height, center.getBlockZ() - halfSize, center.getBlockZ() + halfSize, Set.copyOf(protectedBlocks));
            this.spartanHellDominions.put(player.getUniqueId(), state);
            this.protectedHellDomainBlocks.addAll(protectedBlocks);
            int strengthAmplifier = Math.min(this.plugin.getConfig().getInt("bloodlines.spartan.hell-dominion.strength-amplifier-at-level-5", 1), level >= 5 ? 1 : 0);
            int speedAmplifier = Math.min(this.plugin.getConfig().getInt("bloodlines.spartan.hell-dominion.speed-amplifier-at-level-5", 0), level >= 5 ? 1 : 0);
            player.addPotionEffect(new PotionEffect(ServerCompat.effect("FIRE_RESISTANCE"), (int)(durationMillis / 50L), 0, true, true, true));
            player.addPotionEffect(new PotionEffect(ServerCompat.effect("STRENGTH", "INCREASE_DAMAGE"), (int)(durationMillis / 50L), strengthAmplifier, true, true, true));
            if (speedAmplifier > 0) {
               player.addPotionEffect(new PotionEffect(ServerCompat.effect("SPEED"), (int)(durationMillis / 50L), speedAmplifier, true, true, true));
            }

            player.setFireTicks((int)(durationMillis / 50L));
            return true;
         }
      }
   }

   private boolean startCustomSpartanDomain(Player player, DomainTemplate customDomain) {
      HellDominionState old = (HellDominionState)this.spartanHellDominions.remove(player.getUniqueId());
      if (old != null) {
         this.endHellDominion(player, old, true);
      }

      DomainPasteResult paste = this.pasteDomainTemplate(player.getLocation().getBlock().getLocation(), customDomain);
      if (paste == null) {
         return false;
      } else {
         Location center = paste.center();
         Set<BlockKey> protectedBlocks = paste.protectedBlocks();
         int level = this.profile(player).activeLevel();
         long durationMillis = (this.plugin.getConfig().getLong("bloodlines.spartan.hell-dominion.duration-seconds", 8L) + (long)Math.max(0, level - 1) * this.plugin.getConfig().getLong("bloodlines.spartan.hell-dominion.duration-seconds-per-level", 1L)) * 1000L;
         HellDominionState state = new HellDominionState(System.currentTimeMillis() + durationMillis, center.getWorld().getName(), center.clone(), paste.halfSize(), paste.maxY() - paste.minY(), paste.changedBlocks(), paste.minX(), paste.maxX(), paste.minY(), paste.maxY(), paste.minZ(), paste.maxZ(), Set.copyOf(protectedBlocks));
         this.spartanHellDominions.put(player.getUniqueId(), state);
         this.protectedHellDomainBlocks.addAll(protectedBlocks);
         int strengthAmplifier = Math.min(this.plugin.getConfig().getInt("bloodlines.spartan.hell-dominion.strength-amplifier-at-level-5", 1), level >= 5 ? 1 : 0);
         int speedAmplifier = Math.min(this.plugin.getConfig().getInt("bloodlines.spartan.hell-dominion.speed-amplifier-at-level-5", 0), level >= 5 ? 1 : 0);
         player.addPotionEffect(new PotionEffect(ServerCompat.effect("FIRE_RESISTANCE"), (int)(durationMillis / 50L), 0, true, true, true));
         player.addPotionEffect(new PotionEffect(ServerCompat.effect("STRENGTH", "INCREASE_DAMAGE"), (int)(durationMillis / 50L), strengthAmplifier, true, true, true));
         if (speedAmplifier > 0) {
            player.addPotionEffect(new PotionEffect(ServerCompat.effect("SPEED"), (int)(durationMillis / 50L), speedAmplifier, true, true, true));
         }

         player.setFireTicks((int)(durationMillis / 50L));
         return true;
      }
   }

   public void startSpartanFlameBarrier(Player player) {
      int level = this.profile(player).activeLevel();
      long durationSeconds = 6L + (long)Math.max(0, level - 4);
      player.addPotionEffect(new PotionEffect(ServerCompat.effect("RESISTANCE", "DAMAGE_RESISTANCE"), (int)(durationSeconds * 20L), 0, true, true, true));
      player.addPotionEffect(new PotionEffect(ServerCompat.effect("FIRE_RESISTANCE"), (int)(durationSeconds * 20L), 0, true, true, true));
      player.addPotionEffect(new PotionEffect(ServerCompat.effect("ABSORPTION"), (int)(durationSeconds * 20L), 0, true, true, true));

      for(LivingEntity nearby : player.getLocation().getNearbyLivingEntities((double)3.0F, (entity) -> this.isEnemyTarget(player, entity))) {
         nearby.setFireTicks(Math.max(nearby.getFireTicks(), 60));
         nearby.damage((double)3.0F + (double)Math.max(0, level - 4) * (double)0.5F, player);
         Vector push = nearby.getLocation().toVector().subtract(player.getLocation().toVector()).normalize().multiply(0.85);
         push.setY(0.22);
         nearby.setVelocity(push);
      }

      this.fxService.play("spartan_flame_barrier", player.getLocation(), null, 1.0, () -> ServerCompat.spawnParticle(player.getWorld(), "FLAME", player.getLocation().add((double)0.0F, (double)1.0F, (double)0.0F), 110, 1.4, 1.1, 1.4, 0.05));
      player.getWorld().playSound(player.getLocation(), Sound.ITEM_ARMOR_EQUIP_NETHERITE, SoundCategory.PLAYERS, 1.0F, 0.8F);
   }

   public void startSpartanFinalAbility(Player player) {
      int level = this.profile(player).activeLevel();
      if (this.plugin.getGameplaySettings().isPublicMode()) {
         Vector direction = player.getEyeLocation().getDirection().normalize().multiply((double)2.0F + (double)(level - 5) * 0.05);
         direction.setY(Math.max(0.18, direction.getY() * 0.2));
         player.setVelocity(direction);
         player.addPotionEffect(new PotionEffect(ServerCompat.effect("SPEED"), 80, 1, true, true, true));
         player.addPotionEffect(new PotionEffect(ServerCompat.effect("STRENGTH", "INCREASE_DAMAGE"), 80, 0, true, true, true));

         for(LivingEntity nearby : player.getLocation().getNearbyLivingEntities((double)3.5F, (entity) -> this.isEnemyTarget(player, entity))) {
            nearby.damage((double)4.5F, player);
            nearby.setFireTicks(Math.max(nearby.getFireTicks(), 80));
         }

         this.fxService.play("spartan_inferno_rush", player.getLocation(), player.getEyeLocation().getDirection(), 1.0, () -> ServerCompat.spawnParticle(player.getWorld(), "FLAME", player.getLocation().add((double)0.0F, (double)1.0F, (double)0.0F), 140, (double)1.0F, 0.8, (double)1.0F, 0.06));
         player.getWorld().playSound(player.getLocation(), Sound.ENTITY_BLAZE_SHOOT, SoundCategory.PLAYERS, 1.0F, 0.65F);
      } else {
         this.startSpartanHellDominion(player);
         player.addPotionEffect(new PotionEffect(ServerCompat.effect("RESISTANCE", "DAMAGE_RESISTANCE"), 120, 0, true, true, true));

         for(LivingEntity nearby : player.getLocation().getNearbyLivingEntities((double)5.0F, (entity) -> this.isEnemyTarget(player, entity))) {
            nearby.setFireTicks(Math.max(nearby.getFireTicks(), 100));
            nearby.damage((double)5.5F, player);
         }

         this.fxService.play("spartan_crimson_domain", player.getLocation(), null, 1.0, () -> ServerCompat.spawnParticle(player.getWorld(), "SOUL_FIRE_FLAME", player.getLocation().add((double)0.0F, (double)1.0F, (double)0.0F), 150, 1.2, (double)1.0F, 1.2, 0.05));
         player.getWorld().playSound(player.getLocation(), Sound.ENTITY_WITHER_SPAWN, SoundCategory.PLAYERS, 0.8F, 1.25F);
      }

   }

   private void sendHellDominionTargetsToNether(Player player, Location center) {
      double radius = this.plugin.getConfig().getDouble("bloodlines.spartan.hell-dominion.nether-send-radius", (double)5.0F);
      int maxTargets = Math.max(0, this.plugin.getConfig().getInt("bloodlines.spartan.hell-dominion.nether-send-max-targets", 2));
      if (maxTargets > 0) {
         World nether = Bukkit.getWorlds().stream().filter((world) -> world.getEnvironment() == Environment.NETHER).findFirst().orElse(null);
         if (nether != null) {
            for(LivingEntity target : center.getNearbyLivingEntities(radius, (entity) -> this.isEnemyTarget(player, entity)).stream().limit((long)maxTargets).toList()) {
               Location destination = this.findSafeNetherLocation(nether, target.getLocation(), target.getLocation().getYaw(), target.getLocation().getPitch());
               if (destination != null) {
                  target.teleport(destination);
                  target.setFireTicks(0);
                  target.setFallDistance(0.0F);
                  ServerCompat.spawnParticle(target.getWorld(), "LARGE_SMOKE|SMOKE_LARGE", destination.clone().add((double)0.0F, (double)1.0F, (double)0.0F), 22, 0.35, 0.55, 0.35, 0.03);
                  target.getWorld().playSound(destination, Sound.ENTITY_ZOMBIFIED_PIGLIN_ANGRY, SoundCategory.PLAYERS, 0.9F, 0.8F);
                  if (target instanceof Player) {
                     Player targetPlayer = (Player)target;
                     this.showPopup(targetPlayer, "Hell Dominion dragged you into the Nether.", NamedTextColor.RED);
                  }
               }
            }

         }
      }
   }

   public void startEarthianWorldbreaker(Player player) {
      UUID uuid = player.getUniqueId();
      this.earthianWorldbreakers.remove(uuid);
      int level = this.profile(player).activeLevel();
      long durationSeconds = this.plugin.getConfig().getLong("bloodlines.earthian.worldbreaker.duration-seconds", 8L) + (long)Math.max(0, level - 1) * this.plugin.getConfig().getLong("bloodlines.earthian.worldbreaker.duration-seconds-per-level", 1L);
      double radius = this.plugin.getConfig().getDouble("bloodlines.earthian.worldbreaker.radius", (double)12.0F) + (double)Math.max(0, level - 1) * this.plugin.getConfig().getDouble("bloodlines.earthian.worldbreaker.radius-per-level", 0.9);
      double damage = this.plugin.getConfig().getDouble("bloodlines.earthian.worldbreaker.damage", (double)12.0F) + (double)Math.max(0, level - 1) * this.plugin.getConfig().getDouble("bloodlines.earthian.worldbreaker.damage-per-level", 1.8);
      double knockback = this.plugin.getConfig().getDouble("bloodlines.earthian.worldbreaker.knockback", 2.8) + (double)Math.max(0, level - 1) * this.plugin.getConfig().getDouble("bloodlines.earthian.worldbreaker.knockback-per-level", 0.18);

      for(LivingEntity nearby : player.getLocation().getNearbyLivingEntities(radius, (entity) -> this.isEnemyTarget(player, entity))) {
         nearby.damage(damage, player);
         Vector push = nearby.getLocation().toVector().subtract(player.getLocation().toVector()).normalize().multiply(knockback);
         push.setY(0.55);
         nearby.setVelocity(push);
      }

      int tntCount = this.plugin.getConfig().getInt("bloodlines.earthian.worldbreaker.tnt-count", 12);
      double tntSpread = this.plugin.getConfig().getDouble("bloodlines.earthian.worldbreaker.tnt-spread", (double)5.0F);

      for(int i = 0; i < tntCount; ++i) {
         Location spawn = player.getLocation().clone().add(ThreadLocalRandom.current().nextDouble(-tntSpread, tntSpread), (double)0.5F + ThreadLocalRandom.current().nextDouble((double)0.0F, 1.6), ThreadLocalRandom.current().nextDouble(-tntSpread, tntSpread));
         TNTPrimed tnt = (TNTPrimed)player.getWorld().spawn(spawn, TNTPrimed.class, (primed) -> {
            primed.setFuseTicks(26 + ThreadLocalRandom.current().nextInt(18));
            primed.setYield(0.0F);
            primed.setSource(player);
            primed.addScoreboardTag("bloodline_worldbreaker_tnt");
         });
         Vector velocity = new Vector(ThreadLocalRandom.current().nextDouble((double)-0.25F, (double)0.25F), ThreadLocalRandom.current().nextDouble(0.18, 0.45), ThreadLocalRandom.current().nextDouble((double)-0.25F, (double)0.25F));
         tnt.setVelocity(velocity);
      }

      int resistanceAmplifier = Math.min(this.plugin.getConfig().getInt("bloodlines.earthian.worldbreaker.resistance-amplifier-at-level-5", 2), level >= 5 ? 2 : 1);
      player.addPotionEffect(new PotionEffect(ServerCompat.effect("RESISTANCE", "DAMAGE_RESISTANCE"), (int)(durationSeconds * 20L), resistanceAmplifier, true, true, true));
      this.earthianWorldbreakers.put(uuid, new EarthianWorldbreakerState(System.currentTimeMillis() + durationSeconds * 1000L, player.getLocation().clone(), radius, List.of()));
      this.fxService.play("earthian_worldbreaker", player.getLocation(), null, Math.max(0.5, Math.min(2.0, this.plugin.getConfig().getDouble("bloodlines.earthian.worldbreaker.radius", 12.0) / 12.0)), () -> ServerCompat.spawnParticle(player.getWorld(), "EXPLOSION_EMITTER|EXPLOSION_HUGE", player.getLocation(), 6));
   }

   public boolean startObsidianCage(Player player) {
      Location center = player.getLocation().getBlock().getLocation();
      List<TemporaryTerrainBlock> changed = new ArrayList();
      long durationTicks = 80L;

      for(int x = -1; x <= 1; ++x) {
         for(int z = -1; z <= 1; ++z) {
            for(int y = -1; y <= 3; ++y) {
               boolean shell = Math.abs(x) == 1 || Math.abs(z) == 1 || y == 3 || y == -1;
               if (shell) {
                  Block block = center.clone().add((double)x, (double)y, (double)z).getBlock();
                  BloodlineManager.BlockKey key = BloodlineManager.BlockKey.of(block.getLocation());
                  if (block.getType() != Material.BEDROCK && !this.protectedCageBlocks.contains(key) && !(block.getState() instanceof org.bukkit.block.Container)) {
                     changed.add(new TemporaryTerrainBlock(block.getLocation(), block.getState()));
                     block.setType(Material.OBSIDIAN, false);
                     this.protectedCageBlocks.add(key);
                  }
               }
            }
         }
      }

      this.pendingCages.add(changed);
      player.teleport(center.clone().add((double)0.5F, 0.1, (double)0.5F));
      player.addPotionEffect(new PotionEffect(ServerCompat.effect("RESISTANCE", "DAMAGE_RESISTANCE"), (int)durationTicks, 1, true, true, true));
      player.addPotionEffect(new PotionEffect(ServerCompat.effect("FIRE_RESISTANCE"), (int)durationTicks, 0, true, true, true));
      this.fxService.play("earthian_obsidian_cage", player.getLocation(), null, 1.0, () -> ServerCompat.spawnParticle(player.getWorld(), "PORTAL", player.getLocation().add((double)0.0F, (double)1.0F, (double)0.0F), 40, 0.7, 1.2, 0.7, 0.03));
      this.plugin.getServer().getScheduler().runTaskLater(this.plugin, () -> {
         if (this.pendingCages.remove(changed)) {
            this.restoreTemporaryTerrain(new EarthianWorldbreakerState(0L, center, (double)0.0F, changed));
         }

         changed.forEach((block) -> this.protectedCageBlocks.remove(BloodlineManager.BlockKey.of(block.location())));
      }, durationTicks);
      return true;
   }

   public boolean startConsume(Player player) {
      RayTraceResult trace = player.getWorld().rayTraceEntities(player.getEyeLocation(), player.getEyeLocation().getDirection(), (double)14.0F, (entity) -> this.isEnemyTarget(player, entity));
      if (trace != null) {
         Entity var4 = trace.getHitEntity();
         if (var4 instanceof LivingEntity) {
            LivingEntity target = (LivingEntity)var4;
            target.addPotionEffect(new PotionEffect(ServerCompat.effect("SLOWNESS", "SLOW"), 100, 6, true, true, true));
            target.addPotionEffect(new PotionEffect(ServerCompat.effect("WEAKNESS"), 100, 2, true, true, true));
            target.addPotionEffect(new PotionEffect(ServerCompat.effect("HUNGER"), 140, 2, true, true, true));
            target.damage((double)8.0F, player);
            this.fxService.play("earthian_consume", target.getLocation(), null, 1.0, () -> ServerCompat.spawnParticle(target.getWorld(), "BLOCK|BLOCK_CRACK", target.getLocation().add((double)0.0F, 0.1, (double)0.0F), 90, 0.7, 0.4, 0.7, target.getLocation().getBlock().getBlockData()));
            return true;
         }
      }

      return false;
   }

   public void endVoidFlight(Player player, boolean interrupted) {
      UUID uuid = player.getUniqueId();
      if (this.voidFlightEndsAt.containsKey(uuid)) {
         this.voidFlightEndsAt.remove(uuid);
         BossBar bossBar = (BossBar)this.voidFlightBossBars.remove(uuid);
         if (bossBar != null) {
            player.hideBossBar(bossBar);
         }

         ItemStack stored = (ItemStack)this.storedChestplates.remove(uuid);
         player.setGliding(false);
         this.restoreChestplateAfterVoidFlight(player, stored);
         this.removeVoidFlightElytra(player);
         if (!this.isOnSolidGround(player)) {
            player.addPotionEffect(new PotionEffect(ServerCompat.effect("SLOW_FALLING"), 100, 0, true, false, true));
         }

         this.updateFlightAvailability(player);
         if (!interrupted) {
            this.showPopup(player, "Void Flight ended", NamedTextColor.GRAY);
         }

      }
   }

   public void startEndermanGuard(Player player) {
      FileConfiguration config = this.plugin.getConfig();
      int durationTicks = Math.max(20, config.getInt("bloodlines.voider.enderman-guard.duration-seconds", 10) * 20);
      int count = Math.max(0, config.getInt("bloodlines.voider.enderman-guard.count", 6));
      double radius = Math.max((double)3.0F, config.getDouble("bloodlines.voider.enderman-guard.target-radius", (double)10.0F));
      player.addPotionEffect(new PotionEffect(ServerCompat.effect("SPEED"), durationTicks, 1, true, true, true));
      player.addPotionEffect(new PotionEffect(ServerCompat.effect("RESISTANCE", "DAMAGE_RESISTANCE"), durationTicks, 0, true, true, true));
      player.addPotionEffect(new PotionEffect(ServerCompat.effect("STRENGTH", "INCREASE_DAMAGE"), durationTicks, 0, true, true, true));
      UUID ownerId = player.getUniqueId();
      this.removeEndermanGuards(ownerId);

      for(int i = 0; i < count; ++i) {
         double angle = (Math.PI * 2.0 * (double)i) / (double)count;
         Location spot = player.getLocation().clone().add(Math.cos(angle) * 2.5, (double)0.0F, Math.sin(angle) * 2.5);
         if (!spot.getBlock().isPassable() || !spot.clone().add((double)0.0F, (double)1.0F, (double)0.0F).getBlock().isPassable()) {
            spot = player.getLocation().clone();
         }

         Enderman guard = (Enderman)player.getWorld().spawn(spot, Enderman.class);
         guard.setPersistent(false);
         guard.setRemoveWhenFarAway(true);
         guard.setCanPickupItems(false);
         guard.customName(Component.text(player.getName() + "'s Guard", NamedTextColor.DARK_PURPLE));
         guard.setCustomNameVisible(true);
         this.endermanGuards.put(guard.getUniqueId(), ownerId);
      }

      long endsAt = System.currentTimeMillis() + (long)durationTicks * 50L;
      this.plugin.getServer().getScheduler().runTaskTimer(this.plugin, (task) -> {
         Player owner = Bukkit.getPlayer(ownerId);
         if (owner != null && owner.isOnline() && !owner.isDead() && System.currentTimeMillis() < endsAt) {
            this.directEndermanGuards(owner, radius);
         } else {
            this.removeEndermanGuards(ownerId);
            task.cancel();
         }

      }, 5L, 5L);
      this.fxService.play("voider_enderman_guard", player.getLocation(), null, 1.0, () -> ServerCompat.spawnParticle(player.getWorld(), "PORTAL", player.getLocation().add((double)0.0F, (double)1.0F, (double)0.0F), 100, 0.9, (double)1.0F, 0.9, 0.08));
      player.getWorld().playSound(player.getLocation(), Sound.ENTITY_ENDERMAN_AMBIENT, SoundCategory.PLAYERS, 1.0F, 0.8F);
   }

   private void directEndermanGuards(Player owner, double radius) {
      Location center = owner.getLocation();
      List<LivingEntity> enemies = new ArrayList<LivingEntity>(center.getNearbyLivingEntities(radius, (entity) -> entity.isValid() && this.isEnemyTarget(owner, entity)));
      enemies.sort(Comparator.comparingDouble((entity) -> entity.getLocation().distanceSquared(center)));
      int index = 0;

      for(Map.Entry<UUID, UUID> entry : Set.copyOf(this.endermanGuards.entrySet())) {
         if (owner.getUniqueId().equals(entry.getValue())) {
            Entity entity = Bukkit.getEntity((UUID)entry.getKey());
            if (entity instanceof Enderman) {
               Enderman guard = (Enderman)entity;
               if (guard.isValid()) {
                  if (enemies.isEmpty()) {
                     guard.setTarget((LivingEntity)null);
                     if (guard.getLocation().distanceSquared(center) > (double)256.0F) {
                        guard.teleport(center);
                     }
                  } else {
                     guard.setTarget((LivingEntity)enemies.get(index % enemies.size()));
                     ++index;
                  }
               }
            }
         }
      }

   }

   private void removeEndermanGuards(UUID owner) {
      for(Map.Entry<UUID, UUID> entry : Set.copyOf(this.endermanGuards.entrySet())) {
         if (owner.equals(entry.getValue())) {
            this.endermanGuards.remove(entry.getKey());
            Entity entity = Bukkit.getEntity((UUID)entry.getKey());
            if (entity != null) {
               ServerCompat.spawnParticle(entity.getWorld(), "PORTAL", entity.getLocation().add((double)0.0F, (double)1.0F, (double)0.0F), 20, 0.3, 0.5, 0.3, 0.1);
               entity.remove();
            }
         }
      }

   }

   public boolean isEndermanGuard(Entity entity) {
      return this.endermanGuards.containsKey(entity.getUniqueId());
   }

   public UUID endermanGuardOwner(Entity entity) {
      return (UUID)this.endermanGuards.get(entity.getUniqueId());
   }

   public boolean guardMayTarget(Entity guard, LivingEntity target) {
      UUID ownerId = (UUID)this.endermanGuards.get(guard.getUniqueId());
      Player owner = ownerId == null ? null : Bukkit.getPlayer(ownerId);
      return owner != null && this.isEnemyTarget(owner, target);
   }

   public void forgetEndermanGuard(Entity entity) {
      this.endermanGuards.remove(entity.getUniqueId());
   }

   public void startVoiderFinalAbility(Player player) {
      if (this.plugin.getGameplaySettings().isPublicMode()) {
         for(LivingEntity nearby : player.getLocation().getNearbyLivingEntities((double)5.5F, (entity) -> this.isEnemyTarget(player, entity))) {
            nearby.damage((double)7.0F, player);
            nearby.addPotionEffect(new PotionEffect(ServerCompat.effect("LEVITATION"), 40, 0, true, true, true));
            nearby.addPotionEffect(new PotionEffect(ServerCompat.effect("DARKNESS"), 80, 0, true, true, true));
         }

         this.fxService.play("voider_void_collapse", player.getLocation(), null, 1.0, () -> ServerCompat.spawnParticle(player.getWorld(), "DRAGON_BREATH", player.getLocation().add((double)0.0F, (double)1.0F, (double)0.0F), 140, 1.3, 0.8, 1.3, 0.05));
         player.getWorld().playSound(player.getLocation(), Sound.ENTITY_ENDER_DRAGON_GROWL, SoundCategory.PLAYERS, 0.6F, 1.3F);
      } else {
         this.startDarkened(player, false);

         for(LivingEntity nearby : player.getLocation().getNearbyLivingEntities((double)6.5F, (entity) -> this.isEnemyTarget(player, entity))) {
            nearby.damage((double)8.5F, player);
            nearby.addPotionEffect(new PotionEffect(ServerCompat.effect("DARKNESS"), 120, 0, true, true, true));
         }

         this.fxService.play("voider_void_domain", player.getLocation(), null, 1.0, () -> ServerCompat.spawnParticle(player.getWorld(), "REVERSE_PORTAL", player.getLocation().add((double)0.0F, (double)1.0F, (double)0.0F), 160, 1.4, (double)1.0F, 1.4, 0.06));
         player.getWorld().playSound(player.getLocation(), Sound.BLOCK_END_PORTAL_SPAWN, SoundCategory.PLAYERS, 0.8F, 1.25F);
      }

   }

   public void applyVoiderDailyPassive(Player player) {
      PlayerProfile profile = this.profile(player);
      int level = profile.activeLevel();
      long now = System.currentTimeMillis();
      long cycleMillis = 86400000L;
      PotionEffectType currentEffect = this.resolveAllowedVoiderDailyEffect(profile.voidDailyEffect());
      if (currentEffect == null || now - profile.voidDailyEffectAssignedAt() >= cycleMillis) {
         PotionEffectType effect = (PotionEffectType)this.voidEffects.get(ThreadLocalRandom.current().nextInt(this.voidEffects.size()));
         profile.setVoidDailyEffect(ServerCompat.effectKey(effect));
         profile.setVoidDailyEffectAssignedAt(now);
         this.markDirty(player);
         currentEffect = effect;
      }

      if (currentEffect != null) {
         int var10000;
         switch (level) {
            case 4 -> var10000 = 1;
            case 5 -> var10000 = Math.max(1, this.plugin.getConfig().getInt("bloodlines.voider.passive.amplifier-at-level-5", 2));
            default -> var10000 = 0;
         }

         int amplifier = var10000;
         player.addPotionEffect(new PotionEffect(currentEffect, 220, amplifier, true, false, true));
      }

   }

   public void removeVoiderDailyPassive(Player player) {
      for(PotionEffectType effect : this.voidEffects) {
         PassiveEffects.remove(player, effect);
      }

   }

   public boolean shouldGrantVoiderInvisibility(Player player, BloodlineType type) {
      World world = player.getWorld();
      if (world != null && world.getEnvironment() == Environment.THE_END) {
         return true;
      } else {
         long now = System.currentTimeMillis();
         boolean var10000;
         switch (type) {
            case VOIDER -> var10000 = false;
            case UNIVERSAL -> var10000 = (Long)this.universalAscensionUntil.getOrDefault(player.getUniqueId(), 0L) > now;
            default -> var10000 = false;
         }

         return var10000;
      }
   }

   public boolean startVoidControl(Player player, boolean universal) {
      int level = this.profile(player).activeLevel();
      double range = this.plugin.getConfig().getDouble("bloodlines.voider.void-control.range", (double)30.0F) + (double)Math.max(0, level - 1) * this.plugin.getConfig().getDouble("bloodlines.voider.void-control.range-per-level", (double)2.0F);
      if (universal) {
         range *= 0.85;
      }

      RayTraceResult trace = player.getWorld().rayTraceEntities(player.getEyeLocation(), player.getEyeLocation().getDirection(), range, (entity) -> this.isEnemyTarget(player, entity));
      if (trace != null) {
         Entity var8 = trace.getHitEntity();
         if (var8 instanceof LivingEntity) {
            LivingEntity target = (LivingEntity)var8;
            int var9 = this.plugin.getConfig().getInt("bloodlines.voider.void-control.duration-seconds", 5) * 20;
            target.addPotionEffect(new PotionEffect(ServerCompat.effect("BLINDNESS"), var9, 0, true, true, true));
            target.addPotionEffect(new PotionEffect(ServerCompat.effect("SLOWNESS", "SLOW"), var9, 255, true, true, true));
            this.fxService.play("voider_void_control", target.getLocation(), target.getLocation().toVector().subtract(player.getLocation().toVector()), Math.max(0.5, Math.min(5.0, target.getLocation().distance(player.getLocation()) / 6.0)), () -> ServerCompat.spawnParticle(target.getWorld(), "PORTAL", target.getLocation().add((double)0.0F, (double)1.0F, (double)0.0F), 36, 0.4, 0.7, 0.4, 0.04));
            return true;
         }
      }

      return false;
   }

   public void startDarkened(Player player, boolean universal) {
      double radius = this.plugin.getConfig().getDouble("bloodlines.voider.darkened.radius", (double)50.0F);
      if (universal) {
         radius *= 0.8;
      }

      int durationTicks = this.plugin.getConfig().getInt("bloodlines.voider.darkened.duration-seconds", 5) * 20;

      for(LivingEntity nearby : player.getLocation().getNearbyLivingEntities(radius, (entity) -> this.isEnemyTarget(player, entity))) {
         nearby.addPotionEffect(new PotionEffect(ServerCompat.effect("DARKNESS"), durationTicks, 0, true, true, true));
      }

   }

   public boolean tryVoidSend(Player player, boolean universal) {
      int level = this.profile(player).activeLevel();
      double range = this.plugin.getConfig().getDouble("bloodlines.voider.void-send.range", (double)35.0F) + (double)Math.max(0, level - 1) * this.plugin.getConfig().getDouble("bloodlines.voider.void-send.range-per-level", (double)2.0F);
      if (universal) {
         range *= 0.8;
      } else {
         range *= (double)1.25F;
      }

      RayTraceResult trace = player.getWorld().rayTraceEntities(player.getEyeLocation(), player.getEyeLocation().getDirection(), range, (entity) -> this.isEnemyTarget(player, entity));
      if (trace != null) {
         Entity var8 = trace.getHitEntity();
         if (var8 instanceof LivingEntity) {
            LivingEntity target = (LivingEntity)var8;
            World end = Bukkit.getWorlds().stream().filter((world) -> world.getEnvironment() == Environment.THE_END).findFirst().orElse(null);
            if (end == null) {
               this.showPopup(player, "No End dimension available.", NamedTextColor.RED);
               return false;
            }

            int radius = this.plugin.getConfig().getInt("bloodlines.voider.void-send.random-radius", 900) + Math.max(0, level - 1) * this.plugin.getConfig().getInt("bloodlines.voider.void-send.random-radius-per-level", 75);
            Location destination = null;

            for(int attempt = 0; attempt < 16; ++attempt) {
               int x = ThreadLocalRandom.current().nextInt(-radius, radius + 1);
               int z = ThreadLocalRandom.current().nextInt(-radius, radius + 1);
               destination = this.findSafeEndstoneLocation(end, x, z);
               if (destination != null) {
                  break;
               }
            }

            if (destination == null) {
               Location spawn = end.getSpawnLocation();
               destination = this.findSafeEndstoneLocation(end, spawn.getBlockX(), spawn.getBlockZ());
            }

            if (destination == null) {
               this.showPopup(player, "No safe End Stone destination found.", NamedTextColor.RED);
               return false;
            }

            target.teleport(destination);
            ServerCompat.spawnParticle(target.getWorld(), "PORTAL", target.getLocation().add((double)0.0F, (double)1.0F, (double)0.0F), 70, 0.6, (double)1.0F, 0.6, 0.06);
            if (target instanceof Player) {
               Player targetPlayer = (Player)target;
               targetPlayer.playSound(targetPlayer.getLocation(), Sound.ENTITY_ENDERMAN_TELEPORT, SoundCategory.PLAYERS, 1.0F, 0.7F);
            }

            return true;
         }
      }

      return false;
   }

   public boolean consumeVoidSendCharge(Player player) {
      PlayerProfile profile = this.profile(player);
      this.rechargeVoidSend(profile);
      if (profile.voidSendCharges() <= 0) {
         return false;
      } else {
         profile.setVoidSendCharges(profile.voidSendCharges() - 1);
         if (profile.voidSendCharges() < 2) {
            profile.setVoidSendLastRechargeAt(System.currentTimeMillis());
         }

         this.markDirty(player);
         return true;
      }
   }

   public void refundVoidSendCharge(Player player) {
      PlayerProfile profile = this.profile(player);
      profile.setVoidSendCharges(profile.voidSendCharges() + 1);
      this.markDirty(player);
   }

   public String nextVoidSendRecharge(Player player) {
      PlayerProfile profile = this.profile(player);
      this.rechargeVoidSend(profile);
      if (profile.voidSendCharges() > 0) {
         return "READY";
      } else {
         long rechargeMillis = this.plugin.getConfig().getLong("bloodlines.voider.void-send.recharge-hours", 12L) * 60L * 60L * 1000L;
         long remaining = profile.voidSendLastRechargeAt() + rechargeMillis - System.currentTimeMillis();
         return TimeUtil.formatMillis(remaining);
      }
   }

   public void switchActiveBloodline(Player player, BloodlineType type) {
      if (!this.denyIfGameplayDisabled(player)) {
         PlayerProfile profile = this.profile(player);
         if (type != profile.activeBloodline()) {
            this.showPopup(player, "You can only change bloodlines with trait potions.", NamedTextColor.RED);
         }

      }
   }

   public boolean applyTraitPotion(Player player, BloodlineType type, int level) {
      if (this.denyIfGameplayDisabled(player)) {
         return false;
      } else if (type == BloodlineType.VOIDER && !this.canUseVoider(player)) {
         this.showPopup(player, "Voider is locked to " + this.allowedVoiderOwnerName() + ".", NamedTextColor.RED);
         return false;
      } else {
         PlayerProfile profile = this.profile(player);
         this.removeAllPassives(player);
         profile.setSingleBloodline(type, Math.max(1, Math.min(5, level)));
         this.clearBloodlineState(profile);
         this.getBloodline(type).applyPassive(player);
         this.updateFlightAvailability(player);
         this.markDirty(player);
         this.showPopup(player, "Switched to " + type.displayName() + " level " + profile.activeLevel(), NamedTextColor.GREEN);
         return true;
      }
   }

   public boolean applyUpgradePotion(Player player) {
      if (this.denyIfGameplayDisabled(player)) {
         return false;
      } else {
         PlayerProfile profile = this.profile(player);
         BloodlineType active = profile.activeBloodline();
         int current = profile.level(active);
         if (current >= 5) {
            this.showPopup(player, active.displayName() + " is already max level.", NamedTextColor.RED);
            return false;
         } else {
            profile.setLevel(active, current + 1);
            this.markDirty(player);
            this.showPopup(player, active.displayName() + " upgraded to level " + profile.level(active), NamedTextColor.GOLD);
            return true;
         }
      }
   }

   public void grantBloodline(Player player, BloodlineType type, int level) {
      if (!this.denyIfGameplayDisabled(player)) {
         if (type == BloodlineType.VOIDER && !this.canUseVoider(player)) {
            this.showPopup(player, "Voider is locked to " + this.allowedVoiderOwnerName() + ".", NamedTextColor.RED);
         } else {
            PlayerProfile profile = this.profile(player);
            profile.setSingleBloodline(type, Math.max(1, Math.min(5, level)));
            this.clearBloodlineState(profile);
            this.removeAllPassives(player);
            this.getBloodline(type).applyPassive(player);
            this.updateFlightAvailability(player);
            this.markDirty(player);
         }
      }
   }

   public void forceActiveBloodline(Player player, BloodlineType type, int level) {
      if (!this.denyIfGameplayDisabled(player)) {
         if (type == BloodlineType.VOIDER && !this.canUseVoider(player)) {
            this.showPopup(player, "Voider is locked to " + this.allowedVoiderOwnerName() + ".", NamedTextColor.RED);
         } else {
            PlayerProfile profile = this.profile(player);
            this.removeAllPassives(player);
            profile.setSingleBloodline(type, Math.max(1, Math.min(5, level)));
            this.clearBloodlineState(profile);
            this.getBloodline(type).applyPassive(player);
            this.updateFlightAvailability(player);
            this.markDirty(player);
         }
      }
   }

   public void adminSetBloodline(UUID targetUuid, BloodlineType type, int level) {
      Player online = Bukkit.getPlayer(targetUuid);
      if (online != null) {
         this.forceActiveBloodline(online, type, level);
         this.plugin.getPlayerDataManager().saveSync(this.profile(online));
      } else {
         PlayerProfile profile = this.plugin.getPlayerDataManager().getOrCreate(targetUuid);
         if (type != BloodlineType.VOIDER || this.canUseVoider(targetUuid)) {
            this.clearBloodlineState(profile);
            profile.setSingleBloodline(type, Math.max(1, Math.min(5, level)));
            this.plugin.getPlayerDataManager().saveSync(profile);
         }
      }
   }

   public void maxAllBaseBloodlines(Player player) {
      if (!this.denyIfGameplayDisabled(player)) {
         PlayerProfile profile = this.profile(player);
         profile.setSingleBloodline(profile.activeBloodline(), 5);
         this.markDirty(player);
      }
   }

   public BloodlineType rerollInitialBloodline(Player player, boolean animated) {
      if (this.denyIfGameplayDisabled(player)) {
         return this.profile(player).activeBloodline();
      } else {
         PlayerProfile profile = this.profile(player);
         BloodlineType rolled = this.rollEligibleInitialBloodline(player);
         this.removeAllPassives(player);
         profile.setSingleBloodline(rolled, 1);
         this.clearBloodlineState(profile);
         if (animated) {
            this.runFirstJoinSelectionAnimation(player, rolled);
         } else {
            this.showPopup(player, "Rerolled to " + rolled.displayName(), rolled.color());
         }

         this.getBloodline(rolled).applyPassive(player);
         this.updateFlightAvailability(player);
         this.markDirty(player);
         return rolled;
      }
   }

   public void unlockUniversal(Player player) {
      if (!this.denyIfGameplayDisabled(player)) {
         PlayerProfile profile = this.profile(player);
         profile.setLevel(BloodlineType.UNIVERSAL, 1);
         profile.setActiveBloodline(BloodlineType.UNIVERSAL);
         this.removeAllPassives(player);
         this.getBloodline(BloodlineType.UNIVERSAL).applyPassive(player);
         this.markDirty(player);
         this.showPopup(player, "Omni unlocked.", NamedTextColor.LIGHT_PURPLE);
      }
   }

   public void handleDamageTaken(Player player, double originalDamage, EntityDamageEvent event) {
      if (!this.isBloodlineGameplayDisabled(player)) {
         BloodlineType active = this.profile(player).activeBloodline();
         if (active == BloodlineType.VERDANT) {
            this.verdant.modifyIncomingDamage(player, originalDamage, event);
            if (event instanceof EntityDamageByEntityEvent byEntity) {
               this.verdant.onHit(player, byEntity);
            }
         }

         EarthianWorldbreakerState worldbreaker = (EarthianWorldbreakerState)this.earthianWorldbreakers.get(player.getUniqueId());
         if (worldbreaker == null || worldbreaker.endsAt() <= System.currentTimeMillis() || event.getCause() != DamageCause.ENTITY_EXPLOSION && event.getCause() != DamageCause.BLOCK_EXPLOSION) {
            if ((active == BloodlineType.EARTHIAN || active == BloodlineType.UNIVERSAL) && event.getCause() == DamageCause.FALL) {
               double base = this.plugin.getConfig().getDouble("bloodlines.earthian.passive.fall-damage-multiplier", (double)0.5F);
               double improvement = this.plugin.getConfig().getDouble("bloodlines.earthian.passive.fall-damage-multiplier-improvement-per-level", 0.05);
               double scaled = Math.max(0.1, base - (double)Math.max(0, this.profile(player).activeLevel() - 1) * improvement);
               event.setDamage(originalDamage * scaled);
            }

         } else {
            event.setCancelled(true);
            event.setDamage((double)0.0F);
         }
      }
   }

   public void handleVelocity(Player player) {
      if (!this.isBloodlineGameplayDisabled(player)) {
         BloodlineType active = this.profile(player).activeBloodline();
         if (this.earthianWorldbreakers.containsKey(player.getUniqueId())) {
            player.setVelocity(new Vector((double)0.0F, Math.max(player.getVelocity().getY(), (double)0.0F), (double)0.0F));
         } else {
            if (active == BloodlineType.EARTHIAN || active == BloodlineType.UNIVERSAL) {
               double base = this.plugin.getConfig().getDouble("bloodlines.earthian.passive.knockback-multiplier", 0.6);
               double improvement = this.plugin.getConfig().getDouble("bloodlines.earthian.passive.knockback-multiplier-improvement-per-level", 0.05);
               double scaled = Math.max(0.15, base - (double)Math.max(0, this.profile(player).activeLevel() - 1) * improvement);
               player.setVelocity(player.getVelocity().multiply(scaled));
            }

         }
      }
   }

   public void handleMeleeHit(Player attacker, Entity target) {
      if (this.meleeHitsInProgress.add(attacker.getUniqueId())) {
         try {
            this.applyMeleeHitEffects(attacker, target);
         } finally {
            this.meleeHitsInProgress.remove(attacker.getUniqueId());
         }

      }
   }

   private void applyMeleeHitEffects(Player attacker, Entity target) {
      if (!this.isBloodlineGameplayDisabled(attacker)) {
         PlayerProfile attackerProfile = this.profile(attacker);
         if (target instanceof LivingEntity) {
            LivingEntity victim = (LivingEntity)target;
            if (attackerProfile.activeBloodline() == BloodlineType.SPARTAN && attackerProfile.spartanFlamingHandsUntil() >= System.currentTimeMillis()) {
               int level = attackerProfile.activeLevel();
               long burnSeconds = this.plugin.getConfig().getLong("bloodlines.spartan.flaming-hands.burn-seconds", 300L) + (long)Math.max(0, level - 1) * this.plugin.getConfig().getLong("bloodlines.spartan.flaming-hands.burn-seconds-per-level", 30L);
               long burnMillis = burnSeconds * 1000L;
               victim.setFireTicks((int)(burnMillis / 50L));
               if (victim instanceof Player) {
                  Player victimPlayer = (Player)victim;
                  PlayerProfile victimProfile = this.profile(victimPlayer);
                  victimProfile.setCursedBySpartan(attacker.getUniqueId());
                  victimProfile.setCursedUntil(System.currentTimeMillis() + burnMillis);
                  this.markDirty(victimPlayer);
               }
            }

            Long blinkHitUntil = (Long)this.voidBlinkHits.get(attacker.getUniqueId());
            if (blinkHitUntil != null && blinkHitUntil >= System.currentTimeMillis()) {
               int level = attackerProfile.activeBloodline() == BloodlineType.VOIDER ? attackerProfile.activeLevel() : attackerProfile.level(BloodlineType.VOIDER);
               double bonusDamage = this.plugin.getConfig().getDouble("bloodlines.voider.void-blink.bonus-damage", (double)3.0F) + (double)Math.max(0, level - 1) * this.plugin.getConfig().getDouble("bloodlines.voider.void-blink.bonus-damage-per-level", (double)0.75F);
               double knockback = this.plugin.getConfig().getDouble("bloodlines.voider.void-blink.knockback", 0.85) + (double)Math.max(0, level - 1) * this.plugin.getConfig().getDouble("bloodlines.voider.void-blink.knockback-per-level", 0.06);
               victim.damage(bonusDamage, attacker);
               Vector push = victim.getLocation().toVector().subtract(attacker.getLocation().toVector()).normalize().multiply(knockback);
               push.setY(0.2);
               victim.setVelocity(push);
               ServerCompat.spawnParticle(victim.getWorld(), "REVERSE_PORTAL", victim.getLocation().add((double)0.0F, (double)1.0F, (double)0.0F), 24, (double)0.25F, 0.35, (double)0.25F, 0.04);
               this.voidBlinkHits.remove(attacker.getUniqueId());
            }

            HellDominionState dominion = (HellDominionState)this.spartanHellDominions.get(attacker.getUniqueId());
            if (dominion != null && dominion.endsAt() >= System.currentTimeMillis()) {
               int level = attackerProfile.activeBloodline() == BloodlineType.SPARTAN ? attackerProfile.activeLevel() : attackerProfile.level(BloodlineType.SPARTAN);
               long bonusBurnSeconds = this.plugin.getConfig().getLong("bloodlines.spartan.hell-dominion.hit-burn-seconds", 6L) + (long)Math.max(0, level - 1) * this.plugin.getConfig().getLong("bloodlines.spartan.hell-dominion.hit-burn-seconds-per-level", 1L);
               victim.setFireTicks(Math.max(victim.getFireTicks(), (int)(bonusBurnSeconds * 20L)));
               if (victim instanceof Player) {
                  Player victimPlayer = (Player)victim;
                  PlayerProfile victimProfile = this.profile(victimPlayer);
                  long extended = Math.max(victimProfile.cursedUntil(), System.currentTimeMillis()) + bonusBurnSeconds * 1000L;
                  victimProfile.setCursedBySpartan(attacker.getUniqueId());
                  victimProfile.setCursedUntil(extended);
                  this.markDirty(victimPlayer);
               }
            }

            Long fusionUntil = (Long)this.universalBloodFusionUntil.get(attacker.getUniqueId());
            if (fusionUntil != null && fusionUntil >= System.currentTimeMillis()) {
               victim.setFireTicks(Math.max(victim.getFireTicks(), 60));
               victim.addPotionEffect(new PotionEffect(ServerCompat.effect("SLOWNESS", "SLOW"), 60, 0, true, true, true));
               victim.addPotionEffect(new PotionEffect(ServerCompat.effect("WEAKNESS"), 60, 0, true, true, true));
            }

            Long ascensionUntil = (Long)this.universalAscensionUntil.get(attacker.getUniqueId());
            if (ascensionUntil != null && ascensionUntil >= System.currentTimeMillis()) {
               victim.damage((double)3.0F + (double)Math.max(0, attackerProfile.activeLevel() - 1) * 0.8, attacker);
               PotionEffectType var10000;
               switch (ThreadLocalRandom.current().nextInt(4)) {
                  case 0 -> var10000 = ServerCompat.effect("SLOWNESS", "SLOW");
                  case 1 -> var10000 = ServerCompat.effect("WEAKNESS");
                  case 2 -> var10000 = ServerCompat.effect("MINING_FATIGUE", "SLOW_DIGGING");
                  default -> var10000 = ServerCompat.effect("BLINDNESS");
               }

               PotionEffectType debuff = var10000;
               victim.addPotionEffect(new PotionEffect(debuff, 60, 0, true, true, true));
            }

            Long riftDashUntil = (Long)this.universalRiftDashUntil.get(attacker.getUniqueId());
            if (riftDashUntil != null && riftDashUntil >= System.currentTimeMillis()) {
               victim.damage((double)4.0F + (double)Math.max(0, attackerProfile.activeLevel() - 1) * 0.7, attacker);
               Vector push = victim.getLocation().toVector().subtract(attacker.getLocation().toVector()).normalize().multiply(0.8);
               push.setY(0.2);
               victim.setVelocity(push);
               this.universalRiftDashUntil.remove(attacker.getUniqueId());
            }

         }
      }
   }

   public void handleDeath(Player victim, Player killer, PlayerDeathEvent event, boolean omniBladeKill) {
      if (killer != null) {
         PlayerProfile killerProfile = this.profile(killer);
         if (killerProfile.cursedBySpartan() != null && killerProfile.cursedBySpartan().equals(victim.getUniqueId())) {
            this.clearCurse(killerProfile);
            this.markDirty(killer);
         }
      }

      PlayerProfile victimProfile = this.profile(victim);
      BloodlineType dropType = victimProfile.activeBloodline() == BloodlineType.UNIVERSAL ? BloodlineType.randomBase() : victimProfile.activeBloodline();
      int dropLevel = Math.max(1, victimProfile.activeLevel());
      boolean lastLevel = victimProfile.activeLevel() <= 1;
      ItemStack reward;
      if (lastLevel) {
         double lastLevelChance = this.plugin.getConfig().getDouble("drops.last-level-trait-potion-chance", (double)1.0F);
         reward = ThreadLocalRandom.current().nextDouble() < lastLevelChance ? this.plugin.getCustomItems().createTraitPotion(dropType, dropLevel, "Dropped from player kills.") : null;
      } else {
         double rareChance = this.plugin.getConfig().getDouble("drops.trait-potion-chance", (double)0.25F);
         reward = ThreadLocalRandom.current().nextDouble() < rareChance ? this.plugin.getCustomItems().createTraitPotion(dropType, dropLevel, "Dropped from player kills.") : this.plugin.getCustomItems().createUpgradePotion();
      }

      boolean penaltyApplies = !this.isBloodlineGameplayDisabled(victim);
      boolean killedByPlayer = killer != null && !killer.getUniqueId().equals(victim.getUniqueId());
      boolean dropsAllowed = killedByPlayer || !this.plugin.getConfig().getBoolean("drops.player-kills-only", true);
      long dropNow = System.currentTimeMillis();
      Player rewardedKiller = killedByPlayer ? killer : null;
      boolean wouldDrop = reward != null && penaltyApplies && dropsAllowed;
      String blockedReason = wouldDrop ? this.dropGuard.check(victim.getUniqueId(), rewardedKiller == null ? null : rewardedKiller.getUniqueId(), addressOf(victim), rewardedKiller == null ? null : addressOf(rewardedKiller), dropNow, this.dropGuardSettings()) : null;
      this.dropGuard.died(victim.getUniqueId(), dropNow);
      this.removeEndermanGuards(victim.getUniqueId());
      if (wouldDrop) {
         if (blockedReason == null) {
            victim.getWorld().dropItemNaturally(victim.getLocation(), reward);
            this.dropGuard.dropped(victim.getUniqueId(), rewardedKiller == null ? null : rewardedKiller.getUniqueId(), dropNow);
         } else {
            this.reportBlockedDrop(victim, rewardedKiller, blockedReason);
         }
      }

      this.maybeDropBlood(victim.getLocation());
      this.endVoidFlight(victim, true);
      this.aquaCurses.remove(victim.getUniqueId());
      this.heldFireballs.remove(victim.getUniqueId());
      HellDominionState dominion = (HellDominionState)this.spartanHellDominions.remove(victim.getUniqueId());
      if (dominion != null) {
         this.endHellDominion(victim, dominion, false);
      }

      this.voidBlinkHits.remove(victim.getUniqueId());
      this.universalBloodFusionUntil.remove(victim.getUniqueId());
      this.universalRiftDashUntil.remove(victim.getUniqueId());
      this.universalAscensionUntil.remove(victim.getUniqueId());
      TidalSurgeState surge = (TidalSurgeState)this.tidalSurges.remove(victim.getUniqueId());
      if (surge != null) {
         this.endAquaTidalSurge(victim, surge, false);
      }

      EarthianWorldbreakerState worldbreaker = (EarthianWorldbreakerState)this.earthianWorldbreakers.remove(victim.getUniqueId());
      if (worldbreaker != null) {
         this.restoreTemporaryTerrain(worldbreaker);
      }

      this.clearCurse(victimProfile);
      if (penaltyApplies) {
         victimProfile.decreaseActiveBloodlineLevel(Math.max(0, this.plugin.getConfig().getInt("death.level-loss", 1)));
      }

      if (omniBladeKill) {
         victimProfile.setOmniBladeSpectatorLocked(true);
      }

      this.clearBloodlineState(victimProfile);
      this.markDirty(victim);
      if (omniBladeKill) {
         this.plugin.getServer().getScheduler().runTask(this.plugin, () -> victim.kick(Component.text("You were slain by the OmniBlade.", NamedTextColor.LIGHT_PURPLE)));
      }

   }

   private DropGuard.Settings dropGuardSettings() {
      FileConfiguration config = this.plugin.getConfig();
      String base = "drops.anti-farm.";
      return new DropGuard.Settings(config.getBoolean(base + "enabled", true), config.getBoolean(base + "block-same-ip", true), Math.max(0L, config.getLong(base + "pair-cooldown-minutes", 60L)) * 60000L, Math.max(0, config.getInt(base + "max-per-killer-per-hour", 4)), Math.max(0, config.getInt(base + "max-per-killer-per-day", 15)), Math.max(0, config.getInt(base + "victim-max-deaths-in-window", 2)), Math.max(0L, config.getLong(base + "victim-window-minutes", 30L)) * 60000L, Math.max(0L, config.getLong(base + "victim-min-alive-seconds", 120L)) * 1000L);
   }

   private static String addressOf(Player player) {
      InetSocketAddress socket = player.getAddress();
      return socket != null && socket.getAddress() != null ? socket.getAddress().getHostAddress() : null;
   }

   private void reportBlockedDrop(Player victim, Player killer, String reason) {
      FileConfiguration config = this.plugin.getConfig();
      if (killer != null && config.getBoolean("drops.anti-farm.notify-killer", true)) {
         killer.sendMessage(Component.text("No potion dropped: " + reason + ".", NamedTextColor.GRAY));
      }

      if (config.getBoolean("drops.anti-farm.log-blocked", false)) {
         this.plugin.getLogger().info("Blocked potion drop (" + (killer == null ? "no killer" : killer.getName()) + " -> " + victim.getName() + "): " + reason);
      }
   }

   public void markDirty(Player player) {
      this.dirtyProfiles.add(player.getUniqueId());
   }

   public ItemStack resolveCustomCraftResult(ItemStack[] matrix) {
      BloodlineType craftedTrait = this.resolveTraitPotionCraft(matrix);
      if (craftedTrait != null) {
         return this.plugin.getCustomItems().createTraitPotion(craftedTrait, this.craftableTraitLevel, "Crafted from an Upgrade Potion.");
      } else if (this.matchesUpgradePotionRecipe(matrix)) {
         return this.plugin.getCustomItems().createUpgradePotion();
      } else if (this.matchesAbilityNullifierRecipe(matrix)) {
         return this.createAbilityNullifierTool();
      } else if (this.matchesBloodBlockRecipe(matrix)) {
         return this.plugin.getCustomItems().createBloodBlock();
      } else if (this.plugin.getConfig().getBoolean("crafting.blood-mace.enabled", true) && this.canDropBlood() && this.matchesBloodMaceRecipe(matrix)) {
         int nextIndex = this.craftedBloodMaces + 1;
         return this.plugin.getCustomItems().createBloodMace(nextIndex, nextIndex, 0);
      } else if (this.plugin.getConfig().getBoolean("crafting.omni-blade.enabled", false) && this.matchesOmniBladeRecipe(matrix)) {
         return this.plugin.getCustomItems().createOmniBlade();
      } else {
         BloodlineType shardType = this.resolveShardCraft(matrix);
         if (shardType != null) {
            return this.plugin.getCustomItems().createBloodlineShard(shardType);
         } else {
            return this.matchesUniversalShardRecipe(matrix) ? this.plugin.getCustomItems().createUniversalCore() : null;
         }
      }
   }

   public boolean isUniversalRecipe(ItemStack result) {
      String type = this.plugin.getCustomItems().getItemType(result);
      return type != null && type.equals("universal_core");
   }

   public ItemStack finalizeBloodMaceCraft(Player crafter) {
      if (!this.canDropBlood()) {
         return null;
      } else {
         ++this.craftedBloodMaces;
         this.saveBloodMaceState();
         ItemStack mace = this.plugin.getCustomItems().createBloodMace(this.craftedBloodMaces, this.craftedBloodMaces, 0);
         this.announceBloodMaceCreated(crafter, this.craftedBloodMaces);
         return mace;
      }
   }

   public boolean setHeldBloodMaceModel(Player player, int customModelData) {
      if (player != null && customModelData >= 0) {
         ItemStack item = player.getInventory().getItemInMainHand();
         if (!this.plugin.getCustomItems().isBloodMace(item)) {
            return false;
         } else {
            int index = Math.max(1, this.plugin.getCustomItems().getBloodMaceIndex(item));
            int createdCount = Math.max(index, this.plugin.getCustomItems().getBloodMaceCreatedCount(item));
            this.plugin.getCustomItems().updateBloodMace(item, index, createdCount, customModelData);
            return true;
         }
      } else {
         return false;
      }
   }

   public boolean setHeldBloodMaceName(Player player, Component name) {
      if (player != null && name != null) {
         ItemStack item = player.getInventory().getItemInMainHand();
         if (this.plugin.getCustomItems().isBloodMace(item) && item.hasItemMeta()) {
            ItemMeta meta = item.getItemMeta();
            meta.displayName(name);
            item.setItemMeta(meta);
            return true;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   public boolean resetHeldBloodMaceName(Player player) {
      if (player == null) {
         return false;
      } else {
         ItemStack item = player.getInventory().getItemInMainHand();
         if (this.plugin.getCustomItems().isBloodMace(item) && item.hasItemMeta()) {
            ItemMeta meta = item.getItemMeta();
            meta.displayName(this.plugin.getCustomItems().defaultBloodMaceName());
            item.setItemMeta(meta);
            return true;
         } else {
            return false;
         }
      }
   }

   public boolean setHeldBloodMaceLore(Player player, List<Component> lore) {
      if (player == null) {
         return false;
      } else {
         ItemStack item = player.getInventory().getItemInMainHand();
         if (this.plugin.getCustomItems().isBloodMace(item) && item.hasItemMeta()) {
            ItemMeta meta = item.getItemMeta();
            ServerCompat.lore(meta, lore == null ? List.of() : lore);
            item.setItemMeta(meta);
            return true;
         } else {
            return false;
         }
      }
   }

   public boolean resetHeldBloodMaceLore(Player player) {
      if (player == null) {
         return false;
      } else {
         ItemStack item = player.getInventory().getItemInMainHand();
         if (this.plugin.getCustomItems().isBloodMace(item) && item.hasItemMeta()) {
            int index = Math.max(1, this.plugin.getCustomItems().getBloodMaceIndex(item));
            int createdCount = Math.max(index, this.plugin.getCustomItems().getBloodMaceCreatedCount(item));
            ItemMeta meta = item.getItemMeta();
            ServerCompat.lore(meta, this.plugin.getCustomItems().defaultBloodMaceLore(index, createdCount));
            item.setItemMeta(meta);
            return true;
         } else {
            return false;
         }
      }
   }

   public NamespacedKey universalRecipeKey() {
      return this.universalRecipeKey;
   }

   private DomainTemplate loadDomainTemplate(BloodlineType type) {
      if (type == null) {
         return null;
      } else {
         File file = this.domainTemplateFile(type);
         if (!file.exists()) {
            return null;
         } else {
            YamlConfiguration yaml = YamlConfiguration.loadConfiguration(file);
            int sizeX = yaml.getInt("size.x", 0);
            int sizeY = yaml.getInt("size.y", 0);
            int sizeZ = yaml.getInt("size.z", 0);
            int anchorX = yaml.getInt("anchor.x", 0);
            int anchorY = yaml.getInt("anchor.y", 0);
            int anchorZ = yaml.getInt("anchor.z", 0);
            List<DomainBlockTemplate> blocks = new ArrayList();

            for(Map<?, ?> entry : yaml.getMapList("blocks")) {
               Object dx = entry.get("dx");
               Object dy = entry.get("dy");
               Object dz = entry.get("dz");
               Object blockData = entry.get("blockData");
               if (dx instanceof Number) {
                  Number x = (Number)dx;
                  if (dy instanceof Number) {
                     Number y = (Number)dy;
                     if (dz instanceof Number) {
                        Number z = (Number)dz;
                        if (blockData instanceof String) {
                           String blockDataString = (String)blockData;
                           blocks.add(new DomainBlockTemplate(x.intValue(), y.intValue(), z.intValue(), blockDataString));
                        }
                     }
                  }
               }
            }

            if (blocks.isEmpty()) {
               return null;
            } else {
               return new DomainTemplate(sizeX, sizeY, sizeZ, anchorX, anchorY, anchorZ, blocks);
            }
         }
      }
   }

   LivingEntity findLivingTarget(Player player, double range, double raySize) {
      RayTraceResult trace = player.getWorld().rayTraceEntities(player.getEyeLocation(), player.getEyeLocation().getDirection(), range, raySize, (entity) -> this.isEnemyTarget(player, entity));
      if (trace != null) {
         Entity var8 = trace.getHitEntity();
         if (var8 instanceof LivingEntity) {
            LivingEntity living = (LivingEntity)var8;
            return living;
         }
      }

      return this.nearestLivingTargetInView(player, range);
   }

   private LivingEntity nearestLivingTargetInView(Player player, double range) {
      Vector direction = player.getEyeLocation().getDirection().normalize();
      LivingEntity best = null;
      double bestDistance = range + (double)1.0F;

      for(LivingEntity entity : player.getLocation().getNearbyLivingEntities(range, (target) -> this.isEnemyTarget(player, target))) {
         Vector toTarget = entity.getEyeLocation().toVector().subtract(player.getEyeLocation().toVector());
         double distance = toTarget.length();
         if (!(distance <= (double)0.0F) && !(distance > range)) {
            double dot = direction.dot(toTarget.normalize());
            if (!(dot < 0.94) && distance < bestDistance) {
               best = entity;
               bestDistance = distance;
            }
         }
      }

      return best;
   }

   private LivingEntity nearestLivingTarget(Player player, double range) {
      LivingEntity best = null;
      double bestDistance = range + (double)1.0F;

      for(LivingEntity entity : player.getLocation().getNearbyLivingEntities(range, (target) -> this.isEnemyTarget(player, target))) {
         double distance = entity.getLocation().distance(player.getLocation());
         if (distance < bestDistance) {
            best = entity;
            bestDistance = distance;
         }
      }

      return best;
   }

   private void tickRaijuCharges(long now) {
      for(Map.Entry<UUID, RaijuChargeState> entry : Set.copyOf(this.raijuCharges.entrySet())) {
         UUID uuid = (UUID)entry.getKey();
         RaijuChargeState state = (RaijuChargeState)entry.getValue();
         Player player = Bukkit.getPlayer(uuid);
         if (player != null && player.isOnline() && state.chargesLeft() > 0) {
            if (state.nextStrikeAt() <= now) {
               double radius = this.plugin.getConfig().getDouble("bloodlines.raiju.electric-charges.radius", (double)10.0F);
               double damage = this.plugin.getConfig().getDouble("bloodlines.raiju.electric-charges.damage", (double)3.0F);

               for(LivingEntity entity : player.getLocation().getNearbyLivingEntities(radius, (target) -> this.isEnemyTarget(player, target))) {
                  entity.getWorld().strikeLightningEffect(entity.getLocation());
                  entity.damage(damage, player);
                  ServerCompat.spawnParticle(entity.getWorld(), "ELECTRIC_SPARK", entity.getLocation().add((double)0.0F, (double)1.0F, (double)0.0F), 18, (double)0.25F, 0.45, (double)0.25F, 0.08);
               }

               int remaining = state.chargesLeft() - 1;
               if (remaining <= 0) {
                  this.raijuCharges.remove(uuid);
                  PlayerProfile profile = this.profile(player);
                  boolean noCooldowns = this.zeroCooldownPlayers.contains(uuid);
                  if (noCooldowns) {
                     profile.clearCooldown("raiju.electric_charges");
                  } else {
                     profile.setCooldown("raiju.electric_charges", now + 300000L);
                  }

                  this.markDirty(player);
                  this.showPopup(player, noCooldowns ? "Electric Charges finished." : "Electric Charges cooling down.", NamedTextColor.YELLOW);
                  this.pushClientState(player, true);
               } else {
                  this.raijuCharges.put(uuid, new RaijuChargeState(remaining, now + 1000L));
                  this.showPopup(player, "Electric Charges: " + remaining, NamedTextColor.YELLOW);
               }
            }
         } else {
            this.raijuCharges.remove(uuid);
         }
      }

   }

   private void tickOtziEffects(long now) {
      for(Map.Entry<UUID, OtziFreezeState> entry : Set.copyOf(this.otziFrozenPlayers.entrySet())) {
         Entity targetEntity = Bukkit.getEntity((UUID)entry.getKey());
         LivingEntity var10000;
         if (targetEntity instanceof LivingEntity living) {
            var10000 = living;
         } else {
            var10000 = null;
         }

         LivingEntity target = var10000;
         OtziFreezeState state = (OtziFreezeState)entry.getValue();
         if (target != null && target.isValid() && state.endsAt() > now) {
            target.addPotionEffect(new PotionEffect(ServerCompat.effect("SLOWNESS", "SLOW"), 40, this.plugin.getConfig().getInt("bloodlines.otzi.freeze.slowness-amplifier", 4), true, true, true));
            target.setFreezeTicks(target.getMaxFreezeTicks());
         } else {
            this.otziFrozenPlayers.remove(entry.getKey());
         }
      }

      for(Map.Entry<UUID, OtziSlipperyFieldState> entry : Set.copyOf(this.otziSlipperyFields.entrySet())) {
         OtziSlipperyFieldState state = (OtziSlipperyFieldState)entry.getValue();
         if (state.endsAt() > now && state.center().getWorld() != null) {
            for(Entity entity : state.center().getWorld().getNearbyEntities(state.center(), state.radius(), (double)3.0F, state.radius())) {
               if (!entity.getUniqueId().equals(entry.getKey()) && (entity instanceof LivingEntity || entity instanceof Vehicle)) {
                  Vector velocity = entity.getVelocity();
                  if (entity.isOnGround() || entity instanceof Vehicle) {
                     entity.setVelocity(new Vector(velocity.getX() * 1.28, velocity.getY(), velocity.getZ() * 1.28));
                  }
               }
            }

            ServerCompat.spawnParticle(state.center().getWorld(), "SNOWFLAKE", state.center().clone().add((double)0.0F, 0.2, (double)0.0F), 25, state.radius() / (double)2.0F, 0.15, state.radius() / (double)2.0F, 0.02);
         } else {
            this.otziSlipperyFields.remove(entry.getKey());
            this.restoreTemporaryBlockStates(state.changedBlocks());
         }
      }

   }

   private void tickHeraEffects(long now) {
      for(Map.Entry<UUID, Long> entry : Set.copyOf(this.heraFlightUntil.entrySet())) {
         Player player = Bukkit.getPlayer((UUID)entry.getKey());
         if ((player == null || !player.isOnline() || (Long)entry.getValue() <= now || this.isBloodlineGameplayDisabled(player)) && player != null) {
            this.endHeraFlight(player, false);
         }
      }

      for(Map.Entry<UUID, HeraControlState> entry : Set.copyOf(this.heraControls.entrySet())) {
         Entity targetEntity = Bukkit.getEntity((UUID)entry.getKey());
         LivingEntity var10000;
         if (targetEntity instanceof LivingEntity living) {
            var10000 = living;
         } else {
            var10000 = null;
         }

         LivingEntity target = var10000;
         HeraControlState state = (HeraControlState)entry.getValue();
         Player caster = Bukkit.getPlayer(state.caster());
         if (target != null && target.isValid() && caster != null && caster.isOnline() && state.endsAt() > now && !this.isBloodlineGameplayDisabled(caster)) {
            Location destination = target.getLocation().add(caster.getEyeLocation().getDirection().normalize().multiply(0.9));
            if (!destination.getBlock().getType().isSolid() && !destination.clone().add((double)0.0F, (double)1.0F, (double)0.0F).getBlock().getType().isSolid()) {
               Vector velocity = destination.toVector().subtract(target.getLocation().toVector()).multiply(0.55);
               velocity.setY(Math.max(-0.2, Math.min(0.45, velocity.getY())));
               target.setVelocity(velocity);
            }

            target.addPotionEffect(new PotionEffect(ServerCompat.effect("SLOWNESS", "SLOW"), 30, 3, true, true, true));
            ServerCompat.spawnParticle(target.getWorld(), "CLOUD", target.getLocation().add((double)0.0F, (double)1.0F, (double)0.0F), 12, (double)0.25F, 0.45, (double)0.25F, 0.02);
         } else {
            this.heraControls.remove(entry.getKey());
         }
      }

   }

   private void endHeraFlight(Player player, boolean silent) {
      this.heraFlightUntil.remove(player.getUniqueId());
      if (player.getGameMode() != GameMode.CREATIVE && player.getGameMode() != GameMode.SPECTATOR) {
         player.setFlying(false);
         if (!this.isBloodlineGameplayDisabled(player)) {
            player.setAllowFlight(this.profile(player).activeBloodline() == BloodlineType.HERA);
         }
      }

      if (!silent) {
         this.showPopup(player, "Hera flight ended.", NamedTextColor.YELLOW);
      }

   }

   private void strikeCosmeticLightning(Player player, Location location) {
      if (location != null && location.getWorld() != null) {
         location.getWorld().strikeLightningEffect(location);

         for(LivingEntity entity : location.getNearbyLivingEntities(1.4)) {
            if (this.isEnemyTarget(player, entity)) {
               entity.damage(this.plugin.getConfig().getDouble("bloodlines.raiju.electro-dash.trail-damage", (double)2.0F), player);
            }
         }

      }
   }

   private void tickPlayers() {
      long now = System.currentTimeMillis();
      this.tickBloodMaceEffects(now);
      this.tickRaijuCharges(now);
      this.tickOtziEffects(now);
      this.tickHeraEffects(now);

      for(Player player : Bukkit.getOnlinePlayers()) {
         if (!this.shouldKickForMissingClientMod(player, now)) {
            if (this.isBloodlineGameplayDisabled(player)) {
               this.removeAllPassives(player);
               this.pushClientState(player, false);
            } else {
               PlayerProfile profile = this.profile(player);
               BloodlineType active = profile.activeBloodline();
               this.getBloodline(active).applyPassive(player);
               GroundSlamState slamState = (GroundSlamState)this.groundSlams.get(player.getUniqueId());
               if (slamState != null && slamState.leftGround()) {
                  double slamGravity = this.plugin.getConfig().getDouble("bloodlines.earthian.ground-slam.slam-gravity", 1.6);
                  Vector velocity = player.getVelocity();
                  player.setVelocity(new Vector(velocity.getX(), Math.min(-slamGravity, velocity.getY() - 0.6), velocity.getZ()));
               }

               if ((active == BloodlineType.EARTHIAN || active == BloodlineType.UNIVERSAL) && now - (Long)this.stillSince.getOrDefault(player.getUniqueId(), now) >= this.earthianRegenDelayMillis(profile)) {
                  player.addPotionEffect(new PotionEffect(ServerCompat.effect("REGENERATION"), 40, 0, true, false, true));
               } else if (active != BloodlineType.EARTHIAN && active != BloodlineType.UNIVERSAL && active != BloodlineType.VERDANT) {
                  PassiveEffects.remove(player, ServerCompat.effect("REGENERATION"));
               }

               if (profile.cursedUntil() > now) {
                  player.setFireTicks(60);
                  double damage = this.plugin.getConfig().getDouble("bloodlines.spartan.flaming-hands.damage-per-second", (double)1.0F) + (double)Math.max(0, profile.level(BloodlineType.SPARTAN) - 1) * this.plugin.getConfig().getDouble("bloodlines.spartan.flaming-hands.damage-per-second-per-level", 0.35);
                  player.damage(damage);
                  ServerCompat.spawnParticle(player.getWorld(), "FLAME", player.getLocation().add((double)0.0F, (double)1.0F, (double)0.0F), 6, 0.2, 0.4, 0.2, 0.01);
               } else if (profile.cursedUntil() != 0L) {
                  this.clearCurse(profile);
                  this.markDirty(player);
               }

               AquaCurseState aquaCurse = (AquaCurseState)this.aquaCurses.get(player.getUniqueId());
               if (aquaCurse != null) {
                  if (!player.isInWater() && aquaCurse.endsAt() > now) {
                     int casterLevel = aquaCurse.casterLevel();
                     int slowAmplifier = Math.min(this.plugin.getConfig().getInt("bloodlines.aqua.suffocation-curse.slowness-amplifier-at-level-5", 2), casterLevel >= 5 ? 2 : Math.max(0, (casterLevel - 1) / 2));
                     player.addPotionEffect(new PotionEffect(ServerCompat.effect("SLOWNESS", "SLOW"), 40, slowAmplifier, true, true, true));
                     player.setRemainingAir(Math.max(-20, player.getRemainingAir() - this.plugin.getConfig().getInt("bloodlines.aqua.suffocation-curse.air-loss-per-second", 45)));
                     Player caster = Bukkit.getPlayer(aquaCurse.caster());
                     double curseDamage = this.plugin.getConfig().getDouble("bloodlines.aqua.suffocation-curse.damage-per-second", (double)1.0F);
                     if (caster != null && caster.isOnline()) {
                        curseDamage += (double)Math.max(0, casterLevel - 1) * this.plugin.getConfig().getDouble("bloodlines.aqua.suffocation-curse.damage-per-second-per-level", 0.35);
                        player.damage(curseDamage, caster);
                     } else {
                        curseDamage += (double)Math.max(0, casterLevel - 1) * this.plugin.getConfig().getDouble("bloodlines.aqua.suffocation-curse.damage-per-second-per-level", 0.35);
                        player.damage(curseDamage);
                     }

                     ServerCompat.spawnParticle(player.getWorld(), "BUBBLE|WATER_BUBBLE", player.getLocation().add((double)0.0F, (double)1.0F, (double)0.0F), 8, 0.2, 0.35, 0.2, 0.03);
                  } else {
                     this.aquaCurses.remove(player.getUniqueId());
                     player.setRemainingAir(player.getMaximumAir());
                  }
               }

               if (profile.spartanFlamingHandsUntil() > now) {
                  Location hands = player.getEyeLocation().add(player.getEyeLocation().getDirection().multiply(0.6)).subtract((double)0.0F, 0.5, (double)0.0F);
                  ServerCompat.spawnParticle(player.getWorld(), "FLAME", hands, 6, 0.15, 0.15, 0.15, 0.01);
                  player.sendActionBar(Component.text("Flaming Hands: " + ((profile.spartanFlamingHandsUntil() - now) / 1000L + 1L) + "s left - your hits set targets on fire", NamedTextColor.GOLD));
               }

               if (profile.spartanFlamingHandsUntil() > 0L && profile.spartanFlamingHandsUntil() <= now) {
                  profile.setSpartanFlamingHandsUntil(0L);
                  this.markDirty(player);
               }

               HeldFireballState heldFireball = (HeldFireballState)this.heldFireballs.get(player.getUniqueId());
               if (heldFireball != null && heldFireball.expiresAt() <= now) {
                  this.heldFireballs.remove(player.getUniqueId());
               }

               HellDominionState dominion = (HellDominionState)this.spartanHellDominions.get(player.getUniqueId());
               if (dominion != null) {
                  if (dominion.endsAt() <= now) {
                     this.spartanHellDominions.remove(player.getUniqueId());
                     this.endHellDominion(player, dominion, true);
                  } else {
                     int level = profile.activeBloodline() == BloodlineType.SPARTAN ? profile.activeLevel() : profile.level(BloodlineType.SPARTAN);
                     double auraRadius = this.plugin.getConfig().getDouble("bloodlines.spartan.hell-dominion.aura-radius", (double)4.0F) + (double)Math.max(0, level - 1) * this.plugin.getConfig().getDouble("bloodlines.spartan.hell-dominion.aura-radius-per-level", 0.2);
                     double auraDamage = this.plugin.getConfig().getDouble("bloodlines.spartan.hell-dominion.aura-damage-per-second", (double)1.0F) + (double)Math.max(0, level - 1) * this.plugin.getConfig().getDouble("bloodlines.spartan.hell-dominion.aura-damage-per-second-per-level", (double)0.25F);
                     Location domainCenter = dominion.center().clone().add((double)0.5F, (double)1.0F, (double)0.5F);
                     ServerCompat.spawnParticle(player.getWorld(), "FLAME", domainCenter, 12, 1.8, 0.7, 1.8, 0.03);
                     ServerCompat.spawnParticle(player.getWorld(), "ASH", domainCenter, 10, 1.8, (double)0.5F, 1.8, 0.01);

                     for(LivingEntity nearby : domainCenter.getNearbyLivingEntities(auraRadius, (entity) -> this.isEnemyTarget(player, entity))) {
                        nearby.damage(auraDamage, player);
                        nearby.setFireTicks(Math.max(nearby.getFireTicks(), 40));
                     }
                  }
               }

               Long fusionUntil = (Long)this.universalBloodFusionUntil.get(player.getUniqueId());
               if (fusionUntil != null && fusionUntil <= now) {
                  this.universalBloodFusionUntil.remove(player.getUniqueId());
               }

               Long ascensionUntil = (Long)this.universalAscensionUntil.get(player.getUniqueId());
               if (ascensionUntil != null) {
                  if (ascensionUntil <= now) {
                     this.universalAscensionUntil.remove(player.getUniqueId());
                     player.setGlowing(false);
                     if (!this.voidFlightEndsAt.containsKey(player.getUniqueId())) {
                        player.setAllowFlight(false);
                     }
                  } else {
                     ServerCompat.spawnParticle(player.getWorld(), "END_ROD", player.getLocation().add((double)0.0F, (double)1.0F, (double)0.0F), 8, 0.3, 0.4, 0.3, 0.02);
                  }
               }

               Long riftDashUntil = (Long)this.universalRiftDashUntil.get(player.getUniqueId());
               if (riftDashUntil != null) {
                  if (riftDashUntil <= now) {
                     this.universalRiftDashUntil.remove(player.getUniqueId());
                  } else {
                     ServerCompat.spawnParticle(player.getWorld(), "FLAME", player.getLocation().add((double)0.0F, 0.6, (double)0.0F), 4, 0.2, 0.1, 0.2, 0.01);
                     ServerCompat.spawnParticle(player.getWorld(), "SPLASH|WATER_SPLASH", player.getLocation().add((double)0.0F, 0.4, (double)0.0F), 4, 0.2, 0.1, 0.2, 0.04);

                     for(LivingEntity nearby : player.getLocation().getNearbyLivingEntities(1.6, (entity) -> this.isEnemyTarget(player, entity))) {
                        nearby.setFireTicks(Math.max(nearby.getFireTicks(), 40));
                        nearby.addPotionEffect(new PotionEffect(ServerCompat.effect("SLOWNESS", "SLOW"), 30, 0, true, true, true));
                     }
                  }
               }

               Long blinkHitUntil = (Long)this.voidBlinkHits.get(player.getUniqueId());
               if (blinkHitUntil != null && blinkHitUntil <= now) {
                  this.voidBlinkHits.remove(player.getUniqueId());
               }

               Long flightEnds = (Long)this.voidFlightEndsAt.get(player.getUniqueId());
               if (flightEnds != null) {
                  BossBar flightBossBar = (BossBar)this.voidFlightBossBars.get(player.getUniqueId());
                  if (flightEnds <= now) {
                     this.endVoidFlight(player, false);
                  } else if (flightBossBar != null) {
                     long remainingMillis = flightEnds - now;
                     long totalDurationMillis = this.plugin.getConfig().getLong("bloodlines.voider.void-flight.duration-seconds", 300L) * 1000L;
                     int level = profile.activeBloodline() == BloodlineType.VOIDER ? profile.activeLevel() : profile.level(BloodlineType.VOIDER);
                     totalDurationMillis += (long)Math.max(0, level - 1) * this.plugin.getConfig().getLong("bloodlines.voider.void-flight.duration-seconds-per-level", 30L) * 1000L;
                     float progress = Math.max(0.0F, Math.min(1.0F, (float)remainingMillis / (float)totalDurationMillis));
                     flightBossBar.name(Component.text("Void Flight: " + TimeUtil.formatMillis(remainingMillis), NamedTextColor.DARK_PURPLE));
                     flightBossBar.progress(progress);
                  }
               }

               TidalSurgeState surge = (TidalSurgeState)this.tidalSurges.get(player.getUniqueId());
               if (surge != null) {
                  if (surge.endsAt() <= now) {
                     this.tidalSurges.remove(player.getUniqueId());
                     this.endAquaTidalSurge(player, surge, true);
                  } else {
                     ServerCompat.spawnParticle(player.getWorld(), "FALLING_WATER", player.getLocation().add((double)0.0F, (double)1.0F, (double)0.0F), 8, 0.35, 0.35, 0.35, 0.04);
                  }
               }

               EarthianWorldbreakerState worldbreaker = (EarthianWorldbreakerState)this.earthianWorldbreakers.get(player.getUniqueId());
               if (worldbreaker != null && worldbreaker.endsAt() <= now) {
                  this.earthianWorldbreakers.remove(player.getUniqueId());
               }

               this.rechargeVoidSend(profile);
               this.updateFlightAvailability(player);
               this.sendCooldownBar(player);
               this.pushClientState(player, false);
            }
         }
      }

   }

   private void triggerGroundSlam(Player player, boolean universal) {
      GroundSlamState state = (GroundSlamState)this.groundSlams.remove(player.getUniqueId());
      double radius = this.plugin.getConfig().getDouble("bloodlines.earthian.ground-slam.radius", (double)4.5F);
      radius += (double)Math.max(0, this.profile(player).activeLevel() - 1) * this.plugin.getConfig().getDouble("bloodlines.earthian.ground-slam.radius-per-level", 0.35);
      double damage = this.plugin.getConfig().getDouble("bloodlines.earthian.ground-slam.damage", (double)5.0F);
      double bonusPerBlock = this.plugin.getConfig().getDouble("bloodlines.earthian.ground-slam.damage-per-fall-block", 0.6);
      double fallBonus = state == null ? (double)0.0F : Math.max((double)0.0F, state.startY() - player.getLocation().getY()) * bonusPerBlock;
      if (universal) {
         radius *= 0.8;
         damage *= (double)0.75F;
      } else {
         damage += (double)(this.profile(player).activeLevel() - 1) * this.plugin.getConfig().getDouble("bloodlines.earthian.ground-slam.damage-per-level", (double)1.0F);
         damage += fallBonus;
      }

      player.setFallDistance(0.0F);
      player.getWorld().createExplosion(player.getLocation().getX(), player.getLocation().getY(), player.getLocation().getZ(), (float)Math.min((double)10.0F, radius / 1.8), false, false, player);
      double slamRadius = radius;
      this.fxService.play("earthian_ground_slam", player.getLocation(), null, Math.max(0.6, Math.min(2.0, slamRadius / 5.0)), () -> {
         ServerCompat.spawnParticle(player.getWorld(), "EXPLOSION_EMITTER|EXPLOSION_HUGE", player.getLocation(), 2);
         ServerCompat.spawnParticle(player.getWorld(), "BLOCK|BLOCK_CRACK", player.getLocation().add((double)0.0F, 0.1, (double)0.0F), 65, slamRadius / (double)2.0F, 0.2, slamRadius / (double)2.0F, player.getLocation().getBlock().getBlockData());
      });
      player.getWorld().playSound(player.getLocation(), Sound.ENTITY_GENERIC_EXPLODE, SoundCategory.PLAYERS, 0.9F, 0.8F);

      for(LivingEntity nearby : player.getLocation().getNearbyLivingEntities(radius, (entity) -> this.isEnemyTarget(player, entity))) {
         nearby.damage(damage, player);
         Vector push = nearby.getLocation().toVector().subtract(player.getLocation().toVector()).normalize().multiply(1.2);
         push.setY(0.45);
         nearby.setVelocity(push);
         if (nearby instanceof Player target) {
            target.setFallDistance(0.0F);
         }
      }

   }

   private void sendCooldownBar(Player player) {
      if (!this.isBloodlineGameplayDisabled(player)) {
         if (!this.usesClientHotkeys(player)) {
            PlayerProfile profile = this.profile(player);
            String primary = this.labelForKey(profile, this.primaryKey(profile.activeBloodline()));
            String secondary = this.labelForKey(profile, this.secondaryKey(profile.activeBloodline()));
            String special = this.labelForKey(profile, this.specialKey(profile.activeBloodline()));
            String fourth = this.labelForKey(profile, this.fourthKey(profile.activeBloodline()));
            String fifth = this.labelForKey(profile, this.fifthKey(profile.activeBloodline()));
            BloodlineType type = profile.activeBloodline();
            String[] names = {this.primaryAbilityLabel(type), this.secondaryAbilityLabel(type), this.specialAbilityLabel(type), this.fourthAbilityLabel(type), this.fifthAbilityLabel(type)};
            String[] cooldowns = {primary, secondary, special, fourth, fifth};
            StringBuilder plain = new StringBuilder();
            for (int slot = 0; slot < names.length; slot++) {
               if (!names[slot].equals("Locked")) {
                  plain.append(slot == 0 ? "" : " ").append(slot + 1).append(':').append(cooldowns[slot]);
               }
            }

            Component fallback = Component.text(plain.toString(), NamedTextColor.YELLOW);
            player.sendActionBar(dev.whiskers.bloodline.util.HudIcons.abilityBar(player, names, cooldowns, fallback));
         }
      }
   }

   private String labelForKey(PlayerProfile profile, String key) {
      if (key == null) {
         return "N/A";
      } else if (key.equals("voider.void_blink_hit")) {
         Long until = (Long)this.voidBlinkHits.get(profile.uuid());
         return until != null && until > System.currentTimeMillis() ? TimeUtil.formatMillis(until - System.currentTimeMillis()) : "READY";
      } else {
         return this.formatCooldown(profile, key);
      }
   }

   private String primaryKey(BloodlineType type) {
      String var10000;
      switch (type) {
         case VOIDER -> var10000 = "voider.void_blink";
         case UNIVERSAL -> var10000 = "universal.rift_dash";
         case AQUA -> var10000 = "aqua.water_dash";
         case SPARTAN -> var10000 = "spartan.fireball";
         case EARTHIAN -> var10000 = "earthian.ground_slam";
         case RAIJU -> var10000 = "raiju.lightning_strike";
         case OTZI -> var10000 = "otzi.freeze";
         case HERA -> var10000 = "hera.updraft";
         case VERDANT, SANGUINE, SHRIEKER -> var10000 = this.extraKey(type, 0);
         default -> throw new IllegalStateException("Unhandled switch case");
      }

      return var10000;
   }

   private String secondaryKey(BloodlineType type) {
      String var10000;
      switch (type) {
         case VOIDER -> var10000 = "voider.void_control";
         case UNIVERSAL -> var10000 = "universal.blood_fusion";
         case AQUA -> var10000 = "aqua.suffocation_curse";
         case SPARTAN -> var10000 = "spartan.flaming_hands";
         case EARTHIAN -> var10000 = "earthian.root_prison";
         case RAIJU -> var10000 = "raiju.dash";
         case OTZI -> var10000 = "otzi.freezing_aura";
         case HERA -> var10000 = "hera.flight";
         case VERDANT, SANGUINE, SHRIEKER -> var10000 = this.extraKey(type, 1);
         default -> throw new IllegalStateException("Unhandled switch case");
      }

      return var10000;
   }

   private String specialKey(BloodlineType type) {
      String var10000;
      switch (type) {
         case VOIDER -> var10000 = "voider.darkened";
         case UNIVERSAL -> var10000 = "universal.ascension";
         case AQUA -> var10000 = "aqua.tidal_surge";
         case SPARTAN -> var10000 = "spartan.hell_dominion";
         case EARTHIAN -> var10000 = "earthian.worldbreaker";
         case RAIJU -> var10000 = "raiju.electric_shock";
         case OTZI -> var10000 = "otzi.slippery_field";
         case HERA -> var10000 = "hera.dash";
         case VERDANT, SANGUINE, SHRIEKER -> var10000 = this.extraKey(type, 2);
         default -> throw new IllegalStateException("Unhandled switch case");
      }

      return var10000;
   }

   private String fourthKey(BloodlineType type) {
      String var10000;
      switch (type) {
         case VOIDER:
            var10000 = "voider.enderman_guard";
            break;
         case UNIVERSAL:
         case AQUA:
         case OTZI:
         default:
            var10000 = null;
            break;
         case SPARTAN:
            var10000 = "spartan.flame_barrier";
            break;
         case EARTHIAN:
            var10000 = "earthian.obsidian_cage";
            break;
         case RAIJU:
            var10000 = "raiju.electric_charges";
            break;
         case HERA:
            var10000 = "hera.control";
            break;
         case VERDANT:
         case SANGUINE:
         case SHRIEKER:
            var10000 = this.extraKey(type, 3);
      }

      return var10000;
   }

   private String fifthKey(BloodlineType type) {
      String var10000;
      switch (type) {
         case VOIDER:
            var10000 = "voider.void_collapse";
            break;
         case UNIVERSAL:
         case AQUA:
         case OTZI:
         default:
            var10000 = null;
            break;
         case SPARTAN:
            var10000 = "spartan.inferno_rush";
            break;
         case EARTHIAN:
            var10000 = "earthian.consume";
            break;
         case RAIJU:
            var10000 = "raiju.electro_dash";
            break;
         case HERA:
            var10000 = "hera.attract";
            break;
         case VERDANT:
         case SANGUINE:
         case SHRIEKER:
            var10000 = this.extraKey(type, 4);
      }

      return var10000;
   }

   private long cooldownDurationMillis(PlayerProfile profile, String key) {
      if (key == null) {
         return 0L;
      } else {
         int level = Math.max(1, profile.activeLevel());
         long var10000;
         switch (key) {
            case "aqua.water_dash" -> var10000 = this.scaledCooldownMillis(this.plugin.getConfig().getLong("bloodlines.aqua.water-dash.cooldown-seconds", 45L), this.plugin.getConfig().getLong("bloodlines.aqua.water-dash.cooldown-reduction-per-level", 5L), 15L, level);
            case "aqua.suffocation_curse" -> var10000 = this.scaledCooldownMillis(this.plugin.getConfig().getLong("bloodlines.aqua.suffocation-curse.cooldown-seconds", 120L), this.plugin.getConfig().getLong("bloodlines.aqua.suffocation-curse.cooldown-reduction-per-level", 10L), 40L, level);
            case "aqua.tidal_surge" -> var10000 = this.scaledCooldownMillis(this.plugin.getConfig().getLong("bloodlines.aqua.tidal-surge.cooldown-seconds", 180L), this.plugin.getConfig().getLong("bloodlines.aqua.tidal-surge.cooldown-reduction-per-level", 15L), 60L, level);
            case "spartan.fireball" -> var10000 = this.scaledCooldownMillis(this.plugin.getConfig().getLong("bloodlines.spartan.fireball.cooldown-seconds", 30L), this.plugin.getConfig().getLong("bloodlines.spartan.fireball.cooldown-reduction-per-level", 3L), 15L, level);
            case "spartan.flaming_hands" -> var10000 = this.scaledCooldownMillis(this.plugin.getConfig().getLong("bloodlines.spartan.flaming-hands.cooldown-seconds", 180L), this.plugin.getConfig().getLong("bloodlines.spartan.flaming-hands.cooldown-reduction-per-level", 10L), 60L, level);
            case "spartan.hell_dominion" -> var10000 = this.scaledCooldownMillis(this.plugin.getConfig().getLong("bloodlines.spartan.hell-dominion.cooldown-seconds", 240L), this.plugin.getConfig().getLong("bloodlines.spartan.hell-dominion.cooldown-reduction-per-level", 15L), 60L, level);
            case "spartan.flame_barrier" -> var10000 = this.scaledCooldownMillis(180L, 8L, 60L, level);
            case "spartan.inferno_rush" -> var10000 = this.scaledCooldownMillis(300L, 10L, 90L, level);
            case "earthian.ground_slam" -> var10000 = this.scaledCooldownMillis(this.plugin.getConfig().getLong("bloodlines.earthian.ground-slam.cooldown-seconds", 45L), this.plugin.getConfig().getLong("bloodlines.earthian.ground-slam.cooldown-reduction-per-level", 5L), 20L, level);
            case "earthian.root_prison" -> var10000 = this.scaledCooldownMillis(this.plugin.getConfig().getLong("bloodlines.earthian.root-trap.cooldown-seconds", 180L), this.plugin.getConfig().getLong("bloodlines.earthian.root-trap.cooldown-reduction-per-level", 10L), 60L, level);
            case "earthian.worldbreaker" -> var10000 = this.scaledCooldownMillis(this.plugin.getConfig().getLong("bloodlines.earthian.worldbreaker.cooldown-seconds", 240L), this.plugin.getConfig().getLong("bloodlines.earthian.worldbreaker.cooldown-reduction-per-level", 15L), 60L, level);
            case "earthian.obsidian_cage" -> var10000 = this.scaledCooldownMillis(240L, 10L, 75L, level);
            case "earthian.consume" -> var10000 = this.scaledCooldownMillis(300L, 12L, 90L, level);
            case "raiju.lightning_strike" -> var10000 = this.scaledCooldownMillis(this.plugin.getConfig().getLong("bloodlines.raiju.lightning-strike.cooldown-seconds", 60L), this.plugin.getConfig().getLong("bloodlines.raiju.lightning-strike.cooldown-reduction-per-level", 4L), 20L, level);
            case "raiju.dash" -> var10000 = this.scaledCooldownMillis(this.plugin.getConfig().getLong("bloodlines.raiju.dash.cooldown-seconds", 25L), this.plugin.getConfig().getLong("bloodlines.raiju.dash.cooldown-reduction-per-level", 2L), 8L, level);
            case "raiju.electric_shock" -> var10000 = this.scaledCooldownMillis(this.plugin.getConfig().getLong("bloodlines.raiju.electric-shock.cooldown-seconds", 90L), this.plugin.getConfig().getLong("bloodlines.raiju.electric-shock.cooldown-reduction-per-level", 5L), 30L, level);
            case "raiju.electric_charges" -> var10000 = this.scaledCooldownMillis(this.plugin.getConfig().getLong("bloodlines.raiju.electric-charges.cooldown-seconds", 300L), this.plugin.getConfig().getLong("bloodlines.raiju.electric-charges.cooldown-reduction-per-level", 0L), 300L, level);
            case "raiju.electro_dash" -> var10000 = this.scaledCooldownMillis(this.plugin.getConfig().getLong("bloodlines.raiju.electro-dash.cooldown-seconds", 120L), this.plugin.getConfig().getLong("bloodlines.raiju.electro-dash.cooldown-reduction-per-level", 0L), 120L, level);
            case "otzi.freeze" -> var10000 = this.scaledCooldownMillis(this.plugin.getConfig().getLong("bloodlines.otzi.freeze.cooldown-seconds", 90L), this.plugin.getConfig().getLong("bloodlines.otzi.freeze.cooldown-reduction-per-level", 5L), 30L, level);
            case "otzi.freezing_aura" -> var10000 = this.scaledCooldownMillis(this.plugin.getConfig().getLong("bloodlines.otzi.freezing-aura.cooldown-seconds", 120L), this.plugin.getConfig().getLong("bloodlines.otzi.freezing-aura.cooldown-reduction-per-level", 5L), 45L, level);
            case "otzi.slippery_field" -> var10000 = this.scaledCooldownMillis(this.plugin.getConfig().getLong("bloodlines.otzi.slippery-field.cooldown-seconds", 180L), this.plugin.getConfig().getLong("bloodlines.otzi.slippery-field.cooldown-reduction-per-level", 8L), 60L, level);
            case "hera.updraft" -> var10000 = this.scaledCooldownMillis(this.plugin.getConfig().getLong("bloodlines.hera.updraft.cooldown-seconds", 90L), this.plugin.getConfig().getLong("bloodlines.hera.updraft.cooldown-reduction-per-level", 5L), 30L, level);
            case "hera.flight" -> var10000 = this.scaledCooldownMillis(this.plugin.getConfig().getLong("bloodlines.hera.flight.cooldown-seconds", 180L), this.plugin.getConfig().getLong("bloodlines.hera.flight.cooldown-reduction-per-level", 8L), 90L, level);
            case "hera.dash" -> var10000 = this.scaledCooldownMillis(this.plugin.getConfig().getLong("bloodlines.hera.dash.cooldown-seconds", 45L), this.plugin.getConfig().getLong("bloodlines.hera.dash.cooldown-reduction-per-level", 3L), 15L, level);
            case "hera.control" -> var10000 = this.scaledCooldownMillis(this.plugin.getConfig().getLong("bloodlines.hera.control.cooldown-seconds", 180L), this.plugin.getConfig().getLong("bloodlines.hera.control.cooldown-reduction-per-level", 8L), 75L, level);
            case "hera.attract" -> var10000 = this.scaledCooldownMillis(this.plugin.getConfig().getLong("bloodlines.hera.attract.cooldown-seconds", 180L), this.plugin.getConfig().getLong("bloodlines.hera.attract.cooldown-reduction-per-level", 8L), 75L, level);
            case "voider.void_blink" -> var10000 = this.scaledCooldownMillis(this.plugin.getConfig().getLong("bloodlines.voider.void-blink.cooldown-seconds", 30L), this.plugin.getConfig().getLong("bloodlines.voider.void-blink.cooldown-reduction-per-level", 3L), 12L, level);
            case "voider.void_control" -> var10000 = this.scaledCooldownMillis(this.plugin.getConfig().getLong("bloodlines.voider.void-control.cooldown-seconds", 180L), this.plugin.getConfig().getLong("bloodlines.voider.void-control.cooldown-reduction-per-level", 10L), 45L, level);
            case "voider.darkened" -> var10000 = this.scaledCooldownMillis(this.plugin.getConfig().getLong("bloodlines.voider.darkened.cooldown-seconds", 240L), this.plugin.getConfig().getLong("bloodlines.voider.darkened.cooldown-reduction-per-level", 10L), 60L, level);
            case "voider.enderman_guard" -> var10000 = this.scaledCooldownMillis(210L, 8L, 75L, level);
            case "voider.void_collapse" -> var10000 = this.scaledCooldownMillis(300L, 12L, 90L, level);
            case "universal.rift_dash" -> var10000 = this.scaledCooldownMillis(45L, 3L, 15L, level);
            case "universal.blood_fusion" -> var10000 = this.scaledCooldownMillis(240L, 10L, 60L, level);
            case "universal.ascension" -> var10000 = this.scaledCooldownMillis(360L, 15L, 90L, level);
            case "verdant.bloom", "verdant.thorn_lash", "verdant.spore_cloud", "verdant.thornguard", "verdant.grove" -> var10000 = this.verdant.cooldownMillis(key, level);
            case "sanguine.blood_lash", "sanguine.crimson_pact", "sanguine.hemorrhage", "sanguine.blood_pool", "sanguine.crimson_rage" -> var10000 = this.sanguine.cooldownMillis(key, level);
            case "shrieker.sonic_boom", "shrieker.sculk_spread", "shrieker.shriek", "shrieker.wardens_gaze", "shrieker.deep_dark" -> var10000 = this.shrieker.cooldownMillis(key, level);
            default -> var10000 = 0L;
         }

         return var10000;
      }
   }

   private long scaledCooldownMillis(long baseSeconds, long reductionPerLevel, long minSeconds, int level) {
      long cooldownSeconds = Math.max(minSeconds, baseSeconds - (long)(level - 1) * reductionPerLevel);
      return cooldownSeconds * 1000L;
   }

   private String iconKey(String key) {
      return key != null && key.contains(".") ? key.substring(key.indexOf(46) + 1) : "";
   }

   public boolean isEnemyTarget(Player player, Entity entity) {
      if (entity instanceof LivingEntity && entity != player && !player.getUniqueId().equals(this.endermanGuards.get(entity.getUniqueId()))) {
         boolean var10000;
         if (entity instanceof Tameable) {
            Tameable tameable = (Tameable)entity;
            if (tameable.isTamed()) {
               var10000 = false;
               return var10000;
            }
         }

         var10000 = true;
         return var10000;
      } else {
         return false;
      }
   }

   private void updateFlightAvailability(Player player) {
      if (player.getGameMode() != GameMode.CREATIVE && player.getGameMode() != GameMode.SPECTATOR) {
         if (!this.isBloodlineGameplayDisabled(player)) {
            boolean ascended = (Long)this.universalAscensionUntil.getOrDefault(player.getUniqueId(), 0L) > System.currentTimeMillis();
            boolean heraFlightActive = (Long)this.heraFlightUntil.getOrDefault(player.getUniqueId(), 0L) > System.currentTimeMillis();
            if (!ascended && !heraFlightActive && !this.voidFlightEndsAt.containsKey(player.getUniqueId())) {
               player.setAllowFlight(this.profile(player).activeBloodline() == BloodlineType.HERA);
            } else {
               player.setAllowFlight(true);
            }

         }
      }
   }

   private void rechargeVoidSend(PlayerProfile profile) {
      long rechargeMillis = this.plugin.getConfig().getLong("bloodlines.voider.void-send.recharge-hours", 12L) * 60L * 60L * 1000L;
      if (profile.voidSendCharges() >= 2) {
         profile.setVoidSendLastRechargeAt(System.currentTimeMillis());
      } else {
         long now = System.currentTimeMillis();

         while(profile.voidSendCharges() < 2 && now - profile.voidSendLastRechargeAt() >= rechargeMillis) {
            profile.setVoidSendCharges(profile.voidSendCharges() + 1);
            profile.setVoidSendLastRechargeAt(profile.voidSendLastRechargeAt() + rechargeMillis);
         }

      }
   }

   private void removeAllPassives(Player player) {
      for(Bloodline bloodline : this.bloodlines.values()) {
         bloodline.removePassive(player);
      }

   }

   public boolean isBloodlineGameplayDisabled(Player player) {
      return this.plugin.isBloodlineGameplayDisabled(player.getWorld()) ? true : this.isInsideAbilityDisabledArea(player.getLocation());
   }

   public boolean denyIfGameplayDisabled(Player player) {
      if (!this.isBloodlineGameplayDisabled(player)) {
         return false;
      } else {
         this.showPopup(player, this.isInsideAbilityDisabledArea(player.getLocation()) ? "Bloodline abilities are disabled in this area." : "Bloodline gameplay is disabled in this world.", NamedTextColor.RED);
         return true;
      }
   }

   public boolean isInsideAbilityDisabledArea(Location location) {
      if (location == null) {
         return false;
      } else {
         for(AbilityDisabledArea area : this.abilityDisabledAreas) {
            if (area.contains(location)) {
               return true;
            }
         }

         return false;
      }
   }

   private boolean isGameplayDisabledAt(Location location) {
      if (location != null && location.getWorld() != null) {
         return this.plugin.isBloodlineGameplayDisabled(location.getWorld()) || this.isInsideAbilityDisabledArea(location);
      } else {
         return false;
      }
   }

   private void enforceWorldState(Player player, boolean disableGameplay) {
      if (disableGameplay) {
         this.removeAllPassives(player);
         this.endVoidFlight(player, true);
         player.setGliding(false);
         this.showPopup(player, "Bloodline gameplay is disabled in this world.", NamedTextColor.RED);
         this.pushClientState(player, true);
      } else {
         this.getBloodline(this.profile(player).activeBloodline()).applyPassive(player);
         this.updateFlightAvailability(player);
         this.showPopup(player, "Bloodline gameplay re-enabled in this world.", NamedTextColor.GREEN);
         this.pushClientState(player, true);
      }
   }

   private boolean canUseVoider(Player player) {
      return this.canUseVoiderName(player.getName());
   }

   private boolean canUseVoider(UUID uuid) {
      String name = Bukkit.getOfflinePlayer(uuid).getName();
      return this.canUseVoiderName(name);
   }

   private boolean canUseVoiderName(String name) {
      return this.plugin.getGameplaySettings().isPublicMode() || name != null && name.equalsIgnoreCase(this.allowedVoiderOwnerName());
   }

   private String allowedVoiderOwnerName() {
      return this.plugin.getConfig().getString("bloodlines.voider.owner-username", "W4Whiskers");
   }

   private BloodlineType rollEligibleInitialBloodline(Player player) {
      if (this.plugin.getGameplaySettings().isPublicMode()) {
         return this.plugin.getPlayerDataManager().rollInitialBloodline();
      } else {
         return this.canUseVoider(player) ? this.plugin.getPlayerDataManager().rollInitialBloodline() : this.plugin.getPlayerDataManager().rollNonVoiderBloodline();
      }
   }

   private void runFirstJoinSelectionAnimation(Player player, BloodlineType selected) {
      List<BloodlineType> sequence = List.of(BloodlineType.AQUA, BloodlineType.EARTHIAN, BloodlineType.SPARTAN, BloodlineType.VOIDER, BloodlineType.AQUA, BloodlineType.SPARTAN, BloodlineType.EARTHIAN, BloodlineType.VOIDER, BloodlineType.AQUA, BloodlineType.EARTHIAN, selected);
      int[] delays = new int[]{0, 2, 4, 6, 9, 13, 18, 24, 31, 40, 52};

      for(int index = 0; index < sequence.size(); ++index) {
         BloodlineType shown = (BloodlineType)sequence.get(index);
         int delay = delays[Math.min(index, delays.length - 1)];
         boolean finalReveal = index == sequence.size() - 1;
         this.plugin.getServer().getScheduler().runTaskLater(this.plugin, () -> {
            player.showTitle(Title.title(Component.text(shown.displayName(), shown.color()), Component.text(finalReveal ? "Bloodline Chosen" : "Bloodline Rolling...", NamedTextColor.GRAY), ServerCompat.titleTimes(Duration.ZERO, Duration.ofMillis(finalReveal ? 1100L : 250L), Duration.ofMillis(100L))));
            player.playSound(player.getLocation(), finalReveal ? Sound.UI_TOAST_CHALLENGE_COMPLETE : Sound.UI_BUTTON_CLICK, SoundCategory.PLAYERS, 1.0F, finalReveal ? 1.0F : 1.3F);
         }, (long)delay);
      }

      this.plugin.getServer().getScheduler().runTaskLater(this.plugin, () -> {
         Component message = Component.text(player.getName() + " awakened the " + selected.displayName() + " Bloodline.", selected.color());
         Bukkit.broadcast(message);
         this.showPopup(player, "Your bloodline is " + selected.displayName(), selected.color());
         this.sendFirstJoinWebhook(player, selected);
      }, 62L);
   }

   private boolean allowInput(Player player, String channel) {
      long now = System.currentTimeMillis();
      UUID key = UUID.nameUUIDFromBytes((String.valueOf(player.getUniqueId()) + ":" + channel).getBytes(StandardCharsets.UTF_8));
      long last = (Long)this.inputDebounce.getOrDefault(key, 0L);
      if (now - last < 250L) {
         return false;
      } else {
         this.inputDebounce.put(key, now);
         if (this.shrieker.isSilenced(player)) {
            this.showPopup(player, "You are silenced and can't use abilities.", NamedTextColor.DARK_AQUA);
            return false;
         } else {
            return true;
         }
      }
   }

   private void clearCurse(PlayerProfile profile) {
      profile.setCursedUntil(0L);
      profile.setCursedBySpartan((UUID)null);
   }

   private void clearBloodlineState(PlayerProfile profile) {
      profile.cooldowns().clear();
      profile.setSpartanFlamingHandsUntil(0L);
      this.clearCurse(profile);
      this.aquaCurses.remove(profile.uuid());
      this.heldFireballs.remove(profile.uuid());
      HellDominionState dominion = (HellDominionState)this.spartanHellDominions.remove(profile.uuid());
      if (dominion != null) {
         Player online = Bukkit.getPlayer(profile.uuid());
         this.endHellDominion(online, dominion, online != null);
      }

      this.voidBlinkHits.remove(profile.uuid());
      this.universalBloodFusionUntil.remove(profile.uuid());
      this.universalRiftDashUntil.remove(profile.uuid());
      this.universalAscensionUntil.remove(profile.uuid());
      TidalSurgeState surge = (TidalSurgeState)this.tidalSurges.remove(profile.uuid());
      if (surge != null) {
         Player online = Bukkit.getPlayer(profile.uuid());
         this.endAquaTidalSurge(online, surge, online != null);
      }

      EarthianWorldbreakerState worldbreaker = (EarthianWorldbreakerState)this.earthianWorldbreakers.remove(profile.uuid());
      if (worldbreaker != null) {
         this.restoreTemporaryTerrain(worldbreaker);
      }

   }

   private void flushDirtyProfiles(boolean sync) {
      for(UUID uuid : Set.copyOf(this.dirtyProfiles)) {
         this.dirtyProfiles.remove(uuid);
         PlayerProfile profile = this.plugin.getPlayerDataManager().cached(uuid);
         if (profile != null) {
            if (sync) {
               this.plugin.getPlayerDataManager().saveSync(profile);
            } else {
               this.plugin.getPlayerDataManager().saveAsync(profile);
            }
         }
      }

   }

   private boolean changedBlock(Location from, Location to) {
      return from.getBlockX() != to.getBlockX() || from.getBlockY() != to.getBlockY() || from.getBlockZ() != to.getBlockZ();
   }

   private PotionEffectType resolveAllowedVoiderDailyEffect(String key) {
      if (key != null && !key.isBlank()) {
         PotionEffectType effectType = ServerCompat.effectByKey(key);
         return effectType != null && this.voidEffects.contains(effectType) ? effectType : null;
      } else {
         return null;
      }
   }

   private BloodlineType resolveShardCraft(ItemStack[] matrix) {
      if (matrix != null && matrix.length != 0) {
         int upgradePotions = 0;
         BloodlineType traitType = null;

         for(ItemStack item : matrix) {
            if (item != null && !item.getType().isAir()) {
               String itemType = this.plugin.getCustomItems().getItemType(item);
               if ("upgrade_potion".equals(itemType)) {
                  upgradePotions += item.getAmount();
               } else {
                  if (!"trait_potion".equals(itemType)) {
                     return null;
                  }

                  BloodlineType foundType = this.plugin.getCustomItems().getBloodline(item);
                  if (traitType != null || foundType == null) {
                     return null;
                  }

                  traitType = foundType;
               }
            }
         }

         return upgradePotions == 5 && traitType != null ? traitType : null;
      } else {
         return null;
      }
   }

   private boolean matchesBloodBlockRecipe(ItemStack[] matrix) {
      if (matrix != null && matrix.length >= 9) {
         for(ItemStack item : matrix) {
            if (!this.plugin.getCustomItems().isBloodDrop(item) || item.getAmount() != 1) {
               return false;
            }
         }

         return true;
      } else {
         return false;
      }
   }

   private boolean matchesAbilityNullifierRecipe(ItemStack[] matrix) {
      if (matrix != null && matrix.length >= 9) {
         for(int index = 0; index < matrix.length; ++index) {
            ItemStack item = matrix[index];
            boolean expected = index == 1 || index == 4 || index == 7;
            if (!expected && item != null && !item.getType().isAir()) {
               return false;
            }
         }

         return this.isExactMaterial(matrix[1], Material.STICK) && this.isExactMaterial(matrix[4], Material.ENDER_EYE) && this.isExactMaterial(matrix[7], Material.STICK);
      } else {
         return false;
      }
   }

   private boolean matchesBloodMaceRecipe(ItemStack[] matrix) {
      if (matrix != null && matrix.length >= 9) {
         return this.isExactMaterial(matrix[0], Material.REDSTONE_BLOCK) && this.isExactMaterial(matrix[1], this.heavyCoreMaterial()) && this.isExactMaterial(matrix[2], Material.REDSTONE_BLOCK) && this.isExactMaterial(matrix[3], Material.REDSTONE_BLOCK) && this.isExactMaterial(matrix[4], Material.BLAZE_ROD) && this.isExactMaterial(matrix[5], Material.REDSTONE_BLOCK) && this.plugin.getCustomItems().isBloodBlock(matrix[6]) && this.plugin.getCustomItems().isBloodBlock(matrix[7]) && this.plugin.getCustomItems().isBloodBlock(matrix[8]);
      } else {
         return false;
      }
   }

   private boolean matchesUniversalShardRecipe(ItemStack[] matrix) {
      if (matrix != null && matrix.length >= 9) {
         if (this.isNetherStar(matrix[0]) && this.isNetherStar(matrix[2]) && this.isExactMaterial(matrix[4], Material.DRAGON_EGG) && this.isNetherStar(matrix[6]) && this.isNetherStar(matrix[8])) {
            EnumSet<BloodlineType> required = EnumSet.of(BloodlineType.AQUA, BloodlineType.SPARTAN, BloodlineType.EARTHIAN, BloodlineType.VOIDER);
            EnumSet<BloodlineType> found = EnumSet.noneOf(BloodlineType.class);

            for(int slot : new int[]{1, 3, 5, 7}) {
               BloodlineType type = this.plugin.getCustomItems().getBloodline(matrix[slot]);
               if (this.plugin.getCustomItems().getItemType(matrix[slot]) == null || !"bloodline_shard".equals(this.plugin.getCustomItems().getItemType(matrix[slot])) || type == null || !required.contains(type) || !found.add(type)) {
                  return false;
               }
            }

            return found.equals(required);
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   private boolean matchesOmniBladeRecipe(ItemStack[] matrix) {
      if (matrix != null && matrix.length >= 9) {
         return this.isExactMaterial(matrix[0], Material.ANVIL) && this.plugin.getCustomItems().isBloodMace(matrix[1]) && matrix[1].getAmount() == 1 && this.isExactMaterial(matrix[2], Material.ANVIL) && this.isExactMaterial(matrix[3], this.netheriteSpearMaterial()) && "universal_core".equals(this.plugin.getCustomItems().getItemType(matrix[4])) && this.isExactMaterial(matrix[5], Material.NETHERITE_AXE) && this.isExactMaterial(matrix[6], Material.ANVIL) && this.isExactMaterial(matrix[7], Material.NETHERITE_SWORD) && this.isExactMaterial(matrix[8], Material.ANVIL);
      } else {
         return false;
      }
   }

   private boolean isNetherStar(ItemStack item) {
      return this.isExactMaterial(item, Material.NETHER_STAR);
   }

   private boolean isExactMaterial(ItemStack item, Material material) {
      return item != null && item.getAmount() == 1 && item.getType() == material;
   }

   private Material heavyCoreMaterial() {
      return this.compatibleMaterial("HEAVY_CORE", Material.NETHERITE_BLOCK);
   }

   private Material netheriteSpearMaterial() {
      return this.compatibleMaterial("NETHERITE_SPEAR", Material.NETHERITE_SWORD);
   }

   private Material compatibleMaterial(String name, Material fallback) {
      Material material = Material.matchMaterial(name);
      return material == null ? fallback : material;
   }

   private long earthianRegenDelayMillis(PlayerProfile profile) {
      long baseSeconds = this.plugin.getConfig().getLong("bloodlines.earthian.passive.regen-after-seconds", 20L);
      long reductionPerLevel = this.plugin.getConfig().getLong("bloodlines.earthian.passive.regen-after-seconds-reduction-per-level", 2L);
      long scaledSeconds = Math.max(8L, baseSeconds - (long)Math.max(0, profile.activeLevel() - 1) * reductionPerLevel);
      return scaledSeconds * 1000L;
   }

   private boolean isOnSolidGround(Player player) {
      return player.getLocation().clone().add((double)0.0F, -0.1, (double)0.0F).getBlock().getType().isSolid();
   }

   private void sendFirstJoinWebhook(Player player, BloodlineType type) {
      if (this.plugin.getConfig().getBoolean("discord-webhook.enabled", false)) {
         String url = this.plugin.getConfig().getString("discord-webhook.url", "").trim();
         if (!url.isBlank()) {
            String var10001 = player.getName();
            String var10000 = this.escapeJson(var10001 + " awakened the " + type.displayName() + " Bloodline.");
            String payload = "{\"content\":\"" + var10000 + "\"}";
            HttpRequest request = HttpRequest.newBuilder(URI.create(url)).header("Content-Type", "application/json").POST(BodyPublishers.ofString(payload)).build();
            this.httpClient.sendAsync(request, BodyHandlers.discarding()).exceptionally((throwable) -> {
               this.plugin.getLogger().warning("Failed to send Discord webhook: " + throwable.getMessage());
               return null;
            });
         }
      }
   }

   private void tickBloodMaceEffects(long now) {
      List<UUID> thawed = new ArrayList();

      for(Map.Entry<UUID, BloodMaceFreezeState> entry : this.bloodMaceFrozenTargets.entrySet()) {
         Entity entity = Bukkit.getEntity((UUID)entry.getKey());
         BloodMaceFreezeState state = (BloodMaceFreezeState)entry.getValue();
         if (entity != null && state.endsAt() > now && entity instanceof LivingEntity living) {
            living.addPotionEffect(new PotionEffect(ServerCompat.effect("SLOWNESS", "SLOW"), 40, 7, true, false, true));
            living.addPotionEffect(new PotionEffect(ServerCompat.effect("MINING_FATIGUE", "SLOW_DIGGING"), 40, 4, true, false, true));
            living.addPotionEffect(new PotionEffect(ServerCompat.effect("WEAKNESS"), 40, 1, true, false, true));
            ServerCompat.spawnParticle(living.getWorld(), "ENCHANT|ENCHANTMENT_TABLE", living.getLocation().add((double)0.0F, (double)1.0F, (double)0.0F), 4, 0.2, 0.2, 0.2, 0.01);
         } else {
            thawed.add((UUID)entry.getKey());
         }
      }

      thawed.forEach(this::clearBloodMaceFreeze);
      List<UUID> endedDrains = new ArrayList();

      for(Map.Entry<UUID, BloodMaceDrainState> entry : this.bloodMaceDrains.entrySet()) {
         Player player = Bukkit.getPlayer((UUID)entry.getKey());
         if (player != null && player.isOnline()) {
            BloodMaceDrainState state = (BloodMaceDrainState)entry.getValue();
            if (state.endsAt() > now && !(player.getHealth() >= player.getMaxHealth() - (double)1.0F)) {
               Entity targetEntity = Bukkit.getEntity(state.targetId());
               if (targetEntity instanceof LivingEntity) {
                  LivingEntity target = (LivingEntity)targetEntity;
                  if (!target.isDead() && !(target.getLocation().distanceSquared(player.getLocation()) > (double)400.0F)) {
                     double drain = Math.min((double)2.0F, target.getHealth());
                     if (drain <= (double)0.0F) {
                        endedDrains.add((UUID)entry.getKey());
                     } else {
                        target.damage(drain, player);
                        player.setHealth(Math.min(player.getMaxHealth(), player.getHealth() + drain));
                        ServerCompat.spawnParticle(target.getWorld(), "DAMAGE_INDICATOR", target.getLocation().add((double)0.0F, (double)1.0F, (double)0.0F), 6, 0.2, (double)0.25F, 0.2, 0.01);
                        ServerCompat.spawnParticle(player.getWorld(), "HEART", player.getLocation().add((double)0.0F, (double)1.0F, (double)0.0F), 2, (double)0.25F, (double)0.25F, (double)0.25F, 0.01);
                     }
                     continue;
                  }
               }

               endedDrains.add((UUID)entry.getKey());
            } else {
               endedDrains.add((UUID)entry.getKey());
            }
         } else {
            endedDrains.add((UUID)entry.getKey());
         }
      }

      endedDrains.forEach(this.bloodMaceDrains::remove);
   }

   private void clearBloodMaceFreeze(UUID targetId) {
      BloodMaceFreezeState removed = (BloodMaceFreezeState)this.bloodMaceFrozenTargets.remove(targetId);
      if (removed != null) {
         Entity entity = Bukkit.getEntity(targetId);
         if (entity instanceof Mob) {
            Mob mob = (Mob)entity;
            mob.setAware(removed.mobAware());
         }

      }
   }

   private void maybeDropBlood(Location location) {
      if (location != null && this.canDropBlood()) {
         double chance = this.plugin.getConfig().getDouble("drops.blood-drop-chance", 0.08);
         if (!(ThreadLocalRandom.current().nextDouble() >= chance)) {
            location.getWorld().dropItemNaturally(location, this.plugin.getCustomItems().createBloodDrop());
         }
      }
   }

   private void announceBloodMaceCreated(Player crafter, int createdCount) {
      String message = (crafter == null ? "Someone" : crafter.getName()) + " forged Blood Mace " + createdCount + "/" + this.bloodMaceLimit() + ".";
      Bukkit.broadcast(Component.text(message, NamedTextColor.DARK_RED));
      this.sendDiscordMessage(message);
   }

   private void sendDiscordMessage(String message) {
      if (this.plugin.getConfig().getBoolean("discord-webhook.enabled", false)) {
         String url = this.plugin.getConfig().getString("discord-webhook.url", "").trim();
         if (!url.isBlank()) {
            String var10000 = this.escapeJson(message);
            String payload = "{\"content\":\"" + var10000 + "\"}";
            HttpRequest request = HttpRequest.newBuilder(URI.create(url)).header("Content-Type", "application/json").POST(BodyPublishers.ofString(payload)).build();
            this.httpClient.sendAsync(request, BodyHandlers.discarding()).exceptionally((throwable) -> {
               this.plugin.getLogger().warning("Failed to send Discord webhook: " + throwable.getMessage());
               return null;
            });
         }
      }
   }

   private void loadBloodMaceState() {
      if (!this.bloodMaceStateFile.exists()) {
         this.craftedBloodMaces = 0;
      } else {
         YamlConfiguration yaml = YamlConfiguration.loadConfiguration(this.bloodMaceStateFile);
         this.craftedBloodMaces = Math.max(0, Math.min(this.bloodMaceLimit(), yaml.getInt("crafted", 0)));
      }
   }

   private void saveBloodMaceState() {
      YamlConfiguration yaml = new YamlConfiguration();
      yaml.set("crafted", this.craftedBloodMaces);

      try {
         this.bloodMaceStateFile.getParentFile().mkdirs();
         yaml.save(this.bloodMaceStateFile);
      } catch (IOException exception) {
         this.plugin.getLogger().warning("Failed to save Blood Mace state: " + exception.getMessage());
      }

   }

   private void loadAbilityDisabledAreas() {
      this.abilityDisabledAreas.clear();
      if (this.disabledAreasFile.exists()) {
         YamlConfiguration yaml = YamlConfiguration.loadConfiguration(this.disabledAreasFile);

         for(Map<?, ?> entry : yaml.getMapList("areas")) {
            try {
               UUID owner = UUID.fromString(String.valueOf(entry.get("owner")));
               String world = String.valueOf(entry.get("world"));
               int minX = ((Number)entry.get("minX")).intValue();
               int maxX = ((Number)entry.get("maxX")).intValue();
               int minY = ((Number)entry.get("minY")).intValue();
               int maxY = ((Number)entry.get("maxY")).intValue();
               int minZ = ((Number)entry.get("minZ")).intValue();
               int maxZ = ((Number)entry.get("maxZ")).intValue();
               this.abilityDisabledAreas.add(new AbilityDisabledArea(owner, world, minX, maxX, minY, maxY, minZ, maxZ));
            } catch (RuntimeException var13) {
            }
         }

      }
   }

   private void saveAbilityDisabledAreas() {
      YamlConfiguration yaml = new YamlConfiguration();
      List<Map<String, Object>> entries = new ArrayList();

      for(AbilityDisabledArea area : this.abilityDisabledAreas) {
         Map<String, Object> entry = new LinkedHashMap();
         entry.put("owner", area.owner().toString());
         entry.put("world", area.world());
         entry.put("minX", area.minX());
         entry.put("maxX", area.maxX());
         entry.put("minY", area.minY());
         entry.put("maxY", area.maxY());
         entry.put("minZ", area.minZ());
         entry.put("maxZ", area.maxZ());
         entries.add(entry);
      }

      yaml.set("areas", entries);

      try {
         this.disabledAreasFile.getParentFile().mkdirs();
         yaml.save(this.disabledAreasFile);
      } catch (IOException exception) {
         this.plugin.getLogger().warning("Failed to save ability disabled areas: " + exception.getMessage());
      }

   }

   private String escapeJson(String input) {
      return input.replace("\\", "\\\\").replace("\"", "\\\"");
   }

   private Location findSafeEndstoneLocation(World end, int centerX, int centerZ) {
      for(int offset = 0; offset <= 8; ++offset) {
         for(int x = centerX - offset; x <= centerX + offset; ++x) {
            for(int z = centerZ - offset; z <= centerZ + offset; ++z) {
               int highest = end.getHighestBlockYAt(x, z);
               if (highest > end.getMinHeight()) {
                  Location feet = new Location(end, (double)x + (double)0.5F, (double)highest + (double)1.0F, (double)z + (double)0.5F);
                  Material floor = feet.clone().add((double)0.0F, (double)-1.0F, (double)0.0F).getBlock().getType();
                  Material feetType = feet.getBlock().getType();
                  Material headType = feet.clone().add((double)0.0F, (double)1.0F, (double)0.0F).getBlock().getType();
                  if (floor == Material.END_STONE && feetType.isAir() && headType.isAir()) {
                     return feet;
                  }
               }
            }
         }
      }

      return null;
   }

   private Location findSafeNetherLocation(World nether, Location origin, float yaw, float pitch) {
      int centerX = origin.getBlockX() / 8;
      int centerZ = origin.getBlockZ() / 8;
      int preferredY = this.plugin.getConfig().getInt("bloodlines.spartan.hell-dominion.nether-send-preferred-y", 80);

      for(int offset = 0; offset <= 10; ++offset) {
         for(int x = centerX - offset; x <= centerX + offset; ++x) {
            for(int z = centerZ - offset; z <= centerZ + offset; ++z) {
               for(int y = Math.min(nether.getMaxHeight() - 2, preferredY + 20); y >= Math.max(nether.getMinHeight() + 1, preferredY - 20); --y) {
                  Location feet = new Location(nether, (double)x + (double)0.5F, (double)y, (double)z + (double)0.5F, yaw, pitch);
                  Material floor = feet.clone().add((double)0.0F, (double)-1.0F, (double)0.0F).getBlock().getType();
                  Material feetType = feet.getBlock().getType();
                  Material headType = feet.clone().add((double)0.0F, (double)1.0F, (double)0.0F).getBlock().getType();
                  if (floor.isSolid() && floor != Material.LAVA && floor != Material.FIRE && floor != Material.SOUL_FIRE && feetType.isAir() && headType.isAir()) {
                     return feet;
                  }
               }
            }
         }
      }

      return nether.getSpawnLocation().clone().add((double)0.5F, (double)1.0F, (double)0.5F);
   }

   private Location findSafeBlinkDestination(Player player, double maxDistance) {
      Location eye = player.getEyeLocation();
      Vector direction = eye.getDirection().normalize();
      RayTraceResult hit = player.getWorld().rayTraceBlocks(eye, direction, maxDistance, FluidCollisionMode.NEVER, true);
      double reach = hit == null ? maxDistance : Math.max((double)0.0F, hit.getHitPosition().distance(eye.toVector()) - 0.2);

      for(double distance = reach; distance >= (double)0.75F; distance -= (double)0.25F) {
         Location landing = this.findBlinkLanding(eye.clone().add(direction.clone().multiply(distance)));
         if (landing != null) {
            landing.setYaw(player.getLocation().getYaw());
            landing.setPitch(player.getLocation().getPitch());
            return landing;
         }
      }

      return null;
   }

   private Location findBlinkLanding(Location spot) {
      World world = spot.getWorld();
      if (world == null) {
         return null;
      } else {
         int x = spot.getBlockX();
         int z = spot.getBlockZ();
         int y = spot.getBlockY();

         for(int drop = 0; drop <= 8; ++drop) {
            if (y < world.getMinHeight() || y + 1 >= world.getMaxHeight()) {
               return null;
            }

            Block feet = world.getBlockAt(x, y, z);
            Block head = world.getBlockAt(x, y + 1, z);
            if (!this.hasBlinkRoom(feet) || !this.hasBlinkRoom(head)) {
               return null;
            }

            Material below = world.getBlockAt(x, y - 1, z).getType();
            if (below.isSolid()) {
               return below != Material.MAGMA_BLOCK && below != Material.CACTUS ? new Location(world, (double)x + (double)0.5F, (double)y, (double)z + (double)0.5F) : null;
            }

            --y;
         }

         return null;
      }
   }

   private boolean hasBlinkRoom(Block block) {
      Material type = block.getType();
      return block.isPassable() && type != Material.LAVA && type != Material.FIRE && type != Material.SOUL_FIRE;
   }

   private boolean isSafeBlinkLocation(Location location) {
      Block feet = location.getBlock();
      Block head = feet.getRelative(0, 1, 0);
      Block below = feet.getRelative(0, -1, 0);
      return feet.isPassable() && head.isPassable() && below.getType().isSolid();
   }

   private void startAquaEntityCurse(Player caster, LivingEntity target, int level, long totalTicks) {
      int slownessAmplifier = Math.min(this.plugin.getConfig().getInt("bloodlines.aqua.suffocation-curse.slowness-amplifier-at-level-5", 2), level >= 5 ? 2 : Math.max(0, (level - 1) / 2));
      int[] remainingSeconds = new int[]{(int)Math.max(1L, totalTicks / 20L)};
      target.addPotionEffect(new PotionEffect(ServerCompat.effect("SLOWNESS", "SLOW"), (int)totalTicks, slownessAmplifier, true, true, true));
      this.plugin.getServer().getScheduler().runTaskTimer(this.plugin, (task) -> {
         if (target.isValid() && !target.isDead()) {
            if (!target.isInWater()) {
               int var10003 = remainingSeconds[0];
               int var10000 = remainingSeconds[0];
               remainingSeconds[0] = var10003 - 1;
               if (var10000 > 0) {
                  double curseDamage = this.plugin.getConfig().getDouble("bloodlines.aqua.suffocation-curse.damage-per-second", (double)1.0F) + (double)Math.max(0, level - 1) * this.plugin.getConfig().getDouble("bloodlines.aqua.suffocation-curse.damage-per-second-per-level", 0.35);
                  target.damage(curseDamage, caster);
                  ServerCompat.spawnParticle(target.getWorld(), "BUBBLE|WATER_BUBBLE", target.getLocation().add((double)0.0F, (double)1.0F, (double)0.0F), 8, 0.2, 0.35, 0.2, 0.03);
                  return;
               }
            }

            task.cancel();
         } else {
            task.cancel();
         }
      }, 20L, 20L);
   }

   private void removeVoidFlightElytra(Player player) {
      ItemStack chestplate = player.getInventory().getChestplate();
      if (this.plugin.getCustomItems().isVoidFlightElytra(chestplate)) {
         player.getInventory().setChestplate((ItemStack)null);
      }

      ItemStack[] contents = player.getInventory().getContents();

      for(int slot = 0; slot < contents.length; ++slot) {
         if (this.plugin.getCustomItems().isVoidFlightElytra(contents[slot])) {
            player.getInventory().setItem(slot, (ItemStack)null);
         }
      }

   }

   private void restoreChestplateAfterVoidFlight(Player player, ItemStack stored) {
      ItemStack current = player.getInventory().getChestplate();
      boolean currentIsTemporary = this.plugin.getCustomItems().isVoidFlightElytra(current);
      if (!currentIsTemporary && current != null) {
         if (stored != null && !stored.getType().isAir()) {
            Map<Integer, ItemStack> overflow = player.getInventory().addItem(new ItemStack[]{stored});
            overflow.values().forEach((item) -> player.getWorld().dropItemNaturally(player.getLocation(), item));
         }
      } else {
         player.getInventory().setChestplate(stored);
      }
   }

   private List<TemporaryWaterBlock> createTemporaryWaterArea(Location center, double radius) {
      List<TemporaryWaterBlock> changed = new ArrayList();
      World world = center.getWorld();
      if (world == null || world.getEnvironment() == World.Environment.NETHER) {
         return changed;
      } else {
         int blockRadius = Math.max(1, (int)Math.floor(radius));

         for(int x = -blockRadius; x <= blockRadius; ++x) {
            for(int z = -blockRadius; z <= blockRadius; ++z) {
               if (!((double)(x * x + z * z) > radius * radius)) {
                  Block block = center.clone().add((double)x, (double)0.0F, (double)z).getBlock();
                  if (block.getType().isAir() || this.isWashableBySurge(block.getType())) {
                     Block below = block.getRelative(0, -1, 0);
                     if (below.getType().isSolid()) {
                        changed.add(new TemporaryWaterBlock(block.getLocation(), block.getBlockData().clone()));
                        this.temporarySurgeWater.add(BloodlineManager.BlockKey.of(block.getLocation()));
                        Block above = block.getRelative(0, 1, 0);
                        if (block.getBlockData() instanceof org.bukkit.block.data.Bisected && above.getType() == block.getType()) {
                           changed.add(new TemporaryWaterBlock(above.getLocation(), above.getBlockData().clone()));
                           above.setType(Material.AIR, false);
                        }

                        block.setType(Material.WATER, false);
                     }
                  }
               }
            }
         }

         return changed;
      }
   }

   private void restoreTemporaryWater(TidalSurgeState surge) {
      for(TemporaryWaterBlock changed : surge.changedBlocks()) {
         this.temporarySurgeWater.remove(BloodlineManager.BlockKey.of(changed.location()));
         Block block = changed.location().getBlock();
         boolean plant = this.isWashableBySurge(changed.originalData().getMaterial());
         if (block.getType() == Material.WATER || plant && block.getType().isAir()) {
            block.setBlockData(changed.originalData(), !plant);
         }
      }

      this.sweepSurgeWater(surge);
   }

   private boolean isWashableBySurge(Material material) {
      return switch (material.name()) {
         case "GRASS", "SHORT_GRASS", "TALL_GRASS", "FERN", "LARGE_FERN", "DEAD_BUSH", "SHORT_DRY_GRASS", "TALL_DRY_GRASS", "SNOW",
              "DANDELION", "GOLDEN_DANDELION", "POPPY", "BLUE_ORCHID", "ALLIUM", "AZURE_BLUET", "RED_TULIP", "ORANGE_TULIP", "WHITE_TULIP", "PINK_TULIP",
              "OXEYE_DAISY", "CORNFLOWER", "LILY_OF_THE_VALLEY", "WITHER_ROSE", "TORCHFLOWER", "OPEN_EYEBLOSSOM", "CLOSED_EYEBLOSSOM",
              "SUNFLOWER", "LILAC", "ROSE_BUSH", "PEONY",
              "BUSH", "FIREFLY_BUSH", "RED_SHRUB", "BROWN_MUSHROOM", "RED_MUSHROOM", "MANGROVE_PROPAGULE",
              "LEAF_LITTER", "WILDFLOWERS", "PINK_PETALS", "MOSS_CARPET", "PALE_MOSS_CARPET" -> true;
         default -> material.name().endsWith("_SAPLING");
      };
   }

   private Set<BlockKey> snapshotWater(Location center, int radius) {
      Set<BlockKey> existing = new HashSet<BlockKey>();
      World world = center.getWorld();
      if (world != null && world.getEnvironment() != World.Environment.NETHER) {
         int cx = center.getBlockX();
         int cy = center.getBlockY();
         int cz = center.getBlockZ();

         for(int x = -radius; x <= radius; ++x) {
            for(int y = -3; y <= 3; ++y) {
               for(int z = -radius; z <= radius; ++z) {
                  Block block = world.getBlockAt(cx + x, cy + y, cz + z);
                  if (block.getType() == Material.WATER) {
                     existing.add(BloodlineManager.BlockKey.of(block.getLocation()));
                  }
               }
            }
         }
      }

      return existing;
   }

   private void sweepSurgeWater(TidalSurgeState surge) {
      Location center = surge.center();
      World world = center == null ? null : center.getWorld();
      if (world != null && world.getEnvironment() != World.Environment.NETHER) {
         int radius = surge.sweepRadius();
         int cx = center.getBlockX();
         int cy = center.getBlockY();
         int cz = center.getBlockZ();

         for(int x = -radius; x <= radius; ++x) {
            for(int y = -3; y <= 3; ++y) {
               for(int z = -radius; z <= radius; ++z) {
                  Block block = world.getBlockAt(cx + x, cy + y, cz + z);
                  if (block.getType() == Material.WATER) {
                     BlockKey key = BloodlineManager.BlockKey.of(block.getLocation());
                     if (!surge.preexistingWater().contains(key) && !this.temporarySurgeWater.contains(key)) {
                        block.setType(Material.AIR, true);
                     }
                  }
               }
            }
         }
      }
   }

   private void endAquaTidalSurge(Player player, TidalSurgeState surge, boolean teleportBack) {
      this.restoreTemporaryWater(surge);
      if (player != null && teleportBack && surge.teleported() && surge.returnLocation() != null) {
         player.teleport(surge.returnLocation());
      }

   }

   private void endHellDominion(Player player, HellDominionState dominion, boolean teleportBack) {
      this.restoreTemporaryTerrain(new EarthianWorldbreakerState(0L, dominion.center(), (double)0.0F, dominion.changedBlocks()));
      this.protectedHellDomainBlocks.removeAll(dominion.protectedBlocks());
      if (player != null) {
         player.setFireTicks(0);
      }

   }

   private List<TemporaryTerrainBlock> createTemporaryRoughTerrain(Location center, double radius) {
      List<TemporaryTerrainBlock> changed = new ArrayList();
      int blockRadius = Math.max(1, (int)Math.floor(radius));

      for(int x = -blockRadius; x <= blockRadius; ++x) {
         for(int z = -blockRadius; z <= blockRadius; ++z) {
            if (!((double)(x * x + z * z) > radius * radius)) {
               Block block = center.clone().add((double)x, (double)-1.0F, (double)z).getBlock();
               if (block.getType().isSolid()) {
                  Material replacement = (Math.abs(x) + Math.abs(z)) % 2 == 0 ? Material.COARSE_DIRT : Material.COBBLESTONE;
                  changed.add(new TemporaryTerrainBlock(block.getLocation(), block.getState()));
                  block.setType(replacement, false);
               }
            }
         }
      }

      return changed;
   }

   private void restoreTemporaryTerrain(EarthianWorldbreakerState state) {
      for(TemporaryTerrainBlock changed : state.terrain()) {
         changed.originalState().update(true, false);
      }

   }

   private boolean hasHellDomainSpace(Location center, int halfSize, int height) {
      World world = center.getWorld();
      if (world == null) {
         return false;
      } else {
         for(int x = -halfSize; x <= halfSize; ++x) {
            for(int z = -halfSize; z <= halfSize; ++z) {
               for(int y = 0; y <= height; ++y) {
                  Block block = world.getBlockAt(center.getBlockX() + x, center.getBlockY() + y, center.getBlockZ() + z);
                  if (!block.isPassable() && !block.getType().isAir()) {
                     return false;
                  }
               }
            }
         }

         return true;
      }
   }

   private boolean saveDomainTemplate(BloodlineType type, Location first, Location second) {
      World world = first.getWorld();
      if (world != null && second.getWorld() != null && world.getUID().equals(second.getWorld().getUID())) {
         int minX = Math.min(first.getBlockX(), second.getBlockX());
         int maxX = Math.max(first.getBlockX(), second.getBlockX());
         int minY = Math.min(first.getBlockY(), second.getBlockY());
         int maxY = Math.max(first.getBlockY(), second.getBlockY());
         int minZ = Math.min(first.getBlockZ(), second.getBlockZ());
         int maxZ = Math.max(first.getBlockZ(), second.getBlockZ());
         int centerX = (minX + maxX) / 2;
         int centerY = minY;
         int centerZ = (minZ + maxZ) / 2;
         List<Map<String, Object>> blocks = new ArrayList();

         for(int x = minX; x <= maxX; ++x) {
            for(int y = minY; y <= maxY; ++y) {
               for(int z = minZ; z <= maxZ; ++z) {
                  Block block = world.getBlockAt(x, y, z);
                  if (!block.getType().isAir()) {
                     Map<String, Object> entry = new LinkedHashMap();
                     entry.put("dx", x - centerX);
                     entry.put("dy", y - centerY);
                     entry.put("dz", z - centerZ);
                     entry.put("blockData", block.getBlockData().getAsString());
                     blocks.add(entry);
                  }
               }
            }
         }

         if (blocks.isEmpty()) {
            return false;
         } else {
            YamlConfiguration yaml = new YamlConfiguration();
            yaml.set("size.x", maxX - minX + 1);
            yaml.set("size.y", maxY - minY + 1);
            yaml.set("size.z", maxZ - minZ + 1);
            yaml.set("anchor.x", 0);
            yaml.set("anchor.y", 0);
            yaml.set("anchor.z", 0);
            yaml.set("blocks", blocks);

            try {
               this.domainTemplatesDirectory.mkdirs();
               yaml.save(this.domainTemplateFile(type));
               return true;
            } catch (IOException exception) {
               Logger var10000 = this.plugin.getLogger();
               String var10001 = type.key();
               var10000.warning("Failed to save domain template for " + var10001 + ": " + exception.getMessage());
               return false;
            }
         }
      } else {
         return false;
      }
   }

   private File domainTemplateFile(BloodlineType type) {
      return new File(this.domainTemplatesDirectory, type.key() + ".yml");
   }

   private DomainPasteResult pasteDomainTemplate(Location origin, DomainTemplate template) {
      World world = origin.getWorld();
      if (world == null) {
         return null;
      } else {
         List<TemporaryTerrainBlock> changedBlocks = new ArrayList();
         Set<BlockKey> protectedBlocks = ConcurrentHashMap.newKeySet();
         int minX = Integer.MAX_VALUE;
         int maxX = Integer.MIN_VALUE;
         int minY = Integer.MAX_VALUE;
         int maxY = Integer.MIN_VALUE;
         int minZ = Integer.MAX_VALUE;
         int maxZ = Integer.MIN_VALUE;

         for(DomainBlockTemplate block : template.blocks()) {
            int targetX = origin.getBlockX() + block.dx() - template.anchorX();
            int targetY = origin.getBlockY() + block.dy() - template.anchorY();
            int targetZ = origin.getBlockZ() + block.dz() - template.anchorZ();
            Block target = world.getBlockAt(targetX, targetY, targetZ);
            changedBlocks.add(new TemporaryTerrainBlock(target.getLocation(), target.getState()));
            BlockData data = Bukkit.createBlockData(block.blockData());
            target.setBlockData(data, false);
            protectedBlocks.add(BloodlineManager.BlockKey.of(target.getLocation()));
            minX = Math.min(minX, targetX);
            maxX = Math.max(maxX, targetX);
            minY = Math.min(minY, targetY);
            maxY = Math.max(maxY, targetY);
            minZ = Math.min(minZ, targetZ);
            maxZ = Math.max(maxZ, targetZ);
         }

         if (changedBlocks.isEmpty()) {
            return null;
         } else {
            Location center = new Location(world, (double)origin.getBlockX() + (double)0.5F, (double)origin.getBlockY(), (double)origin.getBlockZ() + (double)0.5F);
            int halfSize = Math.max(1, Math.max((maxX - minX) / 2, (maxZ - minZ) / 2));
            return new DomainPasteResult(center, halfSize, minX, maxX, minY, maxY, minZ, maxZ, changedBlocks, protectedBlocks);
         }
      }
   }

   public void setZeroCooldownMode(Player player, boolean enabled) {
      if (enabled) {
         this.zeroCooldownPlayers.add(player.getUniqueId());
         this.showPopup(player, "Zero cooldown mode enabled.", NamedTextColor.LIGHT_PURPLE);
      } else {
         this.zeroCooldownPlayers.remove(player.getUniqueId());
         this.showPopup(player, "Normal cooldowns restored.", NamedTextColor.YELLOW);
      }

      this.pushClientState(player, true);
   }

   public void clearCooldowns(Player player) {
      this.profile(player).cooldowns().clear();
      this.markDirty(player);
      this.showPopup(player, "Cooldowns cleared.", NamedTextColor.GREEN);
      this.pushClientState(player, true);
   }

   public void showPopup(Player player, String message, NamedTextColor color) {
      if (player != null) {
         if (this.hasClientHud(player)) {
            this.sendPayload(player, this.buildPacket("POPUP", "message", message, "color", color.toString()));
         } else {
            player.sendActionBar(Component.text(message, color));
         }

      }
   }

   private ExtraBloodlineHud extraHudFor(BloodlineType type) {
      ExtraBloodlineHud hud = (ExtraBloodlineHud)this.extraHud.get(type);
      if (hud == null) {
         throw new IllegalStateException("Unhandled switch case");
      } else {
         return hud;
      }
   }

   private String extraKey(BloodlineType type, int slot) {
      ExtraBloodlineHud hud = (ExtraBloodlineHud)this.extraHud.get(type);
      return hud == null ? null : hud.key(slot);
   }

   private String extraName(BloodlineType type, int slot) {
      return this.extraHudFor(type).name(slot);
   }

   private String extraTimerLabel(BloodlineType type) {
      return this.extraHudFor(type).timerLabel();
   }

   private long extraTimerRemaining(Player player, BloodlineType type) {
      return this.extraHudFor(type).timerRemaining(player);
   }

   private long extraTimerTotal(Player player, BloodlineType type) {
      return this.extraHudFor(type).timerTotal(player);
   }

   public VerdantAbilities verdant() {
      return this.verdant;
   }

   public SanguineAbilities sanguine() {
      return this.sanguine;
   }

   public ShriekerAbilities shrieker() {
      return this.shrieker;
   }

   public boolean blocksPotionEffect(Player player, PotionEffectType type) {
      BloodlineType active = this.profile(player).activeBloodline();
      return active == BloodlineType.VERDANT && this.verdant.blocksEffect(player, type) || active == BloodlineType.SHRIEKER && this.shrieker.blocksEffect(player, type);
   }

   boolean fxEnabled() {
      return this.plugin.getConfig().getBoolean("client-mod.effects", true);
   }

   public FxService fx() {
      return this.fxService;
   }

   public void handleClientPayload(Player player, String payload) {
      if (player != null && payload != null && !payload.isBlank()) {
         String[] parts = payload.split("\u001f");
         this.debugClientMod(player, "Received payload: " + parts[0]);
         switch (parts[0]) {
            case "HELLO":
               this.markClientHud(player);
               this.sendClientSecret(player);
               break;
            case "CONNECT":
               this.connectClient(player, parts.length > 1 ? parts[1] : "");
               break;
            case "FX_CAPS":
               this.fxService.setCapability(player, parts.length > 1 && parts[1].equals("enabled=true"));
               break;
            case "ABILITY":
               if (!this.usesClientHotkeys(player)) {
                  return;
               }

               if (parts.length < 2) {
                  return;
               }

               switch (parts[1]) {
                  case "PRIMARY":
                     this.triggerPrimary(player);
                     return;
                  case "SECONDARY":
                     this.triggerSecondary(player);
                     return;
                  case "SPECIAL":
                     this.triggerSpecial(player);
                     return;
                  case "FOURTH":
                     this.triggerFourth(player);
                     return;
                  case "FIFTH":
                     this.triggerFifth(player);
                     return;
                  default:
                     return;
               }
            default:
               this.debugClientMod(player, "Ignoring unknown payload: " + parts[0]);
         }

      }
   }

   public void pushClientState(Player player, boolean force) {
      if (player != null && this.usesClientHotkeys(player)) {
         PlayerProfile profile = this.profile(player);
         BloodlineType active = profile.activeBloodline();
         String primaryKey = this.primaryKey(active);
         String secondaryKey = this.secondaryKey(active);
         String specialKey = this.specialKey(active);
         String fourthKey = this.fourthKey(active);
         String fifthKey = this.fifthKey(active);
         long primaryRemaining = this.remainingCooldown(profile, primaryKey);
         long secondaryRemaining = this.remainingCooldown(profile, secondaryKey);
         long specialRemaining = this.remainingCooldown(profile, specialKey);
         long fourthRemaining = this.remainingCooldown(profile, fourthKey);
         long fifthRemaining = this.remainingCooldown(profile, fifthKey);
         this.sendPayload(player, this.buildPacket("SYNC", "bloodline", active.key(), "bloodlineName", active.displayName(), "level", Integer.toString(profile.activeLevel()), "mode", this.plugin.getGameplaySettings().gameplayMode().name(), "worldDisabled", Boolean.toString(this.isBloodlineGameplayDisabled(player)), "zeroCooldown", Boolean.toString(this.zeroCooldownPlayers.contains(player.getUniqueId())), "omniHeld", "false", "primaryName", this.primaryAbilityLabel(active), "secondaryName", this.secondaryAbilityLabel(active), "specialName", this.specialAbilityLabel(active), "fourthName", this.fourthAbilityLabel(active), "fifthName", this.fifthAbilityLabel(active), "primaryIcon", this.iconKey(primaryKey), "secondaryIcon", this.iconKey(secondaryKey), "specialIcon", this.iconKey(specialKey), "fourthIcon", this.iconKey(fourthKey), "fifthIcon", this.iconKey(fifthKey), "primaryRemaining", Long.toString(primaryRemaining), "secondaryRemaining", Long.toString(secondaryRemaining), "specialRemaining", Long.toString(specialRemaining), "fourthRemaining", Long.toString(fourthRemaining), "fifthRemaining", Long.toString(fifthRemaining), "primaryTotal", Long.toString(this.cooldownDurationMillis(profile, primaryKey)), "secondaryTotal", Long.toString(this.cooldownDurationMillis(profile, secondaryKey)), "specialTotal", Long.toString(this.cooldownDurationMillis(profile, specialKey)), "fourthTotal", Long.toString(this.cooldownDurationMillis(profile, fourthKey)), "fifthTotal", Long.toString(this.cooldownDurationMillis(profile, fifthKey)), "secondaryCharges", "0", "timerLabel", this.currentTimerLabel(active), "timerRemaining", Long.toString(this.currentTimerRemaining(player, active)), "timerTotal", Long.toString(this.currentTimerTotal(player, active)), "primaryUnlocked", Boolean.toString(profile.activeLevel() >= 1), "secondaryUnlocked", Boolean.toString(profile.activeLevel() >= 2), "specialUnlocked", Boolean.toString(profile.activeLevel() >= 3), "fourthUnlocked", Boolean.toString(profile.activeLevel() >= 4), "fifthUnlocked", Boolean.toString(profile.activeLevel() >= 5)));
      }
   }

   private void sendClientSecret(Player player) {
      String secret = this.clientSecrets.computeIfAbsent(player.getUniqueId(), (id) -> UUID.randomUUID().toString());
      this.sendPayload(player, this.buildPacket("SECRET", "value", secret));
   }

   private void connectClient(Player player, String answer) {
      String secret = this.clientSecrets.get(player.getUniqueId());
      if (secret != null && answer.equals("secret=" + secret)) {
         this.markClientHotkeys(player);
      } else {
         this.debugClientMod(player, "Rejected connect: secret does not match.");
      }
   }

   private void beginClientHandshake(Player player) {
      if (!this.plugin.getConfig().getBoolean("client-mod.enabled", true)) {
         this.pendingClientHandshake.remove(player.getUniqueId());
      } else {
         if (this.plugin.getConfig().getBoolean("client-mod.required", true)) {
            long timeoutMillis = Math.max(5L, this.plugin.getConfig().getLong("client-mod.timeout-seconds", 15L)) * 1000L;
            this.pendingClientHandshake.put(player.getUniqueId(), System.currentTimeMillis() + timeoutMillis);
            this.debugClientMod(player, "Waiting for required client mod handshake for " + timeoutMillis / 1000L + "s.");
         } else {
            this.pendingClientHandshake.remove(player.getUniqueId());
            this.debugClientMod(player, "Client mod optional; waiting for handshake without kick.");
         }

      }
   }

   private boolean shouldKickForMissingClientMod(Player player, long now) {
      Long deadline = (Long)this.pendingClientHandshake.get(player.getUniqueId());
      if (deadline != null && !this.usesClientHotkeys(player) && now >= deadline) {
         this.pendingClientHandshake.remove(player.getUniqueId());
         this.debugClientMod(player, "Handshake timed out; kicking player because client mod is required.");
         player.kick(Component.text("You have been kicked because you do not have the mod\nDownload Here: https://modrinth.com/plugin/bloodlinesmp", NamedTextColor.RED));
         return true;
      } else {
         return false;
      }
   }

   void sendPayload(Player player, String payload) {
      byte[] content = payload.getBytes(StandardCharsets.UTF_8);
      byte[] packet = new byte[this.varIntLength(content.length) + content.length];
      int index = this.writeVarInt(packet, 0, content.length);
      System.arraycopy(content, 0, packet, index, content.length);
      player.sendPluginMessage(this.plugin, "bloodline:main", packet);
   }

   String buildPacket(String opcode, String... entries) {
      StringBuilder builder = new StringBuilder(opcode);

      for(int index = 0; index < entries.length - 1; index += 2) {
         builder.append('\u001f').append(entries[index]).append('=').append(entries[index + 1].replace("\u001f", " "));
      }

      return builder.toString();
   }

   private void debugClientMod(Player player, String message) {
      if (this.plugin.getConfig().getBoolean("client-mod.debug", false)) {
         String name = player == null ? "unknown" : player.getName();
         this.plugin.getLogger().info("[ClientMod] [" + name + "] " + message);
      }
   }

   private int varIntLength(int value) {
      int length;
      for(length = 1; (value & -128) != 0; ++length) {
         value >>>= 7;
      }

      return length;
   }

   private int writeVarInt(byte[] target, int index, int value) {
      while((value & -128) != 0) {
         target[index++] = (byte)(value & 127 | 128);
         value >>>= 7;
      }

      target[index++] = (byte)value;
      return index;
   }

   private long nextVoidRechargeMillis(PlayerProfile profile) {
      long rechargeMillis = this.plugin.getConfig().getLong("bloodlines.voider.void-send.recharge-hours", 12L) * 60L * 60L * 1000L;
      return Math.max(0L, profile.voidSendLastRechargeAt() + rechargeMillis - System.currentTimeMillis());
   }

   private String primaryAbilityLabel(BloodlineType type) {
      String var10000;
      switch (type) {
         case VOIDER -> var10000 = "Void Blink";
         case UNIVERSAL -> var10000 = "Rift Dash";
         case AQUA -> var10000 = "Water Dash";
         case SPARTAN -> var10000 = "Fireball";
         case EARTHIAN -> var10000 = "Ground Slam";
         case RAIJU -> var10000 = "Lightning Strike";
         case OTZI -> var10000 = "Freeze";
         case HERA -> var10000 = "Updraft";
         case VERDANT, SANGUINE, SHRIEKER -> var10000 = this.extraName(type, 0);
         default -> throw new IllegalStateException("Unhandled switch case");
      }

      return var10000;
   }

   private String secondaryAbilityLabel(BloodlineType type) {
      String var10000;
      switch (type) {
         case VOIDER -> var10000 = "Void Control";
         case UNIVERSAL -> var10000 = "Blood Fusion";
         case AQUA -> var10000 = "Suffocation Curse";
         case SPARTAN -> var10000 = "Flaming Hands";
         case EARTHIAN -> var10000 = "Root Trap";
         case RAIJU -> var10000 = "Dash";
         case OTZI -> var10000 = "Freezing Aura";
         case HERA -> var10000 = "Flight";
         case VERDANT, SANGUINE, SHRIEKER -> var10000 = this.extraName(type, 1);
         default -> throw new IllegalStateException("Unhandled switch case");
      }

      return var10000;
   }

   private String specialAbilityLabel(BloodlineType type) {
      String var10000;
      switch (type) {
         case VOIDER -> var10000 = "Darkened";
         case UNIVERSAL -> var10000 = "Ascension";
         case AQUA -> var10000 = "Tidal Surge";
         case SPARTAN -> var10000 = "Hell Domain";
         case EARTHIAN -> var10000 = "Worldbreaker";
         case RAIJU -> var10000 = "Electric Shock";
         case OTZI -> var10000 = "Slippery Field";
         case HERA -> var10000 = "Dash";
         case VERDANT, SANGUINE, SHRIEKER -> var10000 = this.extraName(type, 2);
         default -> throw new IllegalStateException("Unhandled switch case");
      }

      return var10000;
   }

   private String fourthAbilityLabel(BloodlineType type) {
      String var10000;
      switch (type) {
         case VOIDER -> var10000 = "Enderman Guard";
         case UNIVERSAL -> var10000 = "Locked";
         case AQUA -> var10000 = "Locked";
         case SPARTAN -> var10000 = "Flame Barrier";
         case EARTHIAN -> var10000 = "Obsidian Cage";
         case RAIJU -> var10000 = "Electric Charges";
         case OTZI -> var10000 = "Locked";
         case HERA -> var10000 = "Wind Control";
         case VERDANT, SANGUINE, SHRIEKER -> var10000 = this.extraName(type, 3);
         default -> throw new IllegalStateException("Unhandled switch case");
      }

      return var10000;
   }

   private String fifthAbilityLabel(BloodlineType type) {
      GameplayMode mode = this.plugin.getGameplaySettings().gameplayMode();
      String var10000;
      switch (type) {
         case VOIDER -> var10000 = mode == GameplayMode.PUBLIC ? "Void Collapse" : "Void Domain";
         case UNIVERSAL -> var10000 = "Locked";
         case AQUA -> var10000 = "Locked";
         case SPARTAN -> var10000 = mode == GameplayMode.PUBLIC ? "Inferno Rush" : "Crimson Domain";
         case EARTHIAN -> var10000 = "Consume";
         case RAIJU -> var10000 = "Electro Dash";
         case OTZI -> var10000 = "Locked";
         case HERA -> var10000 = "Gravity Pull";
         case VERDANT, SANGUINE, SHRIEKER -> var10000 = this.extraName(type, 4);
         default -> throw new IllegalStateException("Unhandled switch case");
      }

      return var10000;
   }

   private String currentTimerLabel(BloodlineType active) {
      String var10000;
      switch (active) {
         case VOIDER -> var10000 = "";
         case UNIVERSAL -> var10000 = "Ascension";
         case AQUA -> var10000 = "Tidal Surge";
         case SPARTAN -> var10000 = "Hell Domain";
         case EARTHIAN -> var10000 = "Worldbreaker";
         case RAIJU -> var10000 = "Electro Dash";
         case OTZI -> var10000 = "Slippery Field";
         case HERA -> var10000 = "Flight";
         case VERDANT, SANGUINE, SHRIEKER -> var10000 = this.extraTimerLabel(active);
         default -> throw new IllegalStateException("Unhandled switch case");
      }

      return var10000;
   }

   private long currentTimerRemaining(Player player, BloodlineType active) {
      UUID uuid = player.getUniqueId();
      long now = System.currentTimeMillis();
      long var10000;
      switch (active) {
         case VOIDER:
            var10000 = 0L;
            break;
         case UNIVERSAL:
            var10000 = Math.max(0L, (Long)this.universalAscensionUntil.getOrDefault(uuid, 0L) - now);
            break;
         case AQUA:
            TidalSurgeState tidalState = (TidalSurgeState)this.tidalSurges.get(uuid);
            var10000 = tidalState == null ? 0L : Math.max(0L, tidalState.endsAt() - now);
            break;
         case SPARTAN:
            HellDominionState hellState = (HellDominionState)this.spartanHellDominions.get(uuid);
            var10000 = hellState == null ? 0L : Math.max(0L, hellState.endsAt() - now);
            break;
         case EARTHIAN:
            EarthianWorldbreakerState earthState = (EarthianWorldbreakerState)this.earthianWorldbreakers.get(uuid);
            var10000 = earthState == null ? 0L : Math.max(0L, earthState.endsAt() - now);
            break;
         case RAIJU:
            var10000 = Math.max(0L, (Long)this.raijuElectroDashUntil.getOrDefault(uuid, 0L) - now);
            break;
         case OTZI:
            OtziSlipperyFieldState otziState = (OtziSlipperyFieldState)this.otziSlipperyFields.get(uuid);
            var10000 = otziState == null ? 0L : Math.max(0L, otziState.endsAt() - now);
            break;
         case HERA:
            var10000 = Math.max(0L, (Long)this.heraFlightUntil.getOrDefault(uuid, 0L) - now);
            break;
         case VERDANT:
         case SANGUINE:
         case SHRIEKER:
            var10000 = this.extraTimerRemaining(player, active);
            break;
         default:
            throw new IllegalStateException("Unhandled switch case");
      }

      return var10000;
   }

   private long currentTimerTotal(Player player, BloodlineType active) {
      int level = Math.max(1, this.profile(player).activeLevel());
      long var10000;
      switch (active) {
         case VOIDER -> var10000 = 0L;
         case UNIVERSAL -> var10000 = (10L + (long)Math.max(0, level - 1)) * 1000L;
         case AQUA -> var10000 = (this.plugin.getConfig().getLong("bloodlines.aqua.tidal-surge.duration-seconds", 10L) + (long)Math.max(0, level - 1) * this.plugin.getConfig().getLong("bloodlines.aqua.tidal-surge.duration-seconds-per-level", 1L)) * 1000L;
         case SPARTAN -> var10000 = (this.plugin.getConfig().getLong("bloodlines.spartan.hell-dominion.duration-seconds", 8L) + (long)Math.max(0, level - 1) * this.plugin.getConfig().getLong("bloodlines.spartan.hell-dominion.duration-seconds-per-level", 1L)) * 1000L;
         case EARTHIAN -> var10000 = (this.plugin.getConfig().getLong("bloodlines.earthian.worldbreaker.duration-seconds", 8L) + (long)Math.max(0, level - 1) * this.plugin.getConfig().getLong("bloodlines.earthian.worldbreaker.duration-seconds-per-level", 1L)) * 1000L;
         case RAIJU -> var10000 = this.plugin.getConfig().getLong("bloodlines.raiju.electro-dash.duration-seconds", 12L) * 1000L;
         case OTZI -> var10000 = this.plugin.getConfig().getLong("bloodlines.otzi.slippery-field.duration-seconds", 30L) * 1000L;
         case HERA -> var10000 = this.plugin.getConfig().getLong("bloodlines.hera.flight.duration-seconds", 30L) * 1000L;
         case VERDANT, SANGUINE, SHRIEKER -> var10000 = this.extraTimerTotal(player, active);
         default -> throw new IllegalStateException("Unhandled switch case");
      }

      return var10000;
   }

   private static record GroundSlamState(long armedAt, boolean leftGround, boolean universal, double startY) {
      private GroundSlamState withLeftGround(boolean value) {
         return new GroundSlamState(this.armedAt, value, this.universal, this.startY);
      }
   }

   private static record AquaCurseState(UUID caster, long endsAt, int casterLevel) {
   }

   private static record BloodMaceFreezeState(UUID caster, long endsAt, boolean mobAware) {
   }

   private static record BloodMaceDrainState(UUID targetId, long endsAt) {
   }

   private static record TemporaryWaterBlock(Location location, BlockData originalData) {
   }

   private static record TidalSurgeState(long endsAt, List<TemporaryWaterBlock> changedBlocks, Location returnLocation, boolean teleported, Location center, int sweepRadius, Set<BlockKey> preexistingWater) {
   }

   private static record HeldFireballState(long expiresAt) {
   }

   private static record HellDominionState(long endsAt, String worldName, Location center, int halfSize, int height, List<TemporaryTerrainBlock> changedBlocks, int minX, int maxX, int minY, int maxY, int minZ, int maxZ, Set<BlockKey> protectedBlocks) {
      private boolean contains(Location location) {
         if (location != null && location.getWorld() != null && location.getWorld().getName().equals(this.worldName)) {
            return location.getBlockX() >= this.minX && location.getBlockX() <= this.maxX && location.getBlockY() >= this.minY && location.getBlockY() <= this.maxY && location.getBlockZ() >= this.minZ && location.getBlockZ() <= this.maxZ;
         } else {
            return false;
         }
      }
   }

   private static record TemporaryTerrainBlock(Location location, BlockState originalState) {
   }

   private static record TemporaryBlockState(Location location, BlockState originalState) {
   }

   private static record EarthianWorldbreakerState(long endsAt, Location center, double radius, List<TemporaryTerrainBlock> terrain) {
   }

   private static record DomainSelection(Location first, Location second) {
   }

   private static record RaijuChargeState(int chargesLeft, long nextStrikeAt) {
   }

   private static record OtziFreezeState(UUID caster, long endsAt, Location location) {
   }

   private static record OtziSlipperyFieldState(Location center, double radius, long endsAt, List<TemporaryBlockState> changedBlocks) {
   }

   private static record HeraControlState(UUID caster, long endsAt) {
   }

   private static record HeraDoubleJumpState(int count, long windowStartAt) {
   }

   private static record AbilityDisabledArea(UUID owner, String world, int minX, int maxX, int minY, int maxY, int minZ, int maxZ) {
      private static AbilityDisabledArea from(UUID owner, Location first, Location second) {
         int minX = Math.min(first.getBlockX(), second.getBlockX());
         int maxX = Math.max(first.getBlockX(), second.getBlockX());
         int minY = Math.min(first.getBlockY(), second.getBlockY());
         int maxY = Math.max(first.getBlockY(), second.getBlockY());
         int minZ = Math.min(first.getBlockZ(), second.getBlockZ());
         int maxZ = Math.max(first.getBlockZ(), second.getBlockZ());
         String world = first.getWorld() == null ? "unknown" : first.getWorld().getName();
         return new AbilityDisabledArea(owner, world, minX, maxX, minY, maxY, minZ, maxZ);
      }

      private boolean contains(Location location) {
         if (location != null && location.getWorld() != null && location.getWorld().getName().equals(this.world)) {
            return location.getBlockX() >= this.minX && location.getBlockX() <= this.maxX && location.getBlockY() >= this.minY && location.getBlockY() <= this.maxY && location.getBlockZ() >= this.minZ && location.getBlockZ() <= this.maxZ;
         } else {
            return false;
         }
      }
   }

   private static record DomainTemplate(int sizeX, int sizeY, int sizeZ, int anchorX, int anchorY, int anchorZ, List<DomainBlockTemplate> blocks) {
   }

   private static record DomainBlockTemplate(int dx, int dy, int dz, String blockData) {
   }

   private static record DomainPasteResult(Location center, int halfSize, int minX, int maxX, int minY, int maxY, int minZ, int maxZ, List<TemporaryTerrainBlock> changedBlocks, Set<BlockKey> protectedBlocks) {
   }

   private static record BlockKey(String world, int x, int y, int z) {
      private static BlockKey of(Location location) {
         String worldName = location.getWorld() == null ? "unknown" : location.getWorld().getName();
         return new BlockKey(worldName, location.getBlockX(), location.getBlockY(), location.getBlockZ());
      }
   }
}
