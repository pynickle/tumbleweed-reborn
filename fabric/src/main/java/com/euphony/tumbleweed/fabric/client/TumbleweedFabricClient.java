package com.euphony.tumbleweed.fabric.client;

import com.euphony.tumbleweed.Tumbleweed;
import com.euphony.tumbleweed.client.TumbleweedClientHandlers;
import com.euphony.tumbleweed.client.TumbleweedModel;
import com.euphony.tumbleweed.client.TumbleweedRenderer;
import com.euphony.tumbleweed.network.AnchorPayload;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;

public final class TumbleweedFabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        EntityRendererRegistry.register(Tumbleweed.entityType(), TumbleweedRenderer::new);
        EntityModelLayerRegistry.registerModelLayer(TumbleweedRenderer.MAIN_LAYER, TumbleweedModel::createLayer);
        ClientPlayNetworking.registerGlobalReceiver(
                AnchorPayload.TYPE,
                (payload, context) -> context.client().execute(() -> TumbleweedClientHandlers.handleAnchorSync(payload))
        );
    }
}
