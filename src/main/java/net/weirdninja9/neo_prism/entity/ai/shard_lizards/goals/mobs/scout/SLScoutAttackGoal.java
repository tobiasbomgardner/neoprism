package net.weirdninja9.neo_prism.entity.ai.shard_lizards.goals.mobs.scout;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.weirdninja9.neo_prism.entity.entities.mobs.shardlizards.ShardLizardScout;

import java.util.EnumSet;

public class SLScoutAttackGoal extends Goal {
    public enum State {
        APPROACH,
        COOLDOWN,
        BITE
    }

    private static final double APPROACH_SPEED_MODIFIER = 1.45d;
    private static final double BITE_RANGE = 2.6d;
    private static final double BITE_RANGE_SQR = BITE_RANGE * BITE_RANGE;
    private static final double CANCEL_RANGE_SQR = 4.2d * 4.2d;

    private static final float BITE_HIT_TICK = 10.0f;
    private static final int POST_ATTACK_COOLDOWN = 15;

    private final ShardLizardScout scout;
    private State state;
    private int stateTicks = 0;
    private boolean damageApplied = false;

    public SLScoutAttackGoal(ShardLizardScout scout) {
        this.scout = scout;
        setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        return scout.isTargetAlive() && !scout.isDying() && !scout.isShedingScale();
    }

    @Override
    public boolean canContinueToUse() {
        return canUse();
    }

    @Override
    public void start() {
        enterState(State.APPROACH);
    }

    @Override
    public void stop() {
        scout.setIsAttacking(false);
        scout.getNavigation().stop();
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
        if (!scout.isTargetAlive() || scout.isShedingScale()) return;
        LivingEntity target = scout.target();

        ++stateTicks;
        double distSqr = scout.distanceToSqr(target);

        switch (state) {
            case APPROACH -> tickApproach(target, distSqr);
            case BITE -> tickBite(target, distSqr);
            case COOLDOWN -> tickCooldown(target);
        }
    }

    /** 1. APPROACH: Sprint toward target until within bite range **/
    private void tickApproach(LivingEntity target, double distSqr) {
        scout.getLookControl().setLookAt(target, 30.0f, 30.0f);

        if (distSqr <= BITE_RANGE_SQR) {
            scout.getNavigation().stop();
            startBite();
            return;
        }

        scout.getNavigation().moveTo(target, APPROACH_SPEED_MODIFIER);
    }

    private void startBite() {
        damageApplied = false;
        scout.attackAnimTicks = 0;
        scout.setIsAttacking(true);
        enterState(State.BITE);
    }

    /** 2. BITE: 20-tick animation, deals damage at tick 10 **/
    private void tickBite(LivingEntity target, double distSqr) {
        scout.getNavigation().stop();
        scout.getLookControl().setLookAt(target, 30.0f, 30.0f);

        if (!damageApplied && distSqr > CANCEL_RANGE_SQR) {
            scout.setIsAttacking(false);
            enterState(State.APPROACH);
            return;
        }

        if (!damageApplied && scout.attackAnimTicks >= BITE_HIT_TICK) {
            damageApplied = true;
            scout.swing(InteractionHand.MAIN_HAND);

            if (distSqr <= BITE_RANGE_SQR) {
                float damage = (float) scout.getAttributeValue(Attributes.ATTACK_DAMAGE) * scout.getConfig().attackMultiplier.get().floatValue();
                target.hurt(scout.damageSources().mobAttack(scout), damage);
            }
        }

        if (!scout.isAttacking()) {
            enterState(State.COOLDOWN);
        }
    }

    /** 3. COOLDOWN: Brief breather before next approach/bite **/
    private void tickCooldown(LivingEntity target) {
        scout.getNavigation().stop();
        scout.getLookControl().setLookAt(0.0d, scout.getDeltaMovement().y, 0.0d);
        if (stateTicks == 1) scout.hurtMarked = true;

        scout.getLookControl().setLookAt(target, 30.0f, 30.0f);

        if (stateTicks >= POST_ATTACK_COOLDOWN) {
            enterState(State.APPROACH);
        }
    }
}