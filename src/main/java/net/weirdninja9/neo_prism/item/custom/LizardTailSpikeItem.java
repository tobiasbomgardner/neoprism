package net.weirdninja9.neo_prism.item.custom;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.weirdninja9.neo_prism.config.ModConfigHandler;
import net.weirdninja9.neo_prism.entity.entities.projectiles.ShardLizardTailSpike;

public class LizardTailSpikeItem extends Item {
    public LizardTailSpikeItem(Properties pProperties) {
        super(pProperties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack itemInHand = player.getItemInHand(hand);
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.ARROW_SHOOT, SoundSource.NEUTRAL, 0.5F, 0.4F / (level.getRandom().nextFloat() * 0.4F + 0.8F));
        if (!level.isClientSide) {
            ShardLizardTailSpike spike = new ShardLizardTailSpike(level, player);
            spike.setVariant(ModConfigHandler.COMMON.items.lizard.toolsAndWeapons.lizardTailSpike.thrownProjectileVariant.get());
            spike.setBaseDamage(ModConfigHandler.COMMON.items.lizard.toolsAndWeapons.lizardTailSpike.thrownProjectileBaseDamage.get());
            spike.setOwner(player);
            spike.setPickup(true);
            spike.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F, 2.0F, 1.0F);
            level.addFreshEntity(spike);
        }

        player.awardStat(Stats.ITEM_USED.get(this));
        if (ModConfigHandler.COMMON.items.lizard.toolsAndWeapons.lizardTailSpike.isSpikeConsumedOnUse.get() == true) {
            if (!player.getAbilities().instabuild) {
                itemInHand.shrink(1);
            }
        }

        return InteractionResultHolder.sidedSuccess(itemInHand, level.isClientSide);
    }
}