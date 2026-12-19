package com.euphony.tumbleweed;

import com.euphony.tumbleweed.config.TumbleweedConfig;
import com.euphony.tumbleweed.entity.TumbleweedEntity;
import com.euphony.tumbleweed.entity.TumbleweedPhysics;
import com.euphony.tumbleweed.platform.Platform;
import com.euphony.tumbleweed.spawning.SpawnEligibility;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.storage.loot.LootTable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Objects;
import java.util.function.Supplier;

public final class Tumbleweed {
    public static final String MOD_ID = "tumbleweed";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
    public static final Identifier ENTITY_ID = id("tumbleweed");
    public static final ResourceKey<EntityType<?>> ENTITY_KEY =
            ResourceKey.create(Registries.ENTITY_TYPE, ENTITY_ID);
    public static final ResourceKey<LootTable> LOOT_TABLE_KEY =
            ResourceKey.create(Registries.LOOT_TABLE, id("entities/tumbleweed"));

    private static volatile TumbleweedConfig config = TumbleweedConfig.defaults();
    private static volatile SpawnEligibility spawnEligibility = SpawnEligibility.fromConfig(config);
    private static volatile Supplier<EntityType<TumbleweedEntity>> entityType;

    private Tumbleweed() {
    }

    public static void init() {
        TumbleweedConfig loaded = TumbleweedConfig.loadOrCreate(
                Platform.getConfigDirectory().resolve("tumbleweed.json")
        );
        config = loaded;
        spawnEligibility = SpawnEligibility.fromConfig(loaded);
    }

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }

    public static TumbleweedConfig config() {
        return config;
    }

    public static SpawnEligibility spawnEligibility() {
        return spawnEligibility;
    }

    public static void setEntityType(Supplier<EntityType<TumbleweedEntity>> supplier) {
        entityType = Objects.requireNonNull(supplier, "entityType supplier");
    }

    public static EntityType<TumbleweedEntity> entityType() {
        Supplier<EntityType<TumbleweedEntity>> supplier = entityType;
        if (supplier == null) {
            throw new IllegalStateException("Tumbleweed entity type has not been registered yet");
        }
        return supplier.get();
    }

    public static EntityType.Builder<TumbleweedEntity> createEntityTypeBuilder() {
        return EntityType.Builder.of(TumbleweedEntity::new, MobCategory.MISC)
                .sized(TumbleweedPhysics.BASE_SIZE, TumbleweedPhysics.BASE_SIZE)
                .clientTrackingRange(10)
                .updateInterval(30);
    }
}
