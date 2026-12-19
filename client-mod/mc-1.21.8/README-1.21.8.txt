Bloodline Hotkeys - Minecraft 1.21.6 to 1.21.8 (Fabric, Yarn mappings 1.21.8, Java 21)

Build: gradle build (or `gradle universalJar` from the folder above). Jar ends up in build/libs/

Compiled against 1.21.8, meant for 1.21.6 up to 1.21.8. 1.21.9 and 1.21.10 are NOT covered: input events were reworked there.
Differences from mc-1.21.5: DrawContext.drawTexture takes a RenderPipeline (RenderPipelines.GUI_TEXTURED) instead of a render-layer function, and text
with an alpha of 0 is drawn invisible, so plain RGB colours get full alpha (McGfx.opaque, same helper as the 1.21.11 module).

Not compiled or run when this was written. Check that the versions in gradle.properties exist (Yarn / Fabric API for 1.21.8).
Test on 1.21.6 and 1.21.8 (the two ends of the range).
