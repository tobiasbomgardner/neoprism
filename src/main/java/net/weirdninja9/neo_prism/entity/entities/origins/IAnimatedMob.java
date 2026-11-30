package net.weirdninja9.neo_prism.entity.entities.origins;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class IAnimatedMob extends IAnimatedMonster {
    public IAnimatedMob(EntityType<? extends Monster> entityType, Level level) {
        super(entityType, level);
    }

    @Override
    public ItemEntity spawnAtLocation(ItemStack itemStack) {
        ItemEntity itemEntity = spawnAtLocation(itemStack, 0.0f);
        if (itemEntity != null) {
            itemEntity.setGlowingTag(true);
            itemEntity.setExtendedLifetime();
        }
        return itemEntity;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (source.is(DamageTypes.FALL)) return false;
        if (source.is(DamageTypes.IN_WALL)) return false;
        return super.hurt(source, amount);
    }
}