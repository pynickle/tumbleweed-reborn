package com.euphony.tumbleweed.fabric.client;

import com.euphony.tumbleweed.Tumbleweed;
import com.euphony.tumbleweed.client.TumbleweedModel;
import com.euphony.tumbleweed.client.TumbleweedRenderer;
import com.euphony.tumbleweed.entity.TumbleweedEntity;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;

public final class TumbleweedFabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ResourceKey<EntityRendererProvider<?>> rendererKey = ResourceKey.create(
                ClientRegistries.ENTITY_RENDERER,
                Tumbleweed.ENTITY_ID
        );
        EntityRendererProvider<TumbleweedEntity> provider = TumbleweedRenderer::new;
        Registry.register(BuiltInClientRegistries.ENTITY_RENDERER, rendererKey, provider);
        ModelLayerRegistry.registerModelLayer(TumbleweedRenderer.MAIN_LAYER, TumbleweedModel::createLayer);
    }
}
