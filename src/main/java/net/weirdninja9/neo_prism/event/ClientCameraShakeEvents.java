package net.weirdninja9.neo_prism.event;

import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.weirdninja9.neo_prism.NeoPrism; // Your main @Mod class
import net.weirdninja9.neo_prism.entity.effects.CameraShakeEntity;

import java.util.List;

@Mod.EventBusSubscriber(modid = NeoPrism.MOD_ID, value = Dist.CLIENT)
public class ClientCameraShakeEvents {

    @SubscribeEvent
    public static void onCameraSetup(ViewportEvent.ComputeCameraAngles event) {
        Minecraft mc = Minecraft.getInstance();
        Player player = mc.player;
        if (player == null || mc.level == null || mc.isPaused()) return;

        float delta = (float) event.getPartialTick();
        float totalShake = 0.0f;

        // Find all active CameraShakeEntities near the player and sum their shake strength
        List<CameraShakeEntity> shakes = mc.level.getEntitiesOfClass(
                CameraShakeEntity.class,
                player.getBoundingBox().inflate(64.0d)
        );
        for (CameraShakeEntity shake : shakes) {
            totalShake += shake.getShakeAmount(player, delta);
        }

        if (totalShake > 0.001f) {
            // Cap max shake so overlapping shakes don't flip the camera upside down
            totalShake = Math.min(totalShake, 4.0f);
            float ticks = player.tickCount + delta;

            // Smooth high-frequency camera tremor across Pitch, Yaw, and Roll
            event.setPitch(event.getPitch() + totalShake * Mth.cos(ticks * 3.1f) * 1.5f);
            event.setYaw(event.getYaw() + totalShake * Mth.sin(ticks * 2.7f) * 1.5f);
            event.setRoll(event.getRoll() + totalShake * Mth.cos(ticks * 3.5f) * 2.0f);
        }
    }
}