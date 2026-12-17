package com.szc.mobs.client;

import com.szc.mobs.SzcMobs;
import com.szc.mobs.entity.MimicEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib3.model.AnimatedGeoModel;

public class MimicGeoModel extends AnimatedGeoModel<MimicEntity> {
    @Override
    public ResourceLocation getModelResource(MimicEntity entity) {
        return new ResourceLocation(SzcMobs.MOD_ID, "geo/mimic.geo.json");
    }

    @Override
    public ResourceLocation getTextureResource(MimicEntity entity) {
        return new ResourceLocation(SzcMobs.MOD_ID, "textures/entity/mimic_true.png");
    }

    @Override
    public ResourceLocation getAnimationResource(MimicEntity entity) {
        return new ResourceLocation(SzcMobs.MOD_ID, "animations/mimic.animation.json");
    }
}
