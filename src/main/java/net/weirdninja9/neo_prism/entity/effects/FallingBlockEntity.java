package net.weirdninja9.neo_prism.entity.effects;

import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkHooks;
import net.weirdninja9.neo_prism.entity.ModEntities;
import org.joml.Quaternionf;

public class FallingBlockEntity extends Entity {
    private static final EntityDataAccessor<String> MODE = SynchedEntityData.defineId(FallingBlockEntity.class, EntityDataSerializers.STRING);
    private static final EntityDataAccessor<Float> ANIM_V_Y = SynchedEntityData.defineId(FallingBlockEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> DURATION = SynchedEntityData.defineId(FallingBlockEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<BlockState> BLOCK_STATE = SynchedEntityData.defineId(FallingBlockEntity.class, EntityDataSerializers.BLOCK_STATE);
    private static final EntityDataAccessor<Quaternionf> QUATERNION = SynchedEntityData.defineId(FallingBlockEntity.class, EntityDataSerializers.QUATERNION);
    public static float DROP_FACTORS = 0.1f;
    public static int MAX_ACTIVE = 600;
    public float animY = 0;
    public float prevAnimY = 0;

    public enum FallingMoveType {
        RENDER_MOVE, OVERALL_MOVE, SIMULATE_RUPTURE
    }

    public FallingBlockEntity(EntityType<?> entityType, Level level) {
        super(entityType, level);
    }

    public FallingBlockEntity(Level worldIn, BlockState blockState, float vy) {
        super(ModEntities.FALLING_BLOCK_ENTITY.get(), worldIn);
        setMode(FallingMoveType.RENDER_MOVE);
        setBlockState(blockState);
        setAnimVY(vy);
    }

    public FallingBlockEntity(Level level, double px, double py, double pz, BlockState blockState, int duration) {
        super(ModEntities.FALLING_BLOCK_ENTITY.get(), level);
        setMode(FallingMoveType.OVERALL_MOVE);
        setBlockState(blockState);
        setPos(px, py + (double) ((1.0f - getBbHeight()) / 2.0f), pz);
        setDuration(duration);
        xo = px;
        yo = py;
        zo = pz;
        setDeltaMovement(Vec3.ZERO);
    }

    public FallingBlockEntity(Level level, BlockState blockState, Quaternionf quaternionf, int duration, float vy) {
        super(ModEntities.FALLING_BLOCK_ENTITY.get(), level);
        setMode(FallingMoveType.SIMULATE_RUPTURE);
        setBlockState(blockState);
        setQuaternionf(quaternionf);
        setDuration(duration);
        setAnimVY(vy);
    }

    @Override
    protected void defineSynchedData() {
        entityData.define(BLOCK_STATE, Blocks.DIRT.defaultBlockState());
        entityData.define(MODE, FallingMoveType.RENDER_MOVE.toString());
        entityData.define(ANIM_V_Y, 1.0f);
        entityData.define(DURATION, 20);
        entityData.define(QUATERNION, new Quaternionf());
    }

    @Override
    public void tick() {
        if (getMode() != FallingMoveType.OVERALL_MOVE) setDeltaMovement(0, 0, 0);
        super.tick();
        if (tickCount >= MAX_ACTIVE) discard();
        if (getMode() == FallingMoveType.OVERALL_MOVE) {
            if (!isNoGravity()) {
                setDeltaMovement(getDeltaMovement().subtract(0.0d, DROP_FACTORS / 2, 0.0d));
            }
            move(MoverType.SELF, getDeltaMovement());
            setDeltaMovement(getDeltaMovement().scale(0.98d));
            if ((onGround() && tickCount > getDuration()) || tickCount > 300) {
                discard();
            }
        } else if (getMode() == FallingMoveType.RENDER_MOVE) {
            updateY(getAnimVY(), DROP_FACTORS);
        } else {
            float animVY = getAnimVY();
            if (animVY < 0 && tickCount <= getDuration()) {
                prevAnimY = animVY;
                return;
            }
            updateY(animVY, 0.2f);
         }
    }

    private void updateY(float animVY, float dropFactors) {
        prevAnimY = animY;
        animY += animVY;
        if (animY < -0.5) discard();
        setAnimVY(animVY - dropFactors);
    }

    @Override
    public void setDeltaMovement(double x, double y, double z) {
        if (getMode() == FallingMoveType.OVERALL_MOVE) {
            super.setDeltaMovement(x, y, z);
        }
    }

    @Override
    public void setDeltaMovement(Vec3 deltaMovement) {
        if (getMode() == FallingMoveType.OVERALL_MOVE) {
            super.setDeltaMovement(deltaMovement);
        }
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        BlockState blockState = getBlockState();
        tag.put("block_state", NbtUtils.writeBlockState(blockState));
        tag.putInt("duration", getDuration());
        tag.putInt("tickTimer", tickCount);
        tag.putFloat("vy", entityData.get(ANIM_V_Y));
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        setBlockState(NbtUtils.readBlockState(level().holderLookup(Registries.BLOCK), tag.getCompound("block_state")));
        setDuration(tag.getInt("duration"));
        tickCount = tag.getInt("tickTimer");
        setAnimVY(tag.getFloat("vy"));
    }

    @Override
    public boolean displayFireAnimation() {
        return false;
    }

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }

    public BlockState getBlockState() {
        return entityData.get(BLOCK_STATE);
    }

    public void setBlockState(BlockState blockState) {
        entityData.set(BLOCK_STATE, blockState);
    }

    public FallingMoveType getMode() {
        String mode = entityData.get(MODE);
        if (mode.isEmpty()) return FallingMoveType.RENDER_MOVE;
        return FallingMoveType.valueOf(mode);
    }

    public void setMode(FallingMoveType mode) {
        entityData.set(MODE, mode.toString());
    }

    public float getAnimVY() {
        return getEntityData().get(ANIM_V_Y);
    }

    public void setAnimVY(float vy) {
        getEntityData().set(ANIM_V_Y, vy);
    }

    public int getDuration() {
        return getEntityData().get(DURATION);
    }

    public void setDuration(int duration) {
        getEntityData().set(DURATION, duration);
    }

    public Quaternionf getQuaternionf() {
        return getEntityData().get(QUATERNION);
    }

    public void setQuaternionf(Quaternionf quaternionf) {
        getEntityData().set(QUATERNION, quaternionf);
    }
}