package net.tobias.neo_prism.entity.entities.origins;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.ForgeEventFactory;
import net.tobias.neo_prism.block.ModBlocks;
import net.tobias.neo_prism.util.MathUtils;

import java.util.Random;

public class IAnimatedBoss extends IAnimatedMonster {
    private BlockPos homePos;
    public final int REDUCED_DAMAGE_TICKS = 100;
    public final int DAMAGE_ADAPTION_TICKS = 60;
    public final int INACTIVE_TICKS = 260;
    public final int RETURN_TO_SPAWN_TICKS = 100;
    public int reducedDamageTicks = REDUCED_DAMAGE_TICKS;
    public int damageAdaptionTicks = DAMAGE_ADAPTION_TICKS;
    public int inActiveTicks = INACTIVE_TICKS;
    public int returnToSpawnTicks = RETURN_TO_SPAWN_TICKS;
    public int damageTimeFactor = 100;
    int hurtCD = 0;
    private static final int HURT_COOLDOWN = 30;
    float totalDamageTaken = 0;
    private boolean loadedFromNBT = false;
    public int hurtCount = 0;
    public Random random1 = new Random();

    public IAnimatedBoss(EntityType<? extends Monster> entityType, Level level) {
        super(entityType, level);
        setMaxUpStep(1.5f);
        setPersistenceRequired();
    }

    @Override
    public void readAdditionalSaveData(CompoundTag pCompound) {
        float x = pCompound.getInt("posX");
        float y = pCompound.getInt("posY");
        float z = pCompound.getInt("posZ");
        BlockPos blockPos = new BlockPos((int) x, (int) y, (int) z);
        setHomePos(blockPos);
        super.readAdditionalSaveData(pCompound);
        if (pCompound.contains("_td")) {
            long encrypted = pCompound.getLong("_td");
            int bits = (int) (encrypted ^ 0x5F3759DF);
            float loaded = Float.intBitsToFloat(bits);
            totalDamageTaken = Math.max(0.0F, Math.min(loaded, getMaxHealth()));
            loadedFromNBT = true;
        }
    }

    @Override
    public void addAdditionalSaveData(CompoundTag pCompound) {
        pCompound.putInt("posX", getHomePos().getX());
        pCompound.putInt("posY", getHomePos().getY());
        pCompound.putInt("posZ", getHomePos().getZ());
        super.addAdditionalSaveData(pCompound);
        int bits = Float.floatToIntBits(totalDamageTaken);
        long encrypted = (long) bits ^ 0x5F3759DF;
        pCompound.putLong("_td", encrypted);
    }

    public BlockPos getHomePos() {
        return homePos;
    }

    public void setHomePos(BlockPos newHomePos) {
        homePos = newHomePos;
    }

    @Override
    public void tick() {
        if (!level().isClientSide()) {
            if (hurtCD > 0) hurtCD--;
            if (getHealth() > 0.0f) super.setHealth(getHealth());
            if (targetIsNotNull()) inActiveTicks = INACTIVE_TICKS;
            if (returnToSpawnTicks > 0 && inActiveTicks <= 0 && getHomePos().distToCenterSqr(position()) >= 255) returnToSpawnTicks--;
            if (reducedDamageTicks > 0) reducedDamageTicks--;
            if (damageAdaptionTicks > 0) damageAdaptionTicks--;
            if (damageAdaptionTicks == 0) setDamageTimeFactor(100);
            if (target() == null && !level().isClientSide && inActiveTicks > 0) inActiveTicks--;
            if (inActiveTicks <= 0 && returnToSpawnTicks <= 0 && !level().isClientSide && getHomePos().distToCenterSqr(position()) >= 255) {
                moveToBlockPos(getHomePos());
                returnToSpawnTicks = RETURN_TO_SPAWN_TICKS;
            }
            super.tick();
        }
    }

    @Override
    public void aiStep() {
        super.aiStep();
    }

