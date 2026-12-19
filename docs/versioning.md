# Multi-Version Maintenance Guide

Tumbleweed Reborn maintains one dedicated Git branch per supported Minecraft version, advancing sequentially so `semantic-release` assigns clean, non-overlapping major version lines (see `docs/adr/0001-version-branches-map-to-major-releases.md`).

## Release Progression

| Step | Minecraft | Branch (final) | Semver Line | Java | Gradle | Loom | Shadow |
| --- | --- | --- | --- | --- | --- | --- | --- |
| 1 | `1.21.1` | `mc-1.21.1` | `1.x.x` | 21 | `8.14.8` | `dev.architectury.loom` `1.13-SNAPSHOT` | `com.gradleup.shadow` `9.2.2` |
| 2 | `26.1.2` | `mc-26.1.2` | `2.x.x` | 25 | `9.9.3` | `dev.architectury.loom-no-remap` `1.17-SNAPSHOT` | `com.gradleup.shadow` `9.6.1` |
| 3 | `26.2` | `mc-26.2` | `3.x.x` | 25 | `9.9.3` | `dev.architectury.loom-no-remap` `1.17-SNAPSHOT` | `com.gradleup.shadow` `9.6.1` |
| 4 | `26.4.1` | `master` | `4.x.x` | 25 | `9.9.3` | `dev.architectury.loom-no-remap` `1.17-SNAPSHOT` | `com.gradleup.shadow` `9.6.1` |

### Cutting a New Major Version Line

1. Wait for GitHub Actions `semantic-release` on the current version to publish and push its `vN.0.0` tag and `CHANGELOG.md` commit, then `git pull`.
2. Create the maintenance branch for the finished version (`git branch mc-<old>`) and update its `.releaserc.json` (`branches`) and `.github/workflows/release.yml` (`on.push.branches`) to `mc-<old>`.
3. Port `master` to the next Minecraft version and commit with a breaking-change footer:

   ```text
   feat: port to 26.1.2

   BREAKING CHANGE: port to 26.1.2
   ```

## Verified Target Dependency Versions

| Minecraft | Fabric Loader | Fabric API | NeoForge |
| --- | --- | --- | --- |
| `1.21.1` | `0.20.1` | `0.116.19+1.21.1` | `21.1.268` |
| `26.1.2` | `0.20.1` | `0.155.5+26.1.2` | `26.1.2.130` |
| `26.2` | `0.20.1` | `0.161.2+26.2` | `26.2.0.95` |
| `26.4.1` | `0.20.1` | `0.170.0+26.4.1` | `26.4.1.3-beta` |

## Vanilla API Deltas (`1.21.1` -> `26.1.2` -> `26.2` -> `26.4`)

### `1.21.1` -> `26.1.2`

- **Identifiers**: `ResourceLocation` removed -> `Identifier` (`Identifier.fromNamespaceAndPath`), `ResourceKey.location()` -> `ResourceKey.identifier()`.
- **Position Sync**: Drop `ServerEntityMixin`, `AnchorPayload`, `TumbleweedClientHandlers`, and `Platform.sendAnchorSync`; call `setRequiresPrecisePosition(true)` in `TumbleweedEntity` (see `docs/adr/0002-position-sync-by-minecraft-generation.md`).
- **Entity**:
  - `hurt(DamageSource, float)` -> `hurtServer(ServerLevel, DamageSource, float)`.
  - `addAdditionalSaveData` / `readAdditionalSaveData` use `ValueOutput` / `ValueInput` instead of `CompoundTag`.
  - `EntityType.Builder.build(ResourceKey<EntityType<?>>)` replaces `build(String)`.
  - `AbstractMinecart` moved to `net.minecraft.world.entity.vehicle.minecart.AbstractMinecart`; replace `getMinecartType() == Type.RIDEABLE` with `isRideable()`.
- **Mixins**:
  - `FarmBlock` renamed to `FarmlandBlock`; `fallOn(..., double fallDistance)`.
  - `AbstractSkeleton` moved to `net.minecraft.world.entity.monster.skeleton.AbstractSkeleton`; `AbstractArrow` moved to `net.minecraft.world.entity.projectile.arrow.AbstractArrow`.
