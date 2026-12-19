package com.euphony.tumbleweed.config;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TumbleweedConfigTest {

    @Test
    void defaultsMatchAgreedSpecification() {
        TumbleweedConfig config = TumbleweedConfig.defaults();

        assertTrue(config.enableDrops());
        assertEquals(0.5, config.spawnChance());
        assertEquals(8, config.maxPerPlayer());
        assertTrue(config.damageCrops());
        assertFalse(config.dropOnlyByPlayer());
        assertEquals(
                List.of(
                        "#c:is_dry/overworld",
                        "#c:is_sandy",
                        "#c:is_wasteland",
                        "minecraft:desert",
                        "#minecraft:is_badlands"
                ),
                config.biomeWhitelist()
        );
        assertEquals(List.of("minecraft:dead_bush"), config.spawnerBlocks());
    }

    @Test
    void fromJsonClampsNumericBoundsAndFillsMissingFields() {
        String json = """
                {
                  "spawnChance": 2.5,
                  "maxPerPlayer": -4,
                  "dropOnlyByPlayer": true
                }
                """;

        TumbleweedConfig config = TumbleweedConfig.fromJson(json);

        assertTrue(config.enableDrops());
        assertEquals(1.0, config.spawnChance());
        assertEquals(0, config.maxPerPlayer());
        assertTrue(config.damageCrops());
        assertTrue(config.dropOnlyByPlayer());
        assertEquals(TumbleweedConfig.defaults().biomeWhitelist(), config.biomeWhitelist());
        assertEquals(TumbleweedConfig.defaults().spawnerBlocks(), config.spawnerBlocks());
    }

    @Test
    void fromJsonClampsNegativeAndNonFiniteSpawnChance() {
        assertEquals(0.0, TumbleweedConfig.fromJson("{\"spawnChance\": -0.25}").spawnChance());
        assertEquals(0.5, TumbleweedConfig.fromJson("{\"spawnChance\": \"bad\"}").spawnChance());
    }

    @Test
    void fromJsonPreservesExplicitEmptyListsToDisableSpawning() {
        String json = """
                {
                  "biomeWhitelist": [],
                  "spawnerBlocks": []
                }
                """;

        TumbleweedConfig config = TumbleweedConfig.fromJson(json);

        assertEquals(List.of(), config.biomeWhitelist());
        assertEquals(List.of(), config.spawnerBlocks());
    }

    @Test
    void fromJsonTrimsAndFiltersMalformedEntriesAndDeduplicates() {
        String json = """
                {
                  "biomeWhitelist": [
                    " minecraft:desert ",
                    "#c:is_desert",
                    "minecraft:desert",
                    "",
                    "   ",
                    "not valid id",
                    "#bad tag!",
                    "UPPERCASE:biome",
                    "no_namespace"
                  ],
                  "spawnerBlocks": [
                    "minecraft:dead_bush",
                    "#minecraft:sand",
                    "#"
                  ]
                }
                """;

        TumbleweedConfig config = TumbleweedConfig.fromJson(json);

        assertEquals(List.of("minecraft:desert", "#c:is_desert"), config.biomeWhitelist());
        assertEquals(List.of("minecraft:dead_bush", "#minecraft:sand"), config.spawnerBlocks());
    }

    @Test
    void fromJsonFallsBackToDefaultsOnMalformedJson() {
        TumbleweedConfig config = TumbleweedConfig.fromJson("{not-valid-json");

        assertEquals(TumbleweedConfig.defaults(), config);
    }

    @Test
    void loadOrCreateWritesDefaultsAndReloadsEditedFile(@TempDir Path tempDir) throws Exception {
        Path file = tempDir.resolve("tumbleweed.json");

        TumbleweedConfig created = TumbleweedConfig.loadOrCreate(file);
        assertTrue(Files.exists(file));
        assertEquals(TumbleweedConfig.defaults(), created);

        Files.writeString(file, """
                {
                  "enableDrops": false,
                  "spawnChance": 0.25,
                  "maxPerPlayer": 12,
                  "damageCrops": false,
                  "dropOnlyByPlayer": true,
                  "biomeWhitelist": ["minecraft:desert"],
                  "spawnerBlocks": ["#minecraft:sand"]
                }
                """);

        TumbleweedConfig reloaded = TumbleweedConfig.loadOrCreate(file);
        assertFalse(reloaded.enableDrops());
        assertEquals(0.25, reloaded.spawnChance());
        assertEquals(12, reloaded.maxPerPlayer());
        assertFalse(reloaded.damageCrops());
        assertTrue(reloaded.dropOnlyByPlayer());
        assertEquals(List.of("minecraft:desert"), reloaded.biomeWhitelist());
        assertEquals(List.of("#minecraft:sand"), reloaded.spawnerBlocks());
    }

    @Test
    void resourceEntrySpecParsesExactIdAndTagReferences() {
        ResourceEntrySpec exact = ResourceEntrySpec.parse("minecraft:dead_bush").orElseThrow();
        assertFalse(exact.isTag());
        assertEquals("minecraft", exact.namespace());
        assertEquals("dead_bush", exact.path());
        assertEquals("minecraft:dead_bush", exact.canonical());

        ResourceEntrySpec tag = ResourceEntrySpec.parse("#c:is_dry/overworld").orElseThrow();
        assertTrue(tag.isTag());
        assertEquals("c", tag.namespace());
        assertEquals("is_dry/overworld", tag.path());
        assertEquals("#c:is_dry/overworld", tag.canonical());

        assertTrue(ResourceEntrySpec.parse("").isEmpty());
        assertTrue(ResourceEntrySpec.parse("#").isEmpty());
        assertTrue(ResourceEntrySpec.parse("dead_bush").isEmpty());
        assertTrue(ResourceEntrySpec.parse("minecraft:BadPath").isEmpty());
    }
}
