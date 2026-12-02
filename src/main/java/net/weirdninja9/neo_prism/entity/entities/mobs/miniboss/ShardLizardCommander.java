package net.weirdninja9.neo_prism.entity.entities.mobs.miniboss;

import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetActionBarTextPacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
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
import java.util.*;

public class ShardLizardCommander extends IAnimatedMiniBoss implements IShardLizard {
    private final Map<UUID, Integer> vengeanceContributors = new HashMap<>();
    private static final EntityDataAccessor<Integer> VARIANT = SynchedEntityData.defineId(ShardLizardCommander.class, EntityDataSerializers.INT);
    int VARIANT_COUNT = 9;
    private static final EntityDataAccessor<Integer> ATTACK_TYPE =
            SynchedEntityData.defineId(ShardLizardCommander.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> VENGEANCE_METER_VALUE =
            SynchedEntityData.defineId(ShardLizardCommander.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> PAUSE_SUMMON_ANIM =
            SynchedEntityData.defineId(ShardLizardCommander.class, EntityDataSerializers.BOOLEAN);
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

    private int noTargetSleepTicks = 0;
    private static final int SLEEP_AFTER_NO_TARGET_TICKS = 2400; // 2 minutes (2400 ticks)
    private int stunRoarCooldownTicks = 0;
    private int summonCooldownTicks = 0;

    @Override
    public int getActivateAnimDurationTicks() {
        return 75;
    }

    @Override
    public double getActivationRange() {
        return getInActiveRulesConfig().wakeUpDistance.get();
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

    public boolean canUseStunRoar() {
        return stunRoarCooldownTicks <= 0;
    }

    public boolean canUseSummon() {
        if (summonCooldownTicks > 0) return false;
        int activeMinions = level().getEntitiesOfClass(
                LivingEntity.class,
                getBoundingBox().inflate(32.0d),
                e -> e != this && e.isAlive() && e instanceof IShardLizard
        ).size();
        return activeMinions < 6;
    }

    public void triggerAbilityCooldown(int attackType) {
        if (attackType == STUN_ROAR) {
            stunRoarCooldownTicks = 240; // 12 seconds
        } else if (attackType == SUMMON) {
            summonCooldownTicks = 600;   // 30 seconds
        }
    }

    public void recordVengeanceContribution(LivingEntity attacker, int points) {
        if (attacker != null) {
            vengeanceContributors.merge(attacker.getUUID(), points, Integer::sum);
        }
    }

    public void reduceVengeanceMeter(int amount) {
        setVengeanceMeter(Math.max(0, getVengeanceMeterValue() - amount));
    }

    public void clearVengeanceTracking() {
        setVengeanceMeter(0);
        vengeanceContributors.clear();
    }

    @Nullable
    public LivingEntity getTopVengeanceTarget(ServerLevel level) {
        UUID bestId = null;
        int highest = -1;
        for (var entry : vengeanceContributors.entrySet()) {
            if (entry.getValue() > highest && level.getEntity(entry.getKey()) instanceof LivingEntity living && living.isAlive()) {
                highest = entry.getValue();
                bestId = entry.getKey();
            }
        }
        return bestId != null ? (LivingEntity) level.getEntity(bestId) : target();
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
        float roll = getRandom().nextFloat();

        if (roll < 0.05f) {
            return DOUBLE_WHIP_HEAVY_SLASHES_W_SLAM;
        }
        if (roll < 0.13f) {
            return SPIT_FIRE;
        }
        if (roll < 0.35f) {
            List<Integer> secondRarest = new ArrayList<>();
            secondRarest.add(THREE_STRIKES_COMBO);
            secondRarest.add(HEAVY_SLASHES_W_SLAM);
            secondRarest.add(STUN_SLAM);

            if (canUseStunRoar()) {
                secondRarest.add(STUN_ROAR);
                secondRarest.add(STUN_ROAR);
            }
            if (canUseSummon()) {
                secondRarest.add(SUMMON);
            }
            return secondRarest.get(getRandom().nextInt(secondRarest.size()));
        }
        if (roll < 0.55f) {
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
            case VENGEANCE -> new float[] {250.8f};
            default -> new float[] {};
        };
    }

    @Override
    public float getAttackAnimDurationTicks() {
        return switch (getAttackType()) {
            case STUN_ROAR -> 40.0f;
            case SUMMON -> 58.4f;
            case SPIT_FIRE -> 175.0f;
            case BITE, WHIP -> 20.0f;
            case STUN_SLAM -> 35.3f;
            case HEAVY_SLASH -> 50.0f;
            case DOUBLE_WHIP -> 30.0f;
            case HEAVY_SLASHES -> 60.0f;
            case HEAVY_SLASHES_W_SLAM -> 55.0f;
            case THREE_STRIKES_COMBO -> 65.0f;
            case DOUBLE_WHIP_HEAVY_SLASHES_W_SLAM -> 70.0f;
            case VENGEANCE -> 285.0f;
            default -> 0.0f;
        };
    }

    public float[] getCurrentAttackDamage() {
        var combat = getCombatConfig();
        return switch (getAttackType()) {
            case BITE -> scaleArray(new float[]{8.0f}, combat.biteMultiplier.get());
            case STUN_SLAM -> scaleArray(new float[]{10.0f}, combat.heavySlashMultiplier.get());
            case WHIP -> scaleArray(new float[]{7.0f}, combat.whipMultiplier.get());
            case HEAVY_SLASH -> scaleArray(new float[]{11.0f}, combat.heavySlashMultiplier.get());
            case DOUBLE_WHIP -> scaleArray(new float[]{6.5f, 7.5f}, combat.doubleWhipMultiplier.get());
            case HEAVY_SLASHES -> scaleArray(new float[]{9.0f, 10.5f}, combat.heavySlashesMultiplier.get());
            case HEAVY_SLASHES_W_SLAM -> scaleArray(new float[]{9.0f, 10.0f, 12.5f}, combat.heavySlashesWithSlamMultiplier.get());
            case THREE_STRIKES_COMBO -> scaleArray(new float[]{7.5f, 8.5f, 11.5f}, combat.threeComboMultiplier.get());
            case DOUBLE_WHIP_HEAVY_SLASHES_W_SLAM -> scaleArray(new float[]{6.0f, 6.5f, 8.5f, 9.5f, 12.5f}, combat.doubleWhipHeavySlashesWithSlamMultiplier.get());
            case VENGEANCE -> new float[]{isSoulFirePhase() ? 10.0f : 5.0f};
            default -> new float[]{8.0f};
        };
    }

    private float[] scaleArray(float[] base, double mult) {
        float[] scaled = new float[base.length];
        for (int i = 0; i < base.length; i++) {
            scaled[i] = (float) (base[i] * mult);
        }
        return scaled;
    }

    public boolean isSoulFirePhase() {
        return getHealth() <= getMaxHealth() * 0.5f;
    }

    /** [0] = 175.0f (Lift Start)
     * <p>[1] = 220.0f (Lift End)
     * <p>[2] = 230.0f (Go Invisible & Teleport Home)
     * <p>[3] = 240.0f (Become Visible Again)
     */
    public float[] getEffectTicks() {
        if (getAttackType() == VENGEANCE) {
            return new float[] {175.0f, 220.0f, 230.0f, 240.0f};
        } else {
            return new float[] {};
        }
    }

    public int getAttackType() {
        return entityData.get(ATTACK_TYPE);
    }

    public void setAttackType(int attackType) {
        entityData.set(ATTACK_TYPE, Mth.clamp(attackType, STUN_ROAR, VENGEANCE));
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
        entityData.define(PAUSE_SUMMON_ANIM, false);
    }

    public boolean isSummonAnimPaused() {
        return entityData.get(PAUSE_SUMMON_ANIM);
    }

    public void setSummonAnimPaused(boolean paused) {
        entityData.set(PAUSE_SUMMON_ANIM, paused);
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
        int maxMark = getVengeanceConfig().vengeanceFireMark.get();
        int oldVal = getVengeanceMeterValue();
        int newVal = Mth.clamp(oldVal + amount, 0, maxMark);
        entityData.set(VENGEANCE_METER_VALUE, newVal);

        if (!level().isClientSide && newVal != oldVal && getVengeanceConfig().announceMeterStatus.get()) {
            announceVengeanceToContributors(newVal, maxMark);
        }
    }

    private void announceVengeanceToContributors(int current, int max) {
        if (!(level() instanceof ServerLevel serverLevel)) return;

        Component messageComponent = Component.literal("Commander Vengeance: " + current + " / " + max)
                .withStyle(ChatFormatting.DARK_RED);
        ClientboundSetActionBarTextPacket packet = new ClientboundSetActionBarTextPacket(messageComponent);

        for (UUID uuid : vengeanceContributors.keySet()) {
            if (serverLevel.getEntity(uuid) instanceof ServerPlayer serverPlayer
                    && serverPlayer.isAlive()
                    && serverPlayer.distanceToSqr(this) <= 10000.0d) {
                serverPlayer.connection.send(packet);
            }
        }
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return super.hurt(source, amount);

        if (isDormant()) return false;

        if (isAttacking() && getAttackType() == VENGEANCE) return false;

        if (source.getDirectEntity() instanceof Projectile && isAttacking()
                && (getAttackType() == STUN_ROAR || getAttackType() == SPIT_FIRE || getAttackType() == SUMMON)) return false;

        float cap = getCombatConfig().damageCap.get().floatValue();
        if (amount > cap) amount = cap;

        int vengeanceMeterMultiplier = 0;
        if (source.getDirectEntity() instanceof Projectile) {
            amount *= 0.5f;
            vengeanceMeterMultiplier = 1;
        }

        boolean damaged = super.hurt(source, amount);
        if (damaged) {
            if (!(source.getDirectEntity() instanceof Projectile)) {
                invulnerableTime = Math.max(invulnerableTime, 20);
                hurtTime = Math.max(hurtTime, 15);
            }
            // Only stack Vengeance when an actual LivingEntity attacks the Commander (ignore passive fire/fall ticks!)
            if (source.getEntity() instanceof LivingEntity attacker && !(attacker instanceof IShardLizard)) {
                recordVengeanceContribution(attacker, 1 + vengeanceMeterMultiplier);
                addVengeance(1 + vengeanceMeterMultiplier);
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
        goalSelector.addGoal(1, new SLCommanderAttackGoal(this, 1.5f));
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
                .add(Attributes.MAX_HEALTH, 350.0f)
                .add(Attributes.ARMOR, 24.0f)
                .add(Attributes.ARMOR_TOUGHNESS, 8.0f)
                .add(Attributes.ATTACK_DAMAGE, 10.0f)
                .add(Attributes.ATTACK_SPEED, 1.0f)
                .add(Attributes.ATTACK_KNOCKBACK, 0.001f)
                .add(Attributes.FOLLOW_RANGE, 50.0f)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0f)
                .add(Attributes.MOVEMENT_SPEED, 0.16f);
    }

    @Override
    public void tick() {
        super.tick();
        // Safety guard: ensure Commander is never stuck invulnerable when active and not in VENGEANCE
        if (!level().isClientSide && isActive() && !(isAttacking() && getAttackType() == VENGEANCE)) {
            if (isInvulnerable()) {
                setInvulnerable(false);
            }
        }
        if (!level().isClientSide) {
            if (stunRoarCooldownTicks > 0) stunRoarCooldownTicks--;
            if (summonCooldownTicks > 0) summonCooldownTicks--;
        }
        if (!level().isClientSide && isActive() && !isAttacking()) {
            if (getTarget() == null || !getTarget().isAlive()) {
                if (!getInActiveRulesConfig().remainAwake.get()) {
                    noTargetSleepTicks++;
                    if (noTargetSleepTicks >= SLEEP_AFTER_NO_TARGET_TICKS) {
                        noTargetSleepTicks = 0;
                        setIsAttacking(false);
                        setBossState(INACTIVE);
                        if (homePos != null) {
                            moveToBlockPos(homePos);
                            getNavigation().stop();
                        }
                    }
                }
            } else {
                noTargetSleepTicks = 0;
            }
        }
        if (isAttacking() && getAttackType() == SUMMON && isSummonAnimPaused()) {
            attackAnimTicks = 29;
        }
        if (isAttacking() && (getAttackType() == STUN_ROAR || getAttackType() == SPIT_FIRE || getAttackType() == SUMMON || getAttackType() == VENGEANCE)) {
            getNavigation().stop();
            setDeltaMovement(getDeltaMovement().x * 0.1D, getDeltaMovement().y, getDeltaMovement().z * 0.1D);
        }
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
            if (getAttackType() == SUMMON) {
                if (isSummonAnimPaused()) {
                    // Stop all states so setupAnim() can lock frame 29.2 directly
                    for (AnimationState state : getAnimationStates()) {
                        state.stop();
                    }
                    return;
                } else if (!summonAnimationState.isStarted() && attackAnimTicks >= 29) {
                    // Resume smoothly from tick 29 once unpaused!
                    for (AnimationState state : getAnimationStates()) {
                        state.stop();
                    }
                    summonAnimationState.start(tickCount - 29);
                    return;
                }
            }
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