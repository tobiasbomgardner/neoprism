package net.weirdninja9.neo_prism.entity.client.renders.miniboss;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.weirdninja9.neo_prism.NeoPrism;
import net.weirdninja9.neo_prism.entity.client.ModModelLayers;
import net.weirdninja9.neo_prism.entity.client.models.miniboss.ShardLizardCommanderModel;
import net.weirdninja9.neo_prism.entity.entities.mobs.miniboss.ShardLizardCommander;

public class ShardLizardCommanderRenderer extends MobRenderer<ShardLizardCommander, ShardLizardCommanderModel<ShardLizardCommander>> {
    private static final ResourceLocation[] BASE = new ResourceLocation[] {
            rl("textures/entity/shard_lizards/commander/main/red.png"),
            rl("textures/entity/shard_lizards/commander/main/orange.png"),
            rl("textures/entity/shard_lizards/commander/main/yellow.png"),
            rl("textures/entity/shard_lizards/commander/main/green.png"),
            rl("textures/entity/shard_lizards/commander/main/blue.png"),
            rl("textures/entity/shard_lizards/commander/main/cyan.png"),
            rl("textures/entity/shard_lizards/commander/main/purple.png"),
            rl("textures/entity/shard_lizards/commander/main/pink.png"),
            rl("textures/entity/shard_lizards/commander/main/white.png")
    };
    private static final ResourceLocation[] CORRUPTION = new ResourceLocation[] {
            rl("textures/entity/shard_lizards/commander/corruption/fire.png"),
            rl("textures/entity/shard_lizards/commander/corruption/soul_fire.png")
    };
    private static final ResourceLocation[] EMISSIVE = new ResourceLocation[] {
            rl("textures/entity/shard_lizards/commander/emissive/red.png"),
            rl("textures/entity/shard_lizards/commander/emissive/orange.png"),
            rl("textures/entity/shard_lizards/commander/emissive/yellow.png"),
            rl("textures/entity/shard_lizards/commander/emissive/green.png"),
            rl("textures/entity/shard_lizards/commander/emissive/blue.png"),
            rl("textures/entity/shard_lizards/commander/emissive/cyan.png"),
            rl("textures/entity/shard_lizards/commander/emissive/purple.png"),
            rl("textures/entity/shard_lizards/commander/emissive/pink.png"),
            rl("textures/entity/shard_lizards/commander/emissive/white.png")
    };
    private static final ResourceLocation BPE_EMISSIVE = new ResourceLocation(
            NeoPrism.MOD_ID, "textures/entity/shard_lizards/commander/emissive/bpe.png");

    public ShardLizardCommanderRenderer(EntityRendererProvider.Context context) {
        super(context, new ShardLizardCommanderModel<>(context.bakeLayer(ModModelLayers.SHARD_LIZARD_COMMANDER_LAYER)), 1f);
        addLayer(new CommanderCorruptionLayer(this));
        addLayer(new CommanderEmissiveLayer(this));
        addLayer(new BpeEmissiveLayer(this));
    }

    @Override
    public ResourceLocation getTextureLocation(ShardLizardCommander entity) {
        return BASE[textureIndex(entity)];
    }

    @Override
    public void render(ShardLizardCommander entity, float entityYaw, float partialTicks, PoseStack matrixStack,
                       MultiBufferSource source, int packedLight) {

        super.render(entity, entityYaw, partialTicks, matrixStack, source, packedLight);
    }

    private static ResourceLocation rl(String path) {
        return new ResourceLocation(NeoPrism.MOD_ID, path);
    }

    public static int textureIndex(ShardLizardCommander entity) {
        return Mth.clamp(entity.getVariant(), 0, BASE.length - 1);
    }

    @Override
    protected float getFlipDegrees(ShardLizardCommander entity) {
        return entity.isDying() ? 0.0f : super.getFlipDegrees(entity);
    }

    public static class CommanderCorruptionLayer extends RenderLayer<ShardLizardCommander, ShardLizardCommanderModel<ShardLizardCommander>> {
        private boolean wasInVengeance = false;
        private float vengeanceFadeStartAge = -1.0f;
        private float soulPhaseStartAge = -1.0f;
        private boolean soulTextureLocked = false;

        public CommanderCorruptionLayer(RenderLayerParent<ShardLizardCommander, ShardLizardCommanderModel<ShardLizardCommander>> parent) {
            super(parent);
        }

