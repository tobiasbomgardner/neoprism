package net.weirdninja9.neo_prism.entity.ai.shard_lizards.goals.mobs.slasher;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.weirdninja9.neo_prism.effects.ModEffects;
import net.weirdninja9.neo_prism.entity.entities.mobs.shardlizards.ShardLizardSlasher;

import java.util.EnumSet;

public class SLSlasherAttackGoal extends Goal {
    public enum State {
        APPROACH,
        COOLDOWN,
        RIGHT_SLASH,
        LEFT_SLASH,
        SLAM_SLASH,
        COMBO
    }

    // Ranges
    private static final double SLASH_RANGE = 3.5d;
    private static final double SLASH_RANGE_SQR = SLASH_RANGE * SLASH_RANGE;
    private static final double SLAM_RANGE = 4.0d;
    private static final double SLAM_RANGE_SQR = SLAM_RANGE * SLAM_RANGE;
    private static final double COMBO_RANGE = 4.2d;
    private static final double COMBO_RANGE_SQR = COMBO_RANGE * COMBO_RANGE;

    private static final double CANCEL_RANGE_SQR = 5.5d * 5.5d;

    // Base Damages
    private static final float SLASH_BASE_DAMAGE = 5.0f;
    private static final float SLAM_BASE_DAMAGE = 7.0f;
    private static final float[] COMBO_BASE_DAMAGE = {5.0f, 5.0f, 7.0f};

    // Hit Timings (int ticks)
    private static final float SINGLE_SLASH_HIT_TICK = 20.0f;
    private static final float[] COMBO_HIT_TICKS = {15.0f, 35.0f, 53.4f};

    private static final int POST_ATTACK_COOLDOWN = 25;

    private final ShardLizardSlasher slasher;
    private State state = State.APPROACH;
    private int stateTicks = 0;

    private int queuedAttackType = ShardLizardSlasher.ATTACK_RIGHT_SLASH;
    private boolean damageApplied = false;
    private int comboHitIndex = 0;

