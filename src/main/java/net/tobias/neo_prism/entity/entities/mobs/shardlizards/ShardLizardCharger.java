package net.tobias.neo_prism.entity.entities.mobs.shardlizards;

import net.minecraft.resources.ResourceLocation;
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
import net.minecraft.world.phys.Vec3;
import net.tobias.neo_prism.NeoPrism;
import net.tobias.neo_prism.config.ModConfigHandler;
import net.tobias.neo_prism.entity.ai.shard_lizards.goals.ShardLizardChargerAttackGoal;
import net.tobias.neo_prism.entity.entities.origins.AbstractShardLizard;
import net.tobias.neo_prism.entity.entities.origins.IAnimatedMonster;
import net.tobias.neo_prism.entity.entities.origins.IShardLizard;
import net.tobias.neo_prism.util.EntityUtil;

public class ShardLizardCharger extends AbstractShardLizard implements IShardLizard {
    private int dashCooldown = 0;
    private int dashTicks = 0;
    private boolean isDashing = false;

    public ShardLizardCharger(EntityType<? extends Monster> entityType, Level level) {
        super(entityType, level);
        xpReward = 15;
        DEATH_ANIM_TICKS = 25;
    }

    @Override
    public void onAddedToWorld() {
        super.onAddedToWorld();
        EntityUtil.applyHealthMultiplier(this, ModConfigHandler.COMMON.mobs.shardLizards.charger.hpMultiplier.get());
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new ShardLizardChargerAttackGoal(this, 1.5f, true));
        goalSelector.addGoal(2, new WaterAvoidingRandomStrollGoal(this, 1.1D));
        goalSelector.addGoal(3, new RandomLookAroundGoal(this));

        targetSelector.addGoal(0, new NearestAttackableTargetGoal<>(this, Player.class, 25, true, false, livingEntity -> true));
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createLivingAttributes()
                .add(Attributes.MAX_HEALTH, 60f)
                .add(Attributes.ARMOR, 6f)
                .add(Attributes.ARMOR_TOUGHNESS, 2.5f)
                .add(Attributes.ATTACK_DAMAGE, 7f)
                .add(Attributes.ATTACK_SPEED, 2f)
                .add(Attributes.ATTACK_KNOCKBACK, 0.0f)
                .add(Attributes.FOLLOW_RANGE, 70f)
                .add(Attributes.JUMP_STRENGTH, 3f)
                .add(Attributes.KNOCKBACK_RESISTANCE, 2f)
                .add(Attributes.MOVEMENT_SPEED, 0.3f);
    }

    public void setUpAnimationStates() {
        if (isDying()) {
            idleAnimationState.stop();
            if (!deathAnimationState.isStarted()) {
                deathAnimationState.start(tickCount);
            }
            return;
        }

        deathAnimationState.stop();

        if (isAttacking()) {
            idleAnimationState.stop();
            if (!attackAnimationState.isStarted()) {
                attackAnimationState.start(tickCount);
            }
            return;
        }

        attackAnimationState.stop();

        if (getDeltaMovement().horizontalDistanceSqr() > 0.0001D) {
            idleAnimationState.stop();
            return;
        }

        if (!idleAnimationState.isStarted()) {
            idleAnimationState.start(tickCount);
        }
    }

    public void tick() {
        super.tick();

        if (dashCooldown > 0) {
            --dashCooldown;
        }

        if (isDashing) {
            ++dashTicks;
        } else {
            dashTicks = 0;
        }

        if (level().isClientSide) {
            setUpAnimationStates();
        }
    }

    public boolean isDashing() {
        return isDashing;
    }

    public void startDash(Vec3 direction) {
        isDashing = true;
        dashTicks = 0;
        setDeltaMovement(direction.normalize().scale(2.6D));
        setIsAttacking(true);
    }

    public void cancelDash() {
        isDashing = false;
        dashTicks = 0;
        this.dashCooldown = 40;
        setIsAttacking(false);
        setDeltaMovement(0.0D, 0.0D, 0.0D);
    }

    public int getDashCooldown() {
        return dashCooldown;
    }

    public void setDashCooldown(int dashCooldown) {
        this.dashCooldown = Math.max(0, dashCooldown);
    }

    @Override
    public ResourceLocation getDefaultLootTable() {
        return new ResourceLocation(NeoPrism.MOD_ID, "entities/shard_lizards/charger");
    }
}