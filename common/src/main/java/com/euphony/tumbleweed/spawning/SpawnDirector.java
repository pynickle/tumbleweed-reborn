package com.euphony.tumbleweed.spawning;

import com.euphony.tumbleweed.Tumbleweed;
import com.euphony.tumbleweed.config.TumbleweedConfig;
import com.euphony.tumbleweed.entity.TumbleweedEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.levelgen.Heightmap;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class SpawnDirector {
    private SpawnDirector() {
    }

    public static void onServerLevelTick(ServerLevel level) {
        EntityType<TumbleweedEntity> type = Tumbleweed.entityType();
        if (SpawnRules.shouldRunSpawnCycle(level.getGameTime())) {
            ProfilerFiller profiler = Profiler.get();
            profiler.push("spawn_tumbleweed");
            trySpawn(type, level);
            profiler.pop();
        }

        List<? extends TumbleweedEntity> existing = level.getEntities(type, t -> true);
        for (TumbleweedEntity tumbleweed : existing) {
            tumbleweed.tickDespawnNonEntityProcessing();
        }
    }

    private static void trySpawn(EntityType<TumbleweedEntity> type, ServerLevel level) {
        if (!level.getGameRules().get(GameRules.SPAWN_MOBS)) {
            return;
        }

        TumbleweedConfig config = Tumbleweed.config();
        SpawnEligibility eligibility = Tumbleweed.spawnEligibility();
        if (config.maxPerPlayer() <= 0
                || config.spawnChance() <= 0.0
                || eligibility.isBiomeEmpty()
                || eligibility.isSpawnerBlockEmpty()) {
            return;
        }

        Set<ChunkPos> eligibleChunks = new HashSet<>();

        for (Player player : level.players()) {
            if (player.isSpectator()) {
                continue;
            }

            int playerChunkX = Mth.floor(player.getX() / 16.0);
            int playerChunkZ = Mth.floor(player.getZ() / 16.0);

            for (int dx = SpawnRules.CHUNK_SCAN_RADIUS; dx >= -SpawnRules.CHUNK_SCAN_RADIUS; dx--) {
                for (int dz = SpawnRules.CHUNK_SCAN_RADIUS; dz >= -SpawnRules.CHUNK_SCAN_RADIUS; dz--) {
                    if (SpawnRules.isBorderChunkOffset(dx, dz)) {
                        continue;
                    }

                    ChunkPos chunkPos = new ChunkPos(dx + playerChunkX, dz + playerChunkZ);
                    if (eligibleChunks.contains(chunkPos) || !level.getWorldBorder().isWithinBounds(chunkPos)) {
                        continue;
                    }

                    if (!level.isPositionEntityTicking(chunkPos.getWorldPosition())) {
                        continue;
                    }

                    int centerX = chunkPos.getMinBlockX() + 8;
                    int centerZ = chunkPos.getMinBlockZ() + 8;
                    int surfaceY = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, centerX, centerZ);
                    var biome = level.getBiome(new BlockPos(centerX, surfaceY, centerZ));

                    if (!eligibility.matchesBiome(biome)) {
                        continue;
                    }

                    eligibleChunks.add(chunkPos);
                }
            }
        }

        if (eligibleChunks.isEmpty()) {
            return;
        }

        List<ChunkPos> chunkList = new ArrayList<>(eligibleChunks);
        Collections.shuffle(chunkList);

        BlockPos worldSpawn = level.getRespawnData().pos();
        int current = level.getEntities(type, e -> true).size();
        int max = SpawnRules.maxTumbleweeds(config.maxPerPlayer(), eligibleChunks.size());

        for (ChunkPos chunk : chunkList) {
            if (current >= max) {
                break;
            }

            if (level.getRandom().nextDouble() > config.spawnChance()) {
                continue;
            }

            int interiorSpan = 16 - 2 * SpawnRules.SEARCH_RADIUS;
            int baseX = chunk.getMinBlockX() + SpawnRules.SEARCH_RADIUS + level.getRandom().nextInt(interiorSpan);
            int baseZ = chunk.getMinBlockZ() + SpawnRules.SEARCH_RADIUS + level.getRandom().nextInt(interiorSpan);

            BlockPos spawnerPos = findSpawnerBlock(level, eligibility, baseX, baseZ);
            if (spawnerPos == null) {
                continue;
            }

            int packSize = SpawnRules.rollPackSize(level.getRandom().nextFloat());
            int packSpawned = 0;

            for (int attempt = 0; attempt < SpawnRules.SPAWN_ATTEMPTS; attempt++) {
                int x = spawnerPos.getX() + level.getRandom().nextInt(5) - level.getRandom().nextInt(5);
                int y = spawnerPos.getY() + level.getRandom().nextInt(2) - level.getRandom().nextInt(2);
                int z = spawnerPos.getZ() + level.getRandom().nextInt(5) - level.getRandom().nextInt(5);
                BlockPos candidatePos = new BlockPos(x, y, z);

                if (!level.isPositionEntityTicking(candidatePos)) {
                    continue;
                }

                if (!level.getBlockState(candidatePos.below()).canOcclude()) {
                    continue;
                }

                if (level.hasNearbyAlivePlayer(x, y, z, SpawnRules.PLAYER_EXCLUSION_RADIUS)
                        || SpawnRules.isTooCloseToWorldSpawn(
                                x, y, z, worldSpawn.getX(), worldSpawn.getY(), worldSpawn.getZ())) {
                    continue;
                }

                TumbleweedEntity entity = type.create(level, EntitySpawnReason.NATURAL);
                if (entity == null) {
                    continue;
                }
                entity.setSize(level.getRandom().nextInt(5) - 2);
                entity.snapTo(
                        x + 0.5,
                        y + 0.5 + 0.5 * level.getRandom().nextDouble(),
                        z + 0.5,
                        0.0f,
                        0.0f
                );

                if (entity.isNotColliding()) {
                    current++;
                    packSpawned++;
                    level.addFreshEntity(entity);
                }

                if (packSpawned == packSize || current >= max) {
                    break;
                }
            }
        }
    }

    private static BlockPos findSpawnerBlock(ServerLevel level, SpawnEligibility eligibility, int baseX, int baseZ) {
        for (int dx = -SpawnRules.SEARCH_RADIUS; dx <= SpawnRules.SEARCH_RADIUS; dx++) {
            for (int dz = -SpawnRules.SEARCH_RADIUS; dz <= SpawnRules.SEARCH_RADIUS; dz++) {
                BlockPos check = level.getHeightmapPos(
                        Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                        new BlockPos(baseX + dx, 0, baseZ + dz)
                );
                BlockState state = level.getBlockState(check);
                if (eligibility.matchesSpawnerBlock(state.typeHolder())
                        && level.canSeeSkyFromBelowWater(check)) {
                    return check;
                }
            }
        }
        return null;
    }
}
