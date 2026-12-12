package dev.whiskers.bloodline.gui;

import dev.whiskers.bloodline.util.ServerCompat;
import dev.whiskers.bloodline.BloodlinePlugin;
import dev.whiskers.bloodline.data.PlayerDataManager;
import dev.whiskers.bloodline.model.BloodlineType;
import dev.whiskers.bloodline.model.PlayerProfile;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;

public final class AdminPanelGui {
   public static final String LIST_TITLE = "Bloodline Admin";
   public static final String EDIT_TITLE = "Edit Bloodline";
   public static final String DEBUG_TITLE = "Debug Bloodline";
   private static final int PAGE_SIZE = 45;
   private final BloodlinePlugin plugin;
   private final Map<UUID, Integer> pages = new ConcurrentHashMap();
   private final Map<UUID, EditSession> sessions = new ConcurrentHashMap();

   public AdminPanelGui(BloodlinePlugin plugin) {
      this.plugin = plugin;
   }

   public boolean canAccess(Player player) {
      if (!this.plugin.getConfig().getBoolean("admin-panel.enabled", true)) {
         return false;
      } else {
         List<String> allowed = this.plugin.getConfig().getStringList("admin-panel.allowed-usernames");
         return allowed.stream().anyMatch((name) -> name.equalsIgnoreCase(player.getName()));
      }
   }

   public void openList(Player player) {
      int page = Math.max(0, (Integer)this.pages.getOrDefault(player.getUniqueId(), 0));
      List<PlayerDataManager.KnownPlayerRecord> knownPlayers = this.sortedKnownPlayers();
      int maxPage = Math.max(0, (knownPlayers.size() - 1) / 45);
      page = Math.min(page, maxPage);
      this.pages.put(player.getUniqueId(), page);
      Inventory inventory = Bukkit.createInventory(player, 54, Component.text("Bloodline Admin", NamedTextColor.DARK_RED));
      int start = page * 45;

      for(int slot = 0; slot < 45 && start + slot < knownPlayers.size(); ++slot) {
         inventory.setItem(slot, this.createPlayerHead((PlayerDataManager.KnownPlayerRecord)knownPlayers.get(start + slot)));
      }

      inventory.setItem(45, this.createControl(Material.ARROW, NamedTextColor.YELLOW, "Previous Page", page > 0 ? "Go to the previous page" : "No previous page"));
      inventory.setItem(47, this.createControl(Material.COMPASS, NamedTextColor.GREEN, "Refresh", "Reload the player list"));
      inventory.setItem(49, this.createControl(Material.BOOK, NamedTextColor.GOLD, "Player List", "Page " + (page + 1) + "/" + (maxPage + 1)));
      inventory.setItem(51, this.createControl(Material.BARRIER, NamedTextColor.RED, "Close", "Close the admin panel"));
      inventory.setItem(53, this.createControl(Material.ARROW, NamedTextColor.YELLOW, "Next Page", page < maxPage ? "Go to the next page" : "No next page"));
      this.fillEmpty(inventory);
      player.openInventory(inventory);
   }

   public void openEditor(Player player, UUID targetUuid) {
      PlayerProfile profile = this.plugin.getPlayerDataManager().getOrCreate(targetUuid);
      OfflinePlayer target = Bukkit.getOfflinePlayer(targetUuid);
      EditSession session = new EditSession(targetUuid, this.displayName(target, targetUuid), profile.activeBloodline(), Math.max(1, profile.activeLevel()));
      this.sessions.put(player.getUniqueId(), session);
      this.openEditor(player, session);
   }

   public boolean handleClick(Player player, Inventory inventory, int slot) {
      if (inventory == null) {
         return true;
      } else if (inventory.getSize() == 54) {
         return this.handleListClick(player, slot);
      } else if (inventory.getSize() == 45) {
         String title = PlainTextComponentSerializer.plainText().serialize(player.getOpenInventory().title());
         return this.isDebugTitle(title) ? this.handleDebugClick(player, slot) : this.handleEditorClick(player, slot);
      } else {
         return false;
      }
   }

