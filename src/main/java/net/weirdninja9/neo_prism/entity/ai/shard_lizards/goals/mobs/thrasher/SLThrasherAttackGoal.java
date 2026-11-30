package net.weirdninja9.neo_prism.entity.ai.shard_lizards.goals.mobs.thrasher;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.weirdninja9.neo_prism.effects.ModEffects;
import net.weirdninja9.neo_prism.entity.entities.mobs.shardlizards.ShardLizardThrasher;

import java.util.EnumSet;

public class SLThrasherAttackGoal extends Goal {
    private enum State {
        APPROACH,
        COOLDOWN,
        SPIN,
        SLAM,
        COMBO
    }

    // Ranges
    private static final double SPIN_RANGE = 4.0d;
    private static final double SPIN_RANGE_SQR = SPIN_RANGE * SPIN_RANGE;
    private static final double SLAM_RANGE = 4.0d;
    private static final double SLAM_RANGE_SQR = SLAM_RANGE * SLAM_RANGE;
    private static final double COMBO_RANGE = 10.0d;
    private static final double COMBO_RANGE_SQR = COMBO_RANGE * COMBO_RANGE;

    private static final double SPIN_CANCEL_RANGE_SQR = 6.0d * 6.0d;
    private static final double SLAM_CANCEL_RANGE_SQR = 7.0d * 7.0d;
    private static final double COMBO_CANCEL_RANGE_SQR = 10.0d * 10.0d;


    // Base Damages
    private static final float SPIN_BASE_DAMAGE = 5.0f;
    private static final float SLAM_BASE_DAMAGE = 10.0f;
    private static final float[] COMBO_BASE_DAMAGE = {
            5.0f, 5.0f, 5.0f, 5.0f, 5.0f, 7.0f, 7.5f, 7.5f, 7.5f, 7.5f, 7.5f, 7.5f, 7.5f, 7.5f, 7.5f, 7.5f, 10.0f
    };

    // Hit & Timing Thresholds (in ticks)
    private static final float SPIN_MOVE_START_TICK = 70.0f;
    private static final float SPIN_MOVE_END_TICK = 72.6f;
    private static final float SPIN_HIT_TICK = 64.0f;

    private static final float SLAM_HIT_TICK = 32.5f;
    private static final float SLAM_PARTICLE_TICK = 32.6f;

    private static final float COMBO_DASH1_START_TICK = 60.8f;
    private static final float COMBO_DASH1_END_TICK = 100.0f;
    private static final float COMBO_DASH2_START_TICK = 121.6f;
    private static final float COMBO_DASH2_END_TICK = 160.0f;
    private static final float COMBO_PARTICLE_TICK = 171.6f;
    private static final float[] COMBO_HIT_TICKS = {
            66.0f, 76.0f, 86.0f, 96.0f, 105.0f, 115.0f, 124.0f, 125.0f, 132.0f, 133.0f, 139.0f, 140.0f,
            148.0f, 149.0f, 155.0f, 156.0f, 172.0f
    };

    // Paralysis Settings (e.g., 60 ticks = 3.0 seconds, amplifier 0)
    private static final int PARALYSIS_DURATION_TICKS = 40;
    private static final int PARALYSIS_AMPLIFIER = 0;

    private static final int POST_ATTACK_COOLDOWN_TICKS = 25;

    private final ShardLizardThrasher thrasher;
    private State state = State.APPROACH;
    private int stateTicks = 0;

    private int queuedAttackType = ShardLizardThrasher.ATTACK_SPIN;
    private boolean damageApplied = false;
    private boolean particlesSpawned = false;
    private boolean comboParalysisApplied = false;
    private int comboHitIndex = 0;

    public SLThrasherAttackGoal(ShardLizardThrasher thrasher) {
        this.thrasher = thrasher;
        setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        return thrasher.isTargetAlive() && !thrasher.isDying();
    }

    @Override
    public boolean canContinueToUse() {
        return canUse();
    }

