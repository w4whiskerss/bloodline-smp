package dev.whiskers.bloodlinehotkeys.v1_16_5;

import dev.whiskers.bloodlinehotkeys.common.ClientSession;
import dev.whiskers.bloodlinehotkeys.common.ClientSettings;
import dev.whiskers.bloodlinehotkeys.common.FxControls;
import dev.whiskers.bloodlinehotkeys.common.FxEngine;
import dev.whiskers.bloodlinehotkeys.common.HudEditorModel;
import dev.whiskers.bloodlinehotkeys.common.HudGeometry;
import dev.whiskers.bloodlinehotkeys.common.HudLayoutConfig;
import dev.whiskers.bloodlinehotkeys.common.HudPainter;
import dev.whiskers.bloodlinehotkeys.common.KeyLabels;
import dev.whiskers.bloodlinehotkeys.common.Util;
import java.nio.file.Path;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.network.ServerInfo;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.LiteralText;

/**
 * Bloodline Hotkeys for Minecraft 1.16.5 (Fabric, Yarn mappings, Java 8). This class only connects the shared
 * code in {@code ../common} to this version's keys, HUD, network and screens.
 */
public class BloodlineHotkeysClient implements ClientModInitializer {
   private static final String CATEGORY = "key.categories.bloodlinesmp";
   private static BloodlineHotkeysClient instance;
   private final ClientSession session = new ClientSession();
   private final ClientSettings settings = new ClientSettings(configPath());
   private final HudLayoutConfig layout = new HudLayoutConfig(configPath());
   private final HudGeometry geometry = new HudGeometry(this.layout);
   private final KeyLabels keyLabels = new KeyLabels() {
      public String label(int slotIndex) {
         return BloodlineHotkeysClient.this.abilityKeyLabel(slotIndex);
      }
   };
   private final HudPainter painter = new HudPainter(this.session, this.layout, this.geometry, this.keyLabels);
   private final FxEngine fx = new FxEngine(new McParticles(), this.settings);
   private final FxControls fxControls = new FxControls(this.settings, this.fx);
   private boolean fxCapsSent;
   private BloodlineNetworkBridge networkBridge;
   /** primary, secondary, special, fourth, fifth */
   private final KeyBinding[] keys = new KeyBinding[5];
   private KeyBinding configureServerKey;
   private KeyBinding editHudKey;

   private static Path configPath() {
      return FabricLoader.getInstance().getConfigDir().resolve("bloodline_hotkeys.properties");
   }