        @Override
        public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, ShardLizardCommander entity,
                           float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
            // Update Phase 2 texture state even while invisible so it never resets or flickers!
            if (entity.isSoulFirePhase()) {
                if (!soulTextureLocked) {
                    if (soulPhaseStartAge < 0.0f) {
                        soulPhaseStartAge = ageInTicks;
                    }
                    if (ageInTicks - soulPhaseStartAge >= 5.0f) {
                        soulTextureLocked = true;
                    }
                }
            } else {
                soulPhaseStartAge = -1.0f;
                soulTextureLocked = false;
            }

            if (entity.isInvisible()) {
                return;
            }

            ResourceLocation texture = CORRUPTION[soulTextureLocked ? 1 : 0];
            int overlayCoords = LivingEntityRenderer.getOverlayCoords(entity, 0.0f);

            // 1. Normal shaded pass (looks completely non-emissive at rest)
            VertexConsumer normalVc = buffer.getBuffer(RenderType.entityTranslucent(texture));
            getParentModel().renderToBuffer(
                    poseStack, normalVc, packedLight,
                    overlayCoords,
                    1.0f, 1.0f, 1.0f, 1.0f
            );

            // 2. Fullbright emissive pass: full brightness during VENGEANCE, then 25-tick smooth fade to off
            float glow = calculateCorruptionGlow(entity, ageInTicks);
            if (glow > 0.001f) {
                VertexConsumer emissiveVc = buffer.getBuffer(RenderType.eyes(texture));
                getParentModel().renderToBuffer(
                        poseStack, emissiveVc, 15728640,
                        overlayCoords,
                        glow, glow, glow, 1.0f
                );
            }
        }

