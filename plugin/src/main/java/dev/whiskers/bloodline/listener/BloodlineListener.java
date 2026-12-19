package dev.whiskers.bloodline.listener;

import dev.whiskers.bloodline.BloodlinePlugin;
import dev.whiskers.bloodline.manager.BloodlineManager;
import dev.whiskers.bloodline.model.BloodlineType;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.entity.Entity;
import org.bukkit.entity.HumanEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.block.Block;
import org.bukkit.block.Container;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockFromToEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityChangeBlockEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.event.entity.EntityPotionEffectEvent;
import org.bukkit.event.entity.EntityRegainHealthEvent;
import org.bukkit.event.entity.EntityTargetLivingEntityEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.inventory.CraftItemEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.inventory.PrepareItemCraftEvent;
import org.bukkit.event.player.PlayerBucketEmptyEvent;
import org.bukkit.event.player.PlayerBucketFillEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerItemConsumeEvent;
import org.bukkit.event.player.PlayerItemHeldEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerSwapHandItemsEvent;
import org.bukkit.event.player.PlayerToggleFlightEvent;
import org.bukkit.event.player.PlayerToggleSneakEvent;
import org.bukkit.event.player.PlayerVelocityEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.projectiles.ProjectileSource;

public final class BloodlineListener implements Listener {
   private final BloodlinePlugin plugin;
   private final BloodlineManager manager;

   public BloodlineListener(BloodlinePlugin plugin) {
      this.plugin = plugin;
      this.manager = plugin.getBloodlineManager();
   }

   @EventHandler
   public void onJoin(PlayerJoinEvent event) {
      this.manager.handleJoin(event.getPlayer());
   }

   @EventHandler
   public void onQuit(PlayerQuitEvent event) {
      this.manager.handleQuit(event.getPlayer());
   }

   @EventHandler(
      ignoreCancelled = true
   )
   public void onHeldItemChange(PlayerItemHeldEvent event) {
      Player player = event.getPlayer();
      if (!this.manager.isBloodlineGameplayDisabled(player) && !this.manager.usesClientHotkeys(player) && player.isSneaking()) {
         switch (event.getNewSlot()) {
            case 0:
               event.setCancelled(true);
               this.manager.triggerSpecial(player);
               break;
            case 1:
               event.setCancelled(true);
               this.manager.triggerFourth(player);
               break;
            case 2:
               event.setCancelled(true);
               this.manager.triggerFifth(player);
               break;
            default:
               this.manager.pushClientState(player, false);
         }

      } else {
         this.manager.pushClientState(player, false);
      }
   }

   @EventHandler(
      ignoreCancelled = true
   )
   public void onDropItem(PlayerDropItemEvent event) {
      Player player = event.getPlayer();
      if (!this.manager.isBloodlineGameplayDisabled(player) && !this.manager.usesClientHotkeys(player) && player.isSneaking()) {
         event.setCancelled(true);
         this.manager.triggerPrimary(player);
      }
   }

   @EventHandler(
      ignoreCancelled = true
   )
   public void onInteract(PlayerInteractEvent event) {
      if (event.getHand() == EquipmentSlot.HAND) {
         Player player = event.getPlayer();
         ItemStack item = event.getItem();
         Action action = event.getAction();
         if (!this.manager.isAbilityNullifierTool(item) || event.getClickedBlock() == null || action != Action.LEFT_CLICK_BLOCK && action != Action.RIGHT_CLICK_BLOCK) {
            if (!this.manager.isBloodlineGameplayDisabled(player)) {
               if (this.manager.isOtziFrozen(player) && item != null && item.getType() == Material.ENDER_PEARL) {
                  event.setCancelled(true);
               } else if (this.manager.isDomainWand(item) && event.getClickedBlock() != null) {
                  event.setCancelled(true);
                  if (action == Action.LEFT_CLICK_BLOCK) {
                     this.manager.selectDomainPoint(player, event.getClickedBlock().getLocation(), true);
                  } else if (action == Action.RIGHT_CLICK_BLOCK) {
                     this.manager.selectDomainPoint(player, event.getClickedBlock().getLocation(), false);
                  }

               } else {
                  String itemType = this.plugin.getCustomItems().getItemType(item);
                  if ("universal_core".equals(itemType)) {
                     event.setCancelled(true);
                     this.manager.unlockUniversal(player);
                     if (item != null) {
                        item.setAmount(item.getAmount() - 1);
                     }

                  } else if (item == null || item.getType() != Material.GLASS_BOTTLE || !player.isSneaking() || action != Action.RIGHT_CLICK_AIR && action != Action.RIGHT_CLICK_BLOCK) {
                     if (!player.isSneaking() && (action == Action.LEFT_CLICK_AIR || action == Action.LEFT_CLICK_BLOCK) && this.manager.tryLaunchHeldSpartanFireball(player)) {
                        event.setCancelled(true);
                     }

                  } else {
                     if (this.manager.withdrawBloodlineToBottle(player, item)) {
                        event.setCancelled(true);
                     }

                  }
               }
            }
         } else {
            event.setCancelled(true);
            this.manager.selectAbilityNullifierPoint(player, event.getClickedBlock().getLocation(), item);
         }
      }
   }

