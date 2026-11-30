package net.weirdninja9.neo_prism.entity.entities.mobs.shardlizards;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.weirdninja9.neo_prism.NeoPrism;
import net.weirdninja9.neo_prism.config.ModConfigHandler;
import net.weirdninja9.neo_prism.entity.ai.shard_lizards.goals.mobs.thrasher.SLThrasherAttackGoal;
import net.weirdninja9.neo_prism.entity.entities.origins.AbstractShardLizard;
import net.weirdninja9.neo_prism.entity.entities.origins.IShardLizard;
import net.weirdninja9.neo_prism.util.EntityUtil;

import javax.annotation.Nullable;

public class ShardLizardThrasher extends AbstractShardLizard {
    public static final int ATTACK_SPIN = 0;
    public static final int ATTACK_SLAM = 1;
    public static final int ATTACK_COMBO = 2;
    private int idleDelayTicks = 0;

    public final AnimationState spinAnimationState = new AnimationState();
    public final AnimationState slamAnimationState = new AnimationState();
    public final AnimationState comboAnimationState = new AnimationState();

    public ShardLizardThrasher(EntityType<? extends Monster> entityType, Level level) {
        super(entityType, level);
        xpReward = 30;
        DEATH_ANIM_TICKS = 124;
    }

    public ModConfigHandler.Common.Mob.ShardLizards.Thrasher getConfig() {
        return ModConfigHandler.COMMON.mobs.shardLizards.thrasher;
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
    public void setIsAttacking(boolean isAttacking) {
        boolean wasAttacking = entityData.get(IS_ATTACKING);
        if (wasAttacking != isAttacking) {
            entityData.set(IS_ATTACKING, isAttacking);
        }
        attackAnimTicks = 0;
    }

    @Override
    public AnimationState[] getAnimationStates() {
        return new AnimationState[] {idleAnimationState, deathAnimationState, attackAnimationState, spinAnimationState,
                slamAnimationState, comboAnimationState};
    }

    public int chooseRandomAttackType() {
        boolean canUseCombo = (getHealth() / getMaxHealth()) <= 0.5f;
        return canUseCombo ? getRandom().nextInt(3) : getRandom().nextInt(2);
    }

    public void startAttack(int attackType) {
        setAttackType(attackType);
        attackAnimTicks = 0;
        setIsAttacking(true);
    }

    @Override
    public float getAttackAnimDurationTicks() {
        return switch (getAttackType()) {
            case ATTACK_SPIN -> 80.0f;
            case ATTACK_SLAM -> 70.0f;
            case ATTACK_COMBO -> 175.0f;
            default -> 0.0f;
        };
    }

    public void setAttackType(int attackType) {
        entityData.set(ATTACK_TYPE, Mth.clamp(attackType, ATTACK_SPIN, ATTACK_COMBO));
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new SLThrasherAttackGoal(this));
        goalSelector.addGoal(2, new WaterAvoidingRandomStrollGoal(this, 1.1D));
        goalSelector.addGoal(3, new RandomLookAroundGoal(this));

        targetSelector.addGoal(0, new NearestAttackableTargetGoal<>(this, Player.class, 25, true, false, livingEntity -> true));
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
                .add(Attributes.MAX_HEALTH, 70f)
                .add(Attributes.ARMOR, 10f)
                .add(Attributes.ARMOR_TOUGHNESS, 5f)
                .add(Attributes.ATTACK_DAMAGE, 7f)
                .add(Attributes.ATTACK_SPEED, 1f)
                .add(Attributes.ATTACK_KNOCKBACK, 0.0f)
                .add(Attributes.FOLLOW_RANGE, 50f)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0f)
                .add(Attributes.MOVEMENT_SPEED, 0.25f);
    }

    public void setUpAnimationStates() {
        if (isDying()) {
            idleAnimationState.stop();
            spinAnimationState.stop();
            slamAnimationState.stop();
            comboAnimationState.stop();
            if (!deathAnimationState.isStarted()) {
                deathAnimationState.start(tickCount);
            }
            return;
        }

        deathAnimationState.stop();

        if (isAttacking()) {
            idleDelayTicks = 6;
            idleAnimationState.stop();

            switch (getAttackType()) {
                case ATTACK_SLAM:
                    spinAnimationState.stop();
                    comboAnimationState.stop();
                    if (!slamAnimationState.isStarted()) {
                        slamAnimationState.start(tickCount);
                    }
                    break;
                case ATTACK_COMBO:
                    spinAnimationState.stop();
                    slamAnimationState.stop();
                    if (!comboAnimationState.isStarted()) {
                        comboAnimationState.start(tickCount);
                    }
                    break;
                case ATTACK_SPIN:
                default:
                    slamAnimationState.stop();
                    comboAnimationState.stop();
                    if (!spinAnimationState.isStarted()) {
                        spinAnimationState.start(tickCount);
                    }
                    break;
            }
            return;
        }

        spinAnimationState.stop();
        slamAnimationState.stop();
        comboAnimationState.stop();
        attackAnimationState.stop();

        if (getDeltaMovement().horizontalDistanceSqr() > 0.0001d) {
            idleDelayTicks = 4;
            idleAnimationState.stop();
            return;
        }

        if (idleDelayTicks > 0) {
            idleDelayTicks--;
            return;
        }

        if (!idleAnimationState.isStarted()) {
            idleAnimationState.start(tickCount);
        }
    }

    @Override
    public ResourceLocation getDefaultLootTable() {
        return new ResourceLocation(NeoPrism.MOD_ID, "entities/shard_lizards/thrasher");
    }
}