package net.weirdninja9.neo_prism.entity.entities.origins;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetActionBarTextPacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.control.BodyRotationControl;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.weirdninja9.neo_prism.config.ModConfigHandler;
import net.weirdninja9.neo_prism.entity.ai.navigation.EntityRotationPatcher;
import net.weirdninja9.neo_prism.entity.ai.navigation.ModPathNavigation;
import net.weirdninja9.neo_prism.entity.effects.FallingBlockEntity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Iterator;
import java.util.List;

public class IAnimatedMonster extends Monster {
    public static final Logger LOGGER = LoggerFactory.getLogger(IAnimatedMonster.class);
    public int deathAnimTicks = 0;
    public int attackAnimTicks = 0;
    public static final EntityDataAccessor<Boolean> IS_DYING = SynchedEntityData.defineId(IAnimatedMonster.class, EntityDataSerializers.BOOLEAN);
    public static final EntityDataAccessor<Boolean> IS_ATTACKING = SynchedEntityData.defineId(IAnimatedMonster.class, EntityDataSerializers.BOOLEAN);
    public static final EntityDataAccessor<Integer> ATTACK_TYPE = SynchedEntityData.defineId(IAnimatedMonster.class, EntityDataSerializers.INT);
    public final AnimationState idleAnimationState = new AnimationState();
    public final AnimationState deathAnimationState = new AnimationState();
    public final AnimationState attackAnimationState = new AnimationState();
    public static int DEATH_ANIM_TICKS = 0;

    public IAnimatedMonster(EntityType<? extends Monster> entityType, Level level) {
        super(entityType, level);
    }

    public void setUpAnimationStates() {}

    public ModConfigHandler.Common getCommonConfig() {
        return ModConfigHandler.COMMON;
    }
    public ModConfigHandler.Common.Mob getMobsConfig() {
        return ModConfigHandler.COMMON.mobs;
    }

    public AnimationState[] getAnimationStates() {
        return new AnimationState[] {idleAnimationState, deathAnimationState, attackAnimationState};
    }

    public double getDamageCap() {
        return -1.0d;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (this instanceof IShardLizard && source.getEntity() instanceof IShardLizard) {
            return false;
        }

        if (!source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            double cap = getDamageCap();
            if (cap > 0.0d) {
                amount = (float) Math.min(cap, amount);
            }
        }
        return super.hurt(source, amount);
    }

    @Override
    protected boolean canRide(Entity vehicle) {
        return false;
    }

    public int getDeathAnimTicks() {
        return deathAnimTicks;
    }

    public void setDeathAnimTicks(int ticks) {
        deathAnimTicks = ticks;
    }

    public int getAttackAnimTicks() {
        return attackAnimTicks;
    }

    public void setAttackAnimTicks(int ticks) {
        attackAnimTicks = ticks;
    }

    public boolean targetIsNotNull() {
        return target() != null;
    }

    public boolean targetIsNull() {
        return target() == null;
    }

    public boolean isTargetAlive() {
        return targetIsNotNull() && target().isAlive();
    }

    public LivingEntity target() {
        return getTarget();
    }

    public double yaw() {
        return Math.toRadians(-yBodyRot + 90);
    }

    public double pitch() {
        return Math.toRadians(-getXRot() + 90);
    }

    @Override
    public boolean shouldDespawnInPeaceful() {
        return false;
    }

    @Override
    protected BodyRotationControl createBodyControl() {
        return new EntityRotationPatcher(this);
    }

    @Override
    protected PathNavigation createNavigation(Level worldIn) {
        return new ModPathNavigation(this, worldIn);
    }

    @Override
    public void handleEntityEvent(byte id) {
        super.handleEntityEvent(id);
    }

    public boolean isDying() {
        return entityData.get(IS_DYING);
    }

    public void setIsDying(boolean isDying) {
        entityData.set(IS_DYING, isDying);
    }

    public boolean isAttacking() {
        return entityData.get(IS_ATTACKING);
    }

    public void setIsAttacking(boolean isAttacking) {
        entityData.set(IS_ATTACKING, isAttacking);
    }

    public int getAttackType() {
        return entityData.get(ATTACK_TYPE);
    }