   @EventHandler(
      ignoreCancelled = true
   )
   public void onGuardTarget(EntityTargetLivingEntityEvent event) {
      if (event.getTarget() != null && this.manager.isEndermanGuard(event.getEntity()) && !this.manager.guardMayTarget(event.getEntity(), event.getTarget())) {
         event.setCancelled(true);
      }

   }

   @EventHandler(
      ignoreCancelled = true
   )
   public void onGuardChangeBlock(EntityChangeBlockEvent event) {
      if (this.manager.isEndermanGuard(event.getEntity())) {
         event.setCancelled(true);
      }

   }

   @EventHandler(
      priority = EventPriority.LOW,
      ignoreCancelled = true
   )
   public void onGuardFriendlyFire(EntityDamageByEntityEvent event) {
      if (this.manager.isEndermanGuard(event.getEntity()) && event.getDamager() instanceof Player && ((Player)event.getDamager()).getUniqueId().equals(this.manager.endermanGuardOwner(event.getEntity()))) {
         event.setCancelled(true);
      }

   }

   @EventHandler
   public void onGuardDeath(EntityDeathEvent event) {
      if (this.manager.isEndermanGuard(event.getEntity())) {
         event.getDrops().clear();
         event.setDroppedExp(0);
         this.manager.forgetEndermanGuard(event.getEntity());
      }

   }

   @EventHandler(
      ignoreCancelled = true
   )
   public void onMove(PlayerMoveEvent event) {
      if (this.manager.isBloodMaceFrozen(event.getPlayer()) && event.getTo() != null && event.getFrom().distanceSquared(event.getTo()) > 1.0E-4) {
         event.setTo(event.getFrom());
      } else {
         this.manager.handleMove(event.getPlayer(), event.getFrom(), event.getTo());
      }
   }

   @EventHandler(
      ignoreCancelled = true
   )
   public void onToggleFlight(PlayerToggleFlightEvent event) {
      Player player = event.getPlayer();
      if (!this.manager.isBloodlineGameplayDisabled(player)) {
         if (this.plugin.getBloodlineManager().profile(player).activeBloodline() == BloodlineType.HERA && !this.manager.hasActiveHeraFlight(player) && !player.isFlying() && player.getGameMode() != GameMode.CREATIVE && player.getGameMode() != GameMode.SPECTATOR) {
            event.setCancelled(true);
            this.manager.handleHeraDoubleJump(player);
         }

      }
   }

   @EventHandler(
      ignoreCancelled = true
   )
   public void onToggleSneak(PlayerToggleSneakEvent event) {
      this.manager.handleSneakToggle(event.getPlayer());
   }

   @EventHandler(
      ignoreCancelled = true
   )
   public void onInteractEntity(PlayerInteractEntityEvent event) {
   }

   @EventHandler(
      ignoreCancelled = true
   )
   public void onSwapHands(PlayerSwapHandItemsEvent event) {
      Player player = event.getPlayer();
      if (!this.manager.isBloodlineGameplayDisabled(player)) {
         if (player.isSneaking() && !this.manager.usesClientHotkeys(player)) {
            event.setCancelled(true);
            this.manager.triggerSecondary(player);
         }
      }
   }

   @EventHandler(
      ignoreCancelled = true
   )
   public void onDamage(EntityDamageByEntityEvent event) {
      Player attacker = this.resolveAttacker(event);
      this.manager.amplifyBloodMaceFrozenDamage(event);
      if (attacker != null && this.manager.isOtziFrozen(attacker)) {
         event.setCancelled(true);
      } else if (attacker == null || !this.manager.isBloodlineGameplayDisabled(attacker)) {
         if (this.plugin.getGracePeriodManager().isGraceActive() && attacker != null && event.getEntity() instanceof Player) {
            event.setCancelled(true);
            this.manager.showPopup(attacker, "PvP is disabled during grace period.", NamedTextColor.RED);
         } else {
            Entity var4 = event.getEntity();
            if (var4 instanceof Player) {
               Player damagedPlayer = (Player)var4;
               this.manager.handleDamageTaken(damagedPlayer, event.getDamage(), event);
            }

            if (attacker != null) {
               this.manager.handleMeleeHit(attacker, event.getEntity());
               BloodlineType attackerBloodline = this.manager.profile(attacker).activeBloodline();
               if (attackerBloodline == BloodlineType.SANGUINE) {
                  this.manager.sanguine().onDealDamage(attacker, event);
               } else if (attackerBloodline == BloodlineType.SHRIEKER) {
                  this.manager.shrieker().onDealDamage(attacker, event);
               }
            }

         }
      }
   }