    @Override
    public void onAddedToWorld() {
        super.onAddedToWorld();
        setPersistenceRequired();
    }

    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor levelAccessor, DifficultyInstance difficulty, MobSpawnType type, SpawnGroupData spawnData, CompoundTag tag) {
        SpawnGroupData data =  super.finalizeSpawn(levelAccessor, difficulty, type, spawnData, tag);
        setHomePos(blockPosition());
        return data;
    }

    public double damageCap() {
        return 21.0d;
    }

    public float damageReduction() {
        return 1.0f;
    }

    public double healthMultiplier() {
        return 1.0d;
    }

    public double damageMultiplier() {
        return 1.0d;
    }

    public double baseDamage() {
        return 10.0d;
    }

    public double baseHealth() {
        return 20.0d;
    }

    public void moveToBlockPos(BlockPos newHomePos) {
        moveTo(newHomePos, getYRot(), getXRot());
    }

    @Override
    public boolean addEffect(MobEffectInstance effectInstance, Entity entity) {
        return false;
    }

    public double antiCheeseDistance() {
        return 15.0d;
    }

    public static float entityBasedHpDamage(LivingEntity entity, float percentage) {
        return entity.getMaxHealth() * MathUtils.toPercent(percentage);
    }

    public static float toPercent(float percentage) {
        return (float) (percentage * 0.01);
    }

    public boolean damageReductionSystem() {
        return false;
    }

    public boolean damageAdaptionSystem() {
        return false;
    }

    public int adaptionFactor() {
        return 10;
    }

    public int damageTime() {
        return Math.max(20, damageTimeFactor);
    }

    public void setDamageTimeFactor(int amount) {
        damageTimeFactor = amount;
    }

    @Override
    public void setHealth(float newHealth) {
        if (level().isClientSide()) {
            super.setHealth(newHealth);
            return;
        }
        if (tickCount == 0) {
            super.setHealth(getMaxHealth());
        }
    }

    public void addDamage(float amount, DamageSource source) {
        float maxAllowed = (float) damageCap();
        float clamped = Math.min(amount, maxAllowed);

        if (source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) clamped = amount;
        if (clamped <= 0.0f) return;

        float finalDamage = getDamageAfterArmorAbsorb(source, clamped);
        finalDamage = getDamageAfterMagicAbsorb(source, clamped);
        if (finalDamage <= 0.0f) return;

        totalDamageTaken += finalDamage;
        super.setHealth(getHealth());

        hurtCD = HURT_COOLDOWN;
        if (getHealth() <= 0.0f) {
            die(source);
        }
    }

    @Override
    public float getHealth() {
        if (level().isClientSide()) {
            return super.getHealth();
        }
        return Math.max(0.0f, getMaxHealth() - totalDamageTaken);
    }

    @Override
    public boolean isDeadOrDying() {
        return getHealth() <= 0.0f;
    }

    @Override
    public boolean isAlive() {
        return getHealth() > 0.0f && !isRemoved();
    }

    @Override
    public void heal(float amount) {
        if (level().isClientSide()) {
            super.heal(amount);
            return;
        }
        if (amount <= 0.0f || totalDamageTaken <= 0.0f) return;
        totalDamageTaken = Math.max(0.0f, totalDamageTaken - amount);
        super.setHealth(getHealth());
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            return super.hurt(source, amount);
        } else {
            amount = (float) Math.min(damageCap(), amount);
        }
        if (reducedDamage()) amount *= Mth.clamp(toPercent(reducedDamageTicks), 0.5f, amount);
        if (source.is(DamageTypes.FALL) || source.is(DamageTypes.DROWN) || source.is(DamageTypeTags.IS_FIRE) ||
                source.is(DamageTypes.FREEZE) || source.is(DamageTypes.FREEZE)) return false;
        if (target() != null && (distanceTo(target()) > antiCheeseDistance() &&
                !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY))) return false;
        boolean hurt = super.hurt(source, amount);
        if (hurt) {
            damageAdaptionTicks = DAMAGE_ADAPTION_TICKS;
            damageTimeFactor -= adaptionFactor();
            if (hurtCount >= 2) {
                hurtCount = 0;
                if (!level().isClientSide) {
//                    if (ForgeEventFactory.getMobGriefingEvent(level(), this)) {
                        breakCheeseBlocks();
//                    }
                }
            }
            hurtCount++;
        }
        return hurt;
    }

    public boolean reducedDamage() {
        return damageTime() < 100;
    }

    @Override
    public boolean isPushedByFluid() {
        return false;
    }

    @Override
    public void updateFluidHeightAndDoFluidPushing() {}

    @Override
    public void travel(Vec3 travelVector) {
        if (isEffectiveAi() && isInFluidType()) {
            moveRelative(getSpeed(), travelVector);
            move(MoverType.SELF, getDeltaMovement());
            setDeltaMovement(getDeltaMovement().scale(0.8d));
        } else {
            super.travel(travelVector);
        }
    }

    @Override
    public boolean canFreeze() {
        return false;
    }

    public boolean canPlayerHearMusic(Player player) {
        return player != null
                && canAttack(player)
                && distanceTo(player) < 100;
    }

    protected boolean canPlayMusic() {
        return !isSilent() && targetIsNotNull();
    }

    public SoundEvent getBossMusic() {
        return null;
    }

    public void attractParticles(ParticleOptions particleOptions, int cap, int reps, float vec, float offset, float startY, float endY, float velocity) {
        float f = Mth.cos(yBodyRot * ((float) Math.PI / 180F));
        float f1 = Mth.sin(yBodyRot * ((float) Math.PI / 180F));
        double theta = (yBodyRot) * (Math.PI / 180);
        theta += Math.PI / 2;
        double vecX = Math.cos(theta);
        double vecZ = Math.sin(theta);

        int rX = random1.nextInt(-cap, cap);
        int rZ = random1.nextInt(-cap, cap);

        float f2 = (random.nextFloat() - 0F) * 0.5F;
        double d1 = getX() + rX;
        double d2 = getY() + startY + f2;

        double d3 = getZ() + rZ;
        Vec3 vec3 = new Vec3(d1, d2, d3);
        Vec3 vec4 = new Vec3(getX() + vec * vecX + f * offset, position().y + endY, getZ() + vec * vecZ + f1 * offset);
        Vec3 vf = vec4.subtract(vec3);
        Vec3 v = vf.scale(velocity);
        for (int i = 0; i <= reps; i++) {
            if (level().isClientSide) {
                level().addParticle(particleOptions, d1, d2, d3, v.x, v.y, v.z);
            }
        }
    }

    private void breakCheeseBlocks() {
//        if (!level().getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING)) {
//            return;
//        }
        boolean flag = false;
        float inflate = 1.0f;
        AABB aabb = getBoundingBox().inflate(inflate, inflate, inflate);

        for (BlockPos blockPos : BlockPos.betweenClosed(Mth.floor(aabb.minX), Mth.floor(getY()), Mth.floor(aabb.minZ), Mth.floor(getZ()), Mth.floor(aabb.minY), Mth.floor(getY()))) {
            BlockState blockState = level().getBlockState(blockPos);
            if (!blockState.is(ModBlocks.ALL.get("indestructible_block").get())) {
                flag = level().destroyBlock(blockPos, false, this) || flag;
            }

        }
    }
}