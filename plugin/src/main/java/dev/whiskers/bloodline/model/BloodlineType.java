package dev.whiskers.bloodline.model;

import java.util.List;
import java.util.Locale;
import java.util.concurrent.ThreadLocalRandom;
import net.kyori.adventure.text.format.NamedTextColor;
import dev.whiskers.bloodline.util.ServerCompat;
import org.bukkit.Material;

public enum BloodlineType {
   AQUA("Aqua", Material.HEART_OF_THE_SEA, NamedTextColor.AQUA),
   SPARTAN("Spartan", Material.NETHERITE_SWORD, NamedTextColor.GOLD),
   EARTHIAN("Earthian", Material.MOSS_BLOCK, NamedTextColor.GREEN),
   RAIJU("Raiju", Material.LIGHTNING_ROD, NamedTextColor.YELLOW),
   OTZI("Otzi", Material.BLUE_ICE, NamedTextColor.BLUE),
   HERA("Hera", Material.FEATHER, NamedTextColor.WHITE),
   VOIDER("Voider", Material.ENDER_EYE, NamedTextColor.DARK_PURPLE),
   VERDANT("Verdant", Material.FLOWERING_AZALEA, NamedTextColor.DARK_GREEN),
   SANGUINE("Sanguine", Material.REDSTONE_BLOCK, NamedTextColor.DARK_RED),
   SHRIEKER("Shrieker", ServerCompat.SCULK_BLOCK, NamedTextColor.DARK_AQUA),
   UNIVERSAL("Omni", Material.NETHER_STAR, NamedTextColor.LIGHT_PURPLE);

   private final String displayName;
   private final Material icon;
   private final NamedTextColor color;

   private BloodlineType(String displayName, Material icon, NamedTextColor color) {
      this.displayName = displayName;
      this.icon = icon;
      this.color = color;
   }

   public String displayName() {
      return this.displayName;
   }

   public Material icon() {
      return this.icon;
   }

   public NamedTextColor color() {
      return this.color;
   }

   public String key() {
      return this.name().toLowerCase(Locale.ROOT);
   }

   public boolean isBaseBloodline() {
      return this != UNIVERSAL;
   }

   public static BloodlineType fromKey(String key) {
      for(BloodlineType type : values()) {
         if (type.name().equalsIgnoreCase(key) || type.key().equalsIgnoreCase(key) || type.displayName.equalsIgnoreCase(key)) {
            return type;
         }
      }

      return null;
   }

   public static BloodlineType randomBase() {
      List<BloodlineType> base = List.of(AQUA, SPARTAN, EARTHIAN, RAIJU, OTZI, HERA, VOIDER, VERDANT, SANGUINE, SHRIEKER);
      return (BloodlineType)base.get(ThreadLocalRandom.current().nextInt(base.size()));
   }

   // $FF: synthetic method
   private static BloodlineType[] $values() {
      return new BloodlineType[]{AQUA, SPARTAN, EARTHIAN, RAIJU, OTZI, HERA, VOIDER, VERDANT, SANGUINE, SHRIEKER, UNIVERSAL};
   }
}
