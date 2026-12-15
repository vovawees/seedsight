<p align="center">
  <img src="docs/banner.png" alt="SeedSight — guided seed cracking for Minecraft 26.4" width="100%">
</p>

<h1 align="center">SeedSight</h1>

<p align="center">
  <b>Find any world seed — guided, fast, and without manuals.</b><br>
  Fly around, watch the HUD tell you what to do next, and let the cracker do the math.
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Minecraft-26.4-brightgreen" alt="Minecraft 26.4">
  <img src="https://img.shields.io/badge/Fabric_Loader-0.20.1%2B-blue" alt="Fabric Loader">
  <img src="https://img.shields.io/badge/Java-25-orange" alt="Java 25">
  <img src="https://img.shields.io/github/downloads/vovawees/seedsight/total.svg" alt="Downloads">
  <img src="https://img.shields.io/badge/License-MIT-success" alt="MIT License">
</p>

<table align="center">
  <tr>
    <th align="left">At a glance</th>
    <th align="left"></th>
  </tr>
  <tr><td><b>Game</b></td><td>Minecraft Java <b>26.4</b></td></tr>
  <tr><td><b>Loader</b></td><td>Fabric Loader 0.20.1+</td></tr>
  <tr><td><b>Java</b></td><td>25 (bundled with the game)</td></tr>
  <tr><td><b>Languages</b></td><td>English · Русский · Slovenčina (SK)</td></tr>
  <tr><td><b>Side</b></td><td>Client only</td></tr>
  <tr><td><b>License</b></td><td>MIT</td></tr>
</table>

### Contents