    public void setAttackType(int attackType, int min, int max) {
        entityData.set(ATTACK_TYPE, Mth.clamp(attackType, min, max));
    }

    public boolean canBePushedByEntity(Entity entity) {
        return !isVehicle();
    }

    @Override
    protected void updateWalkAnimation(float partialTick) {
        float f;
        if (getPose() == Pose.STANDING) {
            f = Math.min(partialTick * 6f, 1f);
        } else {
            f = 0;
        }
        walkAnimation.update(f, 0.2f);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return null;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return null;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return null;
    }

    @Override
    public ResourceLocation getDefaultLootTable() {
        return null;
    }

    public double getAngleBetweenEntities(Entity first, Entity second) {
        return Math.atan2(second.getZ() - first.getZ(), second.getX() - first.getZ()) * 57.29577951308232f + 90.0f;
    }

    public List<LivingEntity> getEntityLivingBaseNearby(double distanceX, double distanceY, double distanceZ, double radius) {
        return getEntitiesNearby(LivingEntity.class, distanceX, distanceY, distanceZ, radius);
    }

    public <T extends Entity> List<T> getEntitiesNearby(Class<T> entityClass, double x, double y, double z, double radius) {
        return level().getEntitiesOfClass(entityClass, getBoundingBox().inflate(x, y, z), (e) ->
                e != this && (double) distanceTo(e) <= radius + (double) (e.getBbWidth() / 2.0f) && e.getY() <= getY() + y);
    }

    /**
     * Difference between target Y and entity Y.
     * maxHeight = the output of the difference for the value above the entity.
     * minHeight = the output of the difference for the value below the entity.
     */
    public boolean isTargetCheesing(float minHeight, float maxHeight) {
        return targetIsNotNull() && (target().getY() - getY() >= maxHeight || target().getY() - getY() <= minHeight);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(IS_DYING, false);
        entityData.define(IS_ATTACKING, false);
        entityData.define(ATTACK_TYPE, 0);
    }

