package net.weirdninja9.neo_prism.entity.entities.mobs.miniboss;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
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
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.weirdninja9.neo_prism.NeoPrism;
import net.weirdninja9.neo_prism.config.ModConfigHandler;
import net.weirdninja9.neo_prism.entity.ai.shard_lizards.goals.miniboss.SLCommanderAttackGoal;
import net.weirdninja9.neo_prism.entity.entities.origins.IAnimatedMiniBoss;
import net.weirdninja9.neo_prism.entity.entities.origins.IShardLizard;
import net.weirdninja9.neo_prism.util.EntityUtil;

import javax.annotation.Nullable;

public class ShardLizardCommander extends IAnimatedMiniBoss implements IShardLizard {
    private static final EntityDataAccessor<Integer> VARIANT = SynchedEntityData.defineId(ShardLizardCommander.class, EntityDataSerializers.INT);
    int VARIANT_COUNT = 9;
    private static final EntityDataAccessor<Integer> ATTACK_TYPE =
            SynchedEntityData.defineId(ShardLizardCommander.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> VENGEANCE_METER_VALUE =
            SynchedEntityData.defineId(ShardLizardCommander.class, EntityDataSerializers.INT);
    public static final int STUN_ROAR = 0;
    public static final int SUMMON = 1;
    public static final int SPIT_FIRE = 2;
    public static final int BITE = 3;
    public static final int STUN_SLAM = 4;
    public static final int WHIP = 5;
    public static final int HEAVY_SLASH = 6;
    public static final int DOUBLE_WHIP = 7;
    public static final int HEAVY_SLASHES = 8;
    public static final int HEAVY_SLASHES_W_SLAM = 9;
    public static final int THREE_STRIKES_COMBO = 10;
    public static final int DOUBLE_WHIP_HEAVY_SLASHES_W_SLAM = 11;
    public static final int VENGEANCE = 12;

    public final AnimationState stunRoarAnimationState = new AnimationState();
    public final AnimationState summonAnimationState = new AnimationState();
    public final AnimationState spitFireAnimationState = new AnimationState();
    public final AnimationState biteAnimationState = new AnimationState();
    public final AnimationState stunSlamAnimationState = new AnimationState();
    public final AnimationState whipAnimationState = new AnimationState();
    public final AnimationState heavySlashAnimationState = new AnimationState();
    public final AnimationState doubleWhipAnimationState = new AnimationState();
    public final AnimationState heavySlashesAnimationState = new AnimationState();
    public final AnimationState heavySlashesWSlamAnimationState = new AnimationState();
    public final AnimationState threeStrikesComboAnimationState = new AnimationState();
    public final AnimationState doubleWhipHeavySlashesWSlamAnimationState = new AnimationState();
    public final AnimationState vengeanceAnimationState = new AnimationState();

    @Override
    public int getActivateAnimDurationTicks() {
        return 75;
    }

    @Override
    public double getActivationRange() {
        return 50.0d;
    }

    public ShardLizardCommander(EntityType<? extends Monster> entityType, Level level) {
        super(entityType, level);
        xpReward = 50;
        DEATH_ANIM_TICKS = 80;
    }

    public ModConfigHandler.Common.Mob.ShardLizards.Commander getConfig() {
        return ModConfigHandler.COMMON.mobs.shardLizards.commander;
    }
    public ModConfigHandler.Common.Mob.ShardLizards.Commander.Combat getCombatConfig() {
        return ModConfigHandler.COMMON.mobs.shardLizards.commander.combat;
    }
    public ModConfigHandler.Common.Mob.ShardLizards.Commander.Combat.VENGEANCE getVengeanceConfig() {
        return ModConfigHandler.COMMON.mobs.shardLizards.commander.combat.vengeance;
    }
    public ModConfigHandler.Common.Mob.ShardLizards.Commander.InActiveRules getInActiveRulesConfig() {
        return ModConfigHandler.COMMON.mobs.shardLizards.commander.inActiveRules;
    }

    @Override
    public void onAddedToWorld() {
        super.onAddedToWorld();
        EntityUtil.applyHealthMultiplier(this, getCombatConfig().hpMultiplier.get());
    }

    @Override
    public double getDamageCap() {
        return getCombatConfig().damageCap.get();
    }

    @Override
    public AnimationState[] getAnimationStates() {
        return new AnimationState[] {idleAnimationState, attackAnimationState, deathAnimationState, stunRoarAnimationState,
                summonAnimationState, spitFireAnimationState, biteAnimationState, stunSlamAnimationState, whipAnimationState,
                heavySlashAnimationState, doubleWhipAnimationState, heavySlashesAnimationState, heavySlashesWSlamAnimationState,
                threeStrikesComboAnimationState, doubleWhipHeavySlashesWSlamAnimationState, vengeanceAnimationState,
                activateAnimationState};
    }

    public void setIsAttacking(boolean isAttacking) {
        boolean wasAttacking = entityData.get(IS_ATTACKING);
        if (wasAttacking != isAttacking) {
            entityData.set(IS_ATTACKING, isAttacking);
        }
        attackAnimTicks = 0;
    }

    public void startAttackAnimation() {
        if (getVengeanceMeterValue() >= 7) {
            setAttackType(VENGEANCE);
        } else {
            setAttackType(selectAttackType());
        }
        setIsAttacking(true);
    }

    public void startAttack(int attackType) {
        setAttackType(attackType);
        attackAnimTicks = 0;
        setIsAttacking(true);
    }

    private int selectAttackType() {
        boolean canUseSpitFire = getHealth() <= getMaxHealth() * 0.5f;
        float roll = getRandom().nextFloat();

        if (roll < 0.05f) {
            return DOUBLE_WHIP_HEAVY_SLASHES_W_SLAM;
        }
        if (roll < 0.22f) {
            int[] secondRarest = {
                    THREE_STRIKES_COMBO,
                    HEAVY_SLASHES_W_SLAM,
                    STUN_SLAM,
                    STUN_ROAR,
                    SUMMON,
                    SPIT_FIRE
            };
            if (!canUseSpitFire) {
                int[] filtered = {THREE_STRIKES_COMBO, HEAVY_SLASHES_W_SLAM, STUN_SLAM, STUN_ROAR, SUMMON};
                return filtered[getRandom().nextInt(filtered.length)];
            }
            return secondRarest[getRandom().nextInt(secondRarest.length)];
        }
        if (roll < 0.42f) {
            int[] thirdRarest = {HEAVY_SLASHES, DOUBLE_WHIP};
            return thirdRarest[getRandom().nextInt(thirdRarest.length)];
        }

        int[] common = {BITE, WHIP, HEAVY_SLASH};
        return common[getRandom().nextInt(common.length)];
    }

    public float[] getAttackDamageTick() {
        return switch (getAttackType()) {
            case BITE -> new float[] {13.0f};
            case WHIP -> new float[] {19.0f};
            case STUN_SLAM -> new float[] {12.0f};
            case HEAVY_SLASH -> new float[] {24.0f};
            case DOUBLE_WHIP -> new float[] {23.0f, 28.0f};
            case HEAVY_SLASHES -> new float[] {24.0f, 30.0f};
            case HEAVY_SLASHES_W_SLAM -> new float[] {24.0f, 30.0f, 40.0f};
            case THREE_STRIKES_COMBO -> new float[] {24.0f, 29.0f, 39.0f};
            case DOUBLE_WHIP_HEAVY_SLASHES_W_SLAM -> new float[] {24.0f, 29.0f, 39.0f, 44.0f, 55.0f};
            case VENGEANCE -> new float[] {313.4f};
            default -> new float[] {};
        };
    }

    @Override
    public float getAttackAnimDurationTicks() {
        return switch (getAttackType()) {
            case STUN_ROAR, SUMMON -> 40.0f;
            case SPIT_FIRE -> 175.0f;
            case BITE, WHIP -> 20.0f;
            case STUN_SLAM -> 35.3f;
            case HEAVY_SLASH -> 50.0f;
            case DOUBLE_WHIP -> 30.0f;
            case HEAVY_SLASHES -> 60.0f;
            case HEAVY_SLASHES_W_SLAM -> 55.0f;
            case THREE_STRIKES_COMBO -> 65.0f;
            case DOUBLE_WHIP_HEAVY_SLASHES_W_SLAM -> 70.0f;
            case VENGEANCE -> 325.0f;
            default -> 0.0f;
        };
    }

    public float[] getCurrentAttackDamage() {
        return switch (getAttackType()) {
            case BITE, WHIP -> new float[] {5.0f};
            case STUN_SLAM, HEAVY_SLASH -> new float[] {7.0f};
            case DOUBLE_WHIP -> new float[] {3.0f, 5.0f};
            case HEAVY_SLASHES -> new float[] {5.0f, 5.0f};
            case HEAVY_SLASHES_W_SLAM -> new float[] {5.0f, 5.0f, 7.0f};
            case THREE_STRIKES_COMBO -> new float[] {3.0f, 5.0f, 5.0f};
            case DOUBLE_WHIP_HEAVY_SLASHES_W_SLAM -> new float[] {3.0f, 5.0f, 5.0f, 5.0f, 7.0f};
            case VENGEANCE -> new float[] {10.0f};
            default -> new float[] {};
        };
    }

    public float[] getEffectTicks() {
        if (getAttackType() == VENGEANCE) {
            return new float[] {175.0f, 220.0f, 230.0f};
            //175.0f start lift, 220.0f stop lift and make invisible, 230.0f tp.
        } else {
            return new float[] {};
        }
    }

    public int getAttackType() {
        return entityData.get(ATTACK_TYPE);
    }

    public void setAttackType(int attackType) {
        entityData.set(ATTACK_TYPE, Mth.clamp(attackType, STUN_ROAR, VENGEANCE));
        if (level() instanceof ServerLevel serverLevel) {
            String attackName = switch (getAttackType()) {
                case 0 -> "Stun Roar";
                case 1 -> "Summon";
                case 2 -> "Spit Fire";
                case 3 -> "Bite";
                case 4 -> "Stun Slam";
                case 5 -> "Whip";
                case 6 -> "Heavy Slash";
                case 7 -> "Double Whip";
                case 8 -> "Heavy Slashes";
                case 9 -> "Heavy Slashes with Slam";
                case 10 -> "Three Strikes Combo";
                case 11 -> "Double Whip and Heavy Slashes with Slam";
                case 12 -> "VENGEANCE";
                default -> "Unknown";
            };
            for (Player player : serverLevel.players()) {
                player.displayClientMessage(Component.literal(attackName), true);
            }
        }
    }

    public void setVengeanceMeter(int value) {
        entityData.set(VENGEANCE_METER_VALUE, value);
    }

    public int getVengeanceMeterValue() {
        return entityData.get(VENGEANCE_METER_VALUE);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(VARIANT, 0);
        entityData.define(ATTACK_TYPE, BITE);
        entityData.define(VENGEANCE_METER_VALUE, 0);
    }

    public int getVariant() {
        return Mth.clamp(entityData.get(VARIANT), 0, VARIANT_COUNT - 1);
    }

    public void setVariant(int variant) {
        entityData.set(VARIANT, Mth.clamp(variant, 0, VARIANT_COUNT - 1));
    }

    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType spawnType,
                                        SpawnGroupData spawnGroupData, CompoundTag tag) {
        SpawnGroupData data = super.finalizeSpawn(level, difficulty, spawnType, spawnGroupData, tag);
        setVariant(random.nextInt(VARIANT_COUNT));
        return data;
    }

