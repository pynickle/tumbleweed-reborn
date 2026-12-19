package com.euphony.tumbleweed.fabric;

import com.euphony.tumbleweed.Tumbleweed;
import com.euphony.tumbleweed.entity.TumbleweedEntity;
import com.euphony.tumbleweed.spawning.SpawnDirector;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EntityType;

public final class TumbleweedFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        Tumbleweed.init();

        EntityType<TumbleweedEntity> entityType = Registry.register(
                BuiltInRegistries.ENTITY_TYPE,
                Tumbleweed.ENTITY_ID,
                Tumbleweed.createEntityTypeBuilder().build(Tumbleweed.ENTITY_KEY)
        );
        Tumbleweed.setEntityType(() -> entityType);

        ServerTickEvents.END_LEVEL_TICK.register(SpawnDirector::onServerLevelTick);
    }
}
