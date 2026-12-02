package net.weirdninja9.neo_prism.entity.entities.origins;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.weirdninja9.neo_prism.init.ModBlocks;

import javax.annotation.Nullable;

public abstract class IAnimatedMiniBoss extends IAnimatedMob {
    public static final int INACTIVE_TICKS = 260;
    public static final int RETURN_TO_SPAWN_TICKS = 1200;
    public static final int RETURN_WARNING_TICKS = 1;
    public final int REDUCED_DAMAGE_TICKS = 100;

    public int inActiveTicks = INACTIVE_TICKS;
    public int returnToSpawnTicks = RETURN_TO_SPAWN_TICKS;
    public int reducedDamageTicks = REDUCED_DAMAGE_TICKS;
    public int hurtCount = 0;
    private boolean sentReturnWarning = false;
    public BlockPos homePos;

    public static final int INACTIVE = 0;
    public static final int ACTIVATING = 1;
    public static final int ACTIVE = 2;

    private static final EntityDataAccessor<Integer> STATE =
            SynchedEntityData.defineId(IAnimatedMiniBoss.class, EntityDataSerializers.INT);

    public final AnimationState activateAnimationState = new AnimationState();
    private int activateAnimTicks = 0;

    /** Override in each Miniboss to return the length (in ticks) of its activate animation **/
    public abstract int getActivateAnimDurationTicks();

    /** Override in each Miniboss (or pull form config) for the wake-up radius **/
    public abstract double getActivationRange();

    @Override
    public boolean fireImmune() {
        return true;
    }

    public IAnimatedMiniBoss(EntityType<? extends Monster> entityType, Level level) {
        super(entityType, level);
        setPersistenceRequired();
    }

    public int getBossState() {
        return entityData.get(STATE);
    }

    public void setBossState(int state) {
        entityData.set(STATE, state);
    }

    public boolean isUnactivated() {
        return getBossState() == INACTIVE;
    }

    public boolean isActivating() {
        return getBossState() == ACTIVATING;
    }

    public boolean isDormant() {
        return getBossState() != ACTIVE;
    }

    public boolean isActive() {
        return getBossState() == ACTIVE;
    }

    public BlockPos getHomePos() {
        return homePos;
    }

