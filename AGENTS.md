# Tumbleweed Reborn

Multi-loader Minecraft mod (Fabric + NeoForge) built with Architectury Loom and **zero Architectury API runtime dependency** (platform seams use `java.util.ServiceLoader`).

## Toolchain & Branches

| Branch | Minecraft | Semver Line | Java | Gradle | Loom |
| --- | --- | --- | --- | --- | --- |
| `mc-1.21.1` | `1.21.1` | `1.x.x` | Java 21 | `8.14.8` | `dev.architectury.loom` `1.13-SNAPSHOT` (remapped) |
| `mc-26.1.2` | `26.1.2` | `2.x.x` | Java 25 | `9.9.3` | `dev.architectury.loom-no-remap` `1.17-SNAPSHOT` |
| `mc-26.2` *(current on `master`)* | `26.2` | `3.x.x` | Java 25 | `9.9.3` | `dev.architectury.loom-no-remap` `1.17-SNAPSHOT` |
| `master` *(final target)* | `26.4` | `4.x.x` | Java 25 | `9.9.3` | `dev.architectury.loom-no-remap` `1.17-SNAPSHOT` |

- Pin every Gradle 9 branch to Gradle `9.9.3` and Gradle 8 (`1.21.1`) to `8.14.8`.
- See `docs/versioning.md` when porting across Minecraft versions, updating `pack.mcmeta`, or cutting release branches.

## Build & Test

Set `JAVA_HOME` to match the checked-out branch before invoking Gradle:

```powershell
# 1.21.1 (Java 21)
$env:JAVA_HOME = "C:\Users\23304\.jdks\jdk-21.0.12.101-hotspot"
.\gradlew :common:compileJava :fabric:compileJava :neoforge:compileJava :common:test

# 26.x (Java 25)
$env:JAVA_HOME = "D:\Program Files\Eclipse Adoptium\graalvm-jdk-25.0.3+9.1"
.\gradlew :common:compileJava :fabric:compileJava :neoforge:compileJava :common:test
```

When modifying mixins on `1.21.1`, run `.\gradlew :fabric:build :neoforge:build` and verify `:fabric:remapJar` and `:neoforge:remapJar` emit zero `Cannot remap ...` warnings.

## Modules & Common Layout

- `common/`: Shared entity, spawning, config, client rendering, mixins, and JUnit 5 unit tests under `com.euphony.tumbleweed`.
- `fabric/`: `TumbleweedFabric`, `TumbleweedFabricClient`, and `FabricPlatformHelper` (`META-INF/services`).
- `neoforge/`: `TumbleweedNeoForge`, dist-isolated `TumbleweedNeoForgeClient` (`Dist.CLIENT`), and `NeoForgePlatformHelper` (`META-INF/services`).

| Package (`common`) | Responsibility |
| --- | --- |
| `config/` | `TumbleweedConfig` (Gson JSON with normalization & atomic write) and `ResourceEntrySpec` (`id` / `#tag` parser). |
| `entity/` | `TumbleweedEntity`, `TumbleweedPhysics` (pure tested math), and `ShootTumbleweedGoal`. |
| `spawning/` | `SpawnDirector`, `SpawnEligibility`, and `SpawnRules` (pure tested cap/eligibility math). |
| `network/` | `AnchorPayload` (`1.21.1` only; removed on `26.x`, see `docs/adr/0002-position-sync-by-minecraft-generation.md`). |
| `client/` | `TumbleweedModel`, `TumbleweedRenderer`, `TumbleweedRenderState` (`26.x`), and `TumbleweedClientHandlers` (`1.21.1` only) — strictly client-only; never load from server paths. |
| `mixin/` | Mixins registered in `tumbleweed.mixins.json`; prefix all injectors and accessors with `tumbleweed$`. |
| `platform/` | `TumbleweedPlatform` `ServiceLoader` SPI and `Platform` static facade. |

## Vanilla Source Lookup

Inspect vanilla Minecraft classes with the `mcdev` MCP tools (`mc_version` action `set` to the active `minecraft_version`, then `mc_search`, `mc_get_class`, `mc_get_method`, `mc_find_refs`). When `mc_get_method` truncates a body, call `mc_get_class` with `view: "full"`. Pass these instructions to any subagent that needs vanilla source. Never decompile JARs or grep local caches.

## Domain Docs & Decisions

- `GLOSSARY.md`: Canonical domain vocabulary (`Tumbleweed`, `Spawner Block`, `Spawn Director`, `Eligible Chunk`, `Persistence`, `Fading`, `Custom Wind`). Use these exact names in code, tests, and docs.
- `docs/adr/`: Architectural decisions that constrain cross-version structure (`0001` branch-to-major mapping, `0002` position sync split). Check relevant ADRs before changing branching or networking.

## Commits & Releases

- Use Conventional Commits (`type(scope): description`, imperative mood).
- Major Minecraft ports MUST include a `BREAKING CHANGE: port to <mc>` footer after a blank line so `semantic-release` bumps the major version (`1.x` -> `2.x` -> `3.x` -> `4.x`).
- Keep `en_us.json` and `zh_cn.json` in sync for any new translation keys.
