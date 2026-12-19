package com.euphony.tumbleweed.client;

import com.euphony.tumbleweed.entity.TumbleweedEntity;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

public class TumbleweedModel extends HierarchicalModel<TumbleweedEntity> {
    private final ModelPart root;

    public TumbleweedModel(ModelPart root) {
        this.root = root;
    }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition parts = mesh.getRoot();

        CubeDeformation expand = new CubeDeformation(0.1f);
        float quarterPi = (float) (Math.PI / 4.0);

        parts.addOrReplaceChild(
                "planes1",
                CubeListBuilder.create()
                        .addBox(0, -8, -8, 0, 16, 16, expand)
                        .addBox(-8, 0, -8, 16, 0, 16, expand)
                        .addBox(-8, -8, 0, 16, 16, 0, expand),
                PartPose.ZERO
        );

        parts.addOrReplaceChild(
                "planes2",
                CubeListBuilder.create()
                        .addBox(0, -8, -8, 0, 16, 16, expand)
                        .addBox(-8, -8, 0, 16, 16, 0, expand),
                PartPose.rotation(0.0f, quarterPi, 0.0f)
        );

        parts.addOrReplaceChild(
                "planes3",
                CubeListBuilder.create()
                        .addBox(0, -8, -8, 0, 16, 16, expand)
                        .addBox(-8, 0, -8, 16, 0, 16, expand),
                PartPose.rotation(0.0f, 0.0f, quarterPi)
        );

        parts.addOrReplaceChild(
                "planes4",
                CubeListBuilder.create()
                        .addBox(-8, 0, -8, 16, 0, 16, expand)
                        .addBox(-8, -8, 0, 16, 16, 0, expand),
                PartPose.rotation(quarterPi, 0.0f, 0.0f)
        );

        return LayerDefinition.create(mesh, 16, 16);
    }

    @Override
    public void setupAnim(
            TumbleweedEntity entity,
            float limbSwing,
            float limbSwingAmount,
            float ageInTicks,
            float netHeadYaw,
            float headPitch
    ) {
    }

    @Override
    public ModelPart root() {
        return root;
    }
}
