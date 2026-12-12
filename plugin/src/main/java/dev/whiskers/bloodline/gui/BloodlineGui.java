package dev.whiskers.bloodline.gui;

import dev.whiskers.bloodline.util.ServerCompat;
import dev.whiskers.bloodline.BloodlinePlugin;
import dev.whiskers.bloodline.model.BloodlineType;
import dev.whiskers.bloodline.model.PlayerProfile;
import java.util.ArrayList;
import java.util.List;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

public final class BloodlineGui {
   public static final String TITLE = "Bloodline SMP";
   private final BloodlinePlugin plugin;

   public BloodlineGui(BloodlinePlugin plugin) {
      this.plugin = plugin;
   }

   public void open(Player player) {
      PlayerProfile profile = this.plugin.getBloodlineManager().profile(player);
      Inventory inventory = Bukkit.createInventory(player, 36, Component.text("Bloodline SMP", NamedTextColor.DARK_AQUA));
      inventory.setItem(4, this.createStatusItem(profile, player));
      inventory.setItem(10, this.createBloodlineItem(profile, BloodlineType.AQUA));
      inventory.setItem(11, this.createBloodlineItem(profile, BloodlineType.SPARTAN));
      inventory.setItem(12, this.createBloodlineItem(profile, BloodlineType.EARTHIAN));
      inventory.setItem(13, this.createBloodlineItem(profile, BloodlineType.RAIJU));
      inventory.setItem(14, this.createBloodlineItem(profile, BloodlineType.OTZI));
      inventory.setItem(15, this.createBloodlineItem(profile, BloodlineType.HERA));
      inventory.setItem(16, this.createBloodlineItem(profile, BloodlineType.VOIDER));
      inventory.setItem(19, this.createBloodlineItem(profile, BloodlineType.VERDANT));
      inventory.setItem(20, this.createBloodlineItem(profile, BloodlineType.SANGUINE));
      inventory.setItem(21, this.createBloodlineItem(profile, BloodlineType.SHRIEKER));
      inventory.setItem(31, this.createBloodlineItem(profile, BloodlineType.UNIVERSAL));
      player.openInventory(inventory);
   }

   private ItemStack createStatusItem(PlayerProfile profile, Player player) {
      ItemStack item = new ItemStack(Material.BOOK);
      ItemMeta meta = item.getItemMeta();
      meta.displayName(Component.text("Current Bloodline", NamedTextColor.GOLD));
      List<Component> lore = new ArrayList();
      lore.add(Component.text("Active: " + profile.activeBloodline().displayName(), NamedTextColor.YELLOW));
      lore.add(Component.text("Level: " + profile.activeLevel(), NamedTextColor.YELLOW));
      lore.add(Component.empty());
      lore.add(Component.text("Cooldowns", NamedTextColor.AQUA));
      lore.add(Component.text("Primary: " + this.plugin.getBloodlineManager().cooldownLine(player, "primary"), NamedTextColor.GRAY));
      lore.add(Component.text("Secondary: " + this.plugin.getBloodlineManager().cooldownLine(player, "secondary"), NamedTextColor.GRAY));
      lore.add(Component.text("Special: " + this.plugin.getBloodlineManager().cooldownLine(player, "special"), NamedTextColor.GRAY));
      ServerCompat.lore(meta, lore);
      item.setItemMeta(meta);
      return item;
   }

   private ItemStack createBloodlineItem(PlayerProfile profile, BloodlineType type) {
      ItemStack item = new ItemStack(type.icon());
      ItemMeta meta = item.getItemMeta();
      meta.displayName(Component.text(type.displayName(), type == profile.activeBloodline() ? NamedTextColor.GREEN : NamedTextColor.AQUA));
      List<Component> lore = new ArrayList();
      int level = profile.level(type);
      lore.add(Component.text("Owned: " + (level > 0 ? "Yes" : "No"), level > 0 ? NamedTextColor.GREEN : NamedTextColor.RED));
      lore.add(Component.text("Level: " + level + "/5", NamedTextColor.YELLOW));
      if (type == BloodlineType.UNIVERSAL && !profile.owns(BloodlineType.UNIVERSAL)) {
         lore.add(Component.text("Craft the Omni item to unlock it.", NamedTextColor.LIGHT_PURPLE));
      } else if (level > 0) {
         lore.add(Component.text("Click to switch active bloodline.", NamedTextColor.GRAY));
      }

      ServerCompat.lore(meta, lore);
      meta.addItemFlags(new ItemFlag[]{ItemFlag.HIDE_ATTRIBUTES});
      item.setItemMeta(meta);
      return item;
   }
}
