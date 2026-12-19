package com.euphony.tumbleweed.spawning;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SpawnRulesTest {

    @Test
    void maxTumbleweedsScalesWithEligibleChunksAndCeils() {
        assertEquals(0, SpawnRules.maxTumbleweeds(8, 0));
        assertEquals(0, SpawnRules.maxTumbleweeds(0, 225));
        assertEquals(0, SpawnRules.maxTumbleweeds(-3, 225));
        assertEquals(1, SpawnRules.maxTumbleweeds(8, 1));
        assertEquals(7, SpawnRules.maxTumbleweeds(8, 225));
        assertEquals(8, SpawnRules.maxTumbleweeds(8, 289));
        assertEquals(9, SpawnRules.maxTumbleweeds(8, 290));
    }

    @Test
    void borderChunkOffsetExcludesOuterRingOfEight() {
        assertTrue(SpawnRules.isBorderChunkOffset(-8, 0));
        assertTrue(SpawnRules.isBorderChunkOffset(8, 3));
        assertTrue(SpawnRules.isBorderChunkOffset(0, -8));
        assertTrue(SpawnRules.isBorderChunkOffset(-4, 8));
        assertFalse(SpawnRules.isBorderChunkOffset(7, -7));
        assertFalse(SpawnRules.isBorderChunkOffset(0, 0));
    }

    @Test
    void spawnCycleTriggersEvery200TicksAtOffset7() {
        assertTrue(SpawnRules.shouldRunSpawnCycle(7L));
        assertTrue(SpawnRules.shouldRunSpawnCycle(207L));
        assertTrue(SpawnRules.shouldRunSpawnCycle(407L));
        assertFalse(SpawnRules.shouldRunSpawnCycle(0L));
        assertFalse(SpawnRules.shouldRunSpawnCycle(200L));
        assertFalse(SpawnRules.shouldRunSpawnCycle(206L));
    }

    @Test
    void packSizeIsTwoBelowTwentyPercentAndOneOtherwise() {
        assertEquals(2, SpawnRules.rollPackSize(0.0f));
        assertEquals(2, SpawnRules.rollPackSize(0.1999f));
        assertEquals(1, SpawnRules.rollPackSize(0.2f));
        assertEquals(1, SpawnRules.rollPackSize(0.95f));
    }

    @Test
    void worldSpawnExclusionRadiusIsTwentyFourBlocks() {
        assertTrue(SpawnRules.isTooCloseToWorldSpawn(0, 64, 0, 0, 64, 0));
        assertTrue(SpawnRules.isTooCloseToWorldSpawn(23, 64, 0, 0, 64, 0));
        assertFalse(SpawnRules.isTooCloseToWorldSpawn(24, 64, 0, 0, 64, 0));
    }
}