- [Quick start](#quick-start)
- [Screenshots](#screenshots)
- [Features](#features)
- [How it works](#how-it-works)
- [Commands & keys](#commands--keys)
- [Supported structures](#supported-structures)
- [Settings](#settings)
- [FAQ](#faq)
- [Building from source](#building-from-source)
- [Credits](#credits)

---

## Quick start

1. Install **[Fabric Loader 0.20.1+](https://fabricmc.net/use/)** for **Minecraft 26.4**.
2. Download `seedsight-1.0.0.jar` from [Releases](https://github.com/vovawees/seedsight/releases) and drop it into your `mods` folder.
3. Join a world and type:

   ```
   /seedsight auto
   ```

   Done. Easy mode enables everything — outlines through walls, all finders, biome collection, HUD. From then on you just **fly and explore**: the HUD's last line always shows the next step, and `/seedsight guide` explains where to look for what.

## Screenshots

<p align="center">
  <img src="docs/screenshots/hud.png" alt="SeedSight HUD in game" width="100%">
</p>

*HUD in game: collected bits, nearest structure with exact coordinates and direction, golden beacons — and the guide line telling you the next action.*

<p align="center">
  <img src="docs/screenshots/menu.png" alt="Minecraft 26.4 title screen with SeedSight installed" width="100%">
</p>

*SeedSight on the 26.4 title screen (note "Minecraft 26.4 (Modded)" in the corner).*

## Features

### Guided cracking — the mod thinks, you fly

- **`/seedsight auto`** — one-click setup of a sane profile (also a toggle in settings): mod on, XRAY outlines, HUD, beacons, all structure finders, biome collection, end pillars.
- **`/seedsight guide`** — a personalized walkthrough computed from your live progress: what you have, what's missing, and **which structures can spawn in the biome you are standing in right now** (checked against the real biome rules of every feature).
- **HUD "Next:" line** — the single next action, always on screen: find structures → collect biomes → cracker working → done.
- **Server version auto-detect** — read from the server brand on join (`paper 1.21.4-…`, `spigot …`); no more hunting through the version dropdown.

### Finding structures fast

- **XRAY outlines through walls** + golden **beacons** (vertical light pillars) over every found structure, so you never lose one from sight.
- **Nearest structure in the HUD** — name, exact coordinates, distance in meters and compass direction, updated live.
- **Parallel finders on all CPU cores**, with structure templates built once and shared between instances instead of rebuilt for every chunk.

### Navigation

- **`/seedsight waypoint set|clear`** — personal marker with beacon and HUD distance/direction.
- **`/seedsight stronghold`** — throw 2+ eyes of ender anywhere; the mod least-squares fits their flight lines, estimates the nearest stronghold and sets it as a waypoint.

### Stealth options

- **Passive mode**: the mod sends *zero* packets to the server — anti-xray probing off, only blocks the server already sent are used. Safest on strict anti-cheat servers.
- Anti-xray probes (when enabled) are paced to **2 packets/tick** (down from 100/s) with randomized order and pauses between bursts.

### Accuracy guarantees

- Biome samples without a library equivalent (cave biomes, incl. the new 26.4 `ice_caves`) are skipped instead of poisoning every candidate test.
- Ruined portals are only accepted when a full template match is **unique** — wrong data is never added; terrain damage causes a miss, not a wrong seed.

## How it works

Every structure you find leaks a few bits of the world seed, because its start chunk is derived from the seed. Collect enough bits and the cracker assembles the full 64-bit seed automatically — you only fly and let chunks load.

```mermaid
flowchart LR
    A["/seedsight auto"] --> B["Fly & explore"]
    B --> C["Structures found<br/>outlines + beacons"]
    C --> D{"Enough bits?"}
    D -->|no| B
    D -->|yes| E["Cracker runs<br/>on all cores"]
    E --> F{"Seed unique?"}
    F -->|biomes missing| B
    F -->|yes| G["Seed in chat<br/>click to copy"]
    style G fill:#2EE66B,color:#000
```

| Path | You collect | The mod then |
|---|---|---|
| **Lifting** (main, 1.18+) | ~5 liftable structures (igloos, pyramids, huts, shipwrecks, outposts — 8–9 bits each) | Recovers structure-seed candidates from positions alone — no server data needed |
| **Pillars** (End) | 32 regular bits (e.g. 5+ end cities) + return to (0,0) to read obsidian pillar heights | Brute-forces structure seeds from pillars + positions on all cores |
| **Finish** | 7+ distinct biomes (collected automatically) | Filters the last 16 unknown bits against biome data — also covers 26.4, where servers no longer send the hashed seed |

## Commands & keys

| Command | What it does |
|---|---|
| `/seedsight auto` | One-click easy setup + print the guide |
| `/seedsight guide` | What you have, what's missing, where to look (by your current biome) |
| `/seedsight status` | Bits, biome data, cracker state and candidates at a glance |
| `/seedsight data bits` | Collected base/liftable bits |
| `/seedsight data clear` | Forget collected data (new world/server) |
| `/seedsight data restore` | Restore structures saved from a previous session |
| `/seedsight cracker [ON\|OFF]` | Toggle the whole mod |
| `/seedsight finder reload` | Rescan loaded chunks for structures |
| `/seedsight finder type <name> [ON\|OFF]` | Toggle one finder |
| `/seedsight finder category <name> [ON\|OFF]` | Toggle a whole finder category |
| `/seedsight render outlines [OFF\|ON\|XRAY]` | Outline render mode |
| `/seedsight version <version>` | Set the server MC version (auto-detected on join) |
| `/seedsight waypoint set\|clear` | Marker at your position (beacon + HUD distance) |
| `/seedsight stronghold` | Estimate stronghold from thrown eyes, set as waypoint |
| `/seedsight gui` | Open settings |
| `/seedsight help` | List of commands |

| Key | Action |
|---|---|
| `Right Shift` | Toggle HUD |
| `Right Ctrl` | Open settings |

Both keys are rebindable in Minecraft's control settings (category *SeedSight*).

## Supported structures

| Structure | Where to look | Bits |
|---|---|---|
| Igloo | Snowy biomes | 9 liftable |
| Desert Pyramid | Deserts | 9 liftable |
| Jungle Temple | Jungles | 9 liftable |
| Swamp Hut | Swamps | 9 liftable |
| Shipwreck | Oceans, rivers, beaches | 8 liftable |
| Pillager Outpost | Plains-like biomes | 9 liftable |
| Ocean Monument | Deep oceans | 9 regular |
| Ruined Portal | Almost everywhere (overworld + nether) | 9 regular |
| Trial Chambers | Underground, any biome | 9 regular |
| End City | End outer islands (+ pillars at 0,0) | 6 regular each |
| Buried Treasure | Beaches (chest always at chunk +9,+9) | 6.6 regular |
| Dungeon | Underground caves | decorator data |
| End Pillars | Center island of the End | pillar seed |

`/seedsight guide` always tells you which of these can spawn in your *current* biome.

## Settings

Tabs with an explanation tooltip on every option:

- **Settings** — master switch, Easy mode (one click), outlines, HUD, beacons, server version, stealth (passive mode, probe jitter)
- **Structures** — one toggle per structure finder
- **Decorators & biomes** — dungeons, gates, ores, wells, fungi, biome collection
- **Advanced** — anti-xray probing (legacy dungeon floor probing for pre-1.18 version settings)
- **Info** — found world/structure seeds, pillar data, clear data button

Config file: `config/seedsight.json`. Settings also open from Mod Menu if installed.

## FAQ

<details>
<summary><b>Nothing is found. What now?</b></summary>

Run `/seedsight auto` once, make sure outlines are set to `XRAY`, then fly high and cover distance — structures only register when their chunks load. `/seedsight guide` will tell you exactly what's missing and where to look.
</details>

<details>
<summary><b>The cracker says "no results".</b></summary>

Your data is probably inconsistent — mixed worlds or dimensions with different seeds (common on Paper servers, which often generate dimensions from separate seeds). Run `/seedsight data clear` and start over in a single world.
</details>

<details>
<summary><b>Do I need to set the MC version manually?</b></summary>

No. On join, the mod reads the server brand (e.g. `paper 1.21.4-…`) and sets the version for you. You can still override it any time with `/seedsight version <version>` or in settings. Note: the seedfinding libraries bundled with the mod cover versions up to 1.21.3 for their data tables; for 26.4 worlds those tables are reused (structure salts/spacings have not changed).
</details>

<details>
<summary><b>Is it detectable?</b></summary>

With Passive mode on, SeedSight sends zero packets and only reads what the server already sent you. Anti-xray probing (when enabled) is paced and jittered, but any packet-sending feature can in principle be noticed by very strict anti-cheats — passive mode is the safe choice there.
</details>

<details>
<summary><b>What about the 26.4 hashed-seed removal?</b></summary>

Since 26.4 the server no longer sends clients the hashed seed, so multiplayer finishing now goes through biome data (7+ distinct biomes, collected automatically by the biome finder — that is why it is on by default). In singleplayer the seed is captured from the integrated server and finishing is instant.
</details>

<details>
<summary><b>Does it work in singleplayer?</b></summary>

Yes — the seed is read from the integrated server, structures are found the same way, and the cracker finishes via the hashed-seed path.
</details>

<details>
<summary><b>Can it find nether/end seeds?</b></summary>

Structure placement uses the same world seed in every dimension, so nether ruined portals and end cities/pillars feed the same cracker. Caveat: on Paper-like servers dimensions may run on different seeds — collect data in one dimension/world at a time (see "no results" above).
</details>

## Building from source

Requires **JDK 25** (Gradle 9.9 does not run on JDK 27 yet):

```bash
export JAVA_HOME=/usr/lib/jvm/java-25-openjdk   # adjust to your JDK 25 path
./gradlew build
```

The mod jar lands in `build/libs/`. Dev client: `./gradlew runClient`.

## Credits

SeedSight is a fork of **SeedCrackerX** by [KaptainWutax](https://github.com/KaptainWutax) and [19MisterX98](https://github.com/19MisterX98), based on the [SeedFinding](https://github.com/SeedFinding) libraries — distributed under the MIT license (see `LICENSE`). Maintained by **vovawe**.
