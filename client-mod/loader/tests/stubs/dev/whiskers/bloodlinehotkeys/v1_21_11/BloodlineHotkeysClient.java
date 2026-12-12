package dev.whiskers.bloodlinehotkeys.v1_21_11;
import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.gui.screens.Screen;
public class BloodlineHotkeysClient implements ClientModInitializer {
   public static int started = 0;
   public void onInitializeClient() { started++; }
   static Screen createConfigScreen(Screen parent) { return new Screen("config for " + parent.title); }
}
