package net.weirdninja9.neo_prism.event;

import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.weirdninja9.neo_prism.NeoPrism;
import net.weirdninja9.neo_prism.entity.entities.origins.IAnimatedBoss;

@Mod.EventBusSubscriber(modid = NeoPrism.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class ForgeEvents {
    @SubscribeEvent
    public static void addDamage(LivingHurtEvent event) {
        if (!(event.getEntity() instanceof IAnimatedBoss iBoss)) return;
        iBoss.addDamage(event.getAmount(), event.getSource());
    }
}