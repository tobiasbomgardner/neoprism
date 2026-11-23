package net.tobias.neo_prism.client.durability_tooltip;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;
import net.tobias.neo_prism.config.ModConfigHandler;

import java.util.List;

@Mod.EventBusSubscriber(value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class DurabilityTooltipClient {

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void onItemTooltip(ItemTooltipEvent event) {
        ItemStack item = event.getItemStack();
        TooltipFlag flag = event.getFlags();
        List<Component> lines = event.getToolTip();
        if ((!ModConfigHandler.CLIENT.durabilityTooltip.onlyVanilla.get() || ForgeRegistries.ITEMS.getKey(item.getItem()).getNamespace().equals("minecraft"))
                && (ModConfigHandler.CLIENT.durabilityTooltip.showIfNotDamaged.get() || item.isDamaged())
                && item.isDamageableItem() && (!flag.isAdvanced() || !item.isDamaged())) {
            int maxDurability = item.getMaxDamage();
            int durability = item.getDamageValue();
            if (ModConfigHandler.CLIENT.durabilityTooltip.showWhenBroken.get() || durability > 0) {
                ModConfigHandler.CLIENT.durabilityTooltip.tooltipStyle.get().appendTooltip(lines, durability, maxDurability);
            }
        }
    }
}
