package com.euphony.tumbleweed.spawning;

import com.euphony.tumbleweed.config.ResourceEntrySpec;
import com.euphony.tumbleweed.config.TumbleweedConfig;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class SpawnEligibility {
    private final EntryMatcher<Biome> biomeMatcher;
    private final EntryMatcher<Block> spawnerBlockMatcher;

    private SpawnEligibility(EntryMatcher<Biome> biomeMatcher, EntryMatcher<Block> spawnerBlockMatcher) {
        this.biomeMatcher = biomeMatcher;
        this.spawnerBlockMatcher = spawnerBlockMatcher;
    }

    public static SpawnEligibility fromConfig(TumbleweedConfig config) {
        return new SpawnEligibility(
                EntryMatcher.compile(Registries.BIOME, config.parsedBiomeWhitelist()),
                EntryMatcher.compile(Registries.BLOCK, config.parsedSpawnerBlocks())
        );
    }

    public boolean isBiomeEmpty() {
        return biomeMatcher.isEmpty();
    }

    public boolean isSpawnerBlockEmpty() {
        return spawnerBlockMatcher.isEmpty();
    }

    public boolean matchesBiome(Holder<Biome> biome) {
        return biomeMatcher.matches(biome);
    }

    public boolean matchesSpawnerBlock(Holder<Block> block) {
        return spawnerBlockMatcher.matches(block);
    }

    private static final class EntryMatcher<T> {
        private final Set<ResourceKey<T>> keys;
        private final List<TagKey<T>> tags;

        private EntryMatcher(Set<ResourceKey<T>> keys, List<TagKey<T>> tags) {
            this.keys = keys;
            this.tags = tags;
        }

        static <T> EntryMatcher<T> compile(ResourceKey<Registry<T>> registry, List<ResourceEntrySpec> specs) {
            Set<ResourceKey<T>> keys = new HashSet<>();
            List<TagKey<T>> tags = new ArrayList<>();
            for (ResourceEntrySpec spec : specs) {
                ResourceLocation location = ResourceLocation.fromNamespaceAndPath(spec.namespace(), spec.path());
                if (spec.isTag()) {
                    tags.add(TagKey.create(registry, location));
                } else {
                    keys.add(ResourceKey.create(registry, location));
                }
            }
            return new EntryMatcher<>(Set.copyOf(keys), List.copyOf(tags));
        }

        boolean isEmpty() {
            return keys.isEmpty() && tags.isEmpty();
        }

        boolean matches(Holder<T> holder) {
            for (ResourceKey<T> key : keys) {
                if (holder.is(key)) {
                    return true;
                }
            }
            for (TagKey<T> tag : tags) {
                if (holder.is(tag)) {
                    return true;
                }
            }
            return false;
        }
    }
}