   public boolean isListTitle(String title) {
      return "Bloodline Admin".equals(title);
   }

   public boolean isEditTitle(String title) {
      return title.startsWith("Edit Bloodline");
   }

   public boolean isDebugTitle(String title) {
      return title.startsWith("Debug Bloodline");
   }

   private boolean handleListClick(Player player, int slot) {
      List<PlayerDataManager.KnownPlayerRecord> knownPlayers = this.sortedKnownPlayers();
      int page = (Integer)this.pages.getOrDefault(player.getUniqueId(), 0);
      int maxPage = Math.max(0, (knownPlayers.size() - 1) / 45);
      if (slot == 45 && page > 0) {
         this.pages.put(player.getUniqueId(), page - 1);
         this.openList(player);
         return true;
      } else if (slot == 47) {
         this.openList(player);
         return true;
      } else if (slot == 51) {
         this.sessions.remove(player.getUniqueId());
         player.closeInventory();
         return true;
      } else if (slot == 53 && page < maxPage) {
         this.pages.put(player.getUniqueId(), page + 1);
         this.openList(player);
         return true;
      } else if (slot >= 0 && slot < 45) {
         int index = page * 45 + slot;
         if (index >= knownPlayers.size()) {
            return true;
         } else {
            this.openEditor(player, ((PlayerDataManager.KnownPlayerRecord)knownPlayers.get(index)).uuid());
            return true;
         }
      } else {
         return true;
      }
   }

   private boolean handleEditorClick(Player player, int slot) {
      EditSession session = (EditSession)this.sessions.get(player.getUniqueId());
      if (session == null) {
         this.openList(player);
         return true;
      } else {
         switch (slot) {
            case 9:
               this.selectBloodline(session, BloodlineType.AQUA);
               break;
            case 10:
               this.selectBloodline(session, BloodlineType.SPARTAN);
               break;
            case 11:
               this.selectBloodline(session, BloodlineType.EARTHIAN);
               break;
            case 12:
               this.selectBloodline(session, BloodlineType.RAIJU);
               break;
            case 13:
               this.selectBloodline(session, BloodlineType.OTZI);
               break;
            case 14:
               this.selectBloodline(session, BloodlineType.HERA);
               break;
            case 15:
               this.selectBloodline(session, BloodlineType.VOIDER);
               break;
            case 16:
               this.selectBloodline(session, BloodlineType.UNIVERSAL);
               break;
            case 27:
               this.selectBloodline(session, BloodlineType.VERDANT);
               break;
            case 28:
               this.selectBloodline(session, BloodlineType.SANGUINE);
               break;
            case 29:
               this.selectBloodline(session, BloodlineType.SHRIEKER);
               break;
            case 17:
               this.selectBloodline(session, BloodlineType.randomBase());
               break;
            case 18:
               this.openDebug(player, session);
               return true;
            case 19:
            case 21:
            case 23:
            case 25:
            case 30:
            case 32:
            default:
               break;
            case 20:
               session.setLevel(Math.max(1, session.level() - 1));
               break;
            case 22:
               session.setLevel(1);
               break;
            case 24:
               session.setLevel(Math.min(5, session.level() + 1));
               break;
            case 26:
               session.setLevel(5);
               break;
            case 31:
               this.plugin.getBloodlineManager().adminSetBloodline(session.targetUuid(), session.bloodline(), session.level());
               this.sessions.remove(player.getUniqueId());
               String var10001 = session.targetName();
               player.sendMessage("Saved " + var10001 + " as " + session.bloodline().displayName() + " level " + session.level() + ".");
               this.openList(player);
               return true;
            case 33:
               this.sessions.remove(player.getUniqueId());
               this.openList(player);
               return true;
         }

         this.openEditor(player, session);
         return true;
      }
   }

   private void selectBloodline(EditSession session, BloodlineType type) {
      session.setBloodline(type);
      PlayerProfile profile = this.plugin.getPlayerDataManager().getOrCreate(session.targetUuid());
      session.setLevel(Math.max(1, profile.level(type)));
   }

