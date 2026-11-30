package net.weirdninja9.neo_prism.entity.entities.mobs.shardlizards;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.weirdninja9.neo_prism.NeoPrism;
import net.weirdninja9.neo_prism.config.ModConfigHandler;
import net.weirdninja9.neo_prism.entity.ai.shard_lizards.goals.mobs.charger.SLChargerAttackGoal;
import net.weirdninja9.neo_prism.entity.entities.origins.AbstractShardLizard;
import net.weirdninja9.neo_prism.entity.entities.origins.IShardLizard;
import net.weirdninja9.neo_prism.util.EntityUtil;

import javax.annotation.Nullable;

public class ShardLizardCharger extends AbstractShardLizard implements IShardLizard {
    public static final int ATTACK_BITE = 0;
    public static final int ATTACK_DASH = 1;
    public final AnimationState biteAnimationState = new AnimationState();
    private int dashCooldown = 0;

    public ShardLizardCharger(EntityType<? extends Monster> entityType, Level level) {
        super(entityType, level);
        xpReward = 15;
        DEATH_ANIM_TICKS = 25;
    }

    public ModConfigHandler.Common.Mob.ShardLizards.Charger getConfig() {
        return super.getBaseConfig().charger;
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
        return new AnimationState[] {idleAnimationState, deathAnimationState, attackAnimationState, biteAnimationState};
    }

    @Override
    public float getAttackAnimDurationTicks() {
        return getAttackType() == ATTACK_BITE ? 35.0f : 25.0f;
    }

    @Override
    public void setAttackType(int attackType, int min, int max) {
        entityData.set(ATTACK_TYPE, Mth.clamp(attackType, ATTACK_BITE, ATTACK_DASH));
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new SLChargerAttackGoal(this));
        goalSelector.addGoal(2, new WaterAvoidingRandomStrollGoal(this, 1.1D));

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
        return Monster.createLivingAttributes()
                .add(Attributes.MAX_HEALTH, 50f)
                .add(Attributes.ARMOR, 6f)
                .add(Attributes.ARMOR_TOUGHNESS, 2.5f)
                .add(Attributes.ATTACK_DAMAGE, 7f)
                .add(Attributes.ATTACK_SPEED, 2f)
                .add(Attributes.ATTACK_KNOCKBACK, 0.0f)
                .add(Attributes.FOLLOW_RANGE, 70f)
                .add(Attributes.KNOCKBACK_RESISTANCE, 2f)
                .add(Attributes.MOVEMENT_SPEED, 0.3f);
    }

    @Override
    public void setUpAnimationStates() {
        if (isDying()) {
            idleAnimationState.stop();
            biteAnimationState.stop();
            if (!deathAnimationState.isStarted()) {
                deathAnimationState.start(tickCount);
            }
            return;
        }

        deathAnimationState.stop();

        if (isAttacking() && getAttackType() == ATTACK_BITE) {
            idleAnimationState.stop();
            if (!biteAnimationState.isStarted()) {
                biteAnimationState.start(tickCount);
            }
            return;
        }

        biteAnimationState.stop();

        if (getDeltaMovement().horizontalDistanceSqr() > 0.0001D) {
            idleAnimationState.stop();
            return;
        }

        if (!idleAnimationState.isStarted()) {
            idleAnimationState.start(tickCount);
        }
    }

    @Override
    public int getAttackType() {
        return entityData.get(ATTACK_TYPE);
    }

    public boolean isDashing() {
        return isAttacking() && getAttackType() == ATTACK_DASH;
    }

    public void tick() {
        super.tick();
        if (dashCooldown > 0) --dashCooldown;
    }

    public void startAttack(int attackType) {
        setAttackType(attackType, 0, 0);
        attackAnimTicks = 0;
        setIsAttacking(true);
    }

    public void stopDash(int cooldownTicks) {
        dashCooldown = Math.max(0, cooldownTicks);
        setIsAttacking(false);
        setDeltaMovement(0.0D, getDeltaMovement().y, 0.0D);
        hurtMarked = true;
    }

    public int getDashCooldown() {
        return dashCooldown;
    }

    @Override
    public ResourceLocation getDefaultLootTable() {
        return new ResourceLocation(NeoPrism.MOD_ID, "entities/shard_lizards/charger");
    }
}