    public void setHomePos(BlockPos newHomePos) {
        homePos = newHomePos;
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(STATE, INACTIVE);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        if (homePos != null) {
            tag.putInt("homeX", getHomePos().getX());
            tag.putInt("homeY", getHomePos().getY());
            tag.putInt("homeZ", getHomePos().getZ());
        }
        tag.putInt("state", getBossState());
        super.addAdditionalSaveData(tag);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("homeX")) {
            setHomePos(new BlockPos(tag.getInt("homeX"), tag.getInt("homeY"), tag.getInt("homeZ")));
        }
        setBossState(tag.getInt("state"));
    }

    public int getActivateAnimTicks() {
        return activateAnimTicks;
    }

    @Override
    public void tick() {
        if (isDormant()) {
            getNavigation().stop();
            if (isUnactivated()) {
                setTarget(null);
            }
            setDeltaMovement(0.0d, getDeltaMovement().y, 0.0d);
            yBodyRot = yHeadRot = getYRot();

            if (!level().isClientSide) {
                if (isUnactivated() && tickCount % 5 == 0) {
                    Player trigger = level().getNearestPlayer(
                            getX(), getY(), getZ(), getActivationRange(),
                            entity -> entity instanceof Player p && !p.isCreative() && !p.isSpectator()
                    );
                    if (trigger != null) {
                        setBossState(ACTIVATING);
                        activateAnimTicks = 0;
                        setTarget(trigger);
                    }
                }
            }

            if (isActivating()) {
                activateAnimTicks++;
                if (!level().isClientSide && activateAnimTicks >= getActivateAnimDurationTicks()) {
                    setBossState(ACTIVE);
                }
            }

            super.tick();
            return;
        }
        if (targetIsNotNull()) inActiveTicks = INACTIVE_TICKS;
        if (inActiveTicks > 0) inActiveTicks--;
        if (reducedDamageTicks > 0) reducedDamageTicks--;
        if (!level().isClientSide && homePos != null) {
            double maxLeashDistSqr = 22500.0;
            boolean tooFarFromHome = homePos.distToCenterSqr(position()) >= maxLeashDistSqr;

            if (tooFarFromHome && inActiveTicks <= 0) {
                if (returnToSpawnTicks > 0) {
                    returnToSpawnTicks--;

                    if (returnToSpawnTicks <= RETURN_WARNING_TICKS && !sentReturnWarning) {
                        sentReturnWarning = true;
                        String warningMsg = getDisplayName().getString() + " is preparing to return home!";
                        for (Player player : level().getEntitiesOfClass(Player.class, getBoundingBox().inflate(32.0D))) {
                            sendBasicHotbarMessage(warningMsg, player);
                        }
                    }
                } else {
                    moveToBlockPos(homePos);
                    getNavigation().stop();
                    returnToSpawnTicks = RETURN_TO_SPAWN_TICKS;
                    sentReturnWarning = false;
                }
            } else {
                returnToSpawnTicks = RETURN_TO_SPAWN_TICKS;
                sentReturnWarning = false;
            }
        }
        super.tick();
    }

    public void moveToBlockPos(BlockPos moveToPos) {
        moveTo(moveToPos, getYRot(), getXRot());
    }

    public float damageReduction() {
        return 1.0f;
    }

    @Override
    public double getDamageCap() {
        return 20.0d;
    }

    @Override
    public boolean isPushable() {
        return !isDormant() && super.isPushable();
    }

    @Override
    public void pushEntities() {
        if (!isDormant()) {
            super.pushEntities();
        }
    }

    @Override
    public boolean canBeAffected(MobEffectInstance effectInstance) {
        // Block HARMFUL effects (Poison, Wither, Slowness, Weakness, etc.)
        // Allow BENEFICIAL (Strength, Speed, Regeneration, etc.) and NEUTRAL effects
        return effectInstance.getEffect().getCategory() != MobEffectCategory.HARMFUL;
    }

    @Override
    public void onAddedToWorld() {
        super.onAddedToWorld();
        setPersistenceRequired();
        if (homePos == null) {
            setHomePos(blockPosition());
        }
    }

    @Override
    public boolean shouldDespawnInPeaceful() {
        return false;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (isDormant() && !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return false;

        if (isTargetCheesing(-4, 4)) return false;

        boolean bypassesInvulnerability = source.is(DamageTypeTags.BYPASSES_INVULNERABILITY);
        if ((bypassesInvulnerability || source.is(DamageTypes.MAGIC)) && reducedDamageTicks > 0) amount *= damageReduction();

        boolean hurt = super.hurt(source, amount);
        if (hurt) {
            reducedDamageTicks = REDUCED_DAMAGE_TICKS;
            hurtCount++;
            if (hurtCount >= 2) {
                hurtCount = 0;
                if (!level().isClientSide) {
//                    if (ForgeEventFactory.getMobGriefingEvent(level(), this)) {
                        breakCheeseBlocks();
//                    }
                }
            }
        }
        return hurt;
    }

    @Override
    public void setTarget(@Nullable LivingEntity target) {
        if (target != null && isUnactivated() && !level().isClientSide) {
            setBossState(ACTIVATING);
            activateAnimTicks = 0;
        }
        super.setTarget(target);
    }

    private void breakCheeseBlocks() {
        float inflate = 1.0f;
        AABB aabb = getBoundingBox().inflate(inflate, inflate, inflate);

        for (BlockPos blockPos : BlockPos.betweenClosed(
                Mth.floor(aabb.minX), Mth.floor(getY()), Mth.floor(aabb.minZ),
                Mth.floor(aabb.maxX), Mth.floor(aabb.maxY), Mth.floor(aabb.maxZ))) {
            BlockState blockState = level().getBlockState(blockPos);
            if (!blockState.isAir() && !blockState.is(ModBlocks.ALL.get("dungeon_block").get())) {
                level().destroyBlock(blockPos, false, this);
            }
        }
    }
}