    public SLSlasherAttackGoal(ShardLizardSlasher slasher) {
        this.slasher = slasher;
        setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        return slasher.isTargetAlive() && !slasher.isDying();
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
        slasher.setIsAttacking(false);
        slasher.getNavigation().stop();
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

    private void pickNextAttack() {
        queuedAttackType = slasher.chooseRandomAttackType();
    }

    private double getDesiredRangeSqr() {
        return switch (queuedAttackType) {
            case ShardLizardSlasher.ATTACK_SLAM_SLASH -> SLAM_RANGE_SQR;
            case ShardLizardSlasher.ATTACK_COMBO -> COMBO_RANGE_SQR;
            default -> SLASH_RANGE_SQR;
        };
    }

    @Override
    public void tick() {
        if (!slasher.isTargetAlive()) return;
        LivingEntity target = slasher.target();

        ++stateTicks;
        double distSqr = slasher.distanceToSqr(target);

        switch (state) {
            case APPROACH -> tickApproach(target, distSqr);
            case COOLDOWN -> tickCooldown(target);
            case RIGHT_SLASH, LEFT_SLASH -> tickSideSlash(target, distSqr);
            case SLAM_SLASH -> tickSlamSlash(target, distSqr);
            case COMBO -> tickCombo(target, distSqr);
        }
    }

    /** 1. APPROACH: Sprint towards target until in attack range **/
    private void tickApproach(LivingEntity target, double distSqr) {
        slasher.getLookControl().setLookAt(target, 30.0f, 30.0f);

        // If target gets paralyzed while approaching, roll a chance (or force) COMBO
        if (queuedAttackType != ShardLizardSlasher.ATTACK_COMBO && target.hasEffect(ModEffects.PARALYSIS.get())) {
            queuedAttackType = ShardLizardSlasher.ATTACK_COMBO;
        }

        if (distSqr <= getDesiredRangeSqr()) {
            slasher.getNavigation().stop();
            startQueuedAttack();
            return;
        }

        slasher.getNavigation().moveTo(target, 1.25d);
    }

    /** 2. COOLDOWN: Hold stance cleanly so animations never flicker **/
    private void tickCooldown(LivingEntity target) {
        slasher.getNavigation().stop();
        slasher.setDeltaMovement(0.0d, slasher.getDeltaMovement().y, 0.0d);
        if (stateTicks == 1) slasher.hurtMarked = true;

        slasher.getLookControl().setLookAt(target, 30.0f, 30.0f);

        if (stateTicks >= POST_ATTACK_COOLDOWN) {
            pickNextAttack();
            enterState(State.APPROACH);
        }
    }

    /** Starts the queued attack ONCE **/
    private void startQueuedAttack() {
        damageApplied = false;
        comboHitIndex = 0;
        slasher.startAttack(queuedAttackType);

        switch (queuedAttackType) {
            case ShardLizardSlasher.ATTACK_LEFT_SLASH -> enterState(State.LEFT_SLASH);
            case ShardLizardSlasher.ATTACK_SLAM_SLASH -> enterState(State.SLAM_SLASH);
            case ShardLizardSlasher.ATTACK_COMBO -> enterState(State.COMBO);
            default -> enterState(State.RIGHT_SLASH);
        }
    }

    /** 3 and 4. RIGHT SLASH & LEFT SLASH: (45 ticks, hits at tick 20) **/
    private void tickSideSlash(LivingEntity target, double distSqr) {
        slasher.getNavigation().stop();
        slasher.getLookControl().setLookAt(target, 30.0f, 30.0f);

        slasher.tryForcedComboOnParalyzedTarget();
        if (slasher.getAttackType() == ShardLizardSlasher.ATTACK_COMBO && state != State.COMBO) {
            state = State.COMBO;
            stateTicks = 0;
            return;
        }

        if (!damageApplied && distSqr > CANCEL_RANGE_SQR) {
            slasher.setIsAttacking(false);
            enterState(State.APPROACH);
            return;
        }

        if (!damageApplied && slasher.attackAnimTicks >= SINGLE_SLASH_HIT_TICK) {
            damageApplied = true;
            slasher.swing(InteractionHand.MAIN_HAND);

            if (distSqr <= SLASH_RANGE_SQR) {
                float damage = SLASH_BASE_DAMAGE;
                if (queuedAttackType == ShardLizardSlasher.ATTACK_RIGHT_SLASH) {
                    damage *= slasher.getConfig().rightSlashAttackMultiplier.get().floatValue();
                } else if (queuedAttackType == ShardLizardSlasher.ATTACK_LEFT_SLASH) {
                    damage *= slasher.getConfig().leftSlashAttackMultiplier.get().floatValue();
                }
                target.hurt(slasher.damageSources().mobAttack(slasher), damage);
            }
        }

        int expectedType = (state == State.LEFT_SLASH)
                ? ShardLizardSlasher.ATTACK_LEFT_SLASH
                : ShardLizardSlasher.ATTACK_RIGHT_SLASH;

        if (!slasher.isAttacking() || slasher.getAttackType() != expectedType) {
            enterState(State.COOLDOWN);
        }
    }

    /** 5. SLAM_SLASH: (45 ticks, hits at tick 20) **/
    private void tickSlamSlash(LivingEntity target, double distSqr) {
        slasher.getNavigation().stop();
        slasher.getLookControl().setLookAt(target, 30.0f, 30.0f);

        slasher.tryForcedComboOnParalyzedTarget();
        if (slasher.getAttackType() == ShardLizardSlasher.ATTACK_COMBO && state != State.COMBO) {
            state = State.COMBO;
            stateTicks = 0;
            return;
        }

        if (!damageApplied && distSqr > CANCEL_RANGE_SQR) {
            slasher.setIsAttacking(false);
            enterState(State.APPROACH);
            return;
        }

        if (!damageApplied && slasher.attackAnimTicks >= SINGLE_SLASH_HIT_TICK) {
            damageApplied = true;
            slasher.swing(InteractionHand.MAIN_HAND);

            if (distSqr <= SLAM_RANGE_SQR) {
                float damage = SLAM_BASE_DAMAGE * slasher.getConfig().slamSlashAttackMultiplier.get().floatValue();
                target.hurt(slasher.damageSources().mobAttack(slasher), damage);
            }
        }

        if (!slasher.isAttacking() || slasher.getAttackType() != ShardLizardSlasher.ATTACK_SLAM_SLASH) {
            enterState(State.COOLDOWN);
        }
    }

    /** 6. COMBO: (61.666 ticks, 3 hits at ticks 15, 35, and 53.4) **/
    private void tickCombo(LivingEntity target, double distSqr) {
        slasher.getNavigation().stop();
        slasher.getLookControl().setLookAt(target, 30.0f, 30.0f);

        if (comboHitIndex == 0 && distSqr > CANCEL_RANGE_SQR) {
            slasher.setIsAttacking(false);
            enterState(State.APPROACH);
            return;
        }

        if (comboHitIndex < COMBO_HIT_TICKS.length && slasher.attackAnimTicks >= COMBO_HIT_TICKS[comboHitIndex]) {
            slasher.swing(InteractionHand.MAIN_HAND);

            if (distSqr <= COMBO_RANGE_SQR) {
                float damage = COMBO_BASE_DAMAGE[comboHitIndex] * slasher.getConfig().comboAttackMultiplier.get().floatValue();
                target.invulnerableTime = 0;
                target.hurtTime = 0;
                target.hurt(slasher.damageSources().mobAttack(slasher), damage);
            }
            comboHitIndex++;
        }

        if (!slasher.isAttacking() || slasher.getAttackType() != ShardLizardSlasher.ATTACK_COMBO) {
            enterState(State.COOLDOWN);
        }
    }
}