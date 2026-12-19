package com.euphony.tumbleweed.client;

import com.euphony.tumbleweed.Tumbleweed;
import com.euphony.tumbleweed.entity.TumbleweedEntity;
import com.euphony.tumbleweed.entity.TumbleweedPhysics;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FastColor;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.EntityHitResult;
import org.joml.Quaternionf;

public class TumbleweedRenderer extends EntityRenderer<TumbleweedEntity> {
    public static final ModelLayerLocation MAIN_LAYER = new ModelLayerLocation(Tumbleweed.ENTITY_ID, "main");
    private static final ResourceLocation TEXTURE = Tumbleweed.id("textures/entity/tumbleweed.png");
    private static final RenderType RENDER_TYPE = RenderType.entityTranslucent(TEXTURE);

    private final TumbleweedModel model;
    private final Quaternionf tempQuat = new Quaternionf();

    public TumbleweedRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.model = new TumbleweedModel(context.bakeLayer(MAIN_LAYER));
        this.shadowRadius = 0.4f;
        this.shadowStrength = 0.8f;
    }

    @Override
    public void render(
            TumbleweedEntity entity,
            float entityYaw,
            float partialTicks,
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            int packedLight
    ) {
        float alpha = TumbleweedPhysics.fadeAlpha(entity.prevFadeProgress, entity.fadeProgress, partialTicks);
        this.shadowStrength = alpha * 0.7f;
        this.shadowRadius = entity.getBbWidth() * 0.5f;

        poseStack.pushPose();

        float scale = TumbleweedPhysics.renderScale(entity.getSize());
        float stretch = Mth.lerp(partialTicks, entity.prevStretch, entity.stretch);

        poseStack.translate(0.0f, entity.getBbHeight() * 0.3f, 0.0f);
        poseStack.scale(scale, scale, scale);
        poseStack.scale(1.0f, stretch, 1.0f);

        poseStack.mulPose(entity.prevQuat.slerp(entity.quat, partialTicks, tempQuat));

        poseStack.mulPose(Axis.XP.rotationDegrees(entity.rotOffsetX));
        poseStack.mulPose(Axis.YP.rotationDegrees(entity.rotOffsetY));
        poseStack.mulPose(Axis.ZP.rotationDegrees(entity.rotOffsetZ));

        VertexConsumer consumer = bufferSource.getBuffer(RENDER_TYPE);
        int color = FastColor.ARGB32.colorFromFloat(alpha, 1.0f, 1.0f, 1.0f);

        this.model.renderToBuffer(
                poseStack,
                consumer,
                packedLight,
                OverlayTexture.NO_OVERLAY,
                color
        );

        poseStack.popPose();

        super.render(entity, entityYaw, partialTicks, poseStack, bufferSource, packedLight);
    }

    @Override
    protected boolean shouldShowName(TumbleweedEntity entity) {
        return Minecraft.renderNames()
                && entity.hasCustomName()
                && (entity.shouldShowName()
                || (Minecraft.getInstance().hitResult instanceof EntityHitResult hit && hit.getEntity() == entity));
    }

    @Override
    public ResourceLocation getTextureLocation(TumbleweedEntity entity) {
        return TEXTURE;
    }
}
