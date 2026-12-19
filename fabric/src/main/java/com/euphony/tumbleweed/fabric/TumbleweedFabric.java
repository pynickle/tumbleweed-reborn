package com.euphony.tumbleweed.fabric;

import com.euphony.tumbleweed.Tumbleweed;
import com.euphony.tumbleweed.entity.TumbleweedEntity;
import com.euphony.tumbleweed.network.AnchorPayload;
import com.euphony.tumbleweed.spawning.SpawnDirector;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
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
                Tumbleweed.createEntityTypeBuilder().build(Tumbleweed.ENTITY_ID.toString())
        );
        Tumbleweed.setEntityType(() -> entityType);

        PayloadTypeRegistry.playS2C().register(AnchorPayload.TYPE, AnchorPayload.STREAM_CODEC);
        ServerTickEvents.END_WORLD_TICK.register(SpawnDirector::onServerLevelTick);
    }
}
