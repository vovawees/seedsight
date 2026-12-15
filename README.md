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

<p align="center">
  <a href="#quick-start">Quick start</a> ·
  <a href="#features">Features</a> ·
  <a href="#commands">Commands</a> ·
  <a href="#how-it-works">How it works</a> ·
  <a href="#faq">FAQ</a> ·
  <a href="readmes/READMEru.md">Русский</a>
</p>

---

## Quick start

1. Install **[Fabric Loader 0.20.1+](https://fabricmc.net/use/)** for **Minecraft 26.4**.
2. Download `seedsight-1.0.0.jar` from [Releases](https://github.com/vovawees/seedsight/releases) and drop it into your `mods` folder.
3. Join a world and type:

   ```
   /seedsight auto
   ```

   That's it. Easy mode enables everything (outlines through walls, all finders, biome collection, HUD). From then on you just **fly and explore** — the HUD's last line always tells you the next step, and `/seedsight guide` explains where to look for what.

![SeedSight HUD in game: collected bits, nearest structure with exact coordinates, and the next step](docs/screenshots/hud.png)

*Live HUD: progress, nearest found structure with exact coordinates and direction, golden beacons over structures — and the guide line telling you what to do next.*

## Features

**Guided cracking**
- `/seedsight auto` — one-click setup of a sane profile (also a toggle in settings)
- `/seedsight guide` — personalized step-by-step: what you have, what's missing, and which structures can spawn in the biome you are standing in right now
- HUD "Next:" line — the mod always tells you the single next action
- Server MC version is detected automatically from the server brand on join

**Finding structures fast**
- XRAY outlines through walls + golden **beacons** over every found structure
- HUD shows the nearest structure with exact coordinates, distance and compass direction
- Parallel finders on all CPU cores, cached structure templates, chute-fast chunk scanning

**Navigation**
- `/seedsight waypoint set|clear` — personal marker with beacon + HUD distance
- `/seedsight stronghold` — estimates the nearest stronghold from your thrown eyes of ender and sets it as a waypoint

**Stealth options**
- **Passive mode**: the mod never sends a single packet to the server (anti-xray probing off) — safest on strict anti-cheat servers
- Anti-xray probes are paced at 2 packets/tick (was 100/s) with randomized order and pauses

**Accuracy**
- Biome data points that have no library equivalent (cave biomes, incl. the new `ice_caves`) are skipped instead of poisoning candidate tests
- Ruined portals are only accepted when a full template hypothesis is unique — no wrong data, ever

## Commands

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

**Keys:** `Right Shift` — toggle HUD · `Right Ctrl` — open settings (both rebindable in Minecraft controls)

## How it works

Every structure you find leaks a few bits of the world seed (its start chunk depends on the seed). Collect enough bits and the cracker assembles the seed automatically — you only fly and let chunks load.

| Path | You collect | The mod then |
|---|---|---|
| **Lifting** (main, 1.18+) | ~5 liftable structures (igloos, pyramids, huts, shipwrecks, outposts — 8–9 bits each) | Recovers structure-seed candidates from their positions alone — no server data needed |
| **Pillars** (End) | 32 regular bits (e.g. 5+ end cities) + return to (0,0) to read obsidian pillar heights | Brute-forces structure seeds from pillars + structure positions on all your CPU cores |
| **Finish** | 7+ distinct biomes (collected automatically) | Filters the remaining 16 unknown seed bits against biome data — also fixes the 26.4 case where servers no longer send the hashed seed |

Supported structures and where to look:

| Structure | Where | Bits |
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
| Buried Treasure | Beaches (chest at chunk +9,+9) | 6.6 regular |
| Dungeon | Underground caves | decorator data |
| End Pillars | Center island of the End | pillar seed |

`/seedsight guide` always tells you which of these can spawn in your *current* biome.

## Settings

Organized into tabs with explanations on every option: **Settings** (master switch, Easy mode, outlines, HUD, beacons, version, passive/jitter stealth) · **Structures** · **Decorators & biomes** · **Advanced** (anti-xray probing) · **Info** (found seeds, clear data). Config lives in `config/seedsight.json` and can also be opened from Mod Menu if installed.

## FAQ

**Nothing is found. What now?**
Run `/seedsight auto` once, make sure outlines are `XRAY`, then fly high and cover distance — structures only register when their chunks load. `/seedsight guide` will tell you exactly what's missing.

**The cracker says "no results".**
Your data is probably inconsistent (mixed worlds/dimensions with different seeds — common on Paper servers, which generate dimensions from separate seeds). Run `/seedsight data clear` and start over on one world.

**Do I need to set the MC version manually?**
No — it's auto-detected from the server brand on join. You can still override it with `/seedsight version <version>` or in settings.

**Is it detectable?**
With Passive mode on, the mod sends zero packets and only reads what the server already sent you. Anti-xray probing (when enabled) is paced and jittered, but any packet-sending feature can in principle be noticed by strict anti-cheats — passive mode is the safe choice there.

**Singleplayer?**
Works too — the seed is captured from the integrated server and the cracker finishes via the hashed-seed path instantly.

## Building from source

Requires **JDK 25** (Gradle itself does not run on JDK 27 yet):

```bash
export JAVA_HOME=/usr/lib/jvm/java-25-openjdk   # adjust to your JDK 25 path
./gradlew build
```

The mod jar lands in `build/libs/`. Dev client: `./gradlew runClient`.

## Credits

SeedSight is a fork of **SeedCrackerX** by [KaptainWutax](https://github.com/KaptainWutax) and [19MisterX98](https://github.com/19MisterX98), based on the [SeedFinding](https://github.com/SeedFinding) libraries — distributed under the MIT license (see `LICENSE`). Maintained by **vovawe**.
