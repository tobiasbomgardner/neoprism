package net.weirdninja9.neo_prism.entity.entities.mobs.shardlizards;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.Containers;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.npc.InventoryCarrier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import net.weirdninja9.neo_prism.NeoPrism;
import net.weirdninja9.neo_prism.config.ModConfigHandler;
import net.weirdninja9.neo_prism.entity.entities.origins.AbstractShardLizard;
import net.weirdninja9.neo_prism.entity.entities.origins.IShardLizard;
import net.weirdninja9.neo_prism.item.ModArmorMaterials;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.weirdninja9.neo_prism.entity.ai.shard_lizards.goals.mobs.scout.SLScoutAttackGoal;
import net.weirdninja9.neo_prism.item.ModItems;
import net.weirdninja9.neo_prism.util.EntityUtil;

import javax.annotation.Nullable;

public class ShardLizardScout extends AbstractShardLizard implements InventoryCarrier, IShardLizard {
    private final SimpleContainer inventory = new SimpleContainer(3);
    private static final EntityDataAccessor<Boolean> SHEDING_SCALE =
            SynchedEntityData.defineId(ShardLizardScout.class, EntityDataSerializers.BOOLEAN);
    private static final int SHED_SCALE_ANIMATION_TICKS = 60;

    public final AnimationState shedScaleAnimationState = new AnimationState();
    public final AnimationState biteAnimationState = new AnimationState();
    private int shedScaleAnimationTicks = 0;
    private boolean shouldDropLizardScale = false;

    public ShardLizardScout(EntityType<? extends Monster> entityType, Level level) {
        super(entityType, level);
        setCanPickUpLoot(true);
        xpReward = 10;
        DEATH_ANIM_TICKS = 40;
    }

    public ModConfigHandler.Common.Mob.ShardLizards.Scout getConfig() {
        return super.getBaseConfig().scout;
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
        return new AnimationState[] {idleAnimationState, deathAnimationState, attackAnimationState, biteAnimationState,
                shedScaleAnimationState};
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(SHEDING_SCALE, false);
    }

    public boolean isShedingScale() {
        return entityData.get(SHEDING_SCALE);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new SLScoutAttackGoal(this));
        goalSelector.addGoal(2, new WaterAvoidingRandomStrollGoal(this, 1.1D));

        targetSelector.addGoal(0, new NearestAttackableTargetGoal<>(this, LivingEntity.class, 32, true, false,
                target -> target instanceof Player player
                        && !getConfig().attackFullScaleSet.get()
                        && (getTarget() == player
                        || getLastHurtByMob() == player
                        || !isWearingLizardScaleFullSet(player))));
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

    @Override
    public boolean canAttack(LivingEntity attacker) {
        if (attacker instanceof Player player) {
            if (!getConfig().attackFullScaleSet.get()
                    && isWearingLizardScaleFullSet(player)
                    && getTarget() != player
                    && getLastHurtByMob() != player) {
                return false;
            }
        }
        return !attacker.is(this) && super.canAttack(attacker);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        boolean hurt = super.hurt(source, amount);
        if (getConfig().alertWhenHurt.get()) {
            if (hurt && !level().isClientSide && source.getEntity() instanceof LivingEntity attacker && !(attacker instanceof AbstractShardLizard)) {
                alertNearbyLizardEntities(attacker);
            }
        }
        return hurt;
    }

    private void alertNearbyLizardEntities(LivingEntity attacker) {
        AABB alertBox = new AABB(getX() - 30.0D, getY() - 20.0D, getZ() - 30.0D,
                getX() + 30.0D, getY() + 20.0D, getZ() + 30.0D);

        if (attacker == null) return;

        for (AbstractShardLizard abstractShardLizard : level().getEntitiesOfClass(AbstractShardLizard.class, alertBox,
                other -> other != this)) {
            abstractShardLizard.setTarget(attacker);
            abstractShardLizard.setLastHurtByMob(attacker);
        }
    }

    private static boolean isWearingLizardScaleFullSet(Player player) {
        ItemStack helmet = player.getInventory().getArmor(3);
        ItemStack chestplate = player.getInventory().getArmor(2);
        ItemStack leggings = player.getInventory().getArmor(1);
        ItemStack boots = player.getInventory().getArmor(0);

        if (helmet.isEmpty() || chestplate.isEmpty() || leggings.isEmpty() || boots.isEmpty()) return false;

        return armorIsLizardScale(helmet) && armorIsLizardScale(chestplate)
                && armorIsLizardScale(leggings) && armorIsLizardScale(boots);
    }

