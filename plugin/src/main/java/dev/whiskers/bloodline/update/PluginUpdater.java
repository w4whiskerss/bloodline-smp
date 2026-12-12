package dev.whiskers.bloodline.update;

import dev.whiskers.bloodline.util.ServerCompat;
import dev.whiskers.bloodline.BloodlinePlugin;
import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpResponse.BodyHandlers;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.logging.Logger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

public final class PluginUpdater {
   private static final Pattern ASSET_PATTERN = Pattern.compile("\\{[^{}]*\"name\"\\s*:\\s*\"([^\"]+)\"[^{}]*\"browser_download_url\"\\s*:\\s*\"([^\"]+)\"[^{}]*}", 32);
   private final BloodlinePlugin plugin;
   private final HttpClient httpClient = HttpClient.newHttpClient();

   public PluginUpdater(BloodlinePlugin plugin) {
      this.plugin = plugin;
   }

   public void checkForUpdatesAsync() {
      if (this.plugin.getConfig().getBoolean("auto-update.enabled", false)) {
         this.plugin.getServer().getScheduler().runTaskAsynchronously(this.plugin, () -> {
            try {
               Optional<ReleaseAsset> latestAsset = this.findLatestReleaseAsset();
               if (latestAsset.isEmpty()) {
                  this.plugin.getLogger().info("Auto-update: no matching release asset found.");
                  return;
               }

               ReleaseAsset asset = (ReleaseAsset)latestAsset.get();
               String currentVersion = ServerCompat.pluginVersion(this.plugin);
               if (this.compareVersions(asset.version(), currentVersion) <= 0) {
                  this.plugin.getLogger().info("Auto-update: already on latest version (" + currentVersion + ").");
                  return;
               }

               Path currentJar = this.resolveCurrentPluginJar();
               this.downloadReleaseAsset(asset, currentJar);
               this.cleanupOldPluginJars(currentJar);
               this.plugin.getLogger().info("Auto-update: downloaded " + asset.version() + " into plugins folder. Restart again to load the new version.");
            } catch (Exception exception) {
               this.plugin.getLogger().warning("Auto-update failed: " + exception.getMessage());
            }

         });
      }
   }

   private Optional<ReleaseAsset> findLatestReleaseAsset() throws IOException, InterruptedException {
      String apiUrl = this.plugin.getConfig().getString("auto-update.github-release-api", "https://api.github.com/repos/w4whiskerss/bloodline-smp/releases/latest");
      String assetPrefix = this.plugin.getConfig().getString("auto-update.asset-prefix", "bloodline-smp-");
      HttpRequest request = HttpRequest.newBuilder(URI.create(apiUrl)).header("Accept", "application/vnd.github+json").header("User-Agent", "BloodlineSMP-Updater").GET().build();
      HttpResponse<String> response = this.httpClient.send(request, BodyHandlers.ofString());
      if (response.statusCode() >= 200 && response.statusCode() < 300) {
         List<ReleaseAsset> assets = this.parseReleaseAssets((String)response.body(), assetPrefix);
         return assets.stream().max(Comparator.comparing(ReleaseAsset::version, this::compareVersions));
      } else {
         throw new IOException("GitHub API returned HTTP " + response.statusCode());
      }
   }

   private List<ReleaseAsset> parseReleaseAssets(String json, String assetPrefix) {
      List<ReleaseAsset> assets = new ArrayList();
      Matcher matcher = ASSET_PATTERN.matcher(json);

      while(matcher.find()) {
         String name = matcher.group(1);
         String url = matcher.group(2).replace("\\/", "/");
         if (name.startsWith(assetPrefix) && name.endsWith(".jar")) {
            String version = name.substring(assetPrefix.length(), name.length() - 4);
            if (version.matches("\\d+\\.\\d+\\.\\d+")) {
               assets.add(new ReleaseAsset(name, version, url));
            }
         }
      }

      return assets;
   }

   private Path resolveCurrentPluginJar() throws URISyntaxException {
      return Path.of(this.plugin.getClass().getProtectionDomain().getCodeSource().getLocation().toURI());
   }

   private void downloadReleaseAsset(ReleaseAsset asset, Path targetJar) throws IOException, InterruptedException {
      Path tempFile = Files.createTempFile("bloodline-smp-update-", ".jar");

      try {
         HttpRequest request = HttpRequest.newBuilder(URI.create(asset.downloadUrl())).header("User-Agent", "BloodlineSMP-Updater").GET().build();
         HttpResponse<Path> response = this.httpClient.send(request, BodyHandlers.ofFile(tempFile));
         if (response.statusCode() < 200 || response.statusCode() >= 300) {
            throw new IOException("Release download returned HTTP " + response.statusCode());
         }

         Files.copy(tempFile, targetJar, StandardCopyOption.REPLACE_EXISTING);
      } finally {
         Files.deleteIfExists(tempFile);
      }

   }

   private void cleanupOldPluginJars(Path activeJar) throws IOException {
      Path pluginsDir = activeJar.getParent();
      if (pluginsDir != null && Files.isDirectory(pluginsDir, new LinkOption[0])) {
         String prefix = this.plugin.getConfig().getString("auto-update.asset-prefix", "bloodline-smp-").toLowerCase(Locale.ROOT);
         Stream<Path> paths = Files.list(pluginsDir);

         try {
            paths.filter((x$0) -> Files.isRegularFile(x$0, new LinkOption[0])).filter((path) -> path.getFileName().toString().toLowerCase(Locale.ROOT).startsWith(prefix)).filter((path) -> path.getFileName().toString().toLowerCase(Locale.ROOT).endsWith(".jar")).filter((path) -> !path.equals(activeJar)).forEach((path) -> {
               try {
                  Files.deleteIfExists(path);
               } catch (IOException exception) {
                  Logger var10000 = this.plugin.getLogger();
                  String var10001 = String.valueOf(path.getFileName());
                  var10000.warning("Auto-update could not remove old jar " + var10001 + ": " + exception.getMessage());
               }

            });
         } catch (Throwable var8) {
            if (paths != null) {
               try {
                  paths.close();
               } catch (Throwable var7) {
                  var8.addSuppressed(var7);
               }
            }

            throw var8;
         }

         if (paths != null) {
            paths.close();
         }

      }
   }

   private int compareVersions(String left, String right) {
      int[] leftParts = this.parseVersion(left);
      int[] rightParts = this.parseVersion(right);

      for(int index = 0; index < Math.max(leftParts.length, rightParts.length); ++index) {
         int leftValue = index < leftParts.length ? leftParts[index] : 0;
         int rightValue = index < rightParts.length ? rightParts[index] : 0;
         if (leftValue != rightValue) {
            return Integer.compare(leftValue, rightValue);
         }
      }

      return 0;
   }

   private int[] parseVersion(String version) {
      return Arrays.stream(version.split("\\.")).mapToInt((part) -> {
         try {
            return Integer.parseInt(part);
         } catch (NumberFormatException var2) {
            return 0;
         }
      }).toArray();
   }

   private static record ReleaseAsset(String name, String version, String downloadUrl) {
   }
}
