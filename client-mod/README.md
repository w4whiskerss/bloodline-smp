# Bloodline Hotkeys (client mod)

One repository, one set of shared code, a thin project for each Minecraft version.

```
common/        Code that has no Minecraft classes in it. Fix things here and every version gets the fix.
  src/main/java/.../common   HUD data, protocol handling, layout and bounds, settings, HUD painter, HUD editor logic,
                             BridgeSelector (which Minecraft version uses which bridge)
  src/main/resources         textures, lang files, mod icon
  tests/Check.java           behaviour checks for the shared code (run `gradle checkShared`)
loader/        The two entrypoints every build shares (they read the Minecraft version and start the right bridge).
  tests/                     stand-ins for Fabric/Mod Menu so the entrypoints can be tested without Minecraft (`gradle checkLoader`)
universal/     fabric.mod.json for the single combined jar
build.gradle   Root build: builds every version, then merges them into one jar (tools/ holds the merger)
tools/         MergeUniversal.java (the jar merger) and MergeCheck.java (its tests)
mc-26.2/       Minecraft 26.2     (Fabric, no remapping, Java 25)         classes in dev.whiskers.bloodlinehotkeys.v26_2
mc-26.3/       Minecraft 26.3     (Fabric, no remapping, Java 25, Loom 1.19.4)     classes in dev.whiskers.bloodlinehotkeys.v26_3
mc-26.4/       Minecraft 26.4     (Fabric, no remapping, Java 25, Loom 1.19.7)     classes in dev.whiskers.bloodlinehotkeys.v26_4
mc-1.21.11/    Minecraft 1.21.11  (Fabric, Mojang mappings, Java 21)      classes in dev.whiskers.bloodlinehotkeys.v1_21_11
mc-1.18.2/     Minecraft 1.17-1.18.x (Fabric, Yarn 1.18.2, Java 16 output) classes in dev.whiskers.bloodlinehotkeys.v1_18_2
mc-1.19.2/     Minecraft 1.19.1-1.19.2 (Fabric, Yarn 1.19.2, Java 17)      classes in dev.whiskers.bloodlinehotkeys.v1_19_2
mc-1.19.4/     Minecraft 1.19.3-1.19.4 (Fabric, Yarn 1.19.4, Java 17)      classes in dev.whiskers.bloodlinehotkeys.v1_19_4
mc-1.20.1/     Minecraft 1.20-1.20.4   (Fabric, Yarn 1.20.1, Java 17)      classes in dev.whiskers.bloodlinehotkeys.v1_20_1
mc-1.20.6/     Minecraft 1.20.5-1.20.6 (Fabric, Yarn 1.20.6, Java 21)      classes in dev.whiskers.bloodlinehotkeys.v1_20_6
mc-1.21.1/     Minecraft 1.21-1.21.1   (Fabric, Yarn 1.21.1, Java 21)      classes in dev.whiskers.bloodlinehotkeys.v1_21_1
mc-1.21.5/     Minecraft 1.21.2-1.21.5 (Fabric, Yarn 1.21.5, Java 21)      classes in dev.whiskers.bloodlinehotkeys.v1_21_5
mc-1.21.8/     Minecraft 1.21.6-1.21.8 (Fabric, Yarn 1.21.8, Java 21)      classes in dev.whiskers.bloodlinehotkeys.v1_21_8
mc-1.21.10/    Minecraft 1.21.9-1.21.10 (Fabric, Yarn 1.21.10, Java 21)     classes in dev.whiskers.bloodlinehotkeys.v1_21_10
mc-1.16.5/     Minecraft 1.16.5   (Fabric, Yarn mappings, Java 8 output)  classes in dev.whiskers.bloodlinehotkeys.v1_16_5
```

Each `mc-*` folder is a normal Gradle project that also compiles `../common` and `../loader`. Open them one at a time in your IDE.

## Where to change things

| You want to change | Where |
|---|---|
| How the HUD looks (bar text, colours, boxes, timer, popups) | `common/.../HudPainter.java` |
| Popup colours | `common/.../Util.java` (`popupColor`) |
| What the server sends and how it is read | `common/.../ClientSession.java` |
| Where boxes go, window-size scaling | `common/.../HudGeometry.java`, `HudLayoutConfig.java` |
| Auto-handshake server list and effect settings | `common/.../ClientSettings.java` |
| Ability particle effects | `common/.../Effects.java` (shapes in `Fx.java`, runner in `FxEngine.java`) |
| Mod Menu effect buttons (on/off, intensity, preview) | `common/.../FxControls.java` |
| Particle sprites | `common/src/main/resources/assets/bloodlinesmp` (`particles/*.json` + `textures/particle/*.png`); names listed in `CustomParticles.java` |
| HUD editor behaviour (drag, resize, fields) | `common/.../HudEditorModel.java` |
| Keybinds, screens, networking, drawing calls | the `mc-*` folder for that version only |

