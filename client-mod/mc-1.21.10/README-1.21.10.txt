Bloodline Hotkeys - Minecraft 1.21.9 to 1.21.10 (Fabric, Yarn mappings 1.21.10, Java 21)

Build: gradle build (or `gradle universalJar` from the folder above). Jar ends up in build/libs/

Compiled against 1.21.10, meant for 1.21.9 and 1.21.10. 1.21.11 keeps its own module (mc-1.21.11, Mojang mappings).
Differences from mc-1.21.8: input events became objects (Click, KeyInput, CharInput), key bindings take a KeyBinding.Category instead of a
translation-key string (and no input type), and the HUD is registered through Fabric API's HudElementRegistry (same as mc-1.21.11).

Not compiled or run when this was written. The Yarn calls were checked against the real mappings with tools/yarn_audit.py.
