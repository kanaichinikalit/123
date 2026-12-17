package com.szc.mobs.entity;

import com.mojang.math.Vector3f;
import com.szc.mobs.entity.goal.DisguisedFollowGoal;
import com.szc.mobs.entity.goal.StalkGoal;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.OpenDoorGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import software.bernie.geckolib3.core.IAnimatable;
import software.bernie.geckolib3.core.PlayState;
import software.bernie.geckolib3.core.builder.AnimationBuilder;
import software.bernie.geckolib3.core.builder.ILoopType;
import software.bernie.geckolib3.core.controller.AnimationController;
import software.bernie.geckolib3.core.event.predicate.AnimationEvent;
import software.bernie.geckolib3.core.manager.AnimationData;
import software.bernie.geckolib3.core.manager.AnimationFactory;
import software.bernie.geckolib3.util.GeckoLibUtil;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Imitador: bicho que copia a skin dos jogadores, em 4 estágios.
 * 1 = stalker, 2 = disfarçado, 3 = revelando a forma verdadeira, 4 = caçando.
 */
public class MimicEntity extends Monster implements IAnimatable {
    public static final int STALKER = 1;
    public static final int DISGUISED = 2;
    public static final int REVEALING = 3;
    public static final int HUNTING = 4;

    /** Duração total da revelação (ticks) e quanto dela é só a "pose" com as mãos no peito. */
    public static final int REVEAL_TOTAL = 70;
    public static final int REVEAL_POSE = 30;

    private static final EntityDataAccessor<Integer> DATA_STAGE =
            SynchedEntityData.defineId(MimicEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Optional<UUID>> DATA_SKIN =
            SynchedEntityData.defineId(MimicEntity.class, EntityDataSerializers.OPTIONAL_UUID);
    private static final EntityDataAccessor<Integer> DATA_REVEAL =
            SynchedEntityData.defineId(MimicEntity.class, EntityDataSerializers.INT);

    private final AnimationFactory factory = GeckoLibUtil.createFactory(this);
    private int observeTicks;
    private Player revealTarget;

    public MimicEntity(EntityType<? extends MimicEntity> type, Level level) {
        super(type, level);
        this.xpReward = 30;
        if (this.getNavigation() instanceof GroundPathNavigation nav) {
            nav.setCanOpenDoors(true);
        }
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 60.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.3D)
                .add(Attributes.ATTACK_DAMAGE, 9.0D)
                .add(Attributes.FOLLOW_RANGE, 64.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.6D);
    }