   public void onInitializeClient() {
      instance = this;
      McParticleTypes.register();
      this.settings.load();
      this.layout.load();
      this.keys[0] = this.registerKey("key.bloodline.primary", 86);
      this.keys[1] = this.registerKey("key.bloodline.secondary", 66);
      this.keys[2] = this.registerKey("key.bloodline.special", 78);
      this.keys[3] = this.registerKey("key.bloodline.fourth", 71);
      this.keys[4] = this.registerKey("key.bloodline.fifth", 72);
      this.configureServerKey = this.registerKey("key.bloodline.configure_server", 79);
      this.editHudKey = this.registerKey("key.bloodline.edit_hud", 73);
      this.session.fxListener = this.fx;
      this.networkBridge = new VersionedBloodlineNetworkBridge(this.session::handlePayload);
      this.networkBridge.register();
      ClientTickEvents.END_CLIENT_TICK.register(this::tickClient);
      HudRenderCallback.EVENT.register((matrices, tickDelta) -> this.renderHud(matrices));
      ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> {
         this.session.resetConnection();
         this.fxCapsSent = false;
      });
      ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> {
         this.session.resetAll();
         this.fx.clear();
         this.fxCapsSent = false;
      });
   }

   private KeyBinding registerKey(String translationKey, int defaultKey) {
      return KeyBindingHelper.registerKeyBinding(new KeyBinding(translationKey, InputUtil.Type.KEYSYM, defaultKey, CATEGORY));
   }

   /** Config screen used by the Mod Menu integration; falls back to the parent if the mod hasn't initialised. */
   static Screen createConfigScreen(Screen parent) {
      BloodlineHotkeysClient client = instance;
      return client == null ? parent : client.new SettingsHubScreen(parent);
   }

   private String abilityKeyLabel(int index) {
      return index >= 0 && index < this.keys.length && this.keys[index] != null ? this.keys[index].getBoundKeyLocalizedText().getString() : "?";
   }

   private void tickClient(MinecraftClient client) {
      this.fx.tick();
      if (client.player != null && client.getNetworkHandler() != null) {
         while (this.configureServerKey.wasPressed() && client.currentScreen == null) {
            client.openScreen(new ServerHandshakeConfigScreen(client.currentScreen));
         }

         while (this.editHudKey.wasPressed() && client.currentScreen == null) {
            client.openScreen(new AbilityHudEditorScreen(client.currentScreen));
         }

         if (!this.session.serverDetected && this.session.shouldSendHello()) {
            this.sendOpcode("HELLO");
            this.session.lastHelloAt = System.currentTimeMillis();
         }

         if (!this.session.handshakeCommandSent) {
            this.attemptConfiguredHandshake(client);
         }

         if (this.session.hotkeyHandshakeActive && !this.fxCapsSent) {
            this.sendFxCaps();
            this.fxCapsSent = true;
         }

         if (this.session.hotkeyHandshakeActive) {
            String[] abilities = new String[]{"PRIMARY", "SECONDARY", "SPECIAL", "FOURTH", "FIFTH"};

            for (int slot = 0; slot < abilities.length; ++slot) {
               while (this.keys[slot].wasPressed()) {
                  boolean optional = slot >= 3;
                  String name = slot == 3 ? this.session.hud.fourthName : this.session.hud.fifthName;
                  if (!optional || this.session.hud.omniHeld || this.session.hasVisibleAbility(name)) {
                     this.sendOpcode(ClientSession.abilityPayload(abilities[slot]));
                  }
               }
            }
         }
      } else {
         this.session.resetAll();
         this.fxCapsSent = false;
      }
   }

   private void sendOpcode(String payload) {
      if (this.networkBridge != null && this.networkBridge.canSend()) {
         this.networkBridge.send(payload);
      }
   }

   /** Tells the server whether this client draws its own effects (so it can skip the vanilla particles for us). */
   void sendFxCaps() {
      if (this.session.hotkeyHandshakeActive) {
         this.sendOpcode(ClientSession.fxCapsPayload(this.settings.fxEnabled));
      }
   }

   /** Plays the selected effect a few blocks in front of the player (Mod Menu preview button). */
   void previewEffect() {
      MinecraftClient client = MinecraftClient.getInstance();
      if (client.player != null) {
         double yaw = Math.toRadians((double)client.player.yaw);
         double dx = -Math.sin(yaw);
         double dz = Math.cos(yaw);
         this.fxControls.preview(client.player.getX() + dx * 3.0, client.player.getY(), client.player.getZ() + dz * 3.0, dx, 0.0, dz);
      }
   }

   private void attemptConfiguredHandshake(MinecraftClient client) {
      ServerInfo serverEntry = client.getCurrentServerEntry();
      if (serverEntry != null && serverEntry.address != null) {
         String currentAddress = Util.normalizeServerAddress(serverEntry.address);
         if (this.settings.matches(currentAddress)) {
            client.player.sendChatMessage("/" + ClientSession.HANDSHAKE_COMMAND);
            this.session.handshakeCommandSent = true;
         }
      }
   }

   private void renderHud(MatrixStack matrices) {
      MinecraftClient client = MinecraftClient.getInstance();
      if (client.player != null && !client.options.hudHidden && this.session.hotkeyHandshakeActive && !(client.currentScreen instanceof AbilityHudEditorScreen)) {
         int width = client.getWindow().getScaledWidth();
         int height = client.getWindow().getScaledHeight();
         this.painter.render(new McGfx(matrices, client.textRenderer), width, height);
      }
   }

   private void text(MatrixStack m, TextRenderer font, String value, int x, int y, int color) {
      font.drawWithShadow(m, value, (float)x, (float)y, color);
   }

   private void centered(MatrixStack m, TextRenderer font, String value, int centerX, int y, int color) {
      font.drawWithShadow(m, value, (float)(centerX - font.getWidth(value) / 2), (float)y, color);
   }

   private final class SettingsHubScreen extends Screen {
      private final Screen parent;
      private ButtonWidget previewButton;

      private SettingsHubScreen(Screen parent) {
         super(new LiteralText("Bloodline Hotkeys"));
         this.parent = parent;
      }

      protected void init() {
         int centerX = this.width / 2;
         int centerY = this.height / 2;
         this.addButton(new ButtonWidget(centerX - 100, centerY - 70, 200, 20, new LiteralText("Auto Handshake Servers"), (button) -> {
            if (this.client != null) {
               this.client.openScreen(BloodlineHotkeysClient.this.new ServerHandshakeConfigScreen(this));
            }
         }));
         this.addButton(new ButtonWidget(centerX - 100, centerY - 46, 200, 20, new LiteralText("Edit Ability HUD"), (button) -> {
            if (this.client != null) {
               this.client.openScreen(BloodlineHotkeysClient.this.new AbilityHudEditorScreen(this));
            }
         }));
         this.addButton(new ButtonWidget(centerX - 100, centerY - 12, 200, 20, new LiteralText(BloodlineHotkeysClient.this.fxControls.enabledLabel()), (button) -> {
            BloodlineHotkeysClient.this.fxControls.toggle();
            BloodlineHotkeysClient.this.sendFxCaps();
            button.setMessage(new LiteralText(BloodlineHotkeysClient.this.fxControls.enabledLabel()));
         }));
         this.addButton(new ButtonWidget(centerX - 100, centerY + 12, 200, 20, new LiteralText(BloodlineHotkeysClient.this.fxControls.intensityLabel()), (button) -> {
            BloodlineHotkeysClient.this.fxControls.cycleIntensity();
            button.setMessage(new LiteralText(BloodlineHotkeysClient.this.fxControls.intensityLabel()));
         }));
         this.previewButton = this.addButton(new ButtonWidget(centerX - 100, centerY + 36, 200, 20, new LiteralText(BloodlineHotkeysClient.this.fxControls.previewLabel()), (button) -> {
            BloodlineHotkeysClient.this.previewEffect();
            button.setMessage(new LiteralText(BloodlineHotkeysClient.this.fxControls.previewLabel()));
         }));
         this.previewButton.active = this.client != null && this.client.player != null;
         this.addButton(new ButtonWidget(centerX - 100, centerY + 70, 200, 20, new LiteralText("Done"), (button) -> this.onClose()));
      }

      public void onClose() {
         if (this.client != null) {
            this.client.openScreen(this.parent);
         }
      }

      public void render(MatrixStack matrices, int mouseX, int mouseY, float delta) {
         this.renderBackground(matrices);
         super.render(matrices, mouseX, mouseY, delta);
         BloodlineHotkeysClient.this.centered(matrices, this.textRenderer, this.title.getString(), this.width / 2, this.height / 2 - 92, 16777215);
         BloodlineHotkeysClient.this.centered(matrices, this.textRenderer, this.previewButton.active ? "Effects are drawn by the mod; players without it see vanilla particles" : "Join a world to preview effects", this.width / 2, this.height / 2 + 96, 11184810);
         BloodlineHotkeysClient.this.centered(matrices, this.textRenderer, "Ability keys are under Options > Controls > Key Binds", this.width / 2, this.height / 2 + 108, 13158600);
      }
   }

   private final class ServerHandshakeConfigScreen extends Screen {
      private final Screen parent;
      private TextFieldWidget addressField;

      private ServerHandshakeConfigScreen(Screen parent) {
         super(new LiteralText("Bloodline Handshake Server"));
         this.parent = parent;
      }

      protected void init() {
         int centerX = this.width / 2;
         int centerY = this.height / 2;
         this.addressField = new TextFieldWidget(this.textRenderer, centerX - 110, centerY - 78, 220, 20, new LiteralText("Server IP:Port"));
         this.addressField.setMaxLength(255);
         this.addressField.setText(BloodlineHotkeysClient.this.settings.handshakeServerAddresses.isEmpty() ? "" : BloodlineHotkeysClient.this.settings.handshakeServerAddresses.get(0));
         this.addChild(this.addressField);
         this.addButton(new ButtonWidget(centerX - 110, centerY - 50, 105, 20, new LiteralText("Add Server"), (button) -> {
            if (BloodlineHotkeysClient.this.settings.addServer(this.addressField.getText())) {
               BloodlineHotkeysClient.this.settings.save();
               this.init(this.client, this.width, this.height);
            }
         }));
         this.addButton(new ButtonWidget(centerX + 5, centerY - 50, 105, 20, new LiteralText("Done"), (button) -> {
            if (this.client != null) {
               this.client.openScreen(this.parent);
            }
         }));
         int listY = centerY - 18;
         int maxRows = Math.min(4, BloodlineHotkeysClient.this.settings.handshakeServerAddresses.size());

         for (int index = 0; index < maxRows; ++index) {
            final String address = BloodlineHotkeysClient.this.settings.handshakeServerAddresses.get(index);
            int rowY = listY + index * 22;
            this.addButton(new ButtonWidget(centerX + 40, rowY - 2, 70, 20, new LiteralText("Delete"), (button) -> {
               BloodlineHotkeysClient.this.settings.removeServer(address);
               BloodlineHotkeysClient.this.settings.save();
               this.init(this.client, this.width, this.height);
            }));
         }
      }

      public void onClose() {
         if (this.client != null) {
            this.client.openScreen(this.parent);
         }
      }

      public void render(MatrixStack matrices, int mouseX, int mouseY, float delta) {
         this.renderBackground(matrices);
         super.render(matrices, mouseX, mouseY, delta);
         BloodlineHotkeysClient owner = BloodlineHotkeysClient.this;
         int centerX = this.width / 2;
         int centerY = this.height / 2;
         owner.centered(matrices, this.textRenderer, this.title.getString(), centerX, centerY - 104, 16777215);
         owner.centered(matrices, this.textRenderer, "Saved servers auto-run /bloodlinehandshake", centerX, centerY - 92, 13158600);
         owner.centered(matrices, this.textRenderer, "Saved: " + owner.settings.handshakeServerAddresses.size(), centerX, centerY - 80, 11554896);
         if (this.addressField != null) {
            this.addressField.render(matrices, mouseX, mouseY, delta);
         }

         if (owner.settings.handshakeServerAddresses.isEmpty()) {
            owner.centered(matrices, this.textRenderer, "No saved servers yet", centerX, centerY - 8, 10132122);
         } else {
            int listY = centerY - 18;

            for (int index = 0; index < Math.min(4, owner.settings.handshakeServerAddresses.size()); ++index) {
               owner.text(matrices, this.textRenderer, owner.settings.handshakeServerAddresses.get(index), centerX - 110, listY + index * 22 + 4, 16777215);
            }
         }

         int builtinsY = centerY + 74;
         owner.centered(matrices, this.textRenderer, "Built-in (always auto-handshake):", centerX, builtinsY, 13158600);

         for (int index = 0; index < ClientSettings.BUILTIN_AUTO_HANDSHAKE_SERVERS.size(); ++index) {
            owner.text(matrices, this.textRenderer, ClientSettings.BUILTIN_AUTO_HANDSHAKE_SERVERS.get(index), centerX - 110, builtinsY + 12 + index * 12, -5222320);
         }
      }
   }

   private final class AbilityHudEditorScreen extends Screen {
      private final Screen parent;
      private final HudEditorModel model = new HudEditorModel(BloodlineHotkeysClient.this.session, BloodlineHotkeysClient.this.layout, BloodlineHotkeysClient.this.geometry, BloodlineHotkeysClient.this.painter, BloodlineHotkeysClient.this.keyLabels);
      private TextFieldWidget xField;
      private TextFieldWidget yField;
      private TextFieldWidget sizeField;
      private boolean syncingFields;

      private AbilityHudEditorScreen(Screen parent) {
         super(new LiteralText("Bloodline Ability HUD"));
         this.parent = parent;
      }

      protected void init() {
         this.model.setScreenSize(this.width, this.height);
         int panelX = HudEditorModel.WIDGET_PANEL_X;
         int panelY = HudEditorModel.WIDGET_PANEL_Y;
         this.xField = this.numberField(panelX + 44, panelY + 22, 54, "X");
         this.yField = this.numberField(panelX + 44, panelY + 48, 54, "Y");
         this.sizeField = this.numberField(panelX + 44, panelY + 74, 54, "Size");
         this.addChild(this.xField);
         this.addChild(this.yField);
         this.addChild(this.sizeField);
         this.addButton(new ButtonWidget(panelX, panelY + 108, 98, 20, new LiteralText("Reset Pick"), (button) -> {
            this.model.resetPick();
            this.syncFields();
         }));
         this.addButton(new ButtonWidget(panelX, panelY + 132, 98, 20, new LiteralText("Reset All"), (button) -> {
            this.model.resetAll();
            this.syncFields();
         }));
         this.addButton(new ButtonWidget(panelX, panelY + 156, 98, 20, new LiteralText("Done"), (button) -> {
            this.model.save();
            if (this.client != null) {
               this.client.openScreen(this.parent);
            }
         }));
         this.syncFields();
      }

      private TextFieldWidget numberField(int x, int y, int width, String label) {
         TextFieldWidget field = new TextFieldWidget(this.textRenderer, x, y, width, 20, new LiteralText(label));
         field.setMaxLength(4);
         field.setChangedListener((value) -> {
            if (!this.syncingFields) {
               this.applyFields();
            }
         });
         return field;
      }

      private void syncFields() {
         if (this.xField != null && this.yField != null && this.sizeField != null) {
            String[] values = this.model.fieldValues();
            this.syncingFields = true;
            this.xField.setText(values[0]);
            this.yField.setText(values[1]);
            this.sizeField.setText(values[2]);
            this.syncingFields = false;
         }
      }

      private void applyFields() {
         if (this.xField != null && this.yField != null && this.sizeField != null) {
            this.model.applyFields(this.xField.getText(), this.yField.getText(), this.sizeField.getText());
         }
      }

      public boolean mouseClicked(double mouseX, double mouseY, int button) {
         if (this.model.mouseClicked(mouseX, mouseY, button)) {
            this.syncFields();
            return true;
         } else {
            return super.mouseClicked(mouseX, mouseY, button);
         }
      }

      public boolean mouseDragged(double mouseX, double mouseY, int button, double offsetX, double offsetY) {
         if (this.model.mouseDragged(mouseX, mouseY, button)) {
            this.syncFields();
            return true;
         } else {
            return super.mouseDragged(mouseX, mouseY, button, offsetX, offsetY);
         }
      }

      public boolean mouseReleased(double mouseX, double mouseY, int button) {
         return this.model.mouseReleased(button) ? true : super.mouseReleased(mouseX, mouseY, button);
      }

      public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
         boolean handled = super.keyPressed(keyCode, scanCode, modifiers);
         this.applyFields();
         return handled;
      }

      public boolean charTyped(char chr, int modifiers) {
         boolean handled = super.charTyped(chr, modifiers);
         this.applyFields();
         return handled;
      }

      public void onClose() {
         this.model.save();
         if (this.client != null) {
            this.client.openScreen(this.parent);
         }
      }

      public void render(MatrixStack matrices, int mouseX, int mouseY, float delta) {
         this.renderBackground(matrices);
         this.model.render(new McGfx(matrices, this.textRenderer), this.title.getString());
         super.render(matrices, mouseX, mouseY, delta);
         this.xField.render(matrices, mouseX, mouseY, delta);
         this.yField.render(matrices, mouseX, mouseY, delta);
         this.sizeField.render(matrices, mouseX, mouseY, delta);
      }
   }

   public interface BloodlineNetworkBridge {
      void register();

      boolean canSend();

      void send(String payload);
   }
}
