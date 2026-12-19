package com.euphony.tumbleweed.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonPrimitive;
import com.google.gson.JsonSyntaxException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

public record TumbleweedConfig(
        boolean enableDrops,
        double spawnChance,
        int maxPerPlayer,
        boolean damageCrops,
        boolean dropOnlyByPlayer,
        List<String> biomeWhitelist,
        List<String> spawnerBlocks
) {
    private static final Logger LOGGER = LoggerFactory.getLogger("tumbleweed");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();

    private static final List<String> DEFAULT_BIOME_WHITELIST = List.of(
            "#c:is_dry/overworld",
            "#c:is_sandy",
            "#c:is_wasteland",
            "minecraft:desert",
            "#minecraft:is_badlands"
    );
    private static final List<String> DEFAULT_SPAWNER_BLOCKS = List.of("minecraft:dead_bush");

    private static final TumbleweedConfig DEFAULTS = new TumbleweedConfig(
            true,
            0.5,
            8,
            true,
            false,
            DEFAULT_BIOME_WHITELIST,
            DEFAULT_SPAWNER_BLOCKS
    );

    public TumbleweedConfig {
        spawnChance = clampChance(spawnChance);
        maxPerPlayer = Math.max(0, maxPerPlayer);
        biomeWhitelist = normalizeEntries(biomeWhitelist, DEFAULT_BIOME_WHITELIST);
        spawnerBlocks = normalizeEntries(spawnerBlocks, DEFAULT_SPAWNER_BLOCKS);
    }

    public static TumbleweedConfig defaults() {
        return DEFAULTS;
    }

    public List<ResourceEntrySpec> parsedBiomeWhitelist() {
        return parseAll(biomeWhitelist);
    }

    public List<ResourceEntrySpec> parsedSpawnerBlocks() {
        return parseAll(spawnerBlocks);
    }

    public static TumbleweedConfig fromJson(String json) {
        if (json == null || json.isBlank()) {
            return DEFAULTS;
        }
        try {
            JsonElement parsed = JsonParser.parseString(json);
            if (!parsed.isJsonObject()) {
                return DEFAULTS;
            }
            JsonObject obj = parsed.getAsJsonObject();
            boolean enableDrops = readBoolean(obj, "enableDrops", DEFAULTS.enableDrops);
            double spawnChance = readDouble(obj, "spawnChance", DEFAULTS.spawnChance);
            int maxPerPlayer = readInt(obj, "maxPerPlayer", DEFAULTS.maxPerPlayer);
            boolean damageCrops = readBoolean(obj, "damageCrops", DEFAULTS.damageCrops);
            boolean dropOnlyByPlayer = readBoolean(obj, "dropOnlyByPlayer", DEFAULTS.dropOnlyByPlayer);
            List<String> biomeWhitelist = readStringList(obj, "biomeWhitelist", DEFAULTS.biomeWhitelist);
            List<String> spawnerBlocks = readStringList(obj, "spawnerBlocks", DEFAULTS.spawnerBlocks);
            return new TumbleweedConfig(
                    enableDrops,
                    spawnChance,
                    maxPerPlayer,
                    damageCrops,
                    dropOnlyByPlayer,
                    biomeWhitelist,
                    spawnerBlocks
            );
        } catch (JsonSyntaxException e) {
            LOGGER.warn("Failed to parse Tumbleweed config JSON; falling back to defaults.", e);
            return DEFAULTS;
        }
    }

    public String toJson() {
        return GSON.toJson(this) + "\n";
    }

    public static TumbleweedConfig loadOrCreate(Path file) {
        if (!Files.exists(file)) {
            writeAtomic(file, DEFAULTS.toJson());
            return DEFAULTS;
        }
        try {
            String content = Files.readString(file, StandardCharsets.UTF_8);
            return fromJson(content);
        } catch (IOException e) {
            LOGGER.warn("Failed to read Tumbleweed config at {}; falling back to defaults.", file, e);
            return DEFAULTS;
        }
    }

    private static void writeAtomic(Path file, String content) {
        try {
            Path parent = file.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            Path temp = file.resolveSibling(file.getFileName() + ".tmp");
            Files.writeString(temp, content, StandardCharsets.UTF_8);
            try {
                Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException e) {
            LOGGER.warn("Failed to write default Tumbleweed config to {}.", file, e);
        }
    }

    private static double clampChance(double value) {
        if (!Double.isFinite(value)) {
            return DEFAULTS.spawnChance;
        }
        return Math.max(0.0, Math.min(1.0, value));
    }

    private static boolean readBoolean(JsonObject obj, String key, boolean fallback) {
        JsonElement el = obj.get(key);
        if (el instanceof JsonPrimitive primitive && primitive.isBoolean()) {
            return primitive.getAsBoolean();
        }
        return fallback;
    }

    private static double readDouble(JsonObject obj, String key, double fallback) {
        JsonElement el = obj.get(key);
        if (el instanceof JsonPrimitive primitive && primitive.isNumber()) {
            return primitive.getAsDouble();
        }
        return fallback;
    }

    private static int readInt(JsonObject obj, String key, int fallback) {
        JsonElement el = obj.get(key);
        if (el instanceof JsonPrimitive primitive && primitive.isNumber()) {
            return primitive.getAsInt();
        }
        return fallback;
    }

    private static List<String> readStringList(JsonObject obj, String key, List<String> fallback) {
        JsonElement el = obj.get(key);
        if (el == null || el.isJsonNull() || !el.isJsonArray()) {
            return fallback;
        }
        JsonArray arr = el.getAsJsonArray();
        List<String> values = new ArrayList<>(arr.size());
        for (JsonElement item : arr) {
            if (item instanceof JsonPrimitive primitive && primitive.isString()) {
                values.add(primitive.getAsString());
            }
        }
        return values;
    }

    private static List<String> normalizeEntries(List<String> raw, List<String> fallback) {
        if (raw == null) {
            return fallback;
        }
        Set<String> normalized = new LinkedHashSet<>();
        for (String entry : raw) {
            Optional<ResourceEntrySpec> spec = ResourceEntrySpec.parse(entry);
            spec.ifPresent(s -> normalized.add(s.canonical()));
        }
        return List.copyOf(normalized);
    }

    private static List<ResourceEntrySpec> parseAll(List<String> entries) {
        List<ResourceEntrySpec> specs = new ArrayList<>(entries.size());
        for (String entry : entries) {
            ResourceEntrySpec.parse(entry).ifPresent(specs::add);
        }
        return List.copyOf(specs);
    }
}