    @Override
    protected void registerGoals() {
        final MimicEntity self = this;
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new OpenDoorGoal(this, false));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.25D, true) {
            @Override
            public boolean canUse() {
                return self.getStage() == HUNTING && super.canUse();
            }

            @Override
            public boolean canContinueToUse() {
                return self.getStage() == HUNTING && super.canContinueToUse();
            }
        });
        this.goalSelector.addGoal(3, new StalkGoal(this));
        this.goalSelector.addGoal(3, new DisguisedFollowGoal(this));
        this.targetSelector.addGoal(1, new NearestAttackableTargetGoal<Player>(this, Player.class, true) {
            @Override
            public boolean canUse() {
                return self.getStage() == HUNTING && super.canUse();
            }

            @Override
            public boolean canContinueToUse() {
                return self.getStage() == HUNTING && super.canContinueToUse();
            }
        });
    }

    // ---------- dados sincronizados ----------

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(DATA_STAGE, STALKER);
        this.entityData.define(DATA_SKIN, Optional.empty());
        this.entityData.define(DATA_REVEAL, 0);
    }

    public int getStage() {
        return this.entityData.get(DATA_STAGE);
    }

    public void setStage(int stage) {
        this.entityData.set(DATA_STAGE, stage);
    }

    public UUID getSkinUuid() {
        return this.entityData.get(DATA_SKIN).orElse(null);
    }

    public void setSkinUuid(UUID uuid) {
        this.entityData.set(DATA_SKIN, Optional.ofNullable(uuid));
    }

    public int getRevealTicks() {
        return this.entityData.get(DATA_REVEAL);
    }

    public void setRevealTicks(int ticks) {
        this.entityData.set(DATA_REVEAL, ticks);
    }

    /** Já mostra o corpo verdadeiro (modelo GeckoLib)? */
    public boolean showTrueForm() {
        int stage = getStage();
        return stage == HUNTING || (stage == REVEALING && getRevealTicks() <= REVEAL_TOTAL - REVEAL_POSE);
    }

    public int getObserveTicks() {
        return this.observeTicks;
    }

    public void addObserveTicks(int amount) {
        this.observeTicks += amount;
    }

    // ---------- estágios ----------

    /** Estágio 1 -> 2: passa a andar com a skin de um jogador e ficar perto deles. */
    public void becomeDisguised() {
        List<? extends Player> players = this.level.players();
        if (!players.isEmpty()) {
            Player pick = players.get(this.random.nextInt(players.size()));
            setSkinUuid(pick.getUUID());
        }
        setStage(DISGUISED);
        this.getNavigation().stop();
    }

    /** Estágio 3: foi atacado, mostra a forma verdadeira. */
    private void startReveal(Player attacker) {
        this.revealTarget = attacker;
        setStage(REVEALING);
        setRevealTicks(REVEAL_TOTAL);
        this.getNavigation().stop();
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        int stage = getStage();
        if (stage == REVEALING) {
            return source.isBypassInvul() && super.hurt(source, amount);
        }
        if ((stage == STALKER || stage == DISGUISED) && source.getEntity() instanceof Player player) {
            if (!this.level.isClientSide) {
                startReveal(player);
            }
            return false;
        }
        return super.hurt(source, amount);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level.isClientSide) {
            return;
        }
        if (getSkinUuid() == null && this.tickCount % 20 == 0) {
            Player nearest = this.level.getNearestPlayer(this, 128.0D);
            if (nearest != null) {
                setSkinUuid(nearest.getUUID());
            }
        }
        if (getStage() == REVEALING) {
            tickReveal();
        }
    }

    private void tickReveal() {
        int ticks = getRevealTicks() - 1;
        setRevealTicks(ticks);
        this.getNavigation().stop();
        this.setDeltaMovement(0.0D, Math.min(this.getDeltaMovement().y, 0.0D), 0.0D);
        if (this.revealTarget != null && this.revealTarget.isAlive()) {
            this.getLookControl().setLookAt(this.revealTarget, 30.0F, 30.0F);
        }

        if (ticks == REVEAL_TOTAL - REVEAL_POSE) {
            this.level.playSound(null, this.getX(), this.getY(), this.getZ(),
                    SoundEvents.RAVAGER_ROAR, SoundSource.HOSTILE, 1.6F, 0.6F);
            if (this.level instanceof ServerLevel server) {
                server.sendParticles(new DustParticleOptions(new Vector3f(0.7F, 0.02F, 0.02F), 1.6F),
                        this.getX(), this.getY() + 1.2D, this.getZ(), 60, 0.35D, 0.6D, 0.35D, 0.02D);
            }
        }

        if (ticks <= 0) {
            setStage(HUNTING);
            Player target = this.revealTarget != null && this.revealTarget.isAlive()
                    ? this.revealTarget
                    : this.level.getNearestPlayer(this, 64.0D);
            if (target != null) {
                this.setTarget(target);
            }
        }
    }

    // ---------- salvar / carregar ----------

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("Stage", getStage());
        UUID skin = getSkinUuid();
        if (skin != null) {
            tag.putUUID("Skin", skin);
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        int stage = tag.getInt("Stage");
        if (stage < STALKER || stage > HUNTING) {
            stage = STALKER;
        }
        if (stage == REVEALING) {
            stage = HUNTING;
        }
        setStage(stage);
        if (tag.hasUUID("Skin")) {
            setSkinUuid(tag.getUUID("Skin"));
        }
    }

    // ---------- comportamento geral ----------

    @Override
    protected boolean shouldDespawnInPeaceful() {
        return false;
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return false;
    }

    // ---------- animação (forma verdadeira) ----------

    private <E extends IAnimatable> PlayState predicate(AnimationEvent<E> event) {
        AnimationBuilder builder = new AnimationBuilder();
        if (getStage() == REVEALING) {
            builder.addAnimation("animation.mimic.reveal", ILoopType.EDefaultLoopTypes.HOLD_ON_LAST_FRAME);
        } else if (this.swinging) {
            builder.addAnimation("animation.mimic.attack", ILoopType.EDefaultLoopTypes.LOOP);
        } else if (event.isMoving()) {
            builder.addAnimation("animation.mimic.walk", ILoopType.EDefaultLoopTypes.LOOP);
        } else {
            builder.addAnimation("animation.mimic.idle", ILoopType.EDefaultLoopTypes.LOOP);
        }
        event.getController().setAnimation(builder);
        return PlayState.CONTINUE;
    }

    @Override
    public void registerControllers(AnimationData data) {
        data.addAnimationController(new AnimationController<>(this, "controller", 4, this::predicate));
    }

    @Override
    public AnimationFactory getFactory() {
        return this.factory;
    }
}
