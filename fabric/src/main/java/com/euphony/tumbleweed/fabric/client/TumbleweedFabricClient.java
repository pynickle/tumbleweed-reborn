package com.euphony.tumbleweed.fabric.client;

import com.euphony.tumbleweed.Tumbleweed;
import com.euphony.tumbleweed.client.TumbleweedModel;
import com.euphony.tumbleweed.client.TumbleweedRenderer;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import net.minecraft.client.renderer.entity.EntityRenderers;

public final class TumbleweedFabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        EntityRenderers.register(Tumbleweed.entityType(), TumbleweedRenderer::new);
        ModelLayerRegistry.registerModelLayer(TumbleweedRenderer.MAIN_LAYER, TumbleweedModel::createLayer);
    }
}
