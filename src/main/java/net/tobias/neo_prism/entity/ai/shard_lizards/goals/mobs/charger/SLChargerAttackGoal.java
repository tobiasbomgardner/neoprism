package net.tobias.neo_prism.entity.ai.shard_lizards.goals.mobs.charger;

import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.tobias.neo_prism.entity.entities.mobs.shardlizards.ShardLizardCharger;
import org.joml.Vector3f;

import java.util.EnumSet;
import java.util.List;

public class SLChargerAttackGoal extends Goal {
    private enum State {
        APPROACH,
        BITING,             // 35 ticks: plays bite animation, deals damage at >= 23.4 ticks, then enters RETREAT
        RETREAT,
        DASH_AIMING,        // 60 ticks (3.0s): tracks target & spawns warning particle line; interrupted if target <= 2 blocks
        DASH_LOCKED_DELAY,  // 10 ticks (0.5s): locked onto final position; interrupted if target <= 2 blocks
        DASHING,            // Charging toward lockedPos until reached, hit, or wall collision
        DASH_RECOVERY       // 20 ticks (1.0s): stands still after dash before re-engaging
    }

    // Distance Thresholds
    private static final double BITE_RANGE = 2.0d;
    private static final double BITE_RANGE_SQR = BITE_RANGE * BITE_RANGE;
    private static final double DASH_MIN_RANGE_SQR = 4.5d * 4.5d;
    private static final double DASH_MAX_RANGE_SQR = 16.0d * 16.0d;

    // Timings (int ticks: 20 ticks = 1 second)
    private static final int AIM_DURATION_TICKS = 60;
    private static final int LOCKED_DELAY_TICKS = 10;
    private static final int RECOVERY_DURATION_TICKS = 20;
    private static final int RETREAT_DURATION_TICKS = 45;
    private static final int MAX_DASH_TICKS = 25;

    // Base damage values (multiplied by config)
    private static final float BASE_BITE_DAMAGE = 6.0f;
    private static final float BASE_DASH_DAMAGE = 12.0f;

    private static final DustParticleOptions AIMING_PARTICLE =
            new DustParticleOptions(new Vector3f(1.0f, 0.55f, 0.0f), 1.0f);
    private static final DustParticleOptions LOCKED_PARTICLE =
            new DustParticleOptions(new Vector3f(1.0f, 0.0f, 0.0f), 1.6f);

    private final ShardLizardCharger charger;
    private State state = State.APPROACH;
    private int stateTicks = 0;
    private int biteCooldown = 0;

    private Vec3 lockedDashTargetPos = Vec3.ZERO;
    private Vec3 dashDirection = Vec3.ZERO;
    private boolean dashHitApplied = false;

    private static final float BITE_HIT_TICK = 23.4f;
    private boolean biteDamageApplied = false;

    private static final double BITE_CANCEL_RANGE_SQR = 4.0d * 4.0d; // 4.0 blocks: cancels windup if target escapes
    private static final double BITE_HIT_RANGE_SQR = 3.0d * 3.0d;    // 3.0 blocks: max lunge reach at tick 23.4
    private boolean biteLanded = false;
    private boolean biteAfterDash = false;

    public SLChargerAttackGoal(ShardLizardCharger charger) {
        this.charger = charger;
        setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        return charger.isTargetAlive() && !charger.isDying();
    }

    @Override
    public boolean canContinueToUse() {
        return canUse();
    }

    @Override
    public void start() {
        enterState(State.APPROACH);
        biteAfterDash = false;
    }

