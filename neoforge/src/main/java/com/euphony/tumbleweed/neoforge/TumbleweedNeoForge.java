package com.euphony.tumbleweed.neoforge;

import com.euphony.tumbleweed.Tumbleweed;
import com.euphony.tumbleweed.entity.TumbleweedEntity;
import com.euphony.tumbleweed.spawning.SpawnDirector;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

@Mod(Tumbleweed.MOD_ID)
public final class TumbleweedNeoForge {
    private static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
            DeferredRegister.create(Registries.ENTITY_TYPE, Tumbleweed.MOD_ID);

    private static final DeferredHolder<EntityType<?>, EntityType<TumbleweedEntity>> TUMBLEWEED =
            ENTITY_TYPES.register(
                    "tumbleweed",
                    () -> Tumbleweed.createEntityTypeBuilder().build(Tumbleweed.ENTITY_KEY)
            );

    public TumbleweedNeoForge(IEventBus modEventBus) {
        Tumbleweed.init();
        Tumbleweed.setEntityType(TUMBLEWEED);

        ENTITY_TYPES.register(modEventBus);
        NeoForge.EVENT_BUS.addListener(this::onLevelTickPost);
    }

    private void onLevelTickPost(LevelTickEvent.Post event) {
        if (event.getLevel() instanceof ServerLevel serverLevel) {
            SpawnDirector.onServerLevelTick(serverLevel);
        }
    }
}
