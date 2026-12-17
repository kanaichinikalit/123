package com.szc.mobs.entity.goal;

import com.szc.mobs.entity.MimicEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;

/** Estágio 1: fica de longe vigiando o jogador; se o jogador olhar pra ele, corre pra se esconder. */
public class StalkGoal extends Goal {
    /** Tempo vigiando (ticks) até passar para o estágio 2. 1800 = 90 segundos. */
    private static final int OBSERVE_LIMIT = 1800;

    private final MimicEntity mob;
    private Player target;
    private int fleeTicks;

    public StalkGoal(MimicEntity mob) {
        this.mob = mob;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        if (mob.getStage() != MimicEntity.STALKER) {
            return false;
        }
        this.target = mob.level.getNearestPlayer(mob.getX(), mob.getY(), mob.getZ(), 64.0D, EntitySelector.NO_SPECTATORS);
        return this.target != null;
    }

    @Override
    public boolean canContinueToUse() {
        return mob.getStage() == MimicEntity.STALKER
                && this.target != null && this.target.isAlive() && !this.target.isSpectator()
                && mob.distanceToSqr(this.target) < 80.0D * 80.0D;
    }

    @Override
    public void start() {
        this.fleeTicks = 0;
    }

    @Override
    public void stop() {
        mob.getNavigation().stop();
        this.target = null;
    }

    @Override
    public void tick() {
        double dist = mob.distanceTo(this.target);

        if (this.fleeTicks > 0) {
            this.fleeTicks--;
            if (mob.getNavigation().isDone()) {
                this.fleeTicks = 0;
            }
            return;
        }

        if (dist < 64.0D && isLookedAt(this.target, mob)) {
            Vec3 spot = findHideSpot();
            if (spot != null) {
                mob.getNavigation().moveTo(spot.x, spot.y, spot.z, 1.2D);
                this.fleeTicks = 100;
            }
            return;
        }

        mob.getLookControl().setLookAt(this.target, 30.0F, 30.0F);
        if (dist > 30.0D) {
            mob.getNavigation().moveTo(this.target, 0.6D);
        } else if (dist < 14.0D) {
            Vec3 away = DefaultRandomPos.getPosAway(mob, 12, 6, this.target.position());
            if (away != null) {
                mob.getNavigation().moveTo(away.x, away.y, away.z, 0.6D);
            }
        } else {
            mob.getNavigation().stop();
            mob.addObserveTicks(1);
            if (mob.getObserveTicks() > OBSERVE_LIMIT) {
                mob.becomeDisguised();
            }
        }
    }

    /** O jogador está olhando na direção do bicho (com linha de visão)? */
    public static boolean isLookedAt(Player player, LivingEntity entity) {
        Vec3 view = player.getViewVector(1.0F).normalize();
        Vec3 diff = new Vec3(entity.getX() - player.getX(),
                entity.getEyeY() - player.getEyeY(),
                entity.getZ() - player.getZ());
        diff = diff.normalize();
        return view.dot(diff) > 0.965D && player.hasLineOfSight(entity);
    }

    private Vec3 findHideSpot() {
        RandomSource random = mob.getRandom();
        Vec3 from = this.target.getEyePosition();
        Vec3 best = null;
        double bestDist = -1.0D;
        for (int i = 0; i < 24; i++) {
            double angle = random.nextDouble() * Math.PI * 2.0D;
            double d = 10.0D + random.nextDouble() * 10.0D;
            BlockPos pos = new BlockPos(mob.getX() + Math.cos(angle) * d,
                    mob.getY() + random.nextInt(5) - 2,
                    mob.getZ() + Math.sin(angle) * d);
            if (mob.getNavigation().createPath(pos, 0) == null) {
                continue;
            }
            Vec3 point = Vec3.atBottomCenterOf(pos);
            Vec3 eye = point.add(0.0D, 1.6D, 0.0D);
            boolean hidden = mob.level.clip(new ClipContext(from, eye, ClipContext.Block.COLLIDER,
                    ClipContext.Fluid.NONE, this.target)).getType() != HitResult.Type.MISS;
            double far = point.distanceToSqr(this.target.position());
            if (hidden) {
                return point;
            }
            if (far > bestDist) {
                bestDist = far;
                best = point;
            }
        }
        return best;
    }
}
