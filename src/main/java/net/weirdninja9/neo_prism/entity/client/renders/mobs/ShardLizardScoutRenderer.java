package net.weirdninja9.neo_prism.entity.client.renders.mobs;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.weirdninja9.neo_prism.NeoPrism;
import net.weirdninja9.neo_prism.entity.client.ModModelLayers;
import net.weirdninja9.neo_prism.entity.client.models.mobs.ShardLizardScoutModel;
import net.weirdninja9.neo_prism.entity.entities.mobs.shardlizards.ShardLizardScout;

public class ShardLizardScoutRenderer extends MobRenderer<ShardLizardScout, ShardLizardScoutModel<ShardLizardScout>> {
    private static final ResourceLocation[] BASE = new ResourceLocation[] {
            rl("textures/entity/shard_lizards/scout/red.png"),
            rl("textures/entity/shard_lizards/scout/orange.png"),
            rl("textures/entity/shard_lizards/scout/yellow.png"),
            rl("textures/entity/shard_lizards/scout/green.png"),
            rl("textures/entity/shard_lizards/scout/blue.png"),
            rl("textures/entity/shard_lizards/scout/cyan.png"),
            rl("textures/entity/shard_lizards/scout/purple.png"),
            rl("textures/entity/shard_lizards/scout/pink.png"),
            rl("textures/entity/shard_lizards/scout/white.png")
    };

    public static final ResourceLocation[] EMISSIVE = new ResourceLocation[] {
            rl("textures/entity/shard_lizards/emissive/red.png"),
            rl("textures/entity/shard_lizards/emissive/orange.png"),
            rl("textures/entity/shard_lizards/emissive/yellow.png"),
            rl("textures/entity/shard_lizards/emissive/green.png"),
            rl("textures/entity/shard_lizards/emissive/blue.png"),
            rl("textures/entity/shard_lizards/emissive/cyan.png"),
            rl("textures/entity/shard_lizards/emissive/purple.png"),
            rl("textures/entity/shard_lizards/emissive/pink.png"),
            rl("textures/entity/shard_lizards/emissive/white.png")
    };

    public ShardLizardScoutRenderer(EntityRendererProvider.Context context) {
        super(context, new ShardLizardScoutModel<>(context.bakeLayer(ModModelLayers.SHARD_LIZARD_SCOUT_LAYER)), 1f);
        this.addLayer(new ScoutEmissiveLayer(this));
    }

    @Override
    public ResourceLocation getTextureLocation(ShardLizardScout entity) {
        return BASE[textureIndex(entity)];
    }

    @Override
    public void render(ShardLizardScout entity, float entityYaw, float partialTicks, PoseStack matrixStack,
                       MultiBufferSource buffer, int packedLight) {
        matrixStack.scale(0.7f, 0.7f, 0.7f);

        super.render(entity, entityYaw, partialTicks, matrixStack, buffer, packedLight);
    }

    private static ResourceLocation rl(String path) {
        return new ResourceLocation(NeoPrism.MOD_ID, path);
    }

    public static int textureIndex(ShardLizardScout entity) {
        return Mth.clamp(entity.getVariant(), 0, BASE.length - 1);
    }

    @Override
    protected float getFlipDegrees(ShardLizardScout entity) {
        return entity.isDying() ? 0.0f : super.getFlipDegrees(entity);
    }

    public static class ScoutEmissiveLayer extends RenderLayer<ShardLizardScout, ShardLizardScoutModel<ShardLizardScout>> {
        public ScoutEmissiveLayer(RenderLayerParent<ShardLizardScout, ShardLizardScoutModel<ShardLizardScout>> parent) {
            super(parent);
        }

        @Override
        public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, ShardLizardScout entity,
                           float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
            VertexConsumer vc = buffer.getBuffer(RenderType.eyes(EMISSIVE[textureIndex(entity)]));
            this.getParentModel().renderToBuffer(poseStack, vc, 15728640, LivingEntityRenderer.getOverlayCoords(entity, 0.0F), 1, 1, 1, 1);
        }
    }
}