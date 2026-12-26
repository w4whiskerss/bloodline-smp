package dev.whiskers.bloodlinehotkeys.v26_3;

import dev.whiskers.bloodlinehotkeys.common.ClientSession;
import dev.whiskers.bloodlinehotkeys.common.ClientSettings;
import dev.whiskers.bloodlinehotkeys.common.FxControls;
import dev.whiskers.bloodlinehotkeys.common.FxEngine;
import dev.whiskers.bloodlinehotkeys.common.HudEditorModel;
import dev.whiskers.bloodlinehotkeys.common.HudGeometry;
import dev.whiskers.bloodlinehotkeys.common.HudLayoutConfig;
import dev.whiskers.bloodlinehotkeys.common.HudPainter;
import dev.whiskers.bloodlinehotkeys.common.KeyLabels;
import java.nio.file.Path;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.loader.api.FabricLoader;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class BloodlineHotkeysClient implements ClientModInitializer {
   private static final Logger LOGGER = LoggerFactory.getLogger(BloodlineHotkeysClient.class);
   private static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(Identifier.fromNamespaceAndPath("bloodline", "keybinds"));
   private static BloodlineHotkeysClient instance;
   private final ClientSession session = new ClientSession();
   private final ClientSettings settings = new ClientSettings(configPath());
   private final HudLayoutConfig layout = new HudLayoutConfig(configPath());
   private final HudGeometry geometry = new HudGeometry(this.layout);
   private final KeyLabels keyLabels = this::abilityKeyLabel;
   private final HudPainter painter = new HudPainter(this.session, this.layout, this.geometry, this.keyLabels);
   private final FxEngine fx = new FxEngine(new McParticles(), this.settings);
   private final FxControls fxControls = new FxControls(this.settings, this.fx);
   private boolean fxCapsSent;
   private BloodlineNetworkBridge networkBridge;
   private final KeyMapping[] keys = new KeyMapping[5];
   private KeyMapping editHudKey;

   private static Path configPath() {
      return FabricLoader.getInstance().getConfigDir().resolve("bloodline_hotkeys.properties");
   }

   public void onInitializeClient() {
      instance = this;
      McParticleTypes.register();
      this.settings.load();
      this.layout.load();
      this.keys[0] = this.registerKey("key.bloodline.primary", InputConstants.KEY_V);
      this.keys[1] = this.registerKey("key.bloodline.secondary", InputConstants.KEY_B);
      this.keys[2] = this.registerKey("key.bloodline.special", InputConstants.KEY_N);
      this.keys[3] = this.registerKey("key.bloodline.fourth", InputConstants.KEY_G);
      this.keys[4] = this.registerKey("key.bloodline.fifth", InputConstants.KEY_H);
      this.editHudKey = this.registerKey("key.bloodline.edit_hud", InputConstants.KEY_I);
      this.session.fxListener = this.fx;
      this.networkBridge = new VersionedBloodlineNetworkBridge(this.session::handlePayload);
      this.networkBridge.register();
      ClientTickEvents.END_CLIENT_TICK.register(this::tickClient);
      HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("bloodline_hotkeys", "ability_hud"), (graphics, deltaTracker) -> this.renderHud(graphics));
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

   private KeyMapping registerKey(String translationKey, int defaultKey) {
      return KeyMappingHelper.registerKeyMapping(this.createKeyBinding(translationKey, defaultKey));
   }

   private KeyMapping createKeyBinding(String translationKey, int defaultKey) {
      return new KeyMapping(translationKey, defaultKey, CATEGORY);
   }

   private static int modelButton(MouseButtonEvent click) {
      return click.button() == InputConstants.MOUSE_BUTTON_LEFT ? 0 : 1;
   }

   private static int opaque(int color) {
      return McGfx.opaque(color);
   }

   static Screen createConfigScreen(Screen parent) {
      BloodlineHotkeysClient client = instance;
      return client == null ? parent : client.new SettingsHubScreen(parent);
   }

   private String abilityKeyLabel(int index) {
      return index >= 0 && index < this.keys.length && this.keys[index] != null ? this.keys[index].getTranslatedKeyMessage().getString() : "?";
   }

   private void tickClient(Minecraft client) {
      this.fx.tick();
      if (client.player != null && client.getConnection() != null) {
         while (this.editHudKey.consumeClick() && client.gui.screen() == null) {
            client.gui.setScreen(new AbilityHudEditorScreen(client.gui.screen()));
         }

         if (!this.session.hotkeyHandshakeActive && this.session.shouldSendHello()) {
            this.sendOpcode("HELLO");
            this.session.lastHelloAt = System.currentTimeMillis();
         }

         String connectPayload = this.session.takeConnectPayload();
         if (connectPayload != null) {
            this.sendOpcode(connectPayload);
         }

         if (this.session.hotkeyHandshakeActive && !this.fxCapsSent) {
            this.sendFxCaps();
            this.fxCapsSent = true;
         }

         if (this.session.hotkeyHandshakeActive) {
            String[] abilities = new String[]{"PRIMARY", "SECONDARY", "SPECIAL", "FOURTH", "FIFTH"};

            for (int slot = 0; slot < abilities.length; ++slot) {
               while (this.keys[slot].consumeClick()) {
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

   void sendFxCaps() {
      if (this.session.hotkeyHandshakeActive) {
         this.sendOpcode(ClientSession.fxCapsPayload(this.settings.fxEnabled));
      }
   }

   void previewEffect() {
      Minecraft client = Minecraft.getInstance();
      if (client.player != null) {
         double yaw = Math.toRadians((double)client.player.getYRot());
         double dx = -Math.sin(yaw);
         double dz = Math.cos(yaw);
         this.fxControls.preview(client.player.getX() + dx * 3.0, client.player.getY(), client.player.getZ() + dz * 3.0, dx, 0.0, dz);
      }
   }

   private void renderHud(GuiGraphicsExtractor graphics) {
      Minecraft client = Minecraft.getInstance();
      if (client.player != null && !client.gui.hud.isHidden() && this.session.hotkeyHandshakeActive && !(client.gui.screen() instanceof AbilityHudEditorScreen)) {
         Font font = client.font;
         int width = client.getWindow().getGuiScaledWidth();
         int height = client.getWindow().getGuiScaledHeight();
         this.painter.render(new McGfx(graphics, font), width, height);
         this.renderKeyConflictHint(graphics, font, width);
      }
   }

   private void renderKeyConflictHint(GuiGraphicsExtractor context, Font text, int width) {
      Minecraft client = Minecraft.getInstance();
      Screen screen = client.gui.screen();
      if (screen != null && screen.getClass().getSimpleName().equals("KeybindsScreen")) {
         String conflicts = this.conflictsSummary(client);
         if (!conflicts.isBlank()) {
            int messageWidth = text.width(conflicts);
            int x = Math.max(4, (width - messageWidth) / 2);
            context.text(text, conflicts, x, 6, opaque(-21931));
         }
      }
   }

   private String conflictsSummary(Minecraft client) {
      if (client.options != null && client.options.keyMappings != null) {
         StringBuilder builder = new StringBuilder("BloodlineSMP conflicts: ");
         boolean any = false;
         KeyMapping[] bloodline = new KeyMapping[]{this.keys[0], this.keys[1], this.keys[2], this.keys[3], this.keys[4]};

         for(KeyMapping ours : bloodline) {
            if (ours != null) {
               String ourBound = ours.getTranslatedKeyMessage().getString();

               for(KeyMapping other : client.options.keyMappings) {
                  if (other != null && other != ours) {
                     String otherBound = other.getTranslatedKeyMessage().getString();
                     if (!ours.same(other) && !ourBound.isBlank() && ourBound.equalsIgnoreCase(otherBound)) {
                        if (any) {
                           builder.append(", ");
                        }

                        builder.append(ourBound).append(" (").append(otherBound).append(")");
                        any = true;
                        break;
                     }
                  }
               }
            }
         }

         return any ? builder.toString() : "";
      } else {
         return "";
      }
   }

   private final class SettingsHubScreen extends Screen {
      private final Screen parent;
      private Button effectsButton;
      private Button intensityButton;
      private Button previewButton;

      private SettingsHubScreen(Screen parent) {
         super(Component.literal("Bloodline Hotkeys"));
         this.parent = parent;
      }

      protected void init() {
         int centerX = this.width / 2;
         int centerY = this.height / 2;
         this.clearWidgets();
         this.addRenderableWidget(Button.builder(Component.literal("Edit Ability HUD"), (button) -> {
            if (this.minecraft != null) {
               this.minecraft.gui.setScreen(BloodlineHotkeysClient.this.new AbilityHudEditorScreen(this));
            }

         }).bounds(centerX - 100, centerY - 46, 200, 20).build());
         this.effectsButton = Button.builder(Component.literal(BloodlineHotkeysClient.this.fxControls.enabledLabel()), (button) -> {
            BloodlineHotkeysClient.this.fxControls.toggle();
            BloodlineHotkeysClient.this.sendFxCaps();
            button.setMessage(Component.literal(BloodlineHotkeysClient.this.fxControls.enabledLabel()));
         }).bounds(centerX - 100, centerY - 12, 200, 20).build();
         this.addRenderableWidget(this.effectsButton);
         this.intensityButton = Button.builder(Component.literal(BloodlineHotkeysClient.this.fxControls.intensityLabel()), (button) -> {
            BloodlineHotkeysClient.this.fxControls.cycleIntensity();
            button.setMessage(Component.literal(BloodlineHotkeysClient.this.fxControls.intensityLabel()));
         }).bounds(centerX - 100, centerY + 12, 200, 20).build();
         this.addRenderableWidget(this.intensityButton);
         this.previewButton = Button.builder(Component.literal(BloodlineHotkeysClient.this.fxControls.previewLabel()), (button) -> {
            BloodlineHotkeysClient.this.previewEffect();
            button.setMessage(Component.literal(BloodlineHotkeysClient.this.fxControls.previewLabel()));
         }).bounds(centerX - 100, centerY + 36, 200, 20).build();
         this.previewButton.active = this.minecraft != null && this.minecraft.player != null;
         this.addRenderableWidget(this.previewButton);
         this.addRenderableWidget(Button.builder(Component.literal("Done"), (button) -> {
            this.onClose();
         }).bounds(centerX - 100, centerY + 70, 200, 20).build());
      }

      public void onClose() {
         if (this.minecraft != null) {
            this.minecraft.gui.setScreen(this.parent);
         }

      }

      public void extractRenderState(GuiGraphicsExtractor context, int mouseX, int mouseY, float delta) {
         super.extractRenderState(context, mouseX, mouseY, delta);
         context.centeredText(this.font, this.title, this.width / 2, this.height / 2 - 92, opaque(16777215));
         context.centeredText(this.font, Component.literal(this.previewButton.active ? "Effects are drawn by the mod; players without it see vanilla particles" : "Join a world to preview effects"), this.width / 2, this.height / 2 + 96, opaque(11184810));
         context.centeredText(this.font, Component.literal("Ability keys are under Options > Controls > Key Binds"), this.width / 2, this.height / 2 + 108, opaque(13158600));
      }
   }

   private final class AbilityHudEditorScreen extends Screen {
      private final Screen parent;
      private final HudEditorModel model = new HudEditorModel(BloodlineHotkeysClient.this.session, BloodlineHotkeysClient.this.layout, BloodlineHotkeysClient.this.geometry, BloodlineHotkeysClient.this.painter, BloodlineHotkeysClient.this.keyLabels);
      private EditBox xField;
      private EditBox yField;
      private EditBox sizeField;
      private boolean syncingFields;

      private AbilityHudEditorScreen(Screen parent) {
         super(Component.literal("Bloodline Ability HUD"));
         this.parent = parent;
      }

      protected void init() {
         this.clearWidgets();
         this.model.setScreenSize(this.width, this.height);
         int panelX = HudEditorModel.WIDGET_PANEL_X;
         int panelY = HudEditorModel.WIDGET_PANEL_Y;
         this.xField = this.numberField(panelX + 44, panelY + 22, 54, "X");
         this.yField = this.numberField(panelX + 44, panelY + 48, 54, "Y");
         this.sizeField = this.numberField(panelX + 44, panelY + 74, 54, "Size");
         this.addRenderableWidget(this.xField);
         this.addRenderableWidget(this.yField);
         this.addRenderableWidget(this.sizeField);
         this.addRenderableWidget(Button.builder(Component.literal("Reset Pick"), (button) -> {
            this.model.resetPick();
            this.syncFields();
         }).bounds(panelX, panelY + 108, 98, 20).build());
         this.addRenderableWidget(Button.builder(Component.literal("Reset All"), (button) -> {
            this.model.resetAll();
            this.syncFields();
         }).bounds(panelX, panelY + 132, 98, 20).build());
         this.addRenderableWidget(Button.builder(Component.literal("Done"), (button) -> {
            this.model.save();
            if (this.minecraft != null) {
               this.minecraft.gui.setScreen(this.parent);
            }
         }).bounds(panelX, panelY + 156, 98, 20).build());
         this.syncFields();
      }

      private EditBox numberField(int x, int y, int width, String label) {
         EditBox field = new EditBox(this.font, x, y, width, 20, Component.literal(label));
         field.setMaxLength(4);
         field.setResponder((value) -> {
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
            this.xField.setValue(values[0]);
            this.yField.setValue(values[1]);
            this.sizeField.setValue(values[2]);
            this.syncingFields = false;
         }
      }

      private void applyFields() {
         if (this.xField != null && this.yField != null && this.sizeField != null) {
            this.model.applyFields(this.xField.getValue(), this.yField.getValue(), this.sizeField.getValue());
         }
      }

      public boolean mouseClicked(MouseButtonEvent click, boolean doubleClick) {
         if (this.model.mouseClicked(click.x(), click.y(), modelButton(click))) {
            this.syncFields();
            return true;
         } else {
            return super.mouseClicked(click, doubleClick);
         }
      }

      public boolean mouseDragged(MouseButtonEvent click, double offsetX, double offsetY) {
         if (this.model.mouseDragged(click.x(), click.y(), modelButton(click))) {
            this.syncFields();
            return true;
         } else {
            return super.mouseDragged(click, offsetX, offsetY);
         }
      }

      public boolean mouseReleased(MouseButtonEvent click) {
         return this.model.mouseReleased(modelButton(click)) ? true : super.mouseReleased(click);
      }

      public boolean keyPressed(KeyEvent input) {
         boolean handled = super.keyPressed(input);
         this.applyFields();
         return handled;
      }

      public boolean charTyped(CharacterEvent input) {
         boolean handled = super.charTyped(input);
         this.applyFields();
         return handled;
      }

      public void onClose() {
         this.model.save();
         if (this.minecraft != null) {
            this.minecraft.gui.setScreen(this.parent);
         }
      }

      public void extractBackground(GuiGraphicsExtractor context, int mouseX, int mouseY, float delta) {
         try {
            super.extractBackground(context, mouseX, mouseY, delta);
         } catch (IllegalStateException exception) {
            if (exception.getMessage() == null || !exception.getMessage().contains("blur")) {
               throw exception;
            }

            LOGGER.warn("Skipped AbilityHudEditorScreen background; blur was already applied this frame.", exception);
            context.fill(0, 0, this.width, this.height, -1442840576);
         }
      }

      public void extractRenderState(GuiGraphicsExtractor context, int mouseX, int mouseY, float delta) {
         this.model.render(new McGfx(context, this.font), this.title.getString());
         super.extractRenderState(context, mouseX, mouseY, delta);
      }
   }

   public interface BloodlineNetworkBridge {
      void register();

      boolean canSend();

      void send(String payload);
   }
}
