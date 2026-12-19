package com.euphony.tumbleweed.neoforge;

import com.euphony.tumbleweed.Tumbleweed;
import com.euphony.tumbleweed.entity.TumbleweedEntity;
import com.euphony.tumbleweed.network.AnchorPayload;
import com.euphony.tumbleweed.spawning.SpawnDirector;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.Objects;
import java.util.function.Consumer;

@Mod(Tumbleweed.MOD_ID)
public final class TumbleweedNeoForge {
    private static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
            DeferredRegister.create(Registries.ENTITY_TYPE, Tumbleweed.MOD_ID);

    private static final DeferredHolder<EntityType<?>, EntityType<TumbleweedEntity>> TUMBLEWEED =
            ENTITY_TYPES.register(
                    "tumbleweed",
                    () -> Tumbleweed.createEntityTypeBuilder().build(Tumbleweed.ENTITY_ID.toString())
            );

    private static volatile Consumer<AnchorPayload> anchorClientHandler = payload -> {};

    public TumbleweedNeoForge(IEventBus modEventBus) {
        Tumbleweed.init();
        Tumbleweed.setEntityType(TUMBLEWEED);

        ENTITY_TYPES.register(modEventBus);
        modEventBus.addListener(this::registerPayloads);
        NeoForge.EVENT_BUS.addListener(this::onLevelTickPost);
    }

    public static void setAnchorClientHandler(Consumer<AnchorPayload> handler) {
        anchorClientHandler = Objects.requireNonNull(handler, "anchorClientHandler");
    }

    private void registerPayloads(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("1");
        registrar.playToClient(
                AnchorPayload.TYPE,
                AnchorPayload.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() -> anchorClientHandler.accept(payload))
        );
    }

    private void onLevelTickPost(LevelTickEvent.Post event) {
        if (event.getLevel() instanceof ServerLevel serverLevel) {
            SpawnDirector.onServerLevelTick(serverLevel);
        }
    }
}