   @EventHandler(
      ignoreCancelled = true,
      priority = EventPriority.HIGH
   )
   public void onGenericDamage(EntityDamageEvent event) {
      this.manager.amplifyBloodMaceFrozenDamage(event);
      Entity var3 = event.getEntity();
      if (var3 instanceof Player player) {
         this.manager.handleDamageTaken(player, event.getDamage(), event);
      }

   }

   @EventHandler(
      ignoreCancelled = true
   )
   public void onEntityExplode(EntityExplodeEvent event) {
      if (event.getEntity().getScoreboardTags().contains("bloodline_worldbreaker_tnt")) {
         event.blockList().clear();
      }

   }

   @EventHandler(
      ignoreCancelled = true
   )
   public void onVelocity(PlayerVelocityEvent event) {
      this.manager.handleVelocity(event.getPlayer());
   }

   @EventHandler
   public void onDeath(PlayerDeathEvent event) {
      this.manager.handleDeath(event.getPlayer(), event.getPlayer().getKiller(), event, this.wasKilledByOmniBlade(event.getPlayer()));
   }

   @EventHandler(
      ignoreCancelled = true
   )
   public void onEntityDeath(EntityDeathEvent event) {
      if (!(event.getEntity() instanceof Player) && event.getEntity().getKiller() != null && this.manager.canDropBlood()) {
         if (Math.random() < this.plugin.getConfig().getDouble("drops.mob-blood-drop-chance", 0.025)) {
            event.getDrops().add(this.plugin.getCustomItems().createBloodDrop());
         }

      }
   }

   @EventHandler(
      ignoreCancelled = true
   )
   public void onConsume(PlayerItemConsumeEvent event) {
      if (this.manager.isBloodMaceFrozen(event.getPlayer())) {
         event.setCancelled(true);
      } else {
         ItemStack item = event.getItem();
         String itemType = this.plugin.getCustomItems().getItemType(item);
         boolean trait = "trait_potion".equals(itemType);
         boolean upgrade = "upgrade_potion".equals(itemType);
         if (trait || upgrade) {
            if (this.manager.isBloodlineGameplayDisabled(event.getPlayer())) {
               this.manager.denyIfGameplayDisabled(event.getPlayer());
               event.setCancelled(true);
            } else if (trait) {
               BloodlineType bloodline = this.plugin.getCustomItems().getBloodline(item);
               if (bloodline != null && !this.manager.applyTraitPotion(event.getPlayer(), bloodline, this.plugin.getCustomItems().getStoredLevel(item))) {
                  event.setCancelled(true);
               }
            } else if (!this.manager.applyUpgradePotion(event.getPlayer())) {
               event.setCancelled(true);
            }
         }

      }
   }

   @EventHandler(
      ignoreCancelled = true
   )
   public void onInventoryClick(InventoryClickEvent event) {
      HumanEntity var3 = event.getWhoClicked();
      if (var3 instanceof Player player) {
         String var10 = PlainTextComponentSerializer.plainText().serialize(event.getView().title());
         boolean adminMenu = this.plugin.getAdminPanelGui().isListTitle(var10) || this.plugin.getAdminPanelGui().isEditTitle(var10) || this.plugin.getAdminPanelGui().isDebugTitle(var10);
         boolean testMenu = this.plugin.getTestItemsGui().isTitle(var10);
         boolean bloodlineMenu = var10.equals("Bloodline SMP");
         if (adminMenu || testMenu || bloodlineMenu) {
            event.setCancelled(true);
            Inventory clickedInventory = event.getClickedInventory();
            if (clickedInventory != null && clickedInventory == event.getView().getTopInventory()) {
               if (adminMenu) {
                  this.plugin.getAdminPanelGui().handleClick(player, clickedInventory, event.getSlot());
               } else if (testMenu) {
                  this.plugin.getTestItemsGui().handleClick(player, event.getSlot());
               } else if (!this.manager.isBloodlineGameplayDisabled(player)) {
                  ItemStack current = event.getCurrentItem();
                  if (current != null && current.getType() != Material.AIR) {
                     BloodlineType var10000;
                     switch (current.getType()) {
                        case HEART_OF_THE_SEA -> var10000 = BloodlineType.AQUA;
                        case NETHERITE_SWORD -> var10000 = BloodlineType.SPARTAN;
                        case MOSS_BLOCK -> var10000 = BloodlineType.EARTHIAN;
                        case LIGHTNING_ROD -> var10000 = BloodlineType.RAIJU;
                        case BLUE_ICE -> var10000 = BloodlineType.OTZI;
                        case FEATHER -> var10000 = BloodlineType.HERA;
                        case FLOWERING_AZALEA -> var10000 = BloodlineType.VERDANT;
                        case REDSTONE_BLOCK -> var10000 = BloodlineType.SANGUINE;
                        case ENDER_EYE -> var10000 = BloodlineType.VOIDER;
                        case NETHER_STAR -> var10000 = BloodlineType.UNIVERSAL;
                        default -> var10000 = null;
                     }

                     if (var10000 == null && current.getType() == BloodlineType.SHRIEKER.icon()) {
                        var10000 = BloodlineType.SHRIEKER;
                     }

                     BloodlineType type = var10000;
                     if (type != null) {
                        this.manager.switchActiveBloodline(player, type);
                        this.plugin.getBloodlineGui().open(player);
                     }

                  }
               }
            }
         }
      }
   }