    @Override
    public void push(double x, double y, double z) {
        if (!isVehicle()) super.push(x, y, z);
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide) setUpAnimationStates();
        if (isDying()) return;
        if (isAttacking()) advanceAttackAnimation();
    }

    public boolean advanceAttackAnimation() {
        if (!isAttacking()) return false;
        ++attackAnimTicks;
        if (attackAnimTicks < getAttackAnimDurationTicks()) return false;
        attackAnimTicks = 0;
        if (!level().isClientSide) setIsAttacking(false);
        return true;
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (IS_ATTACKING.equals(key) || ATTACK_TYPE.equals(key)) {
            attackAnimTicks = 0;
        }
    }

    public float getAttackAnimDurationTicks() {
        return 0.0f;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("AttackType", getAttackType());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
    }

    public static void disableShield(LivingEntity entity, int ticks) {
        ((Player) entity).getCooldowns().addCooldown(entity.getUseItem().getItem(), ticks);
        entity.stopUsingItem();
        entity.level().broadcastEntityEvent(entity, (byte) 30);
    }

    protected void repelEntities(float x, float y, float z, float radius) {
        List<LivingEntity> nearbyEntities = getEntityLivingBaseNearby((double) x, (double) y, (double) z, (double) radius);
        Iterator var6 = nearbyEntities.iterator();

        while (var6.hasNext()) {
            Entity entity = (Entity) var6.next();
            if (entity.isPickable() && !entity.noPhysics) {
                double angle = (getAngleBetweenEntities(this, entity) + 90) * Math.PI / 180.0f;
                entity.setDeltaMovement(-0.1 * Math.cos(angle), entity.getDeltaMovement().y, -0.1 * Math.sin(angle));
            }
        }
    }

    public void launch(LivingEntity entity, boolean huge) {
        double deltaX = entity.getX() - getX();
        double deltaZ = entity.getZ() - getZ();
        double distanceSquared = Math.max(deltaX * deltaX + deltaZ * deltaZ, 0.0001f);
        float multiplier = huge ? 2.0f : 0.5f;
        entity.push(deltaX / distanceSquared * (double) multiplier, huge ? 0.5 : 0.2, deltaZ / distanceSquared * (double) multiplier);
    }

    public void launch(LivingEntity entity, float multiplier, float Vy) {
        double deltaX = entity.getX() - getX();
        double deltaZ = entity.getZ() - getZ();
        double distanceSquared = Math.max(deltaX * deltaX + deltaZ * deltaZ, 0.0001f);
        entity.push(deltaX / distanceSquared * (double) multiplier, Vy, deltaZ / distanceSquared * (double) multiplier);
    }

    public void calculatedDash(float multiplier) {
        if (targetIsNotNull()) {
            setDeltaMovement((target().getX() - getX()) * multiplier, 0, (target().getZ()- getZ()) * multiplier);
        }
    }

    public void calculatedDashToPosition(float multiplier, Vec3 position) {
        if (targetIsNotNull()) {
            setDeltaMovement((position.x - getX()) * multiplier, 0, (position.z - getZ()) * multiplier);
        }
    }

    public void calculatedDashToScaledVec(float scale, Vec3 position) {
        if (targetIsNotNull()) {
            Vec3 start = position().subtract(position);
            Vec3 end = start.scale(scale);
            setDeltaMovement((position.x - end.x), 0, (position.z - end.z));
        }
    }

    public void sendBasicHotbarMessage(String message, Player player) {
        Component messageComponent = Component.translatable(message);
        if (player instanceof ServerPlayer serverPlayer) {
            serverPlayer.connection.send(new ClientboundSetActionBarTextPacket(messageComponent));
        }
    }

    public void sendAdvancedHotbarMessage(String message, ChatFormatting formatting, float range) {
        List<Player> playerList = level().getEntitiesOfClass(Player.class, getBoundingBox().inflate(range));
        for (Player player : playerList) {
            Component messageComponent = Component.translatable(message).withStyle(formatting);
            if (player instanceof ServerPlayer serverPlayer) {
                serverPlayer.connection.send(new ClientboundSetActionBarTextPacket(messageComponent));
            }
        }
    }

    public static void applyEffectToLivingEntity(LivingEntity entity, MobEffect effect, int timeInSeconds, int amplifier, boolean ambient, boolean isVisible, boolean showIcon) {
        int timeInTicks = -1;
        if (timeInSeconds != -1) timeInTicks = timeInSeconds * 20;
        entity.addEffect(new MobEffectInstance(effect, timeInTicks, amplifier, ambient, isVisible, showIcon));
    }

    public static void applyEffectToLivingEntities(List<LivingEntity> entities, MobEffect effect, int timeInSeconds, int amplifier, boolean ambient, boolean isVisible, boolean showIcon) {
        int timeInTicks = -1;
        if (timeInSeconds != -1) timeInTicks = timeInSeconds * 20;
        for (LivingEntity entity : entities) {
            entity.addEffect(new MobEffectInstance(effect, timeInTicks, amplifier, ambient, isVisible, showIcon));
        }
    }

    public static void applyStackingEffectToLivingEntity(LivingEntity entity, MobEffect effect, int timeInSeconds, int amplifier, boolean ambient, boolean isVisible, boolean showIcon, int bonusLevel, int maxLevel) {
        int timeInTicks = -1;
        if (timeInSeconds != -1) timeInTicks = timeInSeconds * 20;
        MobEffectInstance effectInstance = entity.getEffect(effect);

        if (entity.hasEffect(effect) && effectInstance != null) {
            int effectLevel = effectInstance.getAmplifier();
            if (effectLevel < maxLevel) {
                entity.addEffect(new MobEffectInstance(effect, timeInTicks, effectLevel + bonusLevel, ambient, isVisible, showIcon));
            }
        } else if (!(entity.hasEffect(effect) && effectInstance != null)) {
            entity.addEffect(new MobEffectInstance(effect, timeInTicks, 0, ambient, isVisible, showIcon));
        }
    }

    public static void applyStackingEffectToLivingEntities(List<LivingEntity> entities, MobEffect effect, int timeInSeconds, int amplifier, boolean ambient, boolean isVisible, boolean showIcon, int bonusLevel, int maxLevel) {
        int timeInTicks = -1;
        if (timeInSeconds != -1) timeInTicks = timeInSeconds * 20;
        for (LivingEntity entity : entities) {
            MobEffectInstance effectInstance = entity.getEffect(effect);

            if (entity.hasEffect(effect) && effectInstance != null) {
                int effectLevel = effectInstance.getAmplifier();
                if (effectLevel < maxLevel) {
                    entity.addEffect(new MobEffectInstance(effect, timeInTicks, effectLevel + bonusLevel, ambient, isVisible, showIcon));
                }
            } else if (!(entity.hasEffect(effect) && effectInstance != null)) {
                entity.addEffect(new MobEffectInstance(effect, timeInTicks, 0, ambient, isVisible, showIcon));
            }
        }
    }

    public void advancedDash(LivingEntity entity, float vec, float offset, float vScale) {
        float fX = Mth.cos(entity.yBodyRot * ((float) Math.PI / 180f));
        float fZ = Mth.sin(entity.yBodyRot * ((float) Math.PI / 180f));
        double theta = (entity.yBodyRot) * (Math.PI / 180);
        theta += Math.PI / 2;
        double vecX = Math.cos(theta);
        double vecZ = Math.sin(theta);
        Vec3 rollPos = new Vec3(entity.getX() + vec * vecX + fX * offset, getY(), entity.getZ() + vec * vecZ +fZ * offset);
        Vec3 sub = position().subtract(rollPos);
        Vec3 finalPos = sub.scale(vScale);
        setDeltaMovement(finalPos.x, getDeltaMovement().y, finalPos.z);
    }

    public void basicDash(float a1, float a2, float minD, boolean cap) {
        if (onGround()) {
            LivingEntity target = target();
            if (target() != null) {
                assert target != null;
                double distanceToTarget = distanceToSqr(target.getX(), target.getY(), target.getZ());
                if (distanceToTarget > minD && cap) {
                    Vec3 vector3d = getDeltaMovement();
                    float f = getYRot() * (float) (Math.PI / 180.0f);
                    Vec3 vector3d1 = new Vec3(-Mth.sin(f), getDeltaMovement().y, Mth.cos(f)).scale(a1).add(vector3d.scale(a2));
                    setDeltaMovement(vector3d1.x, getDeltaMovement().y, vector3d1.z);
                } else {
                    Vec3 vector3d = getDeltaMovement();
                    float f = getYRot() * (float) (Math.PI / 180.0f);
                    Vec3 vector3d1 = new Vec3(-Mth.sin(f), getDeltaMovement().y, Mth.cos(f)).scale(a1).add(vector3d.scale(a2));
                    setDeltaMovement(vector3d1.x, getDeltaMovement().y, vector3d1.z);
                }
            }
        }
    }

    public void basicDash(float a, float minD, boolean cap) {
        if (onGround()) {
            LivingEntity target = target();
            if (target() != null) {
                assert target != null;
                double distanceToTarget = distanceToSqr(target.getX(), target.getY(), target.getZ());
                if (distanceToTarget > minD && cap) {
                    Vec3 vector3d = getDeltaMovement();
                    float f = getYRot() * (float) (Math.PI / 180.0f);
                    Vec3 vector3d1 = new Vec3(-Mth.sin(f), getDeltaMovement().y, Mth.cos(f)).scale(a).add(vector3d.scale(a));
                    setDeltaMovement(vector3d1.x, getDeltaMovement().y, vector3d1.z);
                } else {
                    Vec3 vector3d = getDeltaMovement();
                    float f = getYRot() * (float) (Math.PI / 180.0f);
                    Vec3 vector3d1 = new Vec3(-Mth.sin(f), getDeltaMovement().y, Mth.cos(f)).scale(a).add(vector3d.scale(a));
                    setDeltaMovement(vector3d1.x, getDeltaMovement().y, vector3d1.z);
                }
            }
        }
    }

    @Override
    public void push(Entity entityIn) {
        if (!isVehicle()) {
            if (!isSleeping() && !isPassengerOfSameVehicle(entityIn) && !entityIn.noPhysics && !noPhysics) {
                double d0 = entityIn.getX() - getX();
                double d1 = entityIn.getZ() - getZ();
                double d2 = Mth.absMax(d0, d1);
                if (d2 >= 0.009999999776482582d) {
                    d2 = Mth.sqrt((float) d2);
                    d0 /= d2;
                    d1 /= d2;
                    double d3 = 1.0d / d2;
                    if (d3 > 1.0d) {
                        d3 = 1.0d;
                    }

                    d0 *= d3;
                    d1 *= d3;
                    d0 *= 0.05000000074505806;
                    d1 *= 0.05000000074505806;
                    if (!isVehicle() && canBePushedByEntity(entityIn)) {
                        push(-d0, 0.0, -d1);
                    }

                    if (!entityIn.isVehicle()) {
                        entityIn.push(d0, 0.0, d1);
                    }
                }
            }
        }
    }

    public void spawnDamagingFallingBlocks(float spreadArc, int distance, float mxY, float vec, float damage, float hpDamage, float airBorne) {
        double prepFacing = yBodyRot * (Math.PI / 180);
        double facingAngle = prepFacing + Math.PI / 2;
        int hitY = Mth.floor(getBoundingBox().minY - 0.5f);
        double spread = Math.PI * spreadArc;
        int arcLen = Mth.ceil(distance * spread);
        double minY = getY() - 1;
        double maxY = getY() + mxY;

        for (int i = 0; i < arcLen; i++) {
            double theta = (i / (arcLen -1.0f) - 0.5f) * spread + facingAngle;
            double vx = Math.cos(theta);
            double vz = Math.sin(theta);
            double px = getX() + vx * distance + vec * Math.cos((yBodyRot + 90) * Math.PI / 180);
            double pz = getX() + vz * distance + vec * Math.sin((yBodyRot + 90) * Math.PI / 180);
            int hitX = Mth.floor(px);
            int hitZ = Mth.floor(pz);
            BlockPos pos = new BlockPos(hitX, hitY, hitZ);
            BlockState block = level().getBlockState(pos);
            int maxDepth = 30;

            for (int depthCount = 0; depthCount < maxDepth; depthCount++) {
                if (block.getRenderShape() == RenderShape.MODEL) break;
                pos = pos.below();
                block = level().getBlockState(pos);
            }
            if (block.getRenderShape() != RenderShape.MODEL) {
                block = Blocks.AIR.defaultBlockState();
            }
            FallingBlockEntity fallingBlockEntity = new FallingBlockEntity(level(), hitX + 0.5d, hitY + 1.0d, hitZ + 0.5d, block, 10);
            fallingBlockEntity.push(0, 0.2d + getRandom().nextGaussian() * 0.15d, 0);
            level().addFreshEntity(fallingBlockEntity);
            AABB selection = new AABB(px - 0.5f, minY, pz - 0.5f, px + 0.5f, maxY, pz + 0.5f);
            List<LivingEntity> hitEntities = level().getEntitiesOfClass(LivingEntity.class, selection);
            for (LivingEntity entity : hitEntities) {
                if (!isAlliedTo(entity) && entity != this) {
                    boolean flag = entity.hurt(level().damageSources().mobAttack(this), 11 * damage + Math.min(11 * damage, entity.getMaxHealth() * hpDamage));
                    if (flag) {
                        entity.setDeltaMovement(entity.getDeltaMovement().add(0.0d, airBorne * distance + level().random.nextDouble() * 0.15d, 0.0d));
                    }
                }
            }
        }
    }

    @Override
    public void die(DamageSource source) {
        if (!level().isClientSide() && !isDying()) {
            entityData.set(IS_DYING, true);
            deathAnimTicks = 0;
            setNoAi(true);
            setNoGravity(true);
            setDeltaMovement(Vec3.ZERO);
            setHealth(0.0f);
            return;
        }
        super.die(source);
    }

    @Override
    protected void tickDeath() {
        if (isDying()) {
            ++deathTime;
            ++deathAnimTicks;

            if (deathAnimTicks >= DEATH_ANIM_TICKS && !level().isClientSide()) {
                dropAllDeathLoot(damageSources().generic());
                remove(RemovalReason.KILLED);
            }
            return;
        }
        super.tickDeath();
    }
}