   private boolean handleDebugClick(Player player, int slot) {
      EditSession session = (EditSession)this.sessions.get(player.getUniqueId());
      if (session == null) {
         this.openList(player);
         return true;
      } else {
         switch (slot) {
            case 20:
               this.runDebugAction(player, session, (target) -> this.plugin.getBloodlineManager().setZeroCooldownMode(target, true), "Zero cooldown enabled");
               break;
            case 21:
               this.runDebugAction(player, session, (target) -> this.plugin.getBloodlineManager().setZeroCooldownMode(target, false), "Normal cooldowns restored");
               break;
            case 22:
               this.runDebugAction(player, session, (target) -> this.plugin.getBloodlineManager().clearCooldowns(target), "Cooldowns cleared");
               break;
            case 23:
               this.runDebugAction(player, session, (target) -> this.plugin.getBloodlineManager().pushClientState(target, true), "Client state pushed");
               break;
            case 24:
               this.runDebugAction(player, session, (target) -> this.plugin.getBloodlineManager().rerollInitialBloodline(target, false), "Bloodline rerolled");
               break;
            case 40:
               this.openEditor(player, session);
               return true;
         }

         this.openDebug(player, session);
         return true;
      }
   }

   private void runDebugAction(Player player, EditSession session, Consumer<Player> action, String successMessage) {
      Player target = Bukkit.getPlayer(session.targetUuid());
      if (target == null) {
         player.sendMessage(session.targetName() + " is not online, so this action was skipped.");
      } else {
         action.accept(target);
         player.sendMessage(successMessage + " for " + session.targetName() + ".");
      }
   }

   private void openEditor(Player player, EditSession session) {
      Inventory inventory = Bukkit.createInventory(player, 45, Component.text("Edit Bloodline - " + session.targetName(), NamedTextColor.DARK_RED));
      inventory.setItem(4, this.createSummary(session));
      inventory.setItem(9, this.createBloodlineChoice(BloodlineType.AQUA, session));
      inventory.setItem(10, this.createBloodlineChoice(BloodlineType.SPARTAN, session));
      inventory.setItem(11, this.createBloodlineChoice(BloodlineType.EARTHIAN, session));
      inventory.setItem(12, this.createBloodlineChoice(BloodlineType.RAIJU, session));
      inventory.setItem(13, this.createBloodlineChoice(BloodlineType.OTZI, session));
      inventory.setItem(14, this.createBloodlineChoice(BloodlineType.HERA, session));
      inventory.setItem(15, this.createBloodlineChoice(BloodlineType.VOIDER, session));
      inventory.setItem(16, this.createBloodlineChoice(BloodlineType.UNIVERSAL, session));
      inventory.setItem(27, this.createBloodlineChoice(BloodlineType.VERDANT, session));
      inventory.setItem(28, this.createBloodlineChoice(BloodlineType.SANGUINE, session));
      inventory.setItem(29, this.createBloodlineChoice(BloodlineType.SHRIEKER, session));
      inventory.setItem(17, this.createControl(Material.AMETHYST_SHARD, NamedTextColor.LIGHT_PURPLE, "Random Base", "Pick a random base bloodline"));
      inventory.setItem(18, this.createControl(Material.REDSTONE, NamedTextColor.LIGHT_PURPLE, "Debug", "Open debug actions"));
      inventory.setItem(20, this.createControl(Material.RED_STAINED_GLASS_PANE, NamedTextColor.RED, "Level -1", "Decrease level"));
      inventory.setItem(22, this.createLevelDisplay(session));
      inventory.setItem(24, this.createControl(Material.LIME_STAINED_GLASS_PANE, NamedTextColor.GREEN, "Level +1", "Increase level"));
      inventory.setItem(26, this.createControl(ServerCompat.SET_MAX_ICON, NamedTextColor.GOLD, "Set Max", "Set level to 5"));
      inventory.setItem(31, this.createControl(Material.EMERALD_BLOCK, NamedTextColor.GREEN, "Save", "Apply these edits"));
      inventory.setItem(33, this.createControl(Material.BARRIER, NamedTextColor.RED, "Cancel", "Discard these edits"));
      this.fillEmpty(inventory);
      player.openInventory(inventory);
   }

