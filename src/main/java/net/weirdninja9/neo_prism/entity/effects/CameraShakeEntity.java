package net.weirdninja9.neo_prism.entity.effects;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.network.NetworkHooks;
import net.weirdninja9.neo_prism.config.ModConfigHandler;
import net.weirdninja9.neo_prism.entity.ModEntities;

public class CameraShakeEntity extends Entity {
    private static final EntityDataAccessor<Float> RADIUS = SynchedEntityData.defineId(CameraShakeEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> MAGNITUDE = SynchedEntityData.defineId(CameraShakeEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> DURATION = SynchedEntityData.defineId(CameraShakeEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> FADE_DURATION = SynchedEntityData.defineId(CameraShakeEntity.class, EntityDataSerializers.INT);

    public CameraShakeEntity(EntityType<?> entityType, Level level) {
        super(entityType, level);
    }

    public CameraShakeEntity(Level level, Vec3 position, float radius, float magnitude, int duration, int fade_duration) {
        super(ModEntities.CAMERA_SHAKE_ENTITY.get(), level);
        setRadius(radius);
        setMagnitude(magnitude);
        setDuration(duration);
        setFadeDuration(fade_duration);
        setPos(position.x(), position.y(), position.z());
    }

    @OnlyIn(Dist.CLIENT)
    public float getShakeAmount(Player player, float delta) {
        float ticksDelta = tickCount + delta;
        float timeFrac = 1.0f - (ticksDelta - getDuration()) / (getFadeDuration() + 1.0f);
        float baseAmount = ticksDelta < getDuration() ? getMagnitude() : timeFrac * timeFrac * getMagnitude();
        Vec3 playerPos = player.getEyePosition(delta);
        float distFrac = (float) (1.0f - Mth.clamp(position().distanceTo(playerPos) / getRadius(), 0, 1));
        return baseAmount * distFrac * distFrac;
    }

    @Override
    public void tick() {
        super.tick();
        if (tickCount > getDuration() + getFadeDuration()) discard();
    }

    @Override
    public boolean displayFireAnimation() {
        return false;
    }

    @Override
    public boolean ignoreExplosion() {
        return true;
    }

    @Override
    protected void defineSynchedData() {
        getEntityData().define(RADIUS, 10.0f);
        getEntityData().define(MAGNITUDE, 1.0f);
        getEntityData().define(DURATION, 0);
        getEntityData().define(FADE_DURATION, 5);
    }

    public float getRadius() {
        return getEntityData().get(RADIUS);
    }

    public void setRadius(float radius) {
        getEntityData().set(RADIUS, radius);
    }

    public float getMagnitude() {
        return getEntityData().get(MAGNITUDE);
    }

    public void setMagnitude(float magnitude) {
        getEntityData().set(MAGNITUDE, magnitude);
    }

    public int getDuration() {
        return getEntityData().get(DURATION);
    }

    public void setDuration(int duration) {
        getEntityData().set(DURATION, duration);
    }

    public int getFadeDuration() {
        return getEntityData().get(FADE_DURATION);
    }

    public void setFadeDuration(int fadeDuration) {
        getEntityData().set(FADE_DURATION, fadeDuration);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        setRadius(tag.getFloat("radius"));
        setMagnitude(tag.getFloat("magnitude"));
        setDuration(tag.getInt("duration"));
        setFadeDuration(tag.getInt("fade_duration"));
        tickCount = tag.getInt("ticks_existed");
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putFloat("radius", getRadius());
        tag.putFloat("magnitude", getMagnitude());
        tag.putInt("duration", getDuration());
        tag.putInt("fade_duration", getFadeDuration());
        tag.putInt("ticks_existed", tickCount);
    }

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }

    public static void cameraShake(Level level, Vec3 position, float radius, float magnitude, int duration, int fadeDuration) {
        if (ModConfigHandler.CLIENT.visuals.camera.cameraShakeEnabled.get()) {
            if (!level.isClientSide) {
                CameraShakeEntity cameraShake = new CameraShakeEntity(level, position, radius, magnitude, duration, fadeDuration);
                level.addFreshEntity(cameraShake);
            }
        }
    }
}