package dev.whiskers.bloodline.world;

import java.util.Random;
import org.bukkit.HeightMap;
import org.bukkit.Material;
import org.bukkit.generator.ChunkGenerator;
import org.bukkit.generator.WorldInfo;
import org.jetbrains.annotations.NotNull;

public final class WaterWorldGenerator extends ChunkGenerator {
   private static final int FLOOR_Y = 60;
   private static final int WATER_TOP_Y = 64;

   public void generateNoise(@NotNull WorldInfo worldInfo, @NotNull Random random, int chunkX, int chunkZ, ChunkGenerator.@NotNull ChunkData chunkData) {
      int minY = chunkData.getMinHeight();
      int maxY = chunkData.getMaxHeight();

      for(int x = 0; x < 16; ++x) {
         for(int z = 0; z < 16; ++z) {
            chunkData.setBlock(x, minY, z, Material.BEDROCK);

            for(int y = minY + 1; y < Math.min(58, maxY); ++y) {
               chunkData.setBlock(x, y, z, Material.STONE);
            }

            chunkData.setBlock(x, 58, z, Material.DEEPSLATE);
            chunkData.setBlock(x, 59, z, Material.SANDSTONE);
            chunkData.setBlock(x, 60, z, Material.SAND);

            for(int y = 61; y <= Math.min(64, maxY - 1); ++y) {
               chunkData.setBlock(x, y, z, Material.WATER);
            }
         }
      }

   }

   public int getBaseHeight(@NotNull WorldInfo worldInfo, @NotNull Random random, int x, int z, @NotNull HeightMap heightMap) {
      return 64;
   }

   public boolean shouldGenerateCaves() {
      return false;
   }

   public boolean shouldGenerateDecorations() {
      return false;
   }

   public boolean shouldGenerateMobs() {
      return false;
   }

   public boolean shouldGenerateStructures() {
      return false;
   }

   public boolean shouldGenerateSurface() {
      return false;
   }
}