    public void addVengeance(int amount) {
        entityData.set(VENGEANCE_METER_VALUE, Mth.clamp(getVengeanceMeterValue() + amount, 0, getVengeanceConfig().vengeanceFireMark.get()));
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        int vengeanceMeterMultiplier = 0;
        if (source.getDirectEntity() instanceof Projectile) {
            amount *= 0.5f;
            vengeanceMeterMultiplier = 1;
        }

        if (source.getDirectEntity() instanceof Projectile && isAttacking() && (getAttackType() == STUN_ROAR || getAttackType() == SPIT_FIRE || getAttackType() == SUMMON)) {
            return false;
        }

        boolean damaged = super.hurt(source, amount);
        if (damaged) {
            invulnerableTime = Math.max(invulnerableTime, 20);
            hurtTime = Math.max(hurtTime, 15);
            addVengeance(1);
            if (source.getDirectEntity() instanceof Projectile) {
                addVengeance(vengeanceMeterMultiplier);
            }
        }
        return damaged;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("Variant", getVariant());
        tag.putInt("AttackType", getAttackType());
        tag.putInt("VengeanceMeterValue", getVengeanceMeterValue());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        setVariant(tag.getInt("Variant"));
        setAttackType(tag.getInt("AttackType"));
        setVengeanceMeter(tag.getInt("VengeanceMeterValue"));
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new SLCommanderAttackGoal(this));
        goalSelector.addGoal(2, new WaterAvoidingRandomStrollGoal(this, 1.1D));
        goalSelector.addGoal(3, new RandomLookAroundGoal(this));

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
                .add(Attributes.MAX_HEALTH, 100.0f)
                .add(Attributes.ARMOR, 17.0f)
                .add(Attributes.ARMOR_TOUGHNESS, 2.0f)
                .add(Attributes.ATTACK_DAMAGE, 7.0f)
                .add(Attributes.ATTACK_SPEED, 1.0f)
                .add(Attributes.ATTACK_KNOCKBACK, 0.001f)
                .add(Attributes.FOLLOW_RANGE, 50.0f)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0f)
                .add(Attributes.MOVEMENT_SPEED, 0.1f);
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide) setUpAnimationStates();
        if (isDying()) return;
        if (isAttacking() && (getAttackType() == STUN_ROAR || getAttackType() == SPIT_FIRE || getAttackType() == SUMMON)) {
            getNavigation().stop();
            setDeltaMovement(getDeltaMovement().x * 0.1D, getDeltaMovement().y, getDeltaMovement().z * 0.1D);
        }
        if (isAttacking()) advanceAttackAnimation();
    }

    public void setUpAnimationStates() {
        if (isDying()) {
            playOnlyAnimation(deathAnimationState);
            return;
        }

        if (isUnactivated()) {
            for (AnimationState state : getAnimationStates()) {
                state.stop();
            }
            return;
        }

        if (isActivating()) {
            playOnlyAnimation(activateAnimationState);
            return;
        }

        if (isAttacking()) {
            playOnlyAnimation(getActiveAttackAnimation());
            return;
        }

        if (getDeltaMovement().horizontalDistanceSqr() <= 0.0001d) {
            playOnlyAnimation(idleAnimationState);
        } else {
            for (AnimationState state : getAnimationStates()) {
                state.stop();
            }
        }
    }

    private void playOnlyAnimation(AnimationState targetState) {
        for (AnimationState state : getAnimationStates()) {
            if (state == targetState) {
                if (!state.isStarted()) {
                    state.start(tickCount);
                }
            } else {
                state.stop();
            }
        }
    }

    private AnimationState getActiveAttackAnimation() {
        return switch (getAttackType()) {
            case STUN_ROAR -> stunRoarAnimationState;
            case SUMMON -> summonAnimationState;
            case SPIT_FIRE -> spitFireAnimationState;
            case STUN_SLAM -> stunSlamAnimationState;
            case WHIP -> whipAnimationState;
            case HEAVY_SLASH -> heavySlashAnimationState;
            case DOUBLE_WHIP -> doubleWhipAnimationState;
            case HEAVY_SLASHES -> heavySlashesAnimationState;
            case HEAVY_SLASHES_W_SLAM -> heavySlashesWSlamAnimationState;
            case THREE_STRIKES_COMBO -> threeStrikesComboAnimationState;
            case DOUBLE_WHIP_HEAVY_SLASHES_W_SLAM -> doubleWhipHeavySlashesWSlamAnimationState;
            case VENGEANCE -> vengeanceAnimationState;
            default -> biteAnimationState;
        };
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.CAMEL_AMBIENT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.TURTLE_DEATH;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource pDamageSource) {
        return SoundEvents.TURTLE_HURT;
    }

    @Override
    public ResourceLocation getDefaultLootTable() {
        return new ResourceLocation(NeoPrism.MOD_ID, "entities/shard_lizards/commander");
    }
}