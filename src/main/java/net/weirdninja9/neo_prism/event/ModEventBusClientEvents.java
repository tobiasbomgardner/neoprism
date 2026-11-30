package net.weirdninja9.neo_prism.event;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.weirdninja9.neo_prism.NeoPrism;
import net.weirdninja9.neo_prism.entity.client.ModModelLayers;
import net.weirdninja9.neo_prism.entity.client.models.miniboss.ShardLizardCommanderModel;
import net.weirdninja9.neo_prism.entity.client.models.mobs.*;


@Mod.EventBusSubscriber(modid = NeoPrism.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ModEventBusClientEvents {
    @SubscribeEvent
    public static void registerLayer(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(ModModelLayers.SHARD_LIZARD_SCOUT_LAYER, ShardLizardScoutModel::createBodyLayer);
        event.registerLayerDefinition(ModModelLayers.SHARD_LIZARD_CHARGER_LAYER, ShardLizardChargerModel::createBodyLayer);
        event.registerLayerDefinition(ModModelLayers.SHARD_LIZARD_SLASHER_LAYER, ShardLizardSlasherModel::createBodyLayer);
        event.registerLayerDefinition(ModModelLayers.SHARD_LIZARD_THRASHER_LAYER, ShardLizardThrasherModel::createBodyLayer);
        event.registerLayerDefinition(ModModelLayers.SHARD_LIZARD_SPIKE_THROWER_LAYER, ShardLizardSpikeThrowerModel::createBodyLayer);
        event.registerLayerDefinition(ModModelLayers.SHARD_LIZARD_TAIL_SPIKE_LAYER, ShardLizardTailSpikeModel::createBodyLayer);
        event.registerLayerDefinition(ModModelLayers.SHARD_LIZARD_COMMANDER_LAYER, ShardLizardCommanderModel::createBodyLayer);
    }
}