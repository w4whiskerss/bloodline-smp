# Bloodline SMP Client Mod

Bloodline SMP Client Mod is the companion mod for the **Bloodline SMP** server plugin. It adds the custom HUD, ability icons, cooldown overlays, rebindable keybinds, and live syncing that make the bloodline system work properly on the client.

This mod is made specifically for **Bloodline SMP** Server Plugin and is not intended to be a standalone content mod currently. It exists to display your active bloodline and level, show locked and unlocked abilities, and provide the extra client-side feedback the server plugin cannot fully render by itself. Servers can choose to require it; players without it use the normal plugin controls.

[![Discord](https://cdn.modrinth.com/data/cached_images/de7f2f606702569cd98fc1f6a0b29dbf817dd870.png)](https://discord.gg/mYSNEaDY7d)
[![Fabric](https://cdn.modrinth.com/data/cached_images/513035d1231a86dff137c74e04a5e64633593f10.png)](https://fabricmc.net/)

## Features

- **Ability HUD** with icons, cooldown overlays, active-ability timers, and popup messages
- **Rebindable keybinds** for all five ability slots
- **HUD editor** (default `I`): drag and resize the status bar and each ability box
- **Auto-handshake server list** (default `O`): saved servers connect to the bloodline system automatically
- **Mod Menu support** with a settings screen
- **Colored popups** for ability feedback, level changes and server messages

## Supported versions

- **Minecraft 26.2**
- **Minecraft 1.21.11**
- **Minecraft 1.16.x**

Requires Fabric Loader and Fabric API.

# Bloodline SMP Server Plugin

The Bloodline SMP plugin runs the gameplay: bloodline assignment, abilities, passives, items, crafting and progression. It's for **Paper 1.20.x to 26.2**. Place the jar in your `plugins` folder and restart.

### How it works

- **First join:** each player is rolled a bloodline using weighted chances you can change in the config. Raiju, Otzi and Hera are rarer than the rest by default.
- **Upgrade Potions:** raise your bloodline's level, up to level 5. They drop when a player dies.
- **Trait Potions:** switch you to another bloodline and store a level. They can be crafted, or dropped on death.
- **Death penalty:** each death costs levels (1 by default, set with `death.level-loss`). Your last level is never lost. On your last level a death only drops a Trait Potion.
- **Grace period:** admins can start a timed no-PvP window with `/gracestart`.
- **Two gameplay modes:** `public` and `scripted`. This changes the fifth ability of Spartan and Voider.
- **Disabled worlds and areas:** turn bloodline gameplay off in chosen worlds, or mark no-abilities areas.

<details>
<summary>Crafting Trait Potions</summary>

Each Trait Potion recipe needs two Upgrade Potions plus two of a bloodline-specific item. All of these can be changed in `crafting` in the config.

| Bloodline | Item |
|---|---|
| Aqua | Water Bucket |
| Earthian | Dirt |
| Hera | Breeze Rod (a Feather on servers older than 1.21) |
| Otzi | Blue Ice |
| Raiju | Rabbit Foot |
| Spartan | Blaze Powder |
| Voider | Ender Pearl |

</details>

<details>
<summary>Commands</summary>

| Command | What it does | Permission |
|---|---|---|
| `/bloodline` | Opens the Bloodline menu | everyone |
| `/ability1` to `/ability5` | Trigger your abilities (for players without the client mod) | everyone |
| `/removearea` | Removes a no-abilities area you're standing in | everyone |
| `/bloodlineadmin` | Opens the admin panel | admin panel list |
| `/bloodlinereload` | Reloads the config | `bloodline.reload` |
| `/gracestart`, `/gracestop`, `/gracetimeset` | Control the grace period | `bloodline.grace` |
| `/blooddomainwand` | Gives or saves the Blood Domain Wand | op |
| `/bloodlinetest` | Testing commands | op |

</details>

<details>
<summary>PlaceholderAPI placeholders</summary>

If PlaceholderAPI is installed, the plugin adds `%bloodline_...%` placeholders. In the table, `<bloodline>` is one of `aqua`, `earthian`, `spartan`, `voider`, `raiju`, `otzi`, `hera` or `universal`. Times are in milliseconds.

**Bloodline info**

| Placeholder | Returns |
|---|---|
| `%bloodline_uuid%` | The player's UUID |
| `%bloodline_active%` | Active bloodline key, for example `AQUA` (empty if none) |
| `%bloodline_active_name%` | Active bloodline name, for example `Aqua` (`None` if none) |
| `%bloodline_active_level%` | Active bloodline level (`0` if none) |
| `%bloodline_level_<bloodline>%` | The player's level in that bloodline |
| `%bloodline_owns_<bloodline>%` | `true` or `false`: the player owns that bloodline |
| `%bloodline_is_<bloodline>%` | `true` or `false`: that bloodline is the active one |
| `%bloodline_list%` | All bloodline names, separated by commas |
| `%bloodline_count%` | Number of bloodlines |
| `%bloodline_exists_<bloodline>%` | `true` or `false`: that bloodline exists |
| `%bloodline_all_base_maxed%` | `true` or `false`: every base bloodline is at max level |
| `%bloodline_fresh_assignment%` | `true` or `false`: a new bloodline roll is pending |
| `%bloodline_omni_blade_locked%` | `true` or `false`: Omni Blade spectator lock |

**Cooldowns**

| Placeholder | Returns |
|---|---|
| `%bloodline_cooldown_<key>%` | Time when that cooldown ends (`0` if none) |
| `%bloodline_cooldown_remaining_<key>%` | Time left on that cooldown (`0` if ready) |

The cooldown key is the ability's internal key, for example `voider.void_collapse`.

**Ability states**

| Placeholder | Returns |
|---|---|
| `%bloodline_spartan_flaming_hands%` | `true` or `false`: Flaming Hands is active |
| `%bloodline_spartan_flaming_hands_remaining%` | Time left on Flaming Hands |
| `%bloodline_spartan_flaming_hands_until%` | Time when Flaming Hands ends |
| `%bloodline_spartan_cursed%` | `true` or `false`: the player is cursed |
| `%bloodline_spartan_cursed_remaining%` | Time left on the curse |
| `%bloodline_spartan_cursed_until%` | Time when the curse ends |
| `%bloodline_spartan_cursed_by%` | UUID of the player who cursed them |
| `%bloodline_void_send_charges%` | Void charges |
| `%bloodline_void_send_last_recharge%` | Time of the last charge refill |
| `%bloodline_void_daily_effect%` | Today's random potion effect (empty if none) |
| `%bloodline_void_daily_effect_assigned%` | Time the daily effect was rolled |

</details>

<details>
<summary>Full config.yml</summary>

```yaml
mode: public

admin-mode: false

recipe-book:
  force-discover-all:
    enabled: false
    join-delay-ticks: 40
    reload-delay-ticks: 20

worlds:
  enabled: false
  disabled:
    - hub

grace:
  default-seconds: 300

auto-update:
  enabled: false
  github-release-api: "https://api.github.com/repos/w4whiskerss/bloodline-smp/releases/latest"
  asset-prefix: "bloodline-smp-"

testing:
  enable-test-commands: true

admin-panel:
  enabled: true
  allowed-usernames:
    - your_name_here

first-join-selection:
  chances:
    aqua: 25.0
    earthian: 25.0
    spartan: 25.0
    raiju: 12.5
    otzi: 12.5
    hera: 12.5
    voider: 25.0

discord-webhook:
  enabled: false
  mode: webhook
  url: ""
  bot-token: ""
  channel-id: ""

client-mod:
  enabled: true
  required: true
  timeout-seconds: 15
  debug: false

death:
  # levels lost on each death (minimum level 1 is kept); 0 = no level loss
  level-loss: 1

drops:
  trait-potion-chance: 0.25
  # on a player's last level (level 1) a death only drops a trait potion, with this chance (1.0 = always)
  last-level-trait-potion-chance: 1.0
  blood-drop-chance: 0.08
  mob-blood-drop-chance: 0.025

bloodlines:
  aqua:
    water-strength-amplifier-per-level: 0
    dolphins-grace-amplifier-at-level-5: 0
    water-dash:
      cooldown-seconds: 60
      cooldown-reduction-per-level: 3
      water-strength: 1.7
      land-strength: 1.05
      strength-per-level: 0.08
      hit-radius: 1.3
      hit-radius-per-level: 0.06
      damage: 3.0
      damage-per-level: 0.45
      knockback: 0.9
      knockback-per-level: 0.05
    suffocation-curse:
      duration-seconds: 7
      duration-seconds-per-level: 0
      cooldown-seconds: 180
      cooldown-reduction-per-level: 8
      range: 18.0
      range-per-level: 1.0
      damage-per-second: 0.65
      damage-per-second-per-level: 0.2
      air-loss-per-second: 25
      slowness-amplifier-at-level-5: 1
    tidal-surge:
      duration-seconds: 8
      duration-seconds-per-level: 1
      cooldown-seconds: 300
      cooldown-reduction-per-level: 10
      radius: 4.0
      radius-per-level: 0.25
      damage: 2.5
      damage-per-level: 0.45
      knockback: 0.95
      knockback-per-level: 0.05
      strength-amplifier-at-level-5: 1
      speed-amplifier-at-level-5: 0
      dolphins-grace-amplifier-at-level-5: 0
      teleport-water-world:
        enabled: false
        world-name: "bloodline_aqua_realm"
        spawn-y: 65

  spartan:
    passive:
      strength-amplifier-at-level-5: 0
    fireball:
      cooldown-seconds: 120
      cooldown-reduction-per-level: 6
      hold-seconds: 12
      speed: 1.35
      explosion-power: 1.35
      speed-per-level: 0.06
      explosion-power-per-level: 0.18
    flaming-hands:
      duration-seconds: 25
      duration-seconds-per-level: 3
      burn-seconds: 8
      burn-seconds-per-level: 2
      damage-per-second: 0.65
      damage-per-second-per-level: 0.18
      cooldown-seconds: 600
      cooldown-reduction-per-level: 20
    hell-dominion:
      duration-seconds: 8
      duration-seconds-per-level: 1
      cooldown-seconds: 300
      cooldown-reduction-per-level: 10
      strength-amplifier-at-level-5: 1
      speed-amplifier-at-level-5: 0
      aura-radius: 3.5
      aura-radius-per-level: 0.15
      aura-damage-per-second: 0.65
      aura-damage-per-second-per-level: 0.15
      hit-burn-seconds: 4
      hit-burn-seconds-per-level: 0
      nether-send-radius: 4.0
      nether-send-max-targets: 1
      nether-send-preferred-y: 80
      teleport-fire-world:
        enabled: false
        world-name: "bloodline_spartan_realm"
        spawn-y: 80

  earthian:
    passive:
      regen-after-seconds: 20
      regen-after-seconds-reduction-per-level: 2
      knockback-multiplier: 0.6
      knockback-multiplier-improvement-per-level: 0.05
      fall-damage-multiplier: 0.5
      fall-damage-multiplier-improvement-per-level: 0.05
      resistance-amplifier-at-level-5: 1
    ground-slam:
      launch-power: 1.9
      launch-power-per-level: 0.12
      slam-gravity: 1.6
      radius: 4.5
      radius-per-level: 0.35
      damage: 5.0
      damage-per-level: 1.0
      damage-per-fall-block: 0.6
      cooldown-seconds: 90
      cooldown-reduction-per-level: 8
    root-trap:
      radius: 5.0
      radius-per-level: 0.35
      duration-ticks: 100
      duration-ticks-per-level: 10
      slowness-amplifier-at-level-5: 4
      mining-fatigue-amplifier-at-level-5: 2
      cooldown-seconds: 180
      cooldown-reduction-per-level: 15
    worldbreaker:
      duration-seconds: 8
      duration-seconds-per-level: 1
      cooldown-seconds: 300
      cooldown-reduction-per-level: 12
      radius: 12.0
      radius-per-level: 0.9
      damage: 12.0
      damage-per-level: 1.2
      knockback: 2.0
      knockback-per-level: 0.12
      resistance-amplifier-at-level-5: 1
      slow-amplifier-at-level-5: 2
      tnt-count: 8
      tnt-count-per-level: 1
      tnt-spawn-radius: 4.0
      tnt-spawn-radius-per-level: 0.35
      tnt-fuse-ticks: 32
      explosion-power: 4.0
      explosion-power-per-level: 0.45

  raiju:
    lightning-strike:
      radius: 10.0
      damage: 5.0
      damage-per-level: 0.75
      cooldown-seconds: 60
      cooldown-reduction-per-level: 4
    dash:
      strength: 1.8
      strength-per-level: 0.08
      cooldown-seconds: 25
      cooldown-reduction-per-level: 2
    electric-shock:
      range: 18.0
      duration-ticks: 80
      damage: 4.0
      damage-per-level: 0.5
      cooldown-seconds: 90
      cooldown-reduction-per-level: 5
    electric-charges:
      radius: 10.0
      damage: 3.0
      cooldown-seconds: 300
      cooldown-reduction-per-level: 0
    electro-dash:
      duration-seconds: 12
      strength: 2.1
      trail-damage: 2.0
      cooldown-seconds: 120
      cooldown-reduction-per-level: 0

  otzi:
    freeze:
      range: 18.0
      duration-seconds: 5
      cooldown-seconds: 90
      cooldown-reduction-per-level: 5
    freezing-aura:
      radius: 10.0
      duration-seconds: 15
      cooldown-seconds: 120
      cooldown-reduction-per-level: 5
    slippery-field:
      radius: 10.0
      duration-seconds: 10
      cooldown-seconds: 180
      cooldown-reduction-per-level: 8

  hera:
    double-jump:
      max-per-minute: 3
      window-seconds: 60
    updraft:
      radius: 10.0
      power: 1.5
      cooldown-seconds: 90
      cooldown-reduction-per-level: 5
    flight:
      duration-seconds: 30
      cooldown-seconds: 180
      cooldown-reduction-per-level: 8
    dash:
      strength: 2.2
      cooldown-seconds: 45
      cooldown-reduction-per-level: 3
    control:
      range: 18.0
      duration-seconds: 5
      cooldown-seconds: 180
      cooldown-reduction-per-level: 8
    attract:
      radius: 10.0
      cooldown-seconds: 180
      cooldown-reduction-per-level: 8

  voider:
    # Only enforced in scripted mode. In public mode Voider can be rolled/used by everyone.
    owner-username: "W4Whiskers"
    passive:
      amplifier-at-level-5: 1
    void-blink:
      cooldown-seconds: 45
      cooldown-reduction-per-level: 3
      distance: 12.0
      distance-per-level: 1.0
      follow-up-window-seconds: 3
      bonus-damage: 6.0
      bonus-damage-per-level: 1.25
      knockback: 1.2
      knockback-per-level: 0.12
      invisibility-seconds: 6
      invisibility-seconds-per-level: 1
    darkened:
      radius: 50.0
      duration-seconds: 5
      cooldown-seconds: 240
      cooldown-reduction-per-level: 10
    void-control:
      range: 30.0
      range-per-level: 2.0
      duration-seconds: 5
      cooldown-seconds: 180
      cooldown-reduction-per-level: 10

  universal:
    rift-dash:
      cooldown-seconds: 45
      cooldown-reduction-per-level: 3
    blood-fusion:
      cooldown-seconds: 240
      cooldown-reduction-per-level: 10
      duration-seconds: 8
    ascension:
      cooldown-seconds: 360
      cooldown-reduction-per-level: 15
      duration-seconds: 10

# Craftable potions (ported from the Craftorithm recipes bloodline_*_trait_potion / bloodline_upgrade_potion).
# Apply with /bloodlinereload.
#
# Trait potion (3x3 crafting table):     Upgrade potion (3x3 crafting table):
#   D  B  D                                X  L  X
#   P  E  P                                L  E  L
#   S  D  S                                X  L  X
# D diamond, B blaze rod, E ender eye, P base ingredient, S the bloodline specific item below,
# X experience bottle, L lapis lazuli.
crafting:
  enabled: true
  trait-potion:
    enabled: true
    # Level stored on a crafted trait potion (1-5).
    result-level: 1
    # What the two 'P' slots need. 'upgrade_potion' = this plugin's Upgrade Potion,
    # or any vanilla material name (e.g. DIAMOND, NETHER_STAR).
    base-ingredient: upgrade_potion
    # The two 'S' slots, per bloodline. Every bloodline needs a different item.
    ingredients:
      aqua: WATER_BUCKET
      earthian: DIRT
      hera: BREEZE_ROD
      otzi: BLUE_ICE
      raiju: RABBIT_FOOT
      spartan: BLAZE_POWDER
      voider: ENDER_PEARL
  upgrade-potion:
    enabled: true
```

</details>

## Bloodlines

Abilities unlock as you level up, up to five slots.

<details>
<summary>Aqua</summary>

**Theme:** Water control, pressure, mobility

**Passive:** Water Breathing, Strength, and Dolphin's Grace while in water. Strength grows with your level.

**Abilities**

- `Water Dash`
- `Suffocation Curse`
- `Tidal Surge`

Aqua focuses on movement, pressure, and water-based combat. It is the weakest bloodline in direct raw PvP, but it can still be dangerous through control and positioning.

</details>

<details>
<summary>Earthian</summary>

**Theme:** Tanking, destruction, terrain control

**Passive:** Permanent Resistance, reduced knockback and fall damage, and Regeneration after standing still for 20 seconds. Resistance is stronger at level 5.

**Abilities**

- `Ground Slam`
- `Root Trap`
- `Worldbreaker`
- `Obsidian Cage`
- `Consume`

Earthian is built around area pressure, durability, and battlefield control. It can trap, displace, and overwhelm enemies through terrain-based abilities.

</details>

<details>
<summary>Spartan</summary>

**Theme:** Fire, rage, aggression

**Passive:** Permanent Fire Resistance, plus Strength at level 5.

**Abilities**

- `Fireball`
- `Flaming Hands`
- `Hell Domain`
- `Flame Barrier`
- `Inferno Rush` or `Crimson Domain` depending on server mode

Spartan is a strong offensive bloodline focused on fire, pressure, and direct combat. It rewards aggressive play and high-impact engages.

</details>

<details>
<summary>Voider</summary>

**Theme:** Control, fear, movement, disruption

**Passive:** Invisibility while in the End, and Night Vision from level 4.

**Abilities**

- `Void Blink`
- `Void Control`
- `Darkened`
- `Enderman Guard`
- `Void Collapse` or `Void Domain` depending on server mode

Voider is built around control and high-impact utility. It has strong movement, strong disruption, and some of the most dangerous abilities in the Bloodline SMP system.

</details>

<details>
<summary>Raiju</summary>

**Theme:** Lightning, speed, area denial

**Passive:** Permanent Speed I.

**Abilities**

- `Lightning Strike`
- `Dash`
- `Electric Shock`
- `Electric Charges`
- `Electro Dash`

Raiju is a high-speed lightning bloodline built around chain damage and relentless pressure. Its passive grants permanent Speed I, and its kit combines burst area damage with a devastating dash that leaves a damaging lightning trail behind it.

</details>

<details>
<summary>Otzi</summary>

**Theme:** Ice, crowd control, terrain manipulation

**Passive:** None.

**Abilities**

- `Freeze`
- `Freezing Aura`
- `Slippery Field`

Otzi is a pure control bloodline with no passive, instead pouring all its power into locking enemies down. It can fully immobilize a single target, blanket an area in slowing effects, or turn the battlefield into a sliding ice field to disrupt positioning.

</details>

<details>
<summary>Hera</summary>

**Theme:** Air, mobility, crowd manipulation

**Passive:** Double jump, and no fall damage from up to 10 blocks.

**Abilities**

- `Updraft`
- `Flight`
- `Dash`
- `Wind Control`
- `Gravity Pull`

Hera is an air-based bloodline centered on mobility and repositioning enemies. It offers double jump and temporary Creative Flight for freedom of movement, while its later abilities can launch, pull, or seize control of enemies to dictate fights.

</details>

<details>
<summary>Universal/Omni</summary>

**Theme:** Hybrid, versatility

**Passive:** Weaker versions of the Aqua, Spartan, Earthian, and Voider passives, plus a random level 1 potion effect that changes daily.

**Abilities**

- `Rift Dash`
- `Blood Fusion`
- `Ascension`

Universal/Omni is a mix of Aqua, Earthian, Spartan, & Voider

</details>
