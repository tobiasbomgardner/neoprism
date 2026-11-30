package net.weirdninja9.neo_prism;

import com.mojang.logging.LogUtils;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterParticleProvidersEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.config.ModConfigEvent;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.event.lifecycle.FMLLoadCompleteEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.weirdninja9.neo_prism.config.ModConfigHandler;
import net.weirdninja9.neo_prism.effects.ModEffects;
import net.weirdninja9.neo_prism.entity.ModEntities;
import net.weirdninja9.neo_prism.entity.client.renders.EmptyRenderer;
import net.weirdninja9.neo_prism.entity.client.renders.effect_renders.FallingBlockRenderer;
import net.weirdninja9.neo_prism.entity.client.renders.mobs.*;
import net.weirdninja9.neo_prism.entity.client.renders.mobs.miniboss.ShardLizardCommanderRenderer;
import net.weirdninja9.neo_prism.item.ModItems;
import net.weirdninja9.neo_prism.block.ModBlocks;
import net.weirdninja9.neo_prism.item.ModSpawnEggs;
import net.weirdninja9.neo_prism.particles.ModParticles;
import net.weirdninja9.neo_prism.particles.custom.Flame;
import net.weirdninja9.neo_prism.sounds.ModSounds;
import net.weirdninja9.neo_prism.worldgen.structures.processors.ModProcessors;
import org.slf4j.Logger;

@Mod(NeoPrism.MOD_ID)
public class NeoPrism {
    public static final String MOD_ID = "neo_prism";
    public static final Logger LOGGER = LogUtils.getLogger();

    public NeoPrism(FMLJavaModLoadingContext context) {
        final IEventBus bus = context.getModEventBus();
        ModEntities.register(bus);
        ModSpawnEggs.register(bus);
        ModItems.register(bus);
        ModCreativeModeTabs.register(bus);
        ModEffects.register(bus);
        ModSounds.register(bus);
        ModBlocks.register(bus);
        ModParticles.register(bus);
        ModProcessors.register(bus);
//        ModBlockEntities.register(bus);
//        ModStructures.register(bus);
        ModLoadingContext.get().registerConfig(ModConfig.Type.CLIENT, ModConfigHandler.CLIENT_SPEC);
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, ModConfigHandler.COMMON_SPEC);
        bus.addListener(this::setUp);
        bus.addListener(this::clientSetup);
        bus.addListener(this::complete);
        bus.addListener(this::onModConfigInit);
    }

    private void setUp(final FMLCommonSetupEvent event) {
        MinecraftForge.EVENT_BUS.register(this);
    }

    private void clientSetup(final FMLClientSetupEvent event) {}

    private void complete(final FMLLoadCompleteEvent event) {}

    private void onModConfigInit(final ModConfigEvent event) {
        ModConfig config = event.getConfig();
        if (config.getSpec() == ModConfigHandler.COMMON_SPEC) {
            ModConfigHandler.Common.Item.Prismatic.ToolsAndWeapons item = ModConfigHandler.COMMON.items.prismatic.toolsAndWeapons;
            updateItem(item.prismLighter);
        }
    }

    private void updateItem(ModConfigHandler.Common.Item.Prismatic.ToolsAndWeapons.PrismLighter itemConfig) {
        itemConfig.durability = itemConfig.maxDurability.get();
    }

    @Mod.EventBusSubscriber(modid = MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static class ClientModEvents {
        @SubscribeEvent
        public static void onClientSetup(FMLClientSetupEvent event) {
            EntityRenderers.register(ModEntities.SHARD_LIZARD_SCOUT.get(), ShardLizardScoutRenderer::new);
            EntityRenderers.register(ModEntities.SHARD_LIZARD_CHARGER.get(), ShardLizardChargerRenderer::new);
            EntityRenderers.register(ModEntities.SHARD_LIZARD_SLASHER.get(), ShardLizardSlasherRenderer::new);
            EntityRenderers.register(ModEntities.SHARD_LIZARD_THRASHER.get(), ShardLizardThrasherRenderer::new);
            EntityRenderers.register(ModEntities.SHARD_LIZARD_SPIKE_THROWER.get(), ShardLizardSpikeThrowerRenderer::new);
            EntityRenderers.register(ModEntities.SHARD_LIZARD_TAIL_SPIKE.get(), ShardLizardTailSpikeRenderer::new);
            EntityRenderers.register(ModEntities.SHARD_LIZARD_COMMANDER.get(), ShardLizardCommanderRenderer::new);
            EntityRenderers.register(ModEntities.CAMERA_SHAKE_ENTITY.get(), EmptyRenderer::new);
            EntityRenderers.register(ModEntities.FALLING_BLOCK_ENTITY.get(), FallingBlockRenderer::new);
        }

        @SubscribeEvent
        public static void registerParticleFactories(RegisterParticleProvidersEvent event) {
            event.registerSpriteSet(ModParticles.FLAME.get(), Flame.Provider::new);
        }
    }
}
