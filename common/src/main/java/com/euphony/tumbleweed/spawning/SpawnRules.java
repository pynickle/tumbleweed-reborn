package com.euphony.tumbleweed.spawning;

public final class SpawnRules {
    public static final int TRY_SPAWN_TICKS = 10 * 20;
    public static final int SPAWN_TICK_OFFSET = 7;
    public static final int CHUNK_SCAN_RADIUS = 8;
    public static final int CHUNK_AREA_DIVISOR = 17 * 17;
    public static final int SEARCH_RADIUS = 2;
    public static final int SPAWN_ATTEMPTS = 10;
    public static final double PLAYER_EXCLUSION_RADIUS = 32.0;
    public static final double WORLD_SPAWN_EXCLUSION_RADIUS = 24.0;
    private static final double WORLD_SPAWN_EXCLUSION_RADIUS_SQR = WORLD_SPAWN_EXCLUSION_RADIUS * WORLD_SPAWN_EXCLUSION_RADIUS;

    private SpawnRules() {
    }

    public static int maxTumbleweeds(int maxPerPlayer, int eligibleChunkCount) {
        if (maxPerPlayer <= 0 || eligibleChunkCount <= 0) {
            return 0;
        }
        return (int) Math.ceil(maxPerPlayer * eligibleChunkCount / (double) CHUNK_AREA_DIVISOR);
    }

    public static boolean isBorderChunkOffset(int dx, int dz) {
        return Math.abs(dx) >= CHUNK_SCAN_RADIUS || Math.abs(dz) >= CHUNK_SCAN_RADIUS;
    }

    public static boolean shouldRunSpawnCycle(long gameTime) {
        return Math.floorMod(gameTime, TRY_SPAWN_TICKS) == SPAWN_TICK_OFFSET;
    }

    public static int rollPackSize(float roll) {
        return roll < 0.2f ? 2 : 1;
    }

    public static boolean isTooCloseToWorldSpawn(int x, int y, int z, int spawnX, int spawnY, int spawnZ) {
        long dx = (long) x - spawnX;
        long dy = (long) y - spawnY;
        long dz = (long) z - spawnZ;
        return (dx * dx + dy * dy + dz * dz) < WORLD_SPAWN_EXCLUSION_RADIUS_SQR;
    }
}