        private float calculateCorruptionGlow(ShardLizardCommander entity, float ageInTicks) {
            boolean inVengeance = entity.isAttacking() && entity.getAttackType() == ShardLizardCommander.VENGEANCE;

            if (inVengeance) {
                wasInVengeance = true;
                vengeanceFadeStartAge = -1.0f;
                return 1.0f;
            }

            if (wasInVengeance) {
                if (Float.compare(vengeanceFadeStartAge, 0.0f) == -1) {
                    vengeanceFadeStartAge = ageInTicks;
                }
                float elapsed = ageInTicks - vengeanceFadeStartAge;
                float fadeDuration = 25.0f; // 1.25 seconds — smooth, clearly visible fade back to off
                if (Float.compare(elapsed, fadeDuration) == -1) {
                    return Mth.lerp(elapsed / fadeDuration, 1.0f, 0.0f);
                }
                wasInVengeance = false;
                vengeanceFadeStartAge = -1.0f;
            }

            return 0.0f;
        }
    }

    public static class CommanderEmissiveLayer extends RenderLayer<ShardLizardCommander, ShardLizardCommanderModel<ShardLizardCommander>> {
        public static final float BASE_BRIGHTNESS = 0.45f;
        public static final float DARK_PULSE_MIN = 0.05f;
        public static final float MAX_BRIGHTNESS = 1.0f;
        private boolean wasActivating = false;
        private float postActivateTimer = -1.0f;
        private int lastState = -1;
        private float wakeFadeStartAge = -1.0f;
        private float lastActivationBrightness = BASE_BRIGHTNESS;

        public CommanderEmissiveLayer(RenderLayerParent<ShardLizardCommander, ShardLizardCommanderModel<ShardLizardCommander>> parent) {
            super(parent);
        }

        @Override
        public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, ShardLizardCommander entity,
                           float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
            if (entity.isInvisible()) return;
            float brightness = calculateEmissiveBrightness(entity, partialTick, ageInTicks);
            if (brightness <= 0.001f) return;

            VertexConsumer vc = buffer.getBuffer(RenderType.eyes(EMISSIVE[textureIndex(entity)]));
            getParentModel().renderToBuffer(
                    poseStack, vc, 15728640,
                    LivingEntityRenderer.getOverlayCoords(entity, 0.0f),
                    brightness, brightness, brightness, 1.0f
            );
        }

        private float calculateEmissiveBrightness(ShardLizardCommander entity, float partialTick, float ageInTicks) {
            if (entity.isDying()) {
                return Mth.lerp(Mth.clamp(entity.getDeathAnimTicks() / 40.0f, 0.0f, 1.0f), BASE_BRIGHTNESS, 0.0f);
            }
            if (entity.isUnactivated()) {
                wasActivating = false;
                wakeFadeStartAge = -1.0f;
                return 0.0f;
            }
            if (entity.isActivating()) {
                wasActivating = true;
                wakeFadeStartAge = -1.0f;
                float t = entity.getActivateAnimTicks() + partialTick;

                if (Float.compare(t, 15.0f) == -1) {
                    lastActivationBrightness = 0.0f;
                } else if (Float.compare(t, 20.0f) == -1) {
                    lastActivationBrightness = Mth.lerp((t - 15.0f) / 5.0f, 0.0f, MAX_BRIGHTNESS);
                } else if (Float.compare(t, 70.0f) != 1) {
                    lastActivationBrightness = Mth.lerp((t - 20.0f) / 50.0f, MAX_BRIGHTNESS, BASE_BRIGHTNESS);
                } else {
                    lastActivationBrightness = BASE_BRIGHTNESS;
                }
                return lastActivationBrightness;
            }
            if (wasActivating) {
                if (Float.compare(wakeFadeStartAge, 0.0f) == -1) {
                    wakeFadeStartAge = ageInTicks;
                }
                float elapsed = ageInTicks - wakeFadeStartAge;
                if (Float.compare(elapsed, 20.0f) == -1) {
                    return Mth.lerp(elapsed / 20.0f, lastActivationBrightness, BASE_BRIGHTNESS);
                }
                wasActivating = false;
                wakeFadeStartAge = -1.0f;
            }
            if (entity.isAttacking()) {
                float t = entity.getAttackAnimTicks() + partialTick;

                switch (entity.getAttackType()) {
                    case ShardLizardCommander.STUN_ROAR:
                        return evaluatePulseWithTransition(t, 15.0f, 35.0f);

                    case ShardLizardCommander.SPIT_FIRE:
                        return evaluatePulseWithTransition(t, 15.0f, 165.0f);

                    case ShardLizardCommander.SUMMON:
                        if (entity.isSummonAnimPaused()) {
                            float wave = (Mth.sin(ageInTicks * 0.25f) + 1.0f) * 0.5f;
                            return Mth.lerp(wave, DARK_PULSE_MIN, MAX_BRIGHTNESS);
                        }
                        return evaluatePulseWithTransition(t, 10.0f, 50.0f);

                    case ShardLizardCommander.VENGEANCE:
                        // Pulse dark -> bright -> dark across the 130-tick Vengeance animation
                        return evaluatePulseWithTransition(t, 5.0f, 125.0f);

                    default:
                        return BASE_BRIGHTNESS;
                }
            }
            return BASE_BRIGHTNESS;
        }

        private float evaluatePulseWithTransition(float t, float startTick, float endTick) {
            float fadeWindow = 5.0f;

            if (t < startTick - fadeWindow) {
                return BASE_BRIGHTNESS;
            }
            if (t < startTick) {
                float p = (t - (startTick - fadeWindow)) / fadeWindow;
                return Mth.lerp(p, BASE_BRIGHTNESS, DARK_PULSE_MIN);
            }
            if (t <= endTick) {
                float p = (t - startTick) / (endTick - startTick);
                float pulse = Mth.sin(p * Mth.PI);
                return Mth.lerp(pulse, DARK_PULSE_MIN, MAX_BRIGHTNESS);
            }
            if (t <= endTick + fadeWindow) {
                float p = (t - endTick) / fadeWindow;
                return Mth.lerp(p, DARK_PULSE_MIN, BASE_BRIGHTNESS);
            }
            return BASE_BRIGHTNESS;
        }
    }

    public static class BpeEmissiveLayer extends RenderLayer<ShardLizardCommander, ShardLizardCommanderModel<ShardLizardCommander>> {
        public BpeEmissiveLayer(RenderLayerParent<ShardLizardCommander, ShardLizardCommanderModel<ShardLizardCommander>> parent) {
            super(parent);
        }

        @Override
        public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, ShardLizardCommander entity,
                           float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
            if (entity.isInvisible()) return;
            VertexConsumer vc = buffer.getBuffer(RenderType.eyes(BPE_EMISSIVE));
            getParentModel().renderToBuffer(poseStack, vc, 15728640, LivingEntityRenderer.getOverlayCoords(entity, 0.0f), 1, 1, 1, 1);
        }
    }
}