    private static boolean armorIsLizardScale(ItemStack stack) {
        if (!(stack.getItem() instanceof ArmorItem armorItem)) return false;
        return armorItem.getMaterial() == ModArmorMaterials.LIZARD_SCALE;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 50.0f)
                .add(Attributes.ARMOR, 5.0f)
                .add(Attributes.ARMOR_TOUGHNESS, 2.0f)
                .add(Attributes.ATTACK_DAMAGE, 3.0f)
                .add(Attributes.ATTACK_SPEED, 2.0f)
                .add(Attributes.ATTACK_KNOCKBACK, 0.0f)
                .add(Attributes.FOLLOW_RANGE, 50.0f)
                .add(Attributes.KNOCKBACK_RESISTANCE, 3.0f)
                .add(Attributes.MOVEMENT_SPEED, 0.3f);
    }

    @Override
    public SimpleContainer getInventory() {
        return inventory;
    }

    protected void pickUpItem(ItemEntity itemEntity) {
        ItemStack item = itemEntity.getItem();
        if (wantsToPickUp(item)) {
            SimpleContainer container = getInventory();
            if (!container.canAddItem(item)) return;

            onItemPickup(itemEntity);
            int count = item.getCount();
            ItemStack itemStack = container.addItem(item);
            take(itemEntity, count - itemStack.getCount());
            if (itemStack.isEmpty()) {
                itemEntity.discard();
            } else {
                item.setCount(itemStack.getCount());
            }
        }
    }

    public boolean wantsToPickUp(ItemStack item) {
        return !item.isEmpty() && ModItems.getShards().stream().anyMatch(item::is);
    }

    public void tick() {
        super.tick();
        if (isDying()) {
            return;
        }

        if (!level().isClientSide && target() instanceof Player player
                && !getConfig().attackFullScaleSet.get()
                && isWearingLizardScaleFullSet(player)
                && getLastHurtByMob() != player) setTarget(null);

        if (isShedingScale()) {
            getNavigation().stop();
            attackAnimationState.stop();
            ++shedScaleAnimationTicks;
            if (shedScaleAnimationTicks >= SHED_SCALE_ANIMATION_TICKS) {
                entityData.set(SHEDING_SCALE, false);
                shedScaleAnimationTicks = 0;
                if (shouldDropLizardScale) {
                    shouldDropLizardScale = false;
                    ItemStack drop = new ItemStack(ModItems.ALL.get("lizard_scale").get());
                    ItemEntity itemEntity = new ItemEntity(level(),
                            position().x + 0.5, position().y + 1.0,
                            position().z + 0.5, drop);
                    itemEntity.setGlowingTag(true);
                    itemEntity.setExtendedLifetime();
                    level().addFreshEntity(itemEntity);
                    setSpeed(0.3f);
                }
            }
            return;
        }

        if (!level().isClientSide) {
            int requiredShards = getConfig().requiredShardCountForReward.get();
            if (requiredShards > 0) {
                int totalItemCount = 0;
                for (int cnt = 0; cnt < inventory.getContainerSize(); cnt++) {
                    totalItemCount += inventory.getItem(cnt).getCount();
                }
                if (totalItemCount >= requiredShards) {
                    int itemsRemoved = 0;
                    for (int cnt = 0; cnt < inventory.getContainerSize(); cnt++) {
                        int leftToRemove = requiredShards - itemsRemoved;
                        int itemCount = inventory.getItem(cnt).getCount();
                        int remove = 0;
                        if (leftToRemove >= itemCount) remove = itemCount;
                        else remove = leftToRemove;
                        inventory.removeItem(cnt, remove);
                        itemsRemoved += remove;

                        if (itemsRemoved == requiredShards) {
                            setSpeed(0.0f);
                            entityData.set(SHEDING_SCALE, true);
                            shedScaleAnimationTicks = 0;
                            shouldDropLizardScale = true;
                            break;
                        }
                    }
                }
            }
        }
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        writeInventoryToTag(tag);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        readInventoryFromTag(tag);
    }

    public void setUpAnimationStates() {
        if (isDying()) {
            idleAnimationState.stop();
            shedScaleAnimationState.stop();
            biteAnimationState.stop();
            if (!deathAnimationState.isStarted()) {
                deathAnimationState.start(tickCount);
            }
            return;
        }

        deathAnimationState.stop();

        if (isShedingScale()) {
            idleAnimationState.stop();
            biteAnimationState.stop();
            if (!shedScaleAnimationState.isStarted()) {
                shedScaleAnimationState.start(tickCount);
            }
            return;
        }

        shedScaleAnimationState.stop();

        if (isAttacking()) {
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
    public float getAttackAnimDurationTicks() {
        return 20.0f;
    }

    @Override
    protected void dropCustomDeathLoot(DamageSource damageSource, int lootingLevel, boolean recentlyHit) {
        super.dropCustomDeathLoot(damageSource, lootingLevel, recentlyHit);

        if (!level().isClientSide) {
            Containers.dropContents(level(), this, inventory);
            inventory.clearContent();
        }
    }

    @Override
    public ResourceLocation getDefaultLootTable() {
        return new ResourceLocation(NeoPrism.MOD_ID, "entities/shard_lizards/scout");
    }
}