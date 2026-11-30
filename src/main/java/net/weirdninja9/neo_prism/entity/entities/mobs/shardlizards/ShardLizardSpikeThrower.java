package net.weirdninja9.neo_prism.entity.entities.mobs.shardlizards;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.RangedAttackGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.weirdninja9.neo_prism.NeoPrism;
import net.weirdninja9.neo_prism.config.ModConfigHandler;
import net.weirdninja9.neo_prism.entity.entities.origins.AbstractShardLizard;
import net.weirdninja9.neo_prism.entity.entities.origins.IShardLizard;
import net.weirdninja9.neo_prism.entity.entities.projectiles.ShardLizardTailSpike;
import net.weirdninja9.neo_prism.util.EntityUtil;

import javax.annotation.Nullable;

public class ShardLizardSpikeThrower extends AbstractShardLizard implements RangedAttackMob, IShardLizard {
    private static final int THROW_SPIKE_ANIMATION_TICKS = 40;
    private static final int SPIKE_FIRE_TICK = 5;
    private static final int EXTRA_ATTACK_DELAY_TICKS = 20;

    public final AnimationState fireSpikeAnimationState = new AnimationState();
    private boolean spikeFiredThisAttack = false;
    private LivingEntity queuedSpikeTarget = null;

    public ShardLizardSpikeThrower(EntityType<? extends Monster> pEntityType, Level pLevel) {
        super(pEntityType, pLevel);
        xpReward = 15;
        DEATH_ANIM_TICKS = 45;
    }

    public ModConfigHandler.Common.Mob.ShardLizards.SpikeThrower getConfig() {
        return super.getBaseConfig().spikeThrower;
    }

    @Override
    public void onAddedToWorld() {
        super.onAddedToWorld();
        EntityUtil.applyHealthMultiplier(this, getConfig().hpMultiplier.get());
    }

    @Override
    public double getDamageCap() {
        return getConfig().damageCap.get();
    }

    @Override
    public AnimationState[] getAnimationStates() {
        return new AnimationState[] {idleAnimationState, deathAnimationState, attackAnimationState, fireSpikeAnimationState};
    }

    @Override
    public void performRangedAttack(LivingEntity target, float distanceFactor) {
        if (targetIsNull() || isDying()) return;

        if (isAttacking()) {
            queuedSpikeTarget = target;
            return;
        }

        setIsAttacking(true);
        attackAnimTicks = THROW_SPIKE_ANIMATION_TICKS;
        spikeFiredThisAttack = false;
        queuedSpikeTarget = target;
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new RangedAttackGoal(this, 1.0d, THROW_SPIKE_ANIMATION_TICKS + EXTRA_ATTACK_DELAY_TICKS, 16.0f));
        goalSelector.addGoal(2, new WaterAvoidingRandomStrollGoal(this, 1.1D));

        targetSelector.addGoal(0, new NearestAttackableTargetGoal<>(this, Player.class, true, false));
        targetSelector.addGoal(1, new HurtByTargetGoal(this) {
            @Override
            public boolean canAttack(@Nullable LivingEntity potentialTarget, TargetingConditions conditions) {
                if (potentialTarget instanceof IShardLizard) {
                    return false;
                }
                return super.canAttack(potentialTarget, conditions);
            }
        });
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 50f)
                .add(Attributes.ARMOR, 3f)
                .add(Attributes.ARMOR_TOUGHNESS, 1f)
                .add(Attributes.ATTACK_DAMAGE, 5f)
                .add(Attributes.ATTACK_SPEED, 2f)
                .add(Attributes.ATTACK_KNOCKBACK, 0.0f)
                .add(Attributes.FOLLOW_RANGE, 50f)
                .add(Attributes.KNOCKBACK_RESISTANCE, 3f)
                .add(Attributes.MOVEMENT_SPEED, 0.3f);
    }

    @Override
    public boolean advanceAttackAnimation() {
        if (!isAttacking()) return false;

        if (attackAnimTicks > 0) {
            attackAnimTicks--;

            if (!spikeFiredThisAttack && attackAnimTicks <= THROW_SPIKE_ANIMATION_TICKS - SPIKE_FIRE_TICK) {
                if (queuedSpikeTarget != null && queuedSpikeTarget.isAlive()) {
                    Level level = level();
                    Vec3 from = getEyePosition();
                    Vec3 to = queuedSpikeTarget.getEyePosition();
                    Vec3 dir = to.subtract(from).normalize();

                    ShardLizardTailSpike spike = new ShardLizardTailSpike(level, this);
                    spike.setBaseDamage(getConfig().attackMultiplier.get());
                    spike.setVariant(0);
                    spike.setPickup(false);
                    spike.shoot(dir.x, dir.y, dir.z, 2.0f, 1.0f);
                    level.addFreshEntity(spike);
                }
                spikeFiredThisAttack = true;
            }

            if (attackAnimTicks <= 0) {
                queuedSpikeTarget = null;
                spikeFiredThisAttack = false;
                attackAnimTicks = 0;
                setIsAttacking(false);
                return true;
            }
        }
        return false;
    }

    public void setUpAnimationStates() {
        if (isDying()) {
            idleAnimationState.stop();
            fireSpikeAnimationState.stop();
            if (!deathAnimationState.isStarted()) {
                deathAnimationState.start(tickCount);
            }
            return;
        }

        deathAnimationState.stop();

        if (isAttacking()) {
            idleAnimationState.stop();
            if (!fireSpikeAnimationState.isStarted()) {
                fireSpikeAnimationState.start(tickCount);
            }
            return;
        }

        fireSpikeAnimationState.stop();
        attackAnimationState.stop();

        if (getDeltaMovement().horizontalDistanceSqr() > 0.0001d) {
            idleAnimationState.stop();
            return;
        }

        if (!idleAnimationState.isStarted()) {
            idleAnimationState.start(tickCount);
        }
    }

    @Override
    public ResourceLocation getDefaultLootTable() {
        return new ResourceLocation(NeoPrism.MOD_ID, "entities/shard_lizards/spike_thrower");
    }
}