   private void openDebug(Player player, EditSession session) {
      Inventory inventory = Bukkit.createInventory(player, 45, Component.text("Debug Bloodline - " + session.targetName(), NamedTextColor.DARK_RED));
      inventory.setItem(4, this.createSummary(session));
      inventory.setItem(20, this.createControl(Material.CLOCK, NamedTextColor.LIGHT_PURPLE, "Zero Cooldown", "Enable zero cooldown mode"));
      inventory.setItem(21, this.createControl(Material.BARRIER, NamedTextColor.YELLOW, "Restore Cooldowns", "Disable zero cooldown mode"));
      inventory.setItem(22, this.createControl(Material.MILK_BUCKET, NamedTextColor.AQUA, "Clear Cooldowns", "Clear all active cooldowns"));
      inventory.setItem(23, this.createControl(Material.ENDER_EYE, NamedTextColor.GREEN, "Force Sync", "Resend HUD state to the client"));
      inventory.setItem(24, this.createControl(Material.AMETHYST_CLUSTER, NamedTextColor.GOLD, "Reroll", "Reroll this player's bloodline"));
      inventory.setItem(40, this.createControl(Material.ARROW, NamedTextColor.RED, "Back", "Return to the editor"));
      this.fillEmpty(inventory);
      player.openInventory(inventory);
   }

   private ItemStack createPlayerHead(PlayerDataManager.KnownPlayerRecord knownPlayer) {
      ItemStack head = new ItemStack(Material.PLAYER_HEAD);
      SkullMeta meta = (SkullMeta)head.getItemMeta();
      OfflinePlayer offlinePlayer = Bukkit.getOfflinePlayer(knownPlayer.uuid());
      meta.setOwningPlayer(offlinePlayer);
      meta.displayName(Component.text(knownPlayer.name(), offlinePlayer.isOnline() ? NamedTextColor.GREEN : NamedTextColor.GRAY));
      PlayerProfile profile = this.plugin.getPlayerDataManager().getOrCreate(knownPlayer.uuid());
      List<Component> lore = new ArrayList();
      lore.add(Component.text(offlinePlayer.isOnline() ? "Online" : "Offline", offlinePlayer.isOnline() ? NamedTextColor.GREEN : NamedTextColor.RED));
      lore.add(Component.text("Bloodline: " + profile.activeBloodline().displayName(), profile.activeBloodline().color()));
      lore.add(Component.text("Level: " + profile.activeLevel(), NamedTextColor.YELLOW));
      lore.add(Component.text("Click to edit", NamedTextColor.GRAY));
      ServerCompat.lore(meta, lore);
      head.setItemMeta(meta);
      return head;
   }

   private ItemStack createSummary(EditSession session) {
      ItemStack item = new ItemStack(Material.WRITABLE_BOOK);
      ItemMeta meta = item.getItemMeta();
      meta.displayName(Component.text(session.targetName(), NamedTextColor.GOLD));
      PlayerProfile profile = this.plugin.getPlayerDataManager().getOrCreate(session.targetUuid());
      List<Component> lore = new ArrayList();
      lore.add(Component.text("Current: " + profile.activeBloodline().displayName() + " level " + Math.max(1, profile.activeLevel()), profile.activeBloodline().color()));
      lore.add(Component.text("Selected: " + session.bloodline().displayName() + " level " + session.level(), session.bloodline().color()));
      lore.add(Component.text("Save to apply or Cancel to discard", NamedTextColor.GRAY));
      ServerCompat.lore(meta, lore);
      item.setItemMeta(meta);
      return item;
   }