See `PROTOCOL.md` for the messages the plugin and the client exchange.

The shared code must stay Java 8 compatible (the 1.16.5 build targets Java 8) and must not import any Minecraft class.
The only things it needs from a version are the small `Gfx` and `KeyLabels` interfaces.

## Building

```
gradle universalJar         # builds every version, then merges ONE jar: build/universal/bloodline-hotkeys-<version>-universal.jar
gradle buildAll             # every version, one jar each (mc-*/build/libs)
gradle build                # everything above plus the merger tests
gradle -p mc-26.2 build     # one version on its own
gradle check                # all tests: shared code (checkShared), version detection (checkLoader, checkLoaderUnsupported), jar merger (checkMerge)
```

The root `build.gradle` includes the three `mc-*` folders as a Gradle composite build, so every version keeps its own Loom plugin, mappings and Java level.
Run Gradle on JDK 25 (the 26.x modules compile for Java 25; the others build fine on it). The 26.3 and 26.4 modules need Loom 1.19.4 / 1.19.7, which Fabric API builds with Gradle 9.9.2, so use Gradle 9.9.2 or newer. Set the combined jar's version with `universal_version` in `gradle.properties`.

Requirements: Gradle 9.x and JDK 25 (JDK 21 is enough for `-p mc-1.21.11` / `-p mc-1.16.5` alone). Check `fabric_api_version` in `mc-1.21.11/gradle.properties` against the Fabric API builds that exist for 1.21.11.

## One jar for every version

`gradle universalJar` merges the builds into a single jar. How it works:

1. The shared code (`common` + `loader`) is taken once, from the 1.16.5 build, because that one is Java 8 bytecode and so loads on every Java.
2. From the other builds only their own package (`v1_21_11`, `v26_2`) is copied in. Each version's classes already live in their own package, so nothing collides.
3. At startup `BloodlineHotkeysEntry` asks Fabric for the Minecraft version (`FabricLoader.getModContainer("minecraft")`), `BridgeSelector` picks the matching package, and only that package is ever loaded. Classes that are never loaded can't fail on a missing Minecraft class or a newer Java.

`MergeUniversal` refuses to write the jar if shared code is newer than Java 8, if a bridge or the shared entrypoints are missing, if the sprites/lang files differ between builds, or if Mod Menu stubs leaked in.

Mod Menu: there is exactly one `modmenu` entrypoint, `BloodlineModMenuEntry`. A Mod Menu entrypoint that points at a missing Mod Menu class crashes the game on startup, so the jar must never list several. The entrypoint doesn't name Minecraft's `Screen` class (its name differs per version); it builds Mod Menu's factory at runtime and passes the parent screen to the bridge's `createConfigScreen`.

### Adding a Minecraft version

1. Make an `mc-<version>` folder (copy the nearest one), put its classes in package `dev.whiskers.bloodlinehotkeys.<id>` and keep the class `BloodlineHotkeysClient` with a static `createConfigScreen(Screen)`.
2. Add one line to `BRIDGES` in `common/.../BridgeSelector.java` (id, first version, first version it does *not* cover, label) and a test line in `common/tests/Check.java`.
3. Add the folder to `includeBuild` in `settings.gradle` and to `bridges` in `build.gradle` (the base, oldest-Java build stays first), and its Minecraft range to `universal/fabric.mod.json`.

## Checking the Minecraft calls against the real mappings

`python3 tools/yarn_audit.py` downloads the Yarn mappings from GitHub and checks, for every version-specific bridge, that each Minecraft method or field it uses exists at the version it is compiled against and keeps the same underlying name and descriptor across the whole range it claims to support. It caught the problems below, so run it after adding or widening a bridge. It does not cover Fabric API calls or the two Mojang-mapped modules (1.21.11, 26.2).

