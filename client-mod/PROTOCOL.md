# Client <-> plugin messages

All messages travel on the plugin channel `bloodline:main` as one string; parts are separated by the character U+001F
(shown as `|` below). The first part is the opcode, the rest are `key=value` pairs.

## Existing
| Direction | Message | Meaning |
|---|---|---|
| client -> server | `HELLO` | client asks to connect (once a second until `HOTKEYS_ACK`) |
| server -> client | `SECRET|value=..` | random secret, one per player per join |
| client -> server | `CONNECT|secret=..` | client returns the secret |
| server -> client | `HELLO_ACK`, `HOTKEYS_ACK` | secret accepted, hotkeys on |
| server -> client | `SYNC|bloodline=..|level=..|...` | everything the HUD shows |
| server -> client | `POPUP|message=..|color=..` | popup above the status bar |
| client -> server | `ABILITY|PRIMARY` (or SECONDARY, SPECIAL, FOURTH, FIFTH) | a hotkey was pressed |

## Effects (new)
| Direction | Message | Meaning |
|---|---|---|
| client -> server | `FX_CAPS|enabled=true` | "I draw my own ability effects, don't send me the vanilla particles." Sent once the handshake is accepted and whenever the Mod Menu toggle changes. `enabled=false` = send me vanilla particles. |
| server -> client | `FX|id=raiju_dash|x=..|y=..|z=..|dx=..|dy=..|dz=..|scale=..` | play effect `id` at (x, y, z), pointing along (dx, dy, dz) (a vector, any length), size multiplier `scale` (1 = normal) |

A client without the mod never sends `FX_CAPS`, so the server keeps sending it the normal vanilla particles.
A message with an unknown `id` is ignored by the client, so new effects can be added to the plugin first.

### Effect ids
`raiju_lightning_strike`, `raiju_dash`, `raiju_electric_shock`, `aqua_tidal_surge`, `aqua_water_dash`, `spartan_flame_barrier`, `spartan_hell_domain`, `voider_void_blink`, `voider_darkened`, `otzi_freezing_aura`, `otzi_freeze`, `hera_updraft`, `hera_dash`, `earthian_ground_slam`, `universal_ascension`, `earthian_root_trap`, `earthian_worldbreaker`, `earthian_obsidian_cage`, `earthian_consume`, `raiju_electric_charges`, `raiju_electro_dash`, `spartan_fireball`, `spartan_flaming_hands`, `spartan_inferno_rush`, `spartan_crimson_domain`, `voider_void_control`, `voider_enderman_guard`, `voider_void_collapse`, `voider_void_domain`, `hera_flight`, `hera_wind_control`, `hera_gravity_pull`, `hera_double_jump`, `universal_rift_dash`, `universal_blood_fusion`, `aqua_suffocation_curse`, `otzi_slippery_field`, `verdant_bloom`, `verdant_thorn_lash`, `verdant_spore_cloud`, `verdant_thornguard`, `verdant_grove`, `sanguine_blood_lash`, `sanguine_crimson_pact`, `sanguine_hemorrhage`, `sanguine_blood_pool`, `sanguine_crimson_rage`, `shrieker_sonic_charge`, `shrieker_sonic_boom`, `shrieker_sculk_spread`, `shrieker_shriek`, `shrieker_wardens_gaze`, `shrieker_deep_dark`

Effects are defined in `common/src/main/java/.../common/Effects.java`; add one there and it exists on every version.

### Single player
The effects engine does not care where an effect event comes from. A single-player implementation only has to call
`FxEngine.play(...)` when an ability fires.

Older mods: the `/bloodlinehandshake` command still enables hotkeys; they ignore `SECRET`.
