Bloodline Hotkeys - Minecraft 1.21.2 to 1.21.5 (Fabric, Yarn mappings 1.21.5, Java 21)

Build: gradle build (or `gradle universalJar` from the folder above). Jar ends up in build/libs/

Compiled against 1.21.5, meant for 1.21.2 up to 1.21.5.
Differences from mc-1.21.1: DrawContext.drawTexture takes a render-layer function (RenderLayer::getGuiTextured) as its first argument and sets up
blending itself, so the RenderSystem calls in McGfx are gone.

Not compiled or run when this was written. Check that the versions in gradle.properties exist (Yarn / Fabric API for 1.21.5).
Test on 1.21.2 and 1.21.5 (the two ends of the range).
