package com.euphony.tumbleweed.client;

import com.euphony.tumbleweed.Tumbleweed;
import com.euphony.tumbleweed.entity.TumbleweedEntity;
import com.euphony.tumbleweed.entity.TumbleweedPhysics;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.EntityHitResult;

public class TumbleweedRenderer extends EntityRenderer<TumbleweedEntity, TumbleweedRenderState> {
    public static final ModelLayerLocation MAIN_LAYER = new ModelLayerLocation(Tumbleweed.ENTITY_ID, "main");
    private static final Identifier TEXTURE = Tumbleweed.id("textures/entity/tumbleweed.png");
    private static final RenderType RENDER_TYPE = RenderTypes.entityTranslucent(TEXTURE);

    private final TumbleweedModel model;

    public TumbleweedRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.model = new TumbleweedModel(context.bakeLayer(MAIN_LAYER));
        this.shadowRadius = 0.4f;
        this.shadowStrength = 0.8f;
    }

    @Override
    public TumbleweedRenderState createRenderState() {
        return new TumbleweedRenderState();
    }

    @Override
    public void extractRenderState(TumbleweedEntity entity, TumbleweedRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.alpha = TumbleweedPhysics.fadeAlpha(entity.prevFadeProgress, entity.fadeProgress, partialTicks);
        state.scale = TumbleweedPhysics.renderScale(entity.getSize());
        state.stretch = Mth.lerp(partialTicks, entity.prevStretch, entity.stretch);
        state.bbWidth = entity.getBbWidth();
        state.bbHeight = entity.getBbHeight();
        if (entity.prevQuat != null && entity.quat != null) {
            entity.prevQuat.slerp(entity.quat, partialTicks, state.rotation);
        } else {
            state.rotation.identity();
        }
        state.rotOffsetX = entity.rotOffsetX;
        state.rotOffsetY = entity.rotOffsetY;
        state.rotOffsetZ = entity.rotOffsetZ;
    }

    @Override
    protected float getShadowRadius(TumbleweedRenderState state) {
        return state.bbWidth * 0.5f;
    }

    @Override
    protected float getShadowStrength(TumbleweedRenderState state) {
        return state.alpha * 0.7f;
    }

    @Override
    public void submit(
            TumbleweedRenderState state,
            PoseStack poseStack,
            SubmitNodeCollector submitNodeCollector,
            CameraRenderState camera
    ) {
        poseStack.pushPose();

        poseStack.translate(0.0f, state.bbHeight * 0.3f, 0.0f);
        poseStack.scale(state.scale, state.scale, state.scale);
        poseStack.scale(1.0f, state.stretch, 1.0f);

        poseStack.mulPose(state.rotation);

        poseStack.mulPose(Axis.XP.rotationDegrees(state.rotOffsetX));
        poseStack.mulPose(Axis.YP.rotationDegrees(state.rotOffsetY));
        poseStack.mulPose(Axis.ZP.rotationDegrees(state.rotOffsetZ));

        int color = ARGB.colorFromFloat(state.alpha, 1.0f, 1.0f, 1.0f);
        submitNodeCollector.submitModel(
                this.model,
                state,
                poseStack,
                RENDER_TYPE,
                state.lightCoords,
                OverlayTexture.NO_OVERLAY,
                color,
                null,
                state.outlineColor,
                null
        );

        poseStack.popPose();

        super.submit(state, poseStack, submitNodeCollector, camera);
    }

    @Override
    protected boolean shouldShowName(TumbleweedEntity entity, double distanceToCameraSq) {
        return entity.hasCustomName()
                && (entity.shouldShowName()
                || (Minecraft.getInstance().hitResult instanceof EntityHitResult hit && hit.getEntity() == entity));
    }
}
