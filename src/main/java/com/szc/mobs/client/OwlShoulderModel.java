package com.szc.mobs.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.szc.mobs.SzcMobs;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;

/** Modelo simples (sem GeckoLib) da coruja para quando ela está no ombro do jogador. Gerado a partir do owl.geo.json. */
public class OwlShoulderModel extends Model {
    public static final ModelLayerLocation LAYER =
            new ModelLayerLocation(new ResourceLocation(SzcMobs.MOD_ID, "owl_shoulder"), "main");

    private final ModelPart root;
    private final ModelPart head;

    public OwlShoulderModel(ModelPart root) {
        super(RenderType::entityCutoutNoCull);
        this.root = root;
        this.head = root.getChild("head");
    }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition r = mesh.getRoot();

        r.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-3F, -6F, -2.5F, 6.0F, 6.0F, 5.0F)
                .texOffs(24, 0).addBox(-2F, -5F, -3.5F, 4.0F, 4.0F, 1.0F),
                PartPose.offset(0.0F, 21.0F, 0.0F));

        r.addOrReplaceChild("tail", CubeListBuilder.create()
                .texOffs(36, 0).addBox(-1F, -1.5F, 0.0F, 2.0F, 5.0F, 1.0F)
                .texOffs(44, 0).addBox(-3F, -1F, 0.0F, 2.0F, 4.0F, 1.0F)
                .texOffs(52, 0).addBox(1F, -1F, 0.0F, 2.0F, 4.0F, 1.0F),
                PartPose.offset(0.0F, 19.0F, 2.5F));

        r.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(0, 12).addBox(-4.5F, -7F, -3.5F, 9.0F, 7.0F, 7.0F)
                .texOffs(34, 12).addBox(-4F, -6F, -4.5F, 4.0F, 5.0F, 1.0F)
                .texOffs(46, 12).addBox(0F, -6F, -4.5F, 4.0F, 5.0F, 1.0F)
                .texOffs(58, 12).addBox(-4F, -7F, -4.5F, 8.0F, 1.0F, 1.0F)
                .texOffs(78, 12).addBox(-1F, -8F, -2F, 2.0F, 1.0F, 3.0F)
                .texOffs(90, 12).addBox(-4.5F, -10F, -1.5F, 2.0F, 3.0F, 2.0F)
                .texOffs(100, 12).addBox(2.5F, -10F, -1.5F, 2.0F, 3.0F, 2.0F)
                .texOffs(0, 28).addBox(-5.5F, -4F, -1.5F, 1.0F, 3.0F, 3.0F)
                .texOffs(10, 28).addBox(4.5F, -4F, -1.5F, 1.0F, 3.0F, 3.0F)
                .texOffs(20, 28).addBox(-1F, -4F, -5.5F, 2.0F, 2.0F, 1.0F)
                .texOffs(28, 28).addBox(-0.5F, -2F, -5.5F, 1.0F, 1.0F, 1.0F),
                PartPose.offset(0.0F, 15.0F, 0.0F));

        r.addOrReplaceChild("wing_l", CubeListBuilder.create()
                .texOffs(0, 36).addBox(-1.5F, 0F, -2F, 2.0F, 4.0F, 4.0F)
                .texOffs(28, 36).addBox(-1.5F, 4F, -2F, 1.0F, 2.0F, 4.0F)
                .texOffs(52, 36).addBox(-1.5F, 6F, -2F, 1.0F, 2.0F, 1.0F)
                .texOffs(64, 36).addBox(-1.5F, 6F, -0.5F, 1.0F, 3.0F, 1.0F)
                .texOffs(76, 36).addBox(-1.5F, 6F, 1F, 1.0F, 2.0F, 1.0F),
                PartPose.offset(-3.5F, 15.0F, 0.0F));

        r.addOrReplaceChild("wing_r", CubeListBuilder.create()
                .texOffs(14, 36).addBox(-0.5F, 0F, -2F, 2.0F, 4.0F, 4.0F)
                .texOffs(40, 36).addBox(0.5F, 4F, -2F, 1.0F, 2.0F, 4.0F)
                .texOffs(58, 36).addBox(0.5F, 6F, -2F, 1.0F, 2.0F, 1.0F)
                .texOffs(70, 36).addBox(0.5F, 6F, -0.5F, 1.0F, 3.0F, 1.0F)
                .texOffs(82, 36).addBox(0.5F, 6F, 1F, 1.0F, 2.0F, 1.0F),
                PartPose.offset(3.5F, 15.0F, 0.0F));

        r.addOrReplaceChild("leg_l", CubeListBuilder.create()
                .texOffs(0, 48).addBox(-0.5F, 0F, -1F, 1.0F, 2.0F, 1.0F)
                .texOffs(14, 48).addBox(-1.0F, 2F, -3F, 2.0F, 1.0F, 3.0F),
                PartPose.offset(-1.5F, 21.0F, 0.0F));

        r.addOrReplaceChild("leg_r", CubeListBuilder.create()
                .texOffs(6, 48).addBox(-0.5F, 0F, -1F, 1.0F, 2.0F, 1.0F)
                .texOffs(26, 48).addBox(-1.0F, 2F, -3F, 2.0F, 1.0F, 3.0F),
                PartPose.offset(1.5F, 21.0F, 0.0F));

        return LayerDefinition.create(mesh, 128, 128);
    }

    public void setup(float netHeadYaw, float headPitch) {
        this.head.yRot = netHeadYaw * ((float) Math.PI / 180F);
        this.head.xRot = headPitch * ((float) Math.PI / 180F);
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int light, int overlay,
                               float red, float green, float blue, float alpha) {
        this.root.render(poseStack, buffer, light, overlay, red, green, blue, alpha);
    }
}
