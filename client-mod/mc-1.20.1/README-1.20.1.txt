Bloodline Hotkeys - Minecraft 1.20 to 1.20.4 (Fabric, Yarn mappings 1.20.1, Java 17)

Build: gradle build (or `gradle universalJar` from the folder above). Jar ends up in build/libs/

Compiled against 1.20.1, meant for 1.20 up to 1.20.4. 1.20.5 and 1.20.6 are NOT covered: their networking was rewritten (CustomPayload), they
belong with the 1.21 bridge.
Differences from mc-1.19.4: everything is drawn through DrawContext instead of MatrixStack (HUD callback, McGfx, the three screens).
The screens do not call Screen.renderBackground (its signature changed in 1.20.2); they draw the dim background themselves with
DrawContext.fillGradient so one jar works on 1.20 - 1.20.4.

Not compiled or run when this was written. Check that the versions in gradle.properties exist (Yarn / Fabric API for 1.20.1).
Test on 1.20.1 and 1.20.4 (the two ends of the range).
