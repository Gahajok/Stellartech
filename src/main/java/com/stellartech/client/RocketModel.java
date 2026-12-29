package com.stellartech.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.stellartech.StellarTech;
import com.stellartech.rocket.RocketEntity;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;

public class RocketModel extends EntityModel<RocketEntity> {
    public static final ModelLayerLocation LAYER =
            new ModelLayerLocation(new ResourceLocation(StellarTech.MODID, "rocket"), "main");
    private final ModelPart root;

    public RocketModel(ModelPart root) {
        super(RenderType::entityCutout); // отсекаем изнанку, чтобы пилот видел наружу
        this.root = root;
    }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-6, -10, -6, 12, 28, 12), PartPose.ZERO);
        root.addOrReplaceChild("nose", CubeListBuilder.create().texOffs(0, 40).addBox(-4, -16, -4, 8, 6, 8), PartPose.ZERO);
        root.addOrReplaceChild("tip", CubeListBuilder.create().texOffs(32, 40).addBox(-2, -20, -2, 4, 4, 4), PartPose.ZERO);
        root.addOrReplaceChild("engine", CubeListBuilder.create().texOffs(0, 54).addBox(-4, 18, -4, 8, 6, 8), PartPose.ZERO);
        root.addOrReplaceChild("fins", CubeListBuilder.create()
                .texOffs(48, 0).addBox(-8, 12, -2.5F, 2, 12, 5)
                .texOffs(48, 0).addBox(6, 12, -2.5F, 2, 12, 5)
                .texOffs(48, 20).addBox(-2.5F, 12, -8, 5, 12, 2)
                .texOffs(48, 20).addBox(-2.5F, 12, 6, 5, 12, 2), PartPose.ZERO);
        return LayerDefinition.create(mesh, 64, 128);
    }

    @Override
    public void setupAnim(RocketEntity entity, float limbSwing, float limbSwingAmount,
                          float ageInTicks, float netHeadYaw, float headPitch) {}

    @Override
    public void renderToBuffer(PoseStack pose, VertexConsumer buffer, int light, int overlay,
                               float red, float green, float blue, float alpha) {
        root.render(pose, buffer, light, overlay, red, green, blue, alpha);
    }
}