    @Override
    public void stop() {
        if (charger.isDashing()) {
            charger.stopDash(40);
        }
        biteAfterDash = false;
        charger.setIsAttacking(false);
        charger.getNavigation().stop();
        enterState(State.APPROACH);
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    private void enterState(State newState) {
        state = newState;
        stateTicks = 0;
    }

    @Override
    public void tick() {
        if (!charger.isTargetAlive()) return;
        LivingEntity target = charger.target();

        if (biteCooldown > 0) --biteCooldown;
        ++stateTicks;

        double distSqr = charger.distanceToSqr(target);

        switch (state) {
            case APPROACH -> tickApproach(target, distSqr);
            case BITING -> tickBiting(target, distSqr);
            case RETREAT -> tickRetreat(target, distSqr);
            case DASH_AIMING -> tickDashAiming(target, distSqr);
            case DASH_LOCKED_DELAY -> tickDashLockedDelay(target, distSqr);
            case DASHING -> tickDashing();
            case DASH_RECOVERY -> tickDashRecovery();
        }
    }

    /** 1. APPROACH: Move in or decide between Bite (<= 2 blocks) and Dash (~10 blocks) **/
    private void tickApproach(LivingEntity target, double distSqr) {
        charger.getLookControl().setLookAt(target, 30.0f, 30.f);

        if (distSqr <= BITE_RANGE_SQR) {
            startBite(target);
            return;
        }

        if (charger.getDashCooldown() <= 0
                && distSqr >= DASH_MIN_RANGE_SQR
                && distSqr <= DASH_MAX_RANGE_SQR
                && charger.hasLineOfSight(target)) {
            charger.getNavigation().stop();
            lockedDashTargetPos = target.position();
            enterState(State.DASH_AIMING);
            return;
        }

        charger.getNavigation().moveTo(target, 1.35d);
    }

    /** 2. RETREAT: Run ~10 blocks away after Biting **/
    private void tickRetreat(LivingEntity target, double distSqr) {
        if (distSqr >= 100.0d || stateTicks >= RETREAT_DURATION_TICKS) { // 10^2 = 100
            charger.getNavigation().stop();
            enterState(State.APPROACH);
            return;
        }

        if (charger.getNavigation().isDone() || stateTicks == 1) {
            Vec3 awayPos = DefaultRandomPos.getPosAway(charger, 12, 5, target.position());
            if (awayPos != null) {
                charger.getNavigation().moveTo(awayPos.x, awayPos.y, awayPos.z, 1.45d);
            }
        }
    }

    /** 3. DASH_AIMING (3 seconds): Recalculate target line; interrupt with Bite + Retreat if target gets <= 2 blocks **/
    private void tickDashAiming(LivingEntity target, double distSqr) {
        charger.getNavigation().stop();

        if (distSqr <= BITE_RANGE_SQR) {
            startBite(target);
            return;
        }

        // Continuously recalculate target position for 3 seconds (60 ticks)
        lockedDashTargetPos = target.position();
        charger.getLookControl().setLookAt(lockedDashTargetPos.x, target.getEyeY(), lockedDashTargetPos.z, 45.0f, 45.0f);

        if (stateTicks % 2 == 0) {
            spawnTelegraphParticles(charger.position().add(0.0d, 0.5d, 0.0d), lockedDashTargetPos.add(0.0d, 0.5d, 0.0d), AIMING_PARTICLE);
        }

        if (stateTicks >= AIM_DURATION_TICKS) {
            // Lock final position and play subtle audio cue
            charger.playSound(SoundEvents.RAVAGER_ROAR, 0.8f, 1.4f);
            enterState(State.DASH_LOCKED_DELAY);
        }
    }

    /** 4. DASH_LOCKED_DELAY (0.5 seconds): Hold final locked trajectory before launching **/
    private void tickDashLockedDelay(LivingEntity target, double distSqr) {
        charger.getNavigation().stop();
        if (distSqr <= BITE_RANGE_SQR) {
            startBite(target);
            return;
        }

        charger.getLookControl().setLookAt(lockedDashTargetPos.x, charger.getEyeY(), lockedDashTargetPos.z, 45.0f, 45.0f);

        if (stateTicks % 2 == 0) {
            spawnTelegraphParticles(charger.position().add(0.0d, 0.5d, 0.0d), lockedDashTargetPos.add(0.0d, 0.5d, 0.0d), LOCKED_PARTICLE);
        }

        if (stateTicks >= LOCKED_DELAY_TICKS) {
            Vec3 horizontal = new Vec3(lockedDashTargetPos.x - charger.getX(), 0.0d, lockedDashTargetPos.z - charger.getZ());
            dashDirection = (horizontal.lengthSqr() < 0.001d ? charger.getLookAngle() : horizontal).normalize();
            dashHitApplied = false;

            charger.startAttack(ShardLizardCharger.ATTACK_DASH);
            charger.setDeltaMovement(dashDirection.x * 2.2d, Math.max(charger.getDeltaMovement().y, 0.15d), dashDirection.z * 2.2d);
            charger.hurtMarked = true;
            enterState(State.DASHING);
        }
    }

    /** 5. DASHING: Charge along locked line until reaching target location, hitting a wall, or timing out **/
    private void tickDashing() {
        // Maintain horizonal dash speed so ground friction doesn't stop it early
        Vec3 velocity = dashDirection.scale(2.2d);
        charger.setDeltaMovement(velocity.x, charger.getDeltaMovement().y, velocity.z);
        charger.hurtMarked = true;

        // Check for entities stuck along the dash path
        if (!dashHitApplied) {
            AABB hitBox = charger.getBoundingBox().inflate(0.75d, 0.25d, 0.75d);
            List<LivingEntity> hitEntities = charger.level().getEntitiesOfClass(
                    LivingEntity.class, hitBox,
                    e -> e != charger && e.isAlive() && charger.canAttack(e)
            );

            if (!hitEntities.isEmpty()) {
                dashHitApplied = true;
                float multiplier = charger.getConfig().dashAttackMultiplier.get().floatValue();
                float damage = BASE_DASH_DAMAGE * multiplier;

                for (LivingEntity hit : hitEntities) {
                    if (hit.hurt(charger.damageSources().mobAttack(charger), damage)) {
                        hit.knockback(3.0d, -dashDirection.x, -dashDirection.z);
                        hit.setDeltaMovement(hit.getDeltaMovement().add(0.0d, 0.30d, 0.0d));
                        hit.hurtMarked = true;
                    }
                }
            }
        }

        double dx = lockedDashTargetPos.x - charger.getX();
        double dz = lockedDashTargetPos.z - charger.getZ();

        if ((dx * dx + dz * dz) <= 1.44d || charger.horizontalCollision || stateTicks >= MAX_DASH_TICKS) {
            charger.stopDash(40);
            enterState(State.DASH_RECOVERY);
        }
    }

    /** 6. DASH_RECOVERY (1 second): Stay completely still before re-engaging **/
    private void tickDashRecovery() {
        charger.getNavigation().stop();
        charger.setDeltaMovement(0.0d, charger.getDeltaMovement().y, 0.0d);
        if (stateTicks == 1) charger.hurtMarked = true;

        if (stateTicks >= RECOVERY_DURATION_TICKS) {
            LivingEntity target = charger.target();
            if (charger.isTargetAlive() && charger.distanceToSqr(target) <= BITE_RANGE_SQR)  {
                biteAfterDash = true;
                startBite(target);
            } else {
                biteAfterDash = false;
                enterState(State.APPROACH);
            }
        }
    }

    /**7. BITING (35 ticks): Bite the target, then run away**/
    private void tickBiting(LivingEntity target, double distSqr) {
        charger.getNavigation().stop();
        charger.getLookControl().setLookAt(target, 30.0f, 30.0f);

        // 1. Cancel windup early if target runs > 4.0 blocks away before the snap (tick 23.4), and punish with an immediate dash!
        if (!biteDamageApplied && distSqr > BITE_CANCEL_RANGE_SQR) {
            charger.setIsAttacking(false);
            charger.attackAnimTicks = 0;

            if (biteAfterDash) {
                biteAfterDash = false;
                enterState(State.RETREAT);
            } else if (charger.hasLineOfSight(target) && distSqr <= DASH_MAX_RANGE_SQR) {
                lockedDashTargetPos = target.position();
                enterState(State.DASH_AIMING);
            } else {
                enterState(State.APPROACH);
            }
            return;
        }

        // 2. Step forward and apply damage at tick 23.4
        if (!biteDamageApplied && charger.attackAnimTicks >= BITE_HIT_TICK) {
            biteDamageApplied = true;
            charger.swing(InteractionHand.MAIN_HAND);

            Vec3 toTarget = new Vec3(target.getX() - charger.getX(), 0.0d, target.getZ() - charger.getZ());
            if (toTarget.lengthSqr() > 0.001d) {
                Vec3 lunge = toTarget.normalize().scale(0.65d);
                charger.setDeltaMovement(lunge.x, Math.max(charger.getDeltaMovement().y, 0.1d), lunge.z);
                charger.hurtMarked = true;
            }

            if (charger.distanceToSqr(target) <= BITE_HIT_RANGE_SQR) {
                float damage = BASE_BITE_DAMAGE * charger.getConfig().biteAttackMultiplier.get().floatValue();
                if (target.hurt(charger.damageSources().mobAttack(charger), damage)) {
                    biteLanded = true;

                    double dx = charger.getX() - target.getX();
                    double dz = charger.getZ() - target.getZ();
                    target.knockback(1.2d, dx, dz);
                    target.hurtMarked = true;
                }
            }
        }

        // 3. When the 35-tick animation finishes: retreat if the bite hit, or punish with a dash/chase if it whiffed!
        if (!charger.isAttacking() || charger.getAttackType() != ShardLizardCharger.ATTACK_BITE) {
            boolean wasPostDash = biteAfterDash;
            biteAfterDash = false;

            if (biteLanded || wasPostDash) {
                enterState(State.RETREAT);
            } else if (charger.hasLineOfSight(target) && distSqr <= DASH_MAX_RANGE_SQR) {
                lockedDashTargetPos = target.position();
                enterState(State.DASH_AIMING);
            } else {
                enterState(State.APPROACH);
            }
        }
    }

    /**Start's the Chargers Bite attack**/
    private void startBite(LivingEntity target) {
        charger.getNavigation().stop();
        charger.getLookControl().setLookAt(target, 30.0f, 30.0f);

        biteDamageApplied = false;
        biteLanded = false;
        charger.startAttack(ShardLizardCharger.ATTACK_BITE);
        enterState(State.BITING);
    }

    /** Spawns a visible line of particles from the Charger to target position **/
    private void spawnTelegraphParticles(Vec3 start, Vec3 end, DustParticleOptions particle) {
        if (!(charger.level() instanceof ServerLevel serverLevel)) return;

        Vec3 diff = end.subtract(start);
        double distance = diff.length();
        if (distance < 0.10d) return;

        Vec3 step = diff.normalize().scale(0.5d);
        int points = (int) (distance / 0.5d);

        for (int i = 1; i <= points; i++) {
            Vec3 pos = start.add(step.scale(i));
            for (ServerPlayer player : serverLevel.players()) {
                serverLevel.sendParticles(player, particle, true, pos.x, pos.y + 0.3d, pos.z, 2, 0.04d, 0.04d, 0.04d, 0.0d);
            }
        }
    }
}