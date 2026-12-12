package dev.whiskers.bloodline.gui;

import dev.whiskers.bloodline.util.ServerCompat;
import dev.whiskers.bloodline.BloodlinePlugin;
import dev.whiskers.bloodline.model.BloodlineType;
import java.util.List;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

public final class TestItemsGui {
   public static final String TITLE = "Bloodline Test Items";
   private static final BloodlineType[] TEST_BLOODLINES;
   private final BloodlinePlugin plugin;

   public TestItemsGui(BloodlinePlugin plugin) {
      this.plugin = plugin;
   }

   public void open(Player player) {
      Inventory inventory = Bukkit.createInventory(player, 54, Component.text("Bloodline Test Items", NamedTextColor.DARK_RED));

      for(int column = 0; column < TEST_BLOODLINES.length; ++column) {
         this.placeBloodlineColumn(inventory, column, TEST_BLOODLINES[column]);
      }

      inventory.setItem(7, this.createLabeledItem(Material.EXPERIENCE_BOTTLE, NamedTextColor.GOLD, "Upgrade x1", List.of("Click to get 1 Upgrade Potion")));
      inventory.setItem(8, this.createLabeledItem(Material.EXPERIENCE_BOTTLE, NamedTextColor.GOLD, "Upgrade x5", List.of("Click to get 5 Upgrade Potions")));
      inventory.setItem(16, this.createLabeledItem(Material.NETHER_STAR, NamedTextColor.LIGHT_PURPLE, "Omni Star", List.of("Click to get the Omni Star")));
      inventory.setItem(17, this.plugin.getBloodlineManager().createAbilityNullifierTool());
      inventory.setItem(25, this.plugin.getBloodlineManager().createDomainWand());
      inventory.setItem(53, this.createLabeledItem(Material.BARRIER, NamedTextColor.RED, "Close", List.of("Close this menu")));
      player.openInventory(inventory);
   }

   public boolean isTitle(String title) {
      return "Bloodline Test Items".equals(title);
   }

   public void handleClick(Player player, int slot) {
      if (slot == 53) {
         player.closeInventory();
      } else if (slot == 7) {
         this.give(player, this.plugin.getCustomItems().createUpgradePotion());
      } else if (slot == 8) {
         ItemStack stack = this.plugin.getCustomItems().createUpgradePotion();
         stack.setAmount(5);
         this.give(player, stack);
      } else if (slot == 16) {
         this.give(player, this.plugin.getCustomItems().createUniversalCore());
      } else if (slot == 17) {
         this.give(player, this.plugin.getBloodlineManager().createAbilityNullifierTool());
      } else if (slot == 25) {
         this.give(player, this.plugin.getBloodlineManager().createDomainWand());
      } else {
         int row = slot / 9;
         int column = slot % 9;
         if (column < TEST_BLOODLINES.length && row != 0 && row <= 5) {
            this.give(player, this.plugin.getCustomItems().createTraitPotion(TEST_BLOODLINES[column], row));
         }
      }
   }

   private void placeBloodlineColumn(Inventory inventory, int column, BloodlineType type) {
      inventory.setItem(column, this.createLabeledItem(type.icon(), type.color(), type.displayName(), List.of("Trait potions below")));

      for(int level = 1; level <= 5; ++level) {
         inventory.setItem(level * 9 + column, this.plugin.getCustomItems().createTraitPotion(type, level));
      }

   }

   private ItemStack createLabeledItem(Material material, NamedTextColor color, String name, List<String> loreLines) {
      ItemStack item = new ItemStack(material);
      ItemMeta meta = item.getItemMeta();
      meta.displayName(Component.text(name, color));
      ServerCompat.lore(meta, loreLines.stream().map((line) -> Component.text(line, NamedTextColor.GRAY)).toList());
      item.setItemMeta(meta);
      return item;
   }

   private void give(Player player, ItemStack item) {
      player.getInventory().addItem(new ItemStack[]{item.clone()}).values().forEach((overflow) -> player.getWorld().dropItemNaturally(player.getLocation(), overflow));
      String itemName = item.hasItemMeta() && item.getItemMeta().hasDisplayName() ? PlainTextComponentSerializer.plainText().serialize(item.getItemMeta().displayName()) : item.getType().name();
      player.sendActionBar(Component.text("Given: " + itemName, NamedTextColor.GREEN));
   }

   static {
      TEST_BLOODLINES = new BloodlineType[]{BloodlineType.AQUA, BloodlineType.SPARTAN, BloodlineType.EARTHIAN, BloodlineType.VOIDER, BloodlineType.RAIJU, BloodlineType.OTZI, BloodlineType.HERA, BloodlineType.VERDANT, BloodlineType.SANGUINE, BloodlineType.SHRIEKER};
   }
}
