package com.szc.mobs.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.szc.mobs.entity.MimicEntity;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

/**
 * Enquanto disfarçado desenha um jogador normal com a skin copiada;
 * na forma verdadeira passa o desenho para o renderer GeckoLib.
 */
public class MimicRenderer extends MobRenderer<MimicEntity, MimicPlayerModel> {
    private final MimicPlayerModel wideModel;
    private final MimicPlayerModel slimModel;
    private final MimicGeoRenderer geoRenderer;

    public MimicRenderer(EntityRendererProvider.Context context) {
        super(context, new MimicPlayerModel(context.bakeLayer(ModelLayers.PLAYER), false), 0.5F);
        this.wideModel = this.model;
        this.slimModel = new MimicPlayerModel(context.bakeLayer(ModelLayers.PLAYER_SLIM), true);
        this.geoRenderer = new MimicGeoRenderer(context);
    }

    @Override
    public void render(MimicEntity entity, float entityYaw, float partialTick, PoseStack poseStack,
                       MultiBufferSource bufferSource, int packedLight) {
        if (entity.showTrueForm()) {
            this.geoRenderer.render(entity, entityYaw, partialTick, poseStack, bufferSource, packedLight);
            return;
        }
        this.model = SkinHelper.isSlim(entity.getSkinUuid()) ? this.slimModel : this.wideModel;
        this.model.setAllVisible(true);
        super.render(entity, entityYaw, partialTick, poseStack, bufferSource, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(MimicEntity entity) {
        return SkinHelper.skinOf(entity.getSkinUuid());
    }

    @Override
    protected void scale(MimicEntity entity, PoseStack poseStack, float partialTick) {
        poseStack.scale(0.9375F, 0.9375F, 0.9375F);
    }
}
