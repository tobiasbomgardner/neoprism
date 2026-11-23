package net.tobias.neo_prism.entity.entities.mobs.shardlizards;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.tobias.neo_prism.NeoPrism;
import net.tobias.neo_prism.config.ModConfigHandler;
import net.tobias.neo_prism.entity.ai.shard_lizards.goals.ShardLizardThrasherAttackGoal;
import net.tobias.neo_prism.entity.entities.origins.AbstractShardLizard;
import net.tobias.neo_prism.entity.entities.origins.IShardLizard;
import net.tobias.neo_prism.util.EntityUtil;

public class ShardLizardThrasher extends AbstractShardLizard implements IShardLizard {
    private static final EntityDataAccessor<Integer> ATTACK_TYPE =
            SynchedEntityData.defineId(ShardLizardThrasher.class, EntityDataSerializers.INT);
    public static final int ATTACK_SPIN = 0;
    public static final int ATTACK_SLAM = 1;
    public static final int ATTACK_COMBO = 2;

    public final AnimationState spinAnimationState = new AnimationState();
    public final AnimationState slamAnimationState = new AnimationState();
    public final AnimationState comboAnimationState = new AnimationState();
    private boolean attackDamageApplied = false;
    private float lastComboDamageTicksReached = -1.0f;

    public ShardLizardThrasher(EntityType<? extends Monster> entityType, Level level) {
        super(entityType, level);
        xpReward = 30;
        DEATH_ANIM_TICKS = 124;
    }

    @Override
    public void onAddedToWorld() {
        super.onAddedToWorld();
        EntityUtil.applyHealthMultiplier(this, ModConfigHandler.COMMON.mobs.shardLizards.thrasher.hpMultiplier.get());
    }

    @Override
    public AnimationState[] getAnimationStates() {
        return new AnimationState[] {idleAnimationState, deathAnimationState, attackAnimationState, spinAnimationState,
                slamAnimationState, comboAnimationState};
    }

    public void setIsAttacking(boolean isAttacking) {
        boolean wasAttacking = entityData.get(IS_ATTACKING);
        if (wasAttacking != isAttacking) {
            entityData.set(IS_ATTACKING, isAttacking);
        }
        attackAnimTicks = 0;
        attackDamageApplied = false;
        lastComboDamageTicksReached = -1.0f;
    }

    public void startAttackAnimation() {
        float requiredHealthPercent = getHealth() / getMaxHealth();
        boolean canUseCombo = requiredHealthPercent <= 0.5f;

        if (canUseCombo) {
            setAttackType(getRandom().nextInt(3));
        } else {
            setAttackType(getRandom().nextInt(2));
        }
        attackAnimTicks = 0;
        attackDamageApplied = false;
        lastComboDamageTicksReached = -1.0f;
        setIsAttacking(true);
    }

    public boolean hasAttackDamageApplied() {
        return attackDamageApplied;
    }

    public void setAttackDamageApplied(boolean attackDamageApplied) {
        this.attackDamageApplied = attackDamageApplied;
    }

    public float getLastComboDamageTicksReached() {
        return lastComboDamageTicksReached;
    }

    public void setLastComboDamageTicksReached(float lastComboDamageTicksReached) {
        this.lastComboDamageTicksReached = lastComboDamageTicksReached;
    }

    public float[] getAttackDamageTick() {
        return switch (getAttackType()) {
            case ATTACK_SPIN -> new float[] {64.0f};
            case ATTACK_SLAM -> new float[] {32.5f};
            case ATTACK_COMBO -> new float[] {
                    66.0f, 76.0f, 86.0f, 96.0f, 105.0f, 115.0f, 124.0f, 125.0f, 132.0f,
                    133.0f, 139.0f, 140.0f, 148.0f, 149.0f, 155.0f, 156.0f, 172.0f
            };
            default -> new float[] {};
        };
    }

    public float getAttackAnimationDurationTicks() {
        return switch (getAttackType()) {
            case ATTACK_SPIN -> 80.0f;
            case ATTACK_SLAM -> 70.0f;
            case ATTACK_COMBO -> 175.0f;
            default -> 0.0f;
        };
    }

    public float[] getCurrentAttackDamage() {
        return switch (getAttackType()) {
            case ATTACK_SPIN -> new float[] {5.0f};
            case ATTACK_SLAM -> new float[] {10.0f};
            case ATTACK_COMBO -> new float[] {
                    5.0f, 5.0f, 5.0f, 5.0f, 5.0f, 7.0f, 7.5f, 7.5f, 7.5f, 7.5f, 7.5f, 7.5f, 7.5f, 7.5f, 7.5f, 7.5f, 10.0f
            };
            default -> new float[] {};
        };
    }

    public int getAttackType() {
        return entityData.get(ATTACK_TYPE);
    }

    public void setAttackType(int attackType) {
        entityData.set(ATTACK_TYPE, Mth.clamp(attackType, ATTACK_SPIN, ATTACK_COMBO));
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(ATTACK_TYPE, ATTACK_SPIN);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("AttackType", getAttackType());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        setAttackType(tag.getInt("AttackType"));
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new ShardLizardThrasherAttackGoal(this, 1.5f, true));
        goalSelector.addGoal(2, new WaterAvoidingRandomStrollGoal(this, 1.1D));
        goalSelector.addGoal(3, new RandomLookAroundGoal(this));

        targetSelector.addGoal(0, new NearestAttackableTargetGoal<>(this, Player.class, true, false));
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createLivingAttributes()
                .add(Attributes.MAX_HEALTH, 100f)
                .add(Attributes.ARMOR, 20f)
                .add(Attributes.ARMOR_TOUGHNESS, 10f)
                .add(Attributes.ATTACK_DAMAGE, 7f)
                .add(Attributes.ATTACK_SPEED, 1f)
                .add(Attributes.ATTACK_KNOCKBACK, 0.0f)
                .add(Attributes.FOLLOW_RANGE, 50f)
                .add(Attributes.JUMP_STRENGTH, 3f)
                .add(Attributes.KNOCKBACK_RESISTANCE, 5f)
                .add(Attributes.MOVEMENT_SPEED, 0.1f);
    }

    @Override
    public void tick() {
        super.tick();
        if (isDying()) return;

        if (level().isClientSide) setUpAnimationStates();

        if (isAttacking()) advanceAttackAnimation();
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
            idleAnimationState.stop();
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