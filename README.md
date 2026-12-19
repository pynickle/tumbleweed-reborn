# Tumbleweed Reborn

[![CurseForge](https://img.shields.io/badge/CurseForge-1886279-f16436?style=flat-square&logo=curseforge)](https://www.curseforge.com/projects/1886279)
[![Modrinth](https://img.shields.io/badge/Modrinth-oJKL5em0-00af5c?style=flat-square&logo=modrinth)](https://modrinth.com/project/oJKL5em0)
[![License: LGPL-3.0](https://img.shields.io/badge/License-LGPL--3.0-blue?style=flat-square)](LICENSE)

Adds wind-blown tumbleweeds that roll across deserts and badlands, drop random loot when broken, hop into minecarts, and more — faithfully ported to modern Fabric & NeoForge.

**Tumbleweed Reborn** is a faithful modern continuation and multi-loader port of [konwboj's Tumbleweed](https://www.curseforge.com/minecraft/mc-mods/tumbleweed) for **Fabric** and **NeoForge**, with **no required library dependencies** (only Fabric API on Fabric).

## Features

- **Natural Desert Spawning**: Tumbleweeds spawn near configurable spawner blocks (default: `minecraft:dead_bush`) in configurable dry and sandy biomes (default: `#c:is_dry/overworld`, `#c:is_sandy`, `#c:is_wasteland`, `minecraft:desert`, `#minecraft:is_badlands`).
- **Wind-Driven Physics**: Tumbleweeds tumble, bounce, and drift with the wind across terrain and float on water before gradually fading away.
- **Break for Loot**: Punch or destroy a tumbleweed to receive random items from its customizable loot table (`tumbleweed:entities/tumbleweed`) — from sticks, bones, string, and seeds to rare treasures like iron/gold ingots, saddles, name tags, emeralds, and diamonds.
- **Quirky Interactions**:
  - Use a **Name Tag** on a tumbleweed to name it and prevent it from despawning.
  - Tumbleweeds can hop into empty moving **Minecarts** for a ride.
  - **Skeletons** holding bows occasionally use nearby tumbleweeds for target practice (and can drop music discs when they shoot one).
  - Rolling tumbleweeds can trample **farmland/crops** (respects `mobGriefing` and config).
- **Configurable & Data-Driven**:
  - Unified JSON config at `config/tumbleweed.json`:
    - `enableDrops` (`true`): Drop items when destroyed.
    - `spawnChance` (`0.5`): Per-chunk spawn probability (`0.0`–`1.0`).
    - `maxPerPlayer` (`8`): Per-player tumbleweed cap scaled across loaded chunks.
    - `damageCrops` (`true`): Trample farmland on landing.
    - `dropOnlyByPlayer` (`false`): Restrict loot drops to player kills only.
    - `biomeWhitelist`: List of biome IDs and `#tags` where tumbleweeds may spawn.
    - `spawnerBlocks`: List of block IDs and `#tags` that act as spawn anchors.
  - Customize tiered drop pools (`#tumbleweed:drop_common`, `#tumbleweed:drop_uncommon`, `#tumbleweed:drop_rare`, `#tumbleweed:drop_epic`) and the `tumbleweed:entities/tumbleweed` loot table via standard datapacks.

## Version Roadmap

| Branch | Minecraft | Major Line | Loaders | Java |
| --- | --- | --- | --- | --- |
| `mc-1.21.1` *(initial on `master`)* | `1.21.1` | `1.x.x` | Fabric, NeoForge | Java 21 |
| `mc-26.1.2` *(planned)* | `26.1`–`26.1.2` | `2.x.x` | Fabric, NeoForge | Java 25 |
| `mc-26.2` *(planned)* | `26.2` | `3.x.x` | Fabric, NeoForge | Java 25 |
| `master` *(target)* | `26.4` | `4.x.x` | Fabric, NeoForge | Java 25 |

## Building

```bash
./gradlew :fabric:build :neoforge:build
```

Run unit tests:

```bash
./gradlew :common:test
```

## Credits & License

Originally created by **konwboj**. Maintained and ported to modern Minecraft versions by **ENC_Euphony** under the **LGPL-3.0** license.
