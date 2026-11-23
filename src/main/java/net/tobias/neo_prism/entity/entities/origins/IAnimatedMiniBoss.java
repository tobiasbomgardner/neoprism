package net.tobias.neo_prism.entity.entities.origins;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.ForgeEventFactory;
import net.tobias.neo_prism.block.ModBlocks;

import java.util.Iterator;

public class IAnimatedMiniBoss extends IAnimatedMob {
    public static int INACTIVE_TICKS = 260;
    public static int RETURN_TO_SPAWN_TICKS = 100;
    public int inActiveTicks = INACTIVE_TICKS;
    public int returnToSpawnTicks = RETURN_TO_SPAWN_TICKS;
    public final int REDUCED_DAMAGE_TICKS = 100;
    public final int TICKS_WITHOUT_TARGET = 60;
    public int reducedDamageTicks = REDUCED_DAMAGE_TICKS;
    public int ticksWithoutTarget = TICKS_WITHOUT_TARGET;
    public int hurtCount = 0;
    private BlockPos homePos;

    public IAnimatedMiniBoss(EntityType<? extends Monster> entityType, Level level) {
        super(entityType, level);
        setPersistenceRequired();
    }

    public BlockPos getHomePos() {
        return homePos;
    }

    public void setHomePos(BlockPos newHomePos) {
        homePos = newHomePos;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        tag.putInt("homeX", getHomePos().getX());
        tag.putInt("homeY", getHomePos().getY());
        tag.putInt("homeZ", getHomePos().getZ());
        super.addAdditionalSaveData(tag);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        int x = tag.getInt("homeX");
        int y = tag.getInt("homeY");
        int z = tag.getInt("homeZ");
        BlockPos newHomePos = new BlockPos(x, y, z);
        setHomePos(newHomePos);
        super.readAdditionalSaveData(tag);
    }

    public void regainHealthWithoutTarget(float amount, float speed) {
        if (!level().isClientSide) {
            if (!targetIsNotNull() && ticksWithoutTarget > 0 && !isAttacking()) {
                --ticksWithoutTarget;
            }
            if (ticksWithoutTarget <= 0 && !targetIsNotNull()) {
                if (tickCount % speed == 0) {
                    heal(amount);
                }
            }
            if (targetIsNotNull()) {
                ticksWithoutTarget = TICKS_WITHOUT_TARGET;
            }
        }
    }

    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor levelAccessor, DifficultyInstance difficulty, MobSpawnType type, SpawnGroupData spawnData, CompoundTag tag) {
        SpawnGroupData data =  super.finalizeSpawn(levelAccessor, difficulty, type, spawnData, tag);
        setHomePos(blockPosition());
        return data;
    }

    @Override
    public void tick() {
        if (targetIsNotNull()) inActiveTicks = INACTIVE_TICKS;
        if (inActiveTicks > 0) inActiveTicks--;
        if (returnToSpawnTicks > 0 && inActiveTicks <= 0 && getHomePos().distToCenterSqr(position()) >= 255) returnToSpawnTicks--;
        if (reducedDamageTicks > 0) reducedDamageTicks--;
        regainHealthWithoutTarget(20, 15);
        if (target() == null && !level().isClientSide && inActiveTicks > 0) inActiveTicks--;
        if (inActiveTicks <= 0 && returnToSpawnTicks <= 0 && !level().isClientSide && getHomePos().distToCenterSqr(position()) >= 255) {
            moveToBlockPos(getHomePos());
            returnToSpawnTicks = RETURN_TO_SPAWN_TICKS;
        }
        super.tick();
    }

    public void moveToBlockPos(BlockPos moveToPos) {
        moveTo(moveToPos, getYRot(), getXRot());
    }

    public double damageCap() {
        return 15.0d;
    }

    public float damageReduction() {
        return 1.0f;
    }

    public boolean canApplyMobEffect(MobEffectInstance effectInstance) {
        return false;
    }

    @Override
    public void onAddedToWorld() {
        super.onAddedToWorld();
        setPersistenceRequired();
    }

    @Override
    public boolean shouldDespawnInPeaceful() {
        return false;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (isTargetCheesing(-4, 4)) return false;
        if (reducedDamageTicks <= 0) {
            reducedDamageTicks = REDUCED_DAMAGE_TICKS;
        }
        if (source.is(DamageTypes.FALL)) return false;
        if ((source.is(DamageTypeTags.BYPASSES_INVULNERABILITY) || source.is(DamageTypes.MAGIC)) && reducedDamageTicks > 0) {
            amount *= damageReduction();
        }
        if (source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            return super.hurt(source, amount);
        } else {
            amount = (float) Math.min(damageCap(), amount);
        }
        boolean hurt = super.hurt(source, amount);
        if (hurt) {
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