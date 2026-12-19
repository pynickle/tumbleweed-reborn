# Tumbleweed Reborn

Wind-driven desert tumbleweeds, their periodic spawning, physical interactions, and loot behavior in Minecraft.

## Language

**Tumbleweed**:
A non-living, wind-driven environmental entity that rolls and bounces across terrain, floats on water, and breaks in a single hit to drop loot.
_Avoid_: Mob, creature, living entity

**Spawner Block**:
A sky-exposed block (such as a dead bush) near which a **Tumbleweed** is permitted to appear.
_Avoid_: Spawner, origin block, bush

**Spawn Director**:
The server-side periodic scheduler that evaluates **Eligible Chunks**, enforces the per-player cap, and attempts to place new **Tumbleweeds** near **Spawner Blocks**.
_Avoid_: Spawner, mob spawner

**Eligible Chunk**:
An entity-ticking chunk inside the world border whose surface biome matches the active biome eligibility rules.
_Avoid_: Whitelist chunk, spawning chunk

**Persistence**:
The state in which a **Tumbleweed** is immune to natural aging and despawning because it was named with a name tag or is currently riding a vehicle.
_Avoid_: Immortal, permanent

**Fading**:
The brief visual dissolve phase a **Tumbleweed** enters after exceeding its natural lifetime before being removed from the world.
_Avoid_: Dying, despawning animation

**Custom Wind**:
An optional per-entity wind velocity vector that overrides the default fixed northwest wind on a **Tumbleweed**.
_Avoid_: Wind override, forced velocity
