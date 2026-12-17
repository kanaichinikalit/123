package com.szc.mobs.client;

import com.szc.mobs.entity.MimicEntity;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

/** Modelo de jogador normal, com a pose "mãos enfiadas no peito" durante a revelação. */
public class MimicPlayerModel extends PlayerModel<MimicEntity> {
    public MimicPlayerModel(ModelPart root, boolean slim) {
        super(root, slim);
    }

    @Override
    public void setupAnim(MimicEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks,
                          float netHeadYaw, float headPitch) {
        super.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
        if (entity.getStage() == MimicEntity.REVEALING) {
            float shake = Mth.sin(ageInTicks * 2.5F) * 0.08F;
            this.rightArm.xRot = -1.35F + shake;
            this.rightArm.yRot = -0.55F;
            this.rightArm.zRot = 0.0F;
            this.leftArm.xRot = -1.35F - shake;
            this.leftArm.yRot = 0.55F;
            this.leftArm.zRot = 0.0F;
            this.head.xRot = 0.35F;
            this.hat.copyFrom(this.head);
            this.leftSleeve.copyFrom(this.leftArm);
            this.rightSleeve.copyFrom(this.rightArm);
        }
    }
}
