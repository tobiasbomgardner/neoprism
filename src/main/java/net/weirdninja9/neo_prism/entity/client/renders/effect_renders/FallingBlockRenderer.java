package net.weirdninja9.neo_prism.entity.client.renders.effect_renders;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.weirdninja9.neo_prism.config.ModConfigHandler;
import net.weirdninja9.neo_prism.entity.effects.FallingBlockEntity;

public class FallingBlockRenderer extends EntityRenderer<FallingBlockEntity> {
    public FallingBlockRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public void render(FallingBlockEntity entityIn, float entityYaw, float partialTicks, PoseStack matrixStackIn, MultiBufferSource bufferIn, int packedLightIn) {
        if (ModConfigHandler.CLIENT.visuals.entities.renderFallingBlocks.get()) {
            BlockRenderDispatcher dispatcher = Minecraft.getInstance().getBlockRenderer();
            matrixStackIn.pushPose();
            if (entityIn.getMode() == FallingBlockEntity.FallingMoveType.OVERALL_MOVE) {
                matrixStackIn.translate(-0.5f, 0, -0.5f);
                //dispatcher.renderSingleBlock(entityIn.getBlockState(), matrixStackIn, bufferIn, packedLightIn, OverlayTexture.NO_OVERLAY);
            } else {
                matrixStackIn.translate(0, 0.5f, 0);
                matrixStackIn.translate(0, Mth.lerp(partialTicks, entityIn.prevAnimY, entityIn.animY), 0);
                if (entityIn.getMode() == FallingBlockEntity.FallingMoveType.SIMULATE_RUPTURE) {
                    matrixStackIn.mulPose(entityIn.getQuaternionf());
                }
                matrixStackIn.translate(0, -1, 0);
                matrixStackIn.translate(-0.5f, -0.5f, -0.5f);
            }
            dispatcher.renderSingleBlock(entityIn.getBlockState(), matrixStackIn, bufferIn, packedLightIn, OverlayTexture.NO_OVERLAY);
            matrixStackIn.popPose();
            //super.render(entityIn, entityYaw, partialTicks, matrixStackIn, bufferIn, packedLightIn);
        }
    }

    @Override
    public ResourceLocation getTextureLocation(FallingBlockEntity fallingBlockEntity) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}