- **Rendering**:
  - `EntityRenderer<T, S extends EntityRenderState>` uses `createRenderState` -> `extractRenderState` -> `submit(S, PoseStack, SubmitNodeCollector, CameraRenderState)`.
  - `HierarchicalModel` removed -> extend `EntityModel<TumbleweedRenderState>`.
  - `RenderType` factories moved to `net.minecraft.client.renderer.rendertype.RenderTypes`.
- **GameRules & Loot**:
  - `GameRules` moved to `net.minecraft.world.level.gamerules.GameRules`; `level.getGameRules().get(GameRules.SPAWN_MOBS)` and `GameRules.MOB_GRIEFING`.
  - `LootContextParams` uses `ContextKey<T>` / `ContextKeySet`.
- **`pack.mcmeta`**: Replace `pack_format` with `min_format` / `max_format` (`[84, 0]` for `26.1.2`).
- **Gradle / Shadow**: Switch to `dev.architectury.loom-no-remap` `1.17-SNAPSHOT`, `architectury-plugin` `3.5-SNAPSHOT`, `com.gradleup.shadow` `9.6.1`, standard `implementation` dependencies, and `archivesName = rootProject.archives_name` (`tumbleweed_reborn-<version>.jar`).

### `26.1.2` -> `26.2`

- `pack.mcmeta` `min_format` / `max_format` -> `[88, 0]`.
- `OrderedSubmitNodeCollector.submitNameTag` dropped `distanceToCameraSq`; `extractNameTags` extracted on `EntityRenderer`.
- `Minecraft.renderNames()` removed -> use `!Minecraft.getInstance().gui.hud.isHidden()`.
- `Entity.getId()` throws `IllegalStateException` before ID assignment (`Level.getNextEntityId()` returns `0` on client; only `ServerLevel` assigns IDs in constructor) -> avoid calling `getId()` in client entity constructors and react in `setId(int)`.
- `EntityPredicate` JSON key `type` renamed to `entity_type` (`EntitySubPredicates` dispatched map) -> update loot table `minecraft:entity_properties` predicates.
- NeoForge `neoforge.mods.toml` deprecated `logoFile` -> replace with `iconFile` (for square icons) or `bannerFile`.

### `26.2` -> `26.4`

- `pack.mcmeta` `min_format` / `max_format` -> `[104, 0]`.
- `FarmlandBlock.turnToDirt` removed -> call instance method `((FarmlandBlock) (Object) this).turnToBaseBlock(entity, state, level, pos)`.
- `OrderedSubmitNodeCollector.submitModel` dropped the trailing `CrumblingOverlay` parameter (tinted overload: 9 args instead of 10, `TextureAtlasSprite` -> `UvMapping`; untinted: 7 args instead of 8).
- `PoseStack.mulPose(Quaternionf)` removed -> use `poseStack.rotate(Quaternionfc)` and `poseStack.rotateDegrees(Axis, float)`.
- `SoundType` and `SoundEvents.GRASS_STEP` replaced by `BlockSoundSet` / `BlockSoundCollection` -> use `SoundEvents.GRASS.breakSound()` and `SoundEvents.GRASS.stepSound()`.
- Entity renderers moved to `BuiltInClientRegistries.ENTITY_RENDERER` / `ClientRegistries.ENTITY_RENDERER` -> register via `Registry.register(...)` on Fabric and `DependentDeferredRegister.createEntityRenderers(...)` on NeoForge (`EntityRenderersEvent.RegisterRenderers` removed).
- Loot table JSON schema: `TagEntry` changed `name` to `items` (requiring leading `#` for tags); `LootPoolEntryContainer` replaced `conditions` array with singular `condition`; `LootItemCondition` discriminator changed from `condition` to `type`.
- `Entity.hurtMarked` renamed to `Entity.syncVelocity`.
- `Entity.move` enforces `Entity.getMoveSimulationType()` (defaults to `AUTHORITATIVE_SIDE`, throwing `IllegalStateException` in dev when called client-side) -> override `getMoveSimulationType()` to return `MoveSimulationType.SERVER_AND_CLIENT` for client-predicted entities.
