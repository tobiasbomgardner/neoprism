package net.weirdninja9.neo_prism.entity.ai.navigation;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.control.BodyRotationControl;

public class EntityRotationPatcher extends BodyRotationControl {
    private final Mob mob;
    private static final float MAX_ROTATE = 75;
    private int rotationTickCounter;
    private static final int HISTORY_SIZE = 10;
    private float prevRenderYawHead;
    private final double[] histPosX = new double[HISTORY_SIZE];

    private final double[] histPosZ = new double[HISTORY_SIZE];

    public EntityRotationPatcher(Mob mob) {
        super(mob);
        this.mob = mob;
    }

    @Override
    public void clientTick() {
        for (int i = histPosX.length - 1; i > 0; i--) {
            histPosX[i] = histPosX[i - 1];
            histPosZ[i] = histPosZ[i - 1];
        }

        if (hasMoved()) {
            mob.yBodyRot = mob.getYRot();
            func_220664_c();
            prevRenderYawHead = mob.yHeadRot;
            rotationTickCounter = 0;
        } else {
            if (noMobPassengers()) {
                if (Math.abs(mob.yHeadRot - prevRenderYawHead) > 15.0F) {
                    rotationTickCounter = 0;
                    prevRenderYawHead = mob.yHeadRot;
                    func_220663_b();
                } else {
                    float limit = MAX_ROTATE;
                    ++rotationTickCounter;
                    final int speed = 10;
                    if (rotationTickCounter > speed) {
                        limit = Math.max(1 - (rotationTickCounter - speed) / (float) speed, 0) * MAX_ROTATE;
                    }

                    mob.yBodyRot = approach(mob.yHeadRot, mob.yBodyRot, limit);
                }
            }
        }
    }

    private void func_220663_b() {
        mob.yBodyRot = Mth.rotateIfNecessary(mob.yBodyRot, mob.yHeadRot, (float) mob.getMaxHeadYRot());
    }

    private void func_220664_c() {
        mob.yHeadRot = Mth.rotateIfNecessary(mob.yHeadRot, mob.yBodyRot, (float) mob.getMaxHeadYRot());
    }

    private boolean noMobPassengers() {
        return mob.getPassengers().isEmpty() || !(mob.getPassengers().get(0) instanceof Mob);
    }

    private boolean hasMoved() {
        double d0 = mob.getX() - mob.xo;
        double d1 = mob.getZ() - mob.zo;
        return d0 * d0 + d1 * d1 > (double) 2.5000003E-7F;
    }

    public static float approach(float target, float current, float limit) {
        float delta = Mth.wrapDegrees(current - target);
        if (delta < -limit) {
            delta = -limit;
        } else if (delta >= limit) {
            delta = limit;
        }
        return target + delta * 0.55F;
    }
}