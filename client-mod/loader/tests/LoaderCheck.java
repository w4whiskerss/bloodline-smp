import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import dev.whiskers.bloodlinehotkeys.BloodlineHotkeysEntry;
import dev.whiskers.bloodlinehotkeys.BloodlineModMenuEntry;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.gui.screens.Screen;

/** Runs the shared entrypoints against stand-ins for Fabric and Minecraft (see tests/stubs). */
public class LoaderCheck {
   static int fails = 0;
   static void check(boolean ok, String what) { System.out.println((ok ? "PASS " : "FAIL ") + what); if (!ok) fails++; }

   public static void main(String[] args) throws Exception {
      Class<?> fake = Class.forName("dev.whiskers.bloodlinehotkeys.v1_21_11.BloodlineHotkeysClient");
      java.lang.reflect.Field started = fake.getField("started");

      // Minecraft 1.21.11: the matching bridge starts, and Mod Menu's factory reaches it
      FabricLoader.testVersion = "1.21.11";
      new BloodlineHotkeysEntry().onInitializeClient();
      check(started.getInt(null) == 1, "entrypoint starts the bridge that matches the running version");
      ConfigScreenFactory<?> factory = new BloodlineModMenuEntry().getModConfigScreenFactory();
      Screen made = factory.create(new Screen("parent"));
      check(made != null && made.title.equals("config for parent"), "Mod Menu factory hands the parent screen to the bridge: " + (made == null ? null : made.title));
      check(factory.toString().length() > 0 && factory.equals(factory) && factory.hashCode() == factory.hashCode(), "factory proxy answers toString/equals/hashCode");
   }
}
