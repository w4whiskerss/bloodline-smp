Bloodline Hotkeys - Minecraft 1.21.11 build (Fabric, Mojang official mappings, Java 21)

Derived from the 26.2 source. Differences from the 26.2 build:
  - GUI/render method names for 1.21.11 (GuiGraphics, render(), drawString(), setScreen()),
    Loom uses officialMojangMappings(), Java 21.
  - Key registration looks up Fabric API's helper class at runtime (name changed between Fabric API versions).
  - Left out: single-player abilities and the key-conflict hint on the controls screen.

Build:  Gradle 9.x with Loom 1.17.x (same as the 26.2 project):  gradle build
Check:  gradle.properties -> fabric_api_version must be an existing Fabric API build for 1.21.11
        (https://modrinth.com/mod/fabric-api/versions, filter 1.21.11).

Not compiled or run when this was written - please test.
