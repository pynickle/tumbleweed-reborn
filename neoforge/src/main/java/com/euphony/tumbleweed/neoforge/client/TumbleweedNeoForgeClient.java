package com.euphony.tumbleweed.neoforge.client;

import com.euphony.tumbleweed.Tumbleweed;
import com.euphony.tumbleweed.client.TumbleweedClientHandlers;
import com.euphony.tumbleweed.client.TumbleweedModel;
import com.euphony.tumbleweed.client.TumbleweedRenderer;
import com.euphony.tumbleweed.neoforge.TumbleweedNeoForge;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

@Mod(value = Tumbleweed.MOD_ID, dist = Dist.CLIENT)
public final class TumbleweedNeoForgeClient {
    public TumbleweedNeoForgeClient(IEventBus modEventBus) {
        TumbleweedNeoForge.setAnchorClientHandler(TumbleweedClientHandlers::handleAnchorSync);
        modEventBus.addListener(this::registerRenderers);
        modEventBus.addListener(this::registerLayerDefinitions);
    }

    private void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(Tumbleweed.entityType(), TumbleweedRenderer::new);
    }

    private void registerLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(TumbleweedRenderer.MAIN_LAYER, TumbleweedModel::createLayer);
    }
}