Things it found that a plain compile would not:
- Yarn calls a screen's close method `onClose()` up to 1.17 and `close()` from 1.18. Our screens had `onClose()` without `@Override`, which compiles on every version but is never called on 1.18 and up, so Esc closed everything and the HUD editor never saved. The bridges from 1.18.2 up now use `close()` and every overriding method has `@Override`, so a wrong name becomes a compile error.
- 1.19 removed `ResourceManager.containsResource` (use `getResource(id).isPresent()`), 1.19.4 renamed `GameRenderer.getPositionTexShader` to `getPositionTexProgram`, and 1.21.5 renamed `Registry.getOrEmpty` to `getOptionalValue` and `WorldAccess.addParticle` to `addParticleClient`. These renames are compile-time only; the underlying methods are the same on every version in a range.

## Differences between versions

- 26.2 also shows a hint on the Controls screen when a bloodline key conflicts with another key.
- 1.21.11, 1.17-1.18.x and 1.16.5 don't have that hint.
- 1.17-1.18.x is compiled against 1.18.2 only, so test it on 1.17.1 as well; it stops at 1.19 because chat commands changed there.
- 1.19.1-1.19.2, 1.19.3-1.19.4 and 1.20-1.20.4 are each compiled against one version (1.19.2, 1.19.4, 1.20.1), so test both ends of each range. 1.19.0 is not supported (1.19.1 changed chat commands again). 1.20.5 and 1.20.6 have their own bridge because networking was rewritten there (CustomPayload).
- 1.20.5-1.20.6, 1.21-1.21.1, 1.21.2-1.21.5 and 1.21.6-1.21.8 are each compiled against one version (1.20.6, 1.21.1, 1.21.5, 1.21.8): test both ends of each range. What changes between them: 1.20.5 networking (CustomPayload), 1.21 `Identifier.of`, 1.21.2 `drawTexture` takes a render-layer function, 1.21.6 it takes a render pipeline and text colours need an alpha.
- 26.x is unobfuscated, so a jar built for one 26.x version does not run on the next. 26.3 and 26.4 each have their own module. 26.3 replaced GLFW with SDL (key codes and mouse-button numbers changed, so the default keys use `InputConstants.KEY_*` and the editor converts the button via `InputConstants.MOUSE_BUTTON_LEFT`) and moved `RenderPipeline` to another package. 26.4 changed the GUI render API: `extractRenderState(graphics)` / `extractBackground(graphics)` no longer receive mouse or delta, the HUD element takes only `graphics`, and blits use `GuiPipeline.TEXTURED`. These were taken from Fabric API's own 26.3 and 26.4 sources (imports, mixin signatures and call shapes), not from a compile. 26.3.x and 26.4.x patch releases (such as 26.4.1) are assumed to keep the same API.
- 1.17.x is covered by the 1.17-1.18.x bridge. On 1.17 the Fabric API mod id is `fabric` (1.18 provides it as `fabric-api` plus `fabric`), so that module's standalone jar depends on `fabric` to load on both.
- 1.21.9-1.21.10 is compiled against 1.21.10 and covers the reworked input events (Click, KeyInput, CharInput), key binding categories and `HudElementRegistry`. 1.21.11 keeps its own Mojang-mapped module. The Yarn audit suggests the 1.21.10 bridge would also run on 1.21.11, so `mc-1.21.11` could eventually be dropped; that has not been tested.
- Between 1.19.4 and 1.20 the HUD and screens moved from MatrixStack to DrawContext; the 1.20 bridge draws its own dim screen background because Screen.renderBackground changed signature in 1.20.2.
- The 1.16.5 Mod Menu button now uses the `com.terraformersmc.modmenu` package like the other versions. Mod Menu 1.14.x for 1.16.x used the old `io.github.prospector.modmenu` package; with that old Mod Menu installed the game would fail to start, so test the 1.16.5 jar with the Mod Menu version you actually use.

Nothing here has been built against Minecraft yet. The shared code, the entrypoints and the jar merger compile and pass `gradle check`-equivalent runs, but the Gradle wiring itself has not been run.

## Custom particle sprites

`assets/bloodlinesmp` holds 55 particle sprites (four 16x16 frames each). Every version registers them as particle types named
`bloodlinesmp:<name>` (`McParticleTypes`); each one behaves like a vanilla end rod but uses our texture. Effects list a sprite first and a
vanilla particle after it (`"bloodlinesmp:raiju_arc|electric_spark|crit"`), so if registration ever fails the effect still shows vanilla particles.
`CustomParticles.PENDING` lists sprites that effects already refer to but that have no texture files yet (they fall back to vanilla particles until the files are added and the name is moved to `NAMES`). It is empty right now.
Every sprite is used by at least one effect.
