package net.weirdninja9.neo_prism.init;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.weirdninja9.neo_prism.NeoPrism;

import javax.annotation.Nullable;

public class ModDamageTypes {
    public static final ResourceKey<DamageType> VENGEANCE_DAMAGE =
            ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation(NeoPrism.MOD_ID, "vengeance"));
    public static final ResourceKey<DamageType> CUSTOM_FIRE_DAMAGE =
            ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation(NeoPrism.MOD_ID, "custom_fire_damage"));

    public static DamageSource vengeanceDamage(Level level, @Nullable Entity attacker) {
        return new DamageSource(level.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(VENGEANCE_DAMAGE), attacker);
    }
    public static DamageSource customFireDamage(Level level, @Nullable Entity attacker) {
        return new DamageSource(level.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(CUSTOM_FIRE_DAMAGE), attacker);
    }
}