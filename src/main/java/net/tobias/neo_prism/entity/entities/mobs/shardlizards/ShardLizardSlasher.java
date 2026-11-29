package net.tobias.neo_prism.entity.entities.mobs.shardlizards;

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
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.tobias.neo_prism.NeoPrism;
import net.tobias.neo_prism.config.ModConfigHandler;
import net.tobias.neo_prism.effects.ModEffects;
import net.tobias.neo_prism.entity.ai.shard_lizards.goals.mobs.slasher.SLSlasherAttackGoal;
import net.tobias.neo_prism.entity.entities.origins.AbstractShardLizard;
import net.tobias.neo_prism.util.EntityUtil;

public class ShardLizardSlasher extends AbstractShardLizard {
    public static final int ATTACK_RIGHT_SLASH = 0;
    public static final int ATTACK_LEFT_SLASH = 1;
    public static final int ATTACK_SLAM_SLASH = 2;
    public static final int ATTACK_COMBO = 3;

    public final AnimationState rightSlashAnimationState = new AnimationState();
    public final AnimationState leftSlashAnimationState = new AnimationState();
    public final AnimationState slamSlashAnimationState = new AnimationState();
    public final AnimationState comboAnimationState = new AnimationState();

    public ShardLizardSlasher(EntityType<? extends Monster> entityType, Level level) {
        super(entityType, level);
        xpReward = 20;
        DEATH_ANIM_TICKS = 35;
    }

    public ModConfigHandler.Common.Mob.ShardLizards.Slasher getConfig() {
        return ModConfigHandler.COMMON.mobs.shardLizards.slasher;
    }

    @Override
    public void onAddedToWorld() {
        super.onAddedToWorld();
        EntityUtil.applyHealthMultiplier(this, getConfig().hpMultiplier.get());
    }

    @Override
    public AnimationState[] getAnimationStates() {
        return new AnimationState[] {idleAnimationState, deathAnimationState, attackAnimationState, rightSlashAnimationState,
                leftSlashAnimationState, slamSlashAnimationState, comboAnimationState};
    }

    public int chooseRandomAttackType() {
        boolean canUseCombo = (isTargetAlive() && target().hasEffect(ModEffects.PARALYSIS.get()));
        return canUseCombo ? getRandom().nextInt(4) : getRandom().nextInt(3);
    }

    public void startAttack(int attackType) {
        setAttackType(attackType);
        attackAnimTicks = 0;
        setIsAttacking(true);
    }

    public void setIsAttacking(boolean isAttacking) {
        if (entityData.get(IS_ATTACKING) != isAttacking) {
            entityData.set(IS_ATTACKING, isAttacking);
        }
        attackAnimTicks = 0;
    }

    public void startAttackAnimation() {
        LivingEntity target = getTarget();
        boolean isTargetParalyzed = target != null && target.hasEffect(ModEffects.PARALYSIS.get());
        if (isTargetParalyzed) {
            setAttackType(getRandom().nextInt(4));
        } else {
            setAttackType(getRandom().nextInt(3));
        }
        attackAnimTicks = 0;
        setIsAttacking(true);
    }

    public void tryForcedComboOnParalyzedTarget() {
        LivingEntity target = getTarget();
        if (!isAttacking() || target == null) return;
        if (getAttackType() == ATTACK_COMBO) return;
        if (!target.hasEffect(ModEffects.PARALYSIS.get())) return;

        setAttackType(ATTACK_COMBO);
        attackAnimTicks = 0;
    }

    public float[] getAttackDamageTick() {
        if (getAttackType() == ATTACK_LEFT_SLASH || getAttackType() == ATTACK_RIGHT_SLASH || getAttackType() == ATTACK_SLAM_SLASH) {
            return new float[] {20.0f};
        } else {
            return new float[] {15.0f, 35.0f, 53.4f};
        }
    }

    public float getAttackAnimDurationTicks() {
        if (getAttackType() == ATTACK_LEFT_SLASH || getAttackType() == ATTACK_RIGHT_SLASH || getAttackType() == ATTACK_SLAM_SLASH) {
            return 45.0f;
        } else {
            return 61.666f;
        }
    }

    public float[] getCurrentAttackDamage() {
        return switch (getAttackType()) {
            case ATTACK_SLAM_SLASH -> new float[] {7.0f};
            case ATTACK_LEFT_SLASH, ATTACK_RIGHT_SLASH -> new float[] {5.0f};
            case ATTACK_COMBO -> new float[] {5.0f, 5.0f, 7.0f};
            default -> new float[] {0.0f};
        };
    }

    public void setAttackType(int attackType) {
        entityData.set(ATTACK_TYPE, Mth.clamp(attackType, ATTACK_RIGHT_SLASH, ATTACK_COMBO));
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new SLSlasherAttackGoal(this));
        goalSelector.addGoal(2, new WaterAvoidingRandomStrollGoal(this, 1.1D));
        goalSelector.addGoal(3, new RandomLookAroundGoal(this));

        targetSelector.addGoal(0, new NearestAttackableTargetGoal<>(this, Player.class, true, false));
        targetSelector.addGoal(1, new HurtByTargetGoal(this, LivingEntity.class));
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 50f)
                .add(Attributes.ARMOR, 5f)
                .add(Attributes.ARMOR_TOUGHNESS, 2f)
                .add(Attributes.ATTACK_DAMAGE, 5f)
                .add(Attributes.ATTACK_SPEED, 2f)
                .add(Attributes.ATTACK_KNOCKBACK, 0.0f)
                .add(Attributes.FOLLOW_RANGE, 50f)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0f)
                .add(Attributes.MOVEMENT_SPEED, 0.3f);
    }

    public void setUpAnimationStates() {
        if (isDying()) {
            idleAnimationState.stop();
            rightSlashAnimationState.stop();
            leftSlashAnimationState.stop();
            slamSlashAnimationState.stop();
            comboAnimationState.stop();
            if (!deathAnimationState.isStarted()) {
                deathAnimationState.start(tickCount);
            }
            return;
        }

        deathAnimationState.stop();

        if (isAttacking()) {
            idleAnimationState.stop();

            switch (getAttackType()) {
                case ATTACK_LEFT_SLASH:
                    rightSlashAnimationState.stop();
                    slamSlashAnimationState.stop();
                    comboAnimationState.stop();
                    if (!leftSlashAnimationState.isStarted()) {
                        leftSlashAnimationState.start(tickCount);
                    }
                    break;
                case ATTACK_SLAM_SLASH:
                    rightSlashAnimationState.stop();
                    leftSlashAnimationState.stop();
                    comboAnimationState.stop();
                    if (!slamSlashAnimationState.isStarted()) {
                        slamSlashAnimationState.start(tickCount);
                    }
                    break;
                case ATTACK_COMBO:
                    rightSlashAnimationState.stop();
                    leftSlashAnimationState.stop();
                    slamSlashAnimationState.stop();
                    if (!comboAnimationState.isStarted()) {
                        comboAnimationState.start(tickCount);
                    }
                    break;
                case ATTACK_RIGHT_SLASH:
                default:
                    leftSlashAnimationState.stop();
                    slamSlashAnimationState.stop();
                    comboAnimationState.stop();
                    if (!rightSlashAnimationState.isStarted()) {
                        rightSlashAnimationState.start(tickCount);
                    }
                    break;
            }
            return;
        }

        rightSlashAnimationState.stop();
        leftSlashAnimationState.stop();
        slamSlashAnimationState.stop();
        comboAnimationState.stop();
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
        return new ResourceLocation(NeoPrism.MOD_ID, "entities/shard_lizards/slasher");
    }
}