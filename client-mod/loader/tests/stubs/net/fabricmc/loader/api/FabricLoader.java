package net.fabricmc.loader.api;
import java.util.Optional;
public class FabricLoader {
   public static String testVersion; // null = minecraft not present
   private static final FabricLoader INSTANCE = new FabricLoader();
   public static FabricLoader getInstance() { return INSTANCE; }
   public Optional<ModContainer> getModContainer(String id) {
      if (!id.equals("minecraft") || testVersion == null) return Optional.empty();
      final String v = testVersion;
      return Optional.<ModContainer>of(new ModContainer() { public ModMetadata getMetadata() { return new ModMetadata() { public Version getVersion() { return new Version() { public String getFriendlyString() { return v; } }; } }; } });
   }
}