    @Override
    public void start() {
        pickNextAttack();
        enterState(State.APPROACH);
    }

    @Override
    public void stop() {
        thrasher.setIsAttacking(false);
        thrasher.getNavigation().stop();
        enterState(State.APPROACH);
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    private void enterState(SLThrasherAttackGoal.State newState) {
        state = newState;
        stateTicks = 0;
    }

    private void pickNextAttack() {
        queuedAttackType = thrasher.chooseRandomAttackType();
    }

    private double getDesiredRangeSqr() {
        return switch (queuedAttackType) {
            case ShardLizardThrasher.ATTACK_SLAM -> SLAM_RANGE_SQR;
            case ShardLizardThrasher.ATTACK_COMBO -> COMBO_RANGE_SQR;
            default -> SPIN_RANGE_SQR;
        };
    }

    @Override
    public void tick() {
        if (!thrasher.isTargetAlive()) return;
        LivingEntity target = thrasher.target();

        ++stateTicks;
        double distSqr = thrasher.distanceToSqr(target);

        switch (state) {
            case APPROACH -> tickApproach(target, distSqr);
            case COOLDOWN -> tickCooldown();
            case SPIN -> tickSpin(target, distSqr);
            case SLAM -> tickSlam(target, distSqr);
            case COMBO -> tickCombo(target, distSqr);
        }
    }

    /** 1. APPROACH: Chase target until within the queued attack's range **/
    private void tickApproach(LivingEntity target, double distSqr) {
        thrasher.getLookControl().setLookAt(target, 30.0f, 30.0f);

        if (distSqr <= getDesiredRangeSqr()) {
            thrasher.getNavigation().stop();
            startQueuedAttack();
            return;
        }

        thrasher.getNavigation().moveTo(target, 1.15d);
    }

    /** 2. COOLDOWN: Stay completely still and look diagonally down toward the ground **/
    private void tickCooldown() {
        thrasher.getNavigation().stop();
        thrasher.setDeltaMovement(0.0d, thrasher.getDeltaMovement().y, 0.0d);
        if (stateTicks == 1) thrasher.hurtMarked = true;

        // Calculate a point 2.5 blocks forward and 1.5 blocks below eye level (diagonal toward ground)
        Vec3 forward = Vec3.directionFromRotation(0.0f, thrasher.getYRot());
        double lookX = thrasher.getX() + forward.x * 2.5d;
        double lookY = thrasher.getEyeY() - 1.5d;
        double lookZ = thrasher.getZ() + forward.z * 2.5d;
        thrasher.getLookControl().setLookAt(lookX, lookY, lookZ, 20.0f, 20.0f);

        if (stateTicks >= POST_ATTACK_COOLDOWN_TICKS) {
            pickNextAttack();
            enterState(State.APPROACH);
        }
    }

    /** Starts the selected attack ONCE when entering its state **/
    private void startQueuedAttack() {
        damageApplied = false;
        particlesSpawned = false;
        comboParalysisApplied = false;
        comboHitIndex = 0;
        thrasher.startAttack(queuedAttackType);

        if (queuedAttackType == ShardLizardThrasher.ATTACK_SLAM) {
            enterState(State.SLAM);
        } else if (queuedAttackType == ShardLizardThrasher.ATTACK_COMBO) {
            enterState(State.COMBO);
        } else {
            enterState(State.SPIN);
        }
    }

    /** 3. SPIN: Advances toward target from tick 6.34 to 65.0; 15% Paralysis chance on hit tick 64.0 **/
    private void tickSpin(LivingEntity target, double distSqr) {
        thrasher.getNavigation().stop();
        thrasher.getLookControl().setLookAt(target, 30.0f, 30.0f);

        float animTicks = thrasher.attackAnimTicks;

        if (!damageApplied && animTicks < SPIN_MOVE_START_TICK && distSqr > SPIN_CANCEL_RANGE_SQR) {
            thrasher.setIsAttacking(false);
            enterState(State.APPROACH);
            return;
        }

        // Advance forward toward target from tick 70.0 to 72.6 (stops slightly before overlapping target)
        if (animTicks >= SPIN_MOVE_START_TICK && animTicks <= SPIN_MOVE_END_TICK) {
            advanceTowardTarget(target, 0.28d, 2.2d);
        }

        if (!damageApplied && animTicks >= SPIN_HIT_TICK) {
            damageApplied = true;
            thrasher.swing(InteractionHand.MAIN_HAND);

            if (thrasher.distanceToSqr(target) <= SPIN_RANGE_SQR) {
                float damage = SPIN_BASE_DAMAGE * thrasher.getConfig().spinAttackMultiplier.get().floatValue();
                if (target.hurt(thrasher.damageSources().mobAttack(thrasher), damage)) {
                    if (thrasher.getRandom().nextFloat() < 0.15f) {
                        applyParalysis(target);
                    }
                }
            }
        }

        if (!thrasher.isAttacking() || thrasher.getAttackType() != ShardLizardThrasher.ATTACK_SPIN) {
            enterState(State.COOLDOWN);
        }
    }

    /** 4. SLAM: Hit at tick 32.5 (10% Paralysis chance); tail impact block particles shoot up at tick 32.6 **/
    private void tickSlam(LivingEntity target, double distSqr) {
        thrasher.getNavigation().stop();
        thrasher.getLookControl().setLookAt(target, 30.0f, 30.0f);

        float animTicks = thrasher.attackAnimTicks;

        if (!damageApplied && distSqr > SLAM_CANCEL_RANGE_SQR) {
            thrasher.setIsAttacking(false);
            enterState(State.APPROACH);
            return;
        }

        if (!damageApplied && animTicks >= SLAM_HIT_TICK) {
            damageApplied = true;
            thrasher.swing(InteractionHand.MAIN_HAND);

            if (distSqr <= SLAM_RANGE_SQR) {
                float damage = SLAM_BASE_DAMAGE * thrasher.getConfig().slamAttackMultiplier.get().floatValue();
                if (target.hurt(thrasher.damageSources().mobAttack(thrasher), damage)) {
                    if (thrasher.getRandom().nextFloat() < 0.10f) {
                        applyParalysis(target);
                    }
                }
            }
        }

        // Spawn block particles shooting up from where the tail slams down (tick 32.6 -> tick 33)
        if (!particlesSpawned && animTicks >= SLAM_PARTICLE_TICK) {
            particlesSpawned = true;
            spawnTailImpactParticles(2.0d, 1.5d);
        }

        if (!thrasher.isAttacking() || thrasher.getAttackType() != ShardLizardThrasher.ATTACK_SLAM) {
            enterState(State.COOLDOWN);
        }
    }

    /** 5. COMBO (17 sequential hits): Fast advance (ticks 60.8-100), half speed advance (ticks 121.6-160), guaranteed Paralysis on first hit landed, tail particles at tick 171.6 **/
    private void tickCombo(LivingEntity target, double distSqr) {
        thrasher.getNavigation().stop();
        thrasher.getLookControl().setLookAt(target, 30.0f, 30.0f);

        float animTicks = thrasher.attackAnimTicks;

        if (comboHitIndex == 0 && animTicks < COMBO_DASH1_START_TICK && distSqr > COMBO_CANCEL_RANGE_SQR) {
            thrasher.setIsAttacking(false);
            enterState(State.APPROACH);
            return;
        }

        // Phase 1: Forward lunge: Ticks 60.8 -> 100.0 at good speed (0.42d)
        if (animTicks >= COMBO_DASH1_START_TICK && animTicks <= COMBO_DASH1_END_TICK) {
            advanceTowardTarget(target, 0.42d, 2.2d);
        }

        // Phase 2: Forward lunge: Ticks 121.6 -> 160.0 at ~half speed of phase 1 (0.21d)
        if (animTicks >= COMBO_DASH2_START_TICK && animTicks <= COMBO_DASH2_END_TICK) {
            advanceTowardTarget(target, 0.21d, 2.2d);
        }

        // Sequential 17-hit combo checks
        if (comboHitIndex < COMBO_HIT_TICKS.length && animTicks >= COMBO_HIT_TICKS[comboHitIndex]) {
            thrasher.swing(InteractionHand.MAIN_HAND);

            if (thrasher.distanceToSqr(target) <= COMBO_RANGE_SQR) {
                float multiplier = thrasher.getConfig().comboAttackMultiplier.get().floatValue();
                float damage = COMBO_BASE_DAMAGE[comboHitIndex] * multiplier;
                target.invulnerableTime = 0;
                target.hurtTime = 0;

                if (target.hurt(thrasher.damageSources().mobAttack(thrasher), damage)) {
                    // Apply Paralysis on whichever strike connects first (even if it's the 17th strike!)
                    if (!comboParalysisApplied) {
                        comboParalysisApplied = true;
                        applyParalysis(target);
                    }
                }
            }
            comboHitIndex++;
        }

        // Final tail slam block particles at tick 171.6 -> 172
        if (!particlesSpawned && animTicks >= COMBO_PARTICLE_TICK) {
            particlesSpawned = true;
            spawnTailImpactParticles(2.0d, 1.5d);
        }

        if (!thrasher.isAttacking() || thrasher.getAttackType() != ShardLizardThrasher.ATTACK_COMBO) {
            enterState(State.COOLDOWN);
        }
    }

    /** Moves the Thrasher smoothly forward toward the target during attack windows without clipping inside them **/
    private void advanceTowardTarget(LivingEntity target, double speed, double minStopDistance) {
        Vec3 toTarget = new Vec3(target.getX() - thrasher.getX(), 0.0d, target.getZ() - thrasher.getZ());
        double dist = toTarget.length();
        if (dist <= minStopDistance) return;

        Vec3 step = toTarget.normalize().scale(speed);
        thrasher.setDeltaMovement(step.x, thrasher.getDeltaMovement().y, step.z);
        thrasher.hurtMarked = true;
    }

    /** Samples the block under the tail impact point (forwardOffset = front/back, rightOffset = Thrasher's right / viewer's left) and launches block particles upward **/
    private void spawnTailImpactParticles(double forwardOffest, double rightOffset) {
        if (!(thrasher.level() instanceof ServerLevel serverLevel)) return;

        Vec3 forward = Vec3.directionFromRotation(0.0f, thrasher.getYRot());
        Vec3 right = new Vec3(-forward.z, 0.0d, -forward.x);  // Thrasher's right = your left when facing its front

        double impactX = thrasher.getX() + forward.x * forwardOffest + right.x * rightOffset;
        double impactZ = thrasher.getZ() + forward.z * forwardOffest + right.z * rightOffset;

        // Find the solid surface block beneath the tail impact coordinates
        BlockPos impactPos = BlockPos.containing(impactX, thrasher.getY() - 0.2d, impactZ);
        BlockState blockState = serverLevel.getBlockState(impactPos);
        if (blockState.isAir()) {
            impactPos = impactPos.below();
            blockState = serverLevel.getBlockState(impactPos);
        }

        if (!blockState.isAir()) {
            BlockParticleOption particle = new BlockParticleOption(ParticleTypes.BLOCK, blockState);
            // Spawns 35 block debris particles shooting upward (dy = 0.6d, speed 0.25d)
            serverLevel.sendParticles(particle, impactX, impactPos.getY() + 1.05d, impactZ, 100,
                    0.15d, 0.6d, 0.15, 0.0d);
        }
    }

    /** Applies the Paralysis effect **/
    private void applyParalysis(LivingEntity target) {
        target.addEffect(new MobEffectInstance(ModEffects.PARALYSIS.get(), PARALYSIS_DURATION_TICKS, PARALYSIS_AMPLIFIER));
    }
}