   @EventHandler(
      ignoreCancelled = true
   )
   public void onInventoryDrag(InventoryDragEvent event) {
      String title = PlainTextComponentSerializer.plainText().serialize(event.getView().title());
      if (this.plugin.getAdminPanelGui().isListTitle(title) || this.plugin.getAdminPanelGui().isEditTitle(title) || this.plugin.getAdminPanelGui().isDebugTitle(title) || this.plugin.getTestItemsGui().isTitle(title) || title.equals("Bloodline SMP")) {
         event.setCancelled(true);
      }

   }

   @EventHandler
   public void onPrepareCraft(PrepareItemCraftEvent event) {
      HumanEntity var3 = event.getView().getPlayer();
      if (var3 instanceof Player player) {
         if (this.manager.isBloodlineGameplayDisabled(player)) {
            event.getInventory().setResult((ItemStack)null);
            return;
         }
      }

      ItemStack result = this.manager.resolveCustomCraftResult(event.getInventory().getMatrix());
      if (result != null) {
         event.getInventory().setResult(result);
      } else {
         if (this.isBloodlineCraft(event.getInventory().getResult(), event.getInventory().getMatrix())) {
            event.getInventory().setResult((ItemStack)null);
         }

      }
   }

   @EventHandler(
      ignoreCancelled = true
   )
   public void onCraft(CraftItemEvent event) {
      ItemStack expected = this.manager.resolveCustomCraftResult(event.getInventory().getMatrix());
      ItemStack current = event.getCurrentItem();
      if (current != null && this.plugin.getCustomItems().getItemType(current) != null && (expected == null || !this.sameCustomItem(current, expected))) {
         event.setCancelled(true);
      } else if (expected != null) {
         boolean mace = this.plugin.getCustomItems().isBloodMace(expected);
         if (mace || this.plugin.getCustomItems().isOmniBlade(expected)) {
            if (event.isShiftClick()) {
               event.setCancelled(true);
            } else if (mace) {
               if (event.getWhoClicked() instanceof Player crafter) {
                  ItemStack numbered = this.manager.finalizeBloodMaceCraft(crafter);
                  if (numbered == null) {
                     event.setCancelled(true);
                  } else {
                     event.setCurrentItem(numbered);
                  }
               } else {
                  event.setCancelled(true);
               }
            }
         }
      }

   }

   @SuppressWarnings("unchecked")
   public void registerCrafterGuard() {
      try {
         Class<? extends Event> eventClass = (Class<? extends Event>)Class.forName("org.bukkit.event.block.CrafterCraftEvent");
         this.plugin.getServer().getPluginManager().registerEvent(eventClass, this, EventPriority.NORMAL, (listener, event) -> this.guardCrafterCraft(event), this.plugin, true);
      } catch (ClassNotFoundException | ClassCastException ignored) {
      }

   }

   private void guardCrafterCraft(Event event) {
      try {
         ItemStack result = (ItemStack)event.getClass().getMethod("getResult").invoke(event);
         if (result != null && this.plugin.getCustomItems().getItemType(result) != null) {
            Block block = (Block)event.getClass().getMethod("getBlock").invoke(event);
            boolean allowed = false;
            if (block.getState() instanceof Container container) {
               ItemStack expected = this.manager.resolveCustomCraftResult(container.getInventory().getContents());
               allowed = expected != null && this.sameCustomItem(result, expected);
            }

            if (!allowed && event instanceof Cancellable cancellable) {
               cancellable.setCancelled(true);
            }
         }
      } catch (ReflectiveOperationException exception) {
         this.plugin.getLogger().warning("Could not check a Crafter result: " + exception);
      }
   }

