package net.weirdninja9.neo_prism.util;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

import java.util.UUID;

public class EntityUtil {
    public static final UUID HEALTH_MULT_UUID =
            UUID.fromString("9513569b-57b6-41f5-814e-bdc49b92800f");
    public static final UUID DAMAGE_MULT_UUID =
            UUID.fromString("22653B89-116E-49DC-9B6B-9971489B5BE5");

    public static void applyHealthMultiplier(LivingEntity livingEntity, double healthMultiplier) {
        if (livingEntity.level().isClientSide) return;
        AttributeInstance maxHp = livingEntity.getAttribute(Attributes.MAX_HEALTH);
        if (maxHp == null) return;
        if (livingEntity.getHealth() != livingEntity.getMaxHealth() || (livingEntity.getHealth() != livingEntity.getMaxHealth() && livingEntity.getHealth() != maxHp.getBaseValue()))
            return;
        if (maxHp.getModifier(HEALTH_MULT_UUID) != null) {
            maxHp.removeModifier(HEALTH_MULT_UUID);
        }
        double amount = healthMultiplier - 1.0;
        if (amount != 0.0) {
            AttributeModifier modifier = new AttributeModifier(
                    HEALTH_MULT_UUID,
                    "config_health_multiplier",
                    amount,
                    AttributeModifier.Operation.MULTIPLY_TOTAL
            );
            maxHp.addPermanentModifier(modifier);
            livingEntity.setHealth(livingEntity.getMaxHealth());
        }

        livingEntity.setHealth(Math.min(livingEntity.getHealth(), livingEntity.getMaxHealth()));
    }
}