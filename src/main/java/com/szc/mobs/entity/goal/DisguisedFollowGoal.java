package com.szc.mobs.entity.goal;

import com.szc.mobs.entity.MimicEntity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;

import java.util.EnumSet;

/** Estágio 2: disfarçado com a skin de um jogador, entra na casa e fica perto dos jogadores. */
public class DisguisedFollowGoal extends Goal {
    private final MimicEntity mob;
    private Player target;
    private int repath;

    public DisguisedFollowGoal(MimicEntity mob) {
        this.mob = mob;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        if (mob.getStage() != MimicEntity.DISGUISED) {
            return false;
        }
        this.target = mob.level.getNearestPlayer(mob.getX(), mob.getY(), mob.getZ(), 64.0D, EntitySelector.NO_SPECTATORS);
        return this.target != null;
    }

    @Override
    public boolean canContinueToUse() {
        return mob.getStage() == MimicEntity.DISGUISED && this.target != null
                && this.target.isAlive() && !this.target.isSpectator();
    }

    @Override
    public void stop() {
        mob.getNavigation().stop();
        this.target = null;
    }

    @Override
    public void tick() {
        double dist = mob.distanceTo(this.target);
        mob.getLookControl().setLookAt(this.target, 30.0F, 30.0F);
        if (dist > 7.0D) {
            if (--this.repath <= 0) {
                this.repath = 10;
                mob.getNavigation().moveTo(this.target, 1.0D);
            }
        } else {
            mob.getNavigation().stop();
        }
    }
}