   @EventHandler(
      ignoreCancelled = true
   )
   public void onBlockBreak(BlockBreakEvent event) {
      if (this.manager.isOtziFrozen(event.getPlayer())) {
         event.setCancelled(true);
      } else {
         if (this.manager.isProtectedBloodlineBlock(event.getBlock())) {
            event.setCancelled(true);
         }

      }
   }

   @EventHandler(
      ignoreCancelled = true
   )
   public void onBlockPlace(BlockPlaceEvent event) {
      if (this.manager.isBloodMaceFrozen(event.getPlayer())) {
         event.setCancelled(true);
      } else if (this.manager.isOtziFrozen(event.getPlayer())) {
         event.setCancelled(true);
      } else {
         if (this.manager.isInsideProtectedHellDomain(event.getBlock().getLocation())) {
            event.setCancelled(true);
         }

      }
   }

   @EventHandler(
      ignoreCancelled = true
   )
   public void onBucketEmpty(PlayerBucketEmptyEvent event) {
      if (this.manager.isInsideProtectedHellDomain(event.getBlock().getLocation())) {
         event.setCancelled(true);
      }

   }

   @EventHandler(
      ignoreCancelled = true
   )
   public void onBucketFill(PlayerBucketFillEvent event) {
      if (this.manager.isInsideProtectedHellDomain(event.getBlock().getLocation()) || this.manager.isTemporarySurgeWater(event.getBlock().getLocation())) {
         event.setCancelled(true);
      }

   }

   @EventHandler(
      ignoreCancelled = true
   )
   public void onPotionEffect(EntityPotionEffectEvent event) {
      if (event.getEntity() instanceof Player player && event.getNewEffect() != null && !this.manager.isBloodlineGameplayDisabled(player) && this.manager.blocksPotionEffect(player, event.getNewEffect().getType())) {
         event.setCancelled(true);
      }
   }

   @EventHandler(
      ignoreCancelled = true
   )
   public void onRegainHealth(EntityRegainHealthEvent event) {
      if (this.manager.sanguine().blocksRegeneration(event.getEntity())) {
         event.setCancelled(true);
      }
   }

   @EventHandler(
      ignoreCancelled = true
   )
   public void onFluidFlow(BlockFromToEvent event) {
      if (this.manager.isInsideProtectedHellDomain(event.getBlock().getLocation()) || this.manager.isInsideProtectedHellDomain(event.getToBlock().getLocation())) {
         event.setCancelled(true);
      } else if (this.manager.isTemporarySurgeWater(event.getBlock().getLocation())) {
         event.setCancelled(true);
      }

   }

   private boolean sameCustomItem(ItemStack left, ItemStack right) {
      String leftType = this.plugin.getCustomItems().getItemType(left);
      String rightType = this.plugin.getCustomItems().getItemType(right);
      if (leftType != null && rightType != null && leftType.equals(rightType)) {
         return this.plugin.getCustomItems().getBloodline(left) == this.plugin.getCustomItems().getBloodline(right) && this.plugin.getCustomItems().getStoredLevel(left) == this.plugin.getCustomItems().getStoredLevel(right);
      } else {
         return false;
      }
   }

   private boolean isBloodlineCraft(ItemStack currentResult, ItemStack[] matrix) {
      if (this.plugin.getCustomItems().getItemType(currentResult) != null) {
         return true;
      } else if (matrix == null) {
         return false;
      } else {
         for(ItemStack ingredient : matrix) {
            if (this.plugin.getCustomItems().getItemType(ingredient) != null) {
               return true;
            }
         }

         return false;
      }
   }

   private Player resolveAttacker(EntityDamageByEntityEvent event) {
      Entity var3 = event.getDamager();
      if (var3 instanceof Player player) {
         return player;
      } else {
         Entity var4 = event.getDamager();
         if (var4 instanceof Projectile projectile) {
            ProjectileSource var7 = projectile.getShooter();
            if (var7 instanceof Player player) {
               return player;
            }
         }

         return null;
      }
   }

   private boolean wasKilledByOmniBlade(Player victim) {
      EntityDamageEvent var3 = victim.getLastDamageCause();
      if (var3 instanceof EntityDamageByEntityEvent damageEvent) {
         this.resolveAttacker(damageEvent);
         return false;
      } else {
         return false;
      }
   }
}
