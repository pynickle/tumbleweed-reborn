package com.euphony.tumbleweed.neoforge.client;

import com.euphony.tumbleweed.Tumbleweed;
import com.euphony.tumbleweed.client.TumbleweedModel;
import com.euphony.tumbleweed.client.TumbleweedRenderer;
import com.euphony.tumbleweed.neoforge.TumbleweedNeoForge;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.registries.DependentDeferredRegister;

@Mod(value = Tumbleweed.MOD_ID, dist = Dist.CLIENT)
public final class TumbleweedNeoForgeClient {
    private static final DependentDeferredRegister.EntityRenderers ENTITY_RENDERERS =
            DependentDeferredRegister.createEntityRenderers(Tumbleweed.MOD_ID);

    static {
        ENTITY_RENDERERS.registerRenderer(TumbleweedNeoForge.TUMBLEWEED, TumbleweedRenderer::new);
    }

    public TumbleweedNeoForgeClient(IEventBus modEventBus) {
        ENTITY_RENDERERS.register(modEventBus);
        modEventBus.addListener(this::registerLayerDefinitions);
    }

    private void registerLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(TumbleweedRenderer.MAIN_LAYER, TumbleweedModel::createLayer);
    }
}