   private ItemStack createBloodlineChoice(BloodlineType type, EditSession session) {
      ItemStack item = new ItemStack(type.icon());
      ItemMeta meta = item.getItemMeta();
      boolean selected = type == session.bloodline();
      meta.displayName(Component.text(type.displayName(), selected ? NamedTextColor.GREEN : type.color()));
      List<Component> lore = new ArrayList();
      lore.add(Component.text(selected ? "Selected" : "Click to select", selected ? NamedTextColor.GREEN : NamedTextColor.GRAY));
      PlayerProfile profile = this.plugin.getPlayerDataManager().getOrCreate(session.targetUuid());
      if (profile.activeBloodline() == type) {
         lore.add(Component.text("Active bloodline", NamedTextColor.AQUA));
      }

      int ownedLevel = profile.level(type);
      lore.add(ownedLevel > 0 ? Component.text("Stored level: " + ownedLevel, NamedTextColor.YELLOW) : Component.text("Not owned", NamedTextColor.GRAY));
      if (type == BloodlineType.VOIDER && this.plugin.getGameplaySettings().isScriptedMode()) {
         lore.add(Component.text("Owner-locked in scripted mode", NamedTextColor.DARK_RED));
      }

      ServerCompat.lore(meta, lore);
      meta.addItemFlags(new ItemFlag[]{ItemFlag.HIDE_ATTRIBUTES});
      item.setItemMeta(meta);
      return item;
   }

   private ItemStack createLevelDisplay(EditSession session) {
      ItemStack item = new ItemStack(Material.EXPERIENCE_BOTTLE);
      ItemMeta meta = item.getItemMeta();
      meta.displayName(Component.text("Level " + session.level(), NamedTextColor.YELLOW));
      ServerCompat.lore(meta, List.of(Component.text("Range: 1-5", NamedTextColor.GRAY), Component.text("Use the -/+ buttons to adjust", NamedTextColor.GRAY)));
      item.setItemMeta(meta);
      return item;
   }

   private ItemStack createControl(Material material, NamedTextColor color, String name, String description) {
      ItemStack item = new ItemStack(material);
      ItemMeta meta = item.getItemMeta();
      meta.displayName(Component.text(name, color));
      ServerCompat.lore(meta, List.of(Component.text(description, NamedTextColor.GRAY)));
      item.setItemMeta(meta);
      return item;
   }

   private void fillEmpty(Inventory inventory) {
      ItemStack filler = this.createFiller();

      for(int i = 0; i < inventory.getSize(); ++i) {
         ItemStack current = inventory.getItem(i);
         if (current == null || current.getType() == Material.AIR) {
            inventory.setItem(i, filler);
         }
      }

   }

   private ItemStack createFiller() {
      ItemStack item = new ItemStack(Material.GRAY_STAINED_GLASS_PANE);
      ItemMeta meta = item.getItemMeta();
      meta.displayName(Component.text(" "));
      item.setItemMeta(meta);
      return item;
   }

   private List<PlayerDataManager.KnownPlayerRecord> sortedKnownPlayers() {
      List<PlayerDataManager.KnownPlayerRecord> players = new ArrayList(this.plugin.getPlayerDataManager().knownPlayers());
      players.sort(Comparator.comparing((PlayerDataManager.KnownPlayerRecord player) -> !Bukkit.getOfflinePlayer(player.uuid()).isOnline()).thenComparing(PlayerDataManager.KnownPlayerRecord::name, String.CASE_INSENSITIVE_ORDER));
      return players;
   }

   private String displayName(OfflinePlayer offlinePlayer, UUID targetUuid) {
      return offlinePlayer.getName() != null && !offlinePlayer.getName().isBlank() ? offlinePlayer.getName() : targetUuid.toString();
   }

   private static final class EditSession {
      private final UUID targetUuid;
      private final String targetName;
      private BloodlineType bloodline;
      private int level;

      private EditSession(UUID targetUuid, String targetName, BloodlineType bloodline, int level) {
         this.targetUuid = targetUuid;
         this.targetName = targetName;
         this.bloodline = bloodline;
         this.level = level;
      }

      public UUID targetUuid() {
         return this.targetUuid;
      }

      public String targetName() {
         return this.targetName;
      }

      public BloodlineType bloodline() {
         return this.bloodline;
      }

      public void setBloodline(BloodlineType bloodline) {
         this.bloodline = bloodline;
      }

      public int level() {
         return this.level;
      }

      public void setLevel(int level) {
         this.level = level;
      }
   }
}
