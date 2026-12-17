package com.szc.mobs.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.szc.mobs.SzcMobs;
import com.szc.mobs.entity.OwlEntity;
import com.szc.mobs.registry.ModEntities;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;

/** Desenha a coruja no ombro do jogador (igual ao papagaio). */
public class OwlOnShoulderLayer extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
    // Ajuste aqui se ela ficar grande/pequena ou alta/baixa demais no ombro
    private static final float SCALE = 0.45F;
    private static final float SHOULDER_X = 0.4F;
    private static final float HEIGHT = -1.5F * SCALE;

    private final OwlShoulderModel model;

    public OwlOnShoulderLayer(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> parent,
                              EntityModelSet models) {
        super(parent);
        this.model = new OwlShoulderModel(models.bakeLayer(OwlShoulderModel.LAYER));
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffer, int light, AbstractClientPlayer player,
                       float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks,
                       float netHeadYaw, float headPitch) {
        renderOnShoulder(poseStack, buffer, light, player, netHeadYaw, headPitch, true);
        renderOnShoulder(poseStack, buffer, light, player, netHeadYaw, headPitch, false);
    }

    private void renderOnShoulder(PoseStack poseStack, MultiBufferSource buffer, int light,
                                  AbstractClientPlayer player, float netHeadYaw, float headPitch, boolean left) {
        CompoundTag tag = left ? player.getShoulderEntityLeft() : player.getShoulderEntityRight();
        EntityType.byString(tag.getString("id")).filter(type -> type == ModEntities.OWL.get()).ifPresent(type -> {
            poseStack.pushPose();
            poseStack.translate(left ? SHOULDER_X : -SHOULDER_X, player.isCrouching() ? HEIGHT + 0.2F : HEIGHT, 0.0D);
            poseStack.scale(SCALE, SCALE, SCALE);
            String tex = tag.getInt("Variant") == OwlEntity.VARIANT_SNOWY ? "owl_snowy" : "owl_forest";
            ResourceLocation texture = new ResourceLocation(SzcMobs.MOD_ID, "textures/entity/" + tex + ".png");
            VertexConsumer vc = buffer.getBuffer(this.model.renderType(texture));
            this.model.setup(netHeadYaw, headPitch);
            this.model.renderToBuffer(poseStack, vc, light, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F);
            poseStack.popPose();
        });
    }
}
