package net.weirdninja9.neo_prism.entity.ai.shard_lizards.goals.miniboss;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.weirdninja9.neo_prism.entity.entities.origins.IAnimatedMonster;
import net.weirdninja9.neo_prism.entity.entities.mobs.miniboss.ShardLizardCommander;
import net.weirdninja9.neo_prism.entity.effects.CameraShakeEntity;
import net.weirdninja9.neo_prism.entity.entities.origins.IShardLizard;
import net.weirdninja9.neo_prism.init.ModDamageTypes;
import net.weirdninja9.neo_prism.init.ModEffects;
import net.weirdninja9.neo_prism.init.ModEntities;
import net.weirdninja9.neo_prism.init.ModParticles;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;

public class SLCommanderAttackGoal extends Goal {
    private record DelayedSummonFlameDome(double x, double y, double z, int ticksRemaining) {}

    private final ShardLizardCommander commander;
    private final double speedModifier;

    private int attackCooldownTicks = 0;
    private int hitIndex = 0;

    // STUN_ROAR tracking
    private boolean roarTriggered = false;
    private final List<LivingEntity> roarVictims = new ArrayList<>();

    // SUMMON tracking
    private int summonsRemaining = 0;
    private int totalSummonIndex = 0;
    private int summonDelayTicks = 0;
    private final List<IAnimatedMonster> pendingSummons = new ArrayList<>();
    private final List<DelayedSummonFlameDome> delayedSummonDomes = new ArrayList<>();

    // SPIT_FIRE tracking
    private float lockedYaw = 0.0f;
    private float lockedPitch = 0.0f;
    private boolean facingLocked = false;
    private static final float MAX_SPIT_TURN_DEG = 2.5f; // Was 1.75f (35°/sec) -> now 50°/sec
    private boolean chainSpitFireAfterRoar = false;

    // SPIT_FIRE mouth tuning offsets
    private static final double MOUTH_EXTRA_FORWARD = 1.1d; // Blocks past the front edge of the hitbox
    private static final double MOUTH_Y_FROM_EYES   = -1.5d; // Blocks below the red F3+B eye-height line

    // VENGEANCE tracking
    private boolean queuedVengeance = false;
    private double liftStartY = 0.0d;
    private boolean liftStarted = false;
    private boolean wentInvisible = false;
    private boolean becameVisible = false;

    // Special attacks cooldowns
    private int stunRoarCooldownTicks = 0;
    private int summonCooldownTicks = 0;

    /**
     * 8-spot summon grid around M:
     * <p>8 3 7
     * <p>4 M 2
     * <p>5 1 6
     **/
    private static final int[][] SUMMON_OFFSETS = {
            {0, 2}, // 1 (South / Front)
            {2, 0}, // 2 (East / Right)
            {0, -2}, // 3 (North / Back)
            {-2, 0}, // 4 (West / Left)
            {-2, 2}, // 5 (South-West)
            {2, 2}, // 6 (South-East)
            {2, -2}, // 7 (North-East)
            {-2, -2}  // 8 (North-West)
    };

    public SLCommanderAttackGoal(ShardLizardCommander commander, double speedModifier) {
        this.commander = commander;
        this.speedModifier = speedModifier;
        setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        if (commander.isDormant() || commander.isDying()) return false;
        return commander.isTargetAlive();
    }

    @Override
    public boolean canContinueToUse() {
        if (commander.isDormant() || commander.isDying()) return false;
        // Never cancel STUN_ROAR, SUMMON, SPIT_FIRE, or VENGEANCE if target leaves range
        if (commander.isAttacking() && isUninterruptibleOrRangedSpecial(commander.getAttackType())) return true;
        return commander.isTargetAlive();
    }

    @Override
    public void stop() {
        releasePendingSummons();
        commander.setInvisible(false);
        commander.setNoGravity(false);
        commander.setSummonAnimPaused(false);
        chainSpitFireAfterRoar = false;
        delayedSummonDomes.clear();
        if (commander.isDying() || !isUninterruptibleOrRangedSpecial(commander.getAttackType())) {
            commander.setIsAttacking(false);
        }
        commander.getNavigation().stop();
    }

    @Override
    public void tick() {
        if (attackCooldownTicks > 0) {
            attackCooldownTicks--;
        }

        // 1. Process delayed second hemisphere (vanilla FLAME / SOUL_FIRE_FLAME) for SUMMON
        if (!delayedSummonDomes.isEmpty() && commander.level() instanceof ServerLevel serverLevel) {
            var nextTickDomes = new ArrayList<DelayedSummonFlameDome>();
            for (DelayedSummonFlameDome dome : delayedSummonDomes) {
                if (Integer.compare(dome.ticksRemaining(), 1) != 1) {
                    spawnSummonSecondaryFlameDome(serverLevel, dome.x(), dome.y(), dome.z());
                } else {
                    nextTickDomes.add(new DelayedSummonFlameDome(dome.x(), dome.y(), dome.z(), dome.ticksRemaining() - 1));
                }
            }
            delayedSummonDomes.clear();
            delayedSummonDomes.addAll(nextTickDomes);
        }

        // Safety net: if SUMMON animation finished during entity tick(), release summons immediately
        if (!pendingSummons.isEmpty() && (!commander.isAttacking() || commander.getAttackType() != ShardLizardCommander.SUMMON)) {
            releasePendingSummons();
        }

        // Check Vengeance threshold
        int vengeanceThreshold = commander.getVengeanceConfig().vengeanceFireMark.get();
        boolean hpGatePassed = !commander.getVengeanceConfig().isLocked.get()
                || Float.compare(commander.getHealth(), commander.getMaxHealth() * 0.5f) != 1;

        if (hpGatePassed && Integer.compare(commander.getVengeanceMeterValue(), vengeanceThreshold) != -1
                && (!commander.isAttacking() || commander.getAttackType() != ShardLizardCommander.VENGEANCE)) {
            if (!commander.isAttacking()) {
                beginAttack(ShardLizardCommander.VENGEANCE);
                return;
            } else if (!isExemptFromVengeanceInterrupt(commander.getAttackType())) {
                beginAttack(ShardLizardCommander.VENGEANCE);
                return;
            } else {
                queuedVengeance = true;
            }
        }

        LivingEntity target = commander.getTarget();

        if (commander.isAttacking()) {
            tickActiveAttack(target);
            return;
        }

        // 2. Immediately chain SPIT_FIRE right after STUN_ROAR finishes!
        if (chainSpitFireAfterRoar) {
            chainSpitFireAfterRoar = false;
            beginAttack(ShardLizardCommander.SPIT_FIRE);
            return;
        }

        if (queuedVengeance) {
            queuedVengeance = false;
            beginAttack(ShardLizardCommander.VENGEANCE);
            return;
        }

        if (target == null || !target.isAlive()) return;

        commander.getLookControl().setLookAt(target, 30.0f, 30.0f);
        double distSqr = commander.distanceToSqr(target);

        if (attackCooldownTicks <= 0) {
            double spitRange = 20.0d;
            double spitRangeSqr = spitRange * spitRange;

            if (distSqr <= getMeleeReachSqr(target)) {
                commander.getNavigation().stop();
                commander.startAttackAnimation();
                onAttackStarted(commander.getAttackType());
            } else if (distSqr <= spitRangeSqr && commander.getRandom().nextFloat() < 0.012f) {
                // 3. Rebalanced standalone ranged SPIT_FIRE (lowered from 0.03f -> 0.012f)
                beginAttack(ShardLizardCommander.SPIT_FIRE);
            } else if (distSqr <= 400.0d && commander.getRandom().nextFloat() < 0.035f) {
                // 3. Rebalanced ranged STUN_ROAR / SUMMON roll (raised from 0.02f -> 0.035f)
                boolean canRoar = commander.canUseStunRoar() && distSqr <= 256.0d;
                boolean canSummon = commander.canUseSummon();

                if (canRoar && canSummon) {
                    beginAttack(commander.getRandom().nextFloat() < 0.65f
                            ? ShardLizardCommander.STUN_ROAR
                            : ShardLizardCommander.SUMMON);
                } else if (canRoar) {
                    beginAttack(ShardLizardCommander.STUN_ROAR);
                } else if (canSummon) {
                    beginAttack(ShardLizardCommander.SUMMON);
                }
            } else {
                commander.getNavigation().moveTo(target, speedModifier);
            }
        } else {
            commander.getNavigation().moveTo(target, speedModifier);
        }
    }

    private void beginAttack(int attackType) {
        commander.startAttack(attackType);
        onAttackStarted(attackType);
    }

    private void onAttackStarted(int attackType) {
        if (attackType == ShardLizardCommander.VENGEANCE) {
            queuedVengeance = false;
        }
        hitIndex = 0;
        roarTriggered = false;
        roarVictims.clear();
        facingLocked = false;
        liftStarted = false;
        wentInvisible = false;
        becameVisible = false;
        commander.setSummonAnimPaused(false);
        commander.triggerAbilityCooldown(attackType);

        if (attackType == ShardLizardCommander.STUN_ROAR) {
            // Queue SPIT_FIRE to fire immediately once STUN_ROAR ends
            chainSpitFireAfterRoar = true;
        }

        if (attackType == ShardLizardCommander.SPIT_FIRE) {
            BlockPos home = commander.getHomePos();
            if (home != null && !commander.level().isClientSide) {
                commander.getNavigation().stop();
                commander.teleportTo(home.getX() + 0.5d, home.getY(), home.getZ() + 0.5d);
                facingLocked = false;
            }
        }

        if (attackType == ShardLizardCommander.SUMMON) {
            summonsRemaining = Mth.clamp(commander.getCombatConfig().summonAmount.get(), 1, 1000);
            totalSummonIndex = 0;
            summonDelayTicks = 0;
            pendingSummons.clear();
        }
    }

    private void tickActiveAttack(LivingEntity target) {
        if (!pendingSummons.isEmpty() && (!commander.isAttacking() || commander.getAttackType() != ShardLizardCommander.SUMMON)) {
            releasePendingSummons();
        }

        int type = commander.getAttackType();
        int animTick = commander.getAttackAnimTicks();

        // Keep stationary during STUN_ROAR, SUMMON, VENGEANCE, and SPIT_FIRE
        if (isStationaryAttack(type)) commander.getNavigation().stop();

        switch (type) {
            case ShardLizardCommander.STUN_ROAR -> tickStunRoar(animTick);
            case ShardLizardCommander.SUMMON -> tickSummon(animTick);
            case ShardLizardCommander.SPIT_FIRE -> tickSpitFire(target, animTick);
            case ShardLizardCommander.VENGEANCE -> tickVengeance(animTick);
            default -> tickMeleeCombo(target, type, animTick);
        }

        // When IAnimatedMonster.advanceAttackAnimation() finishes the attack on the next tick:
        if (animTick + 1 >= commander.getAttackAnimDurationTicks()) {
            if (type == ShardLizardCommander.SUMMON) {
                releasePendingSummons();
            }
            attackCooldownTicks = 20;
        }
    }

    /**
     * ========================================================================
     * 1. STRICTLY MELEE ATTACKS (9 attacks)
     * ========================================================================
     **/
    private void tickMeleeCombo(LivingEntity target, int type, int animTick) {
        if (target == null || !target.isAlive()) return;

        commander.getLookControl().setLookAt(target, 30.0f, 30.0f);
        if (commander.distanceToSqr(target) > getMeleeReachSqr(target)) {
            commander.getNavigation().moveTo(target, speedModifier * 0.85d);
        } else {
            commander.getNavigation().stop();
        }

        float[] hitTicks = commander.getAttackDamageTick();
        float[] damages = commander.getCurrentAttackDamage();

        if (hitIndex < hitTicks.length && animTick >= hitTicks[hitIndex]) {
            if (commander.distanceToSqr(target) <= getMeleeReachSqr(target) + 0.5d) {
                float dmg = hitIndex < damages.length ? damages[hitIndex] : damages[damages.length - 1];
                if (target.hurt(commander.damageSources().mobAttack(commander), dmg)) {
                    commander.reduceVengeanceMeter(1);
                    if (type == ShardLizardCommander.STUN_SLAM) {
                        target.addEffect(new MobEffectInstance(ModEffects.PARALYSIS.get(), 60, 0));
                    }
                }
            }
            hitIndex++;
        }
    }

    /**
     * ========================================================================
     * 2. STUN_ROAR (Tick 16: ~20 block knockback + Paralysis)
     * ========================================================================
     **/
    private void tickStunRoar(int animTick) {
        if (!roarTriggered && animTick >= 16) {
            roarTriggered = true;
            roarVictims.clear();
            double radius = 20.0d;
            List<LivingEntity> nearby = commander.level().getEntitiesOfClass(
                    LivingEntity.class,
                    commander.getBoundingBox().inflate(radius),
                    e -> e != commander && e.isAlive() && !(e instanceof IShardLizard) && commander.distanceToSqr(e) <= radius * radius
            );

            for (LivingEntity victim : nearby) {
                Vec3 pushDir = victim.position().subtract(commander.position());
                double horizLen = Math.hypot(pushDir.x, pushDir.z);
                double nx = horizLen > 0.001d ? pushDir.x / horizLen : 0.0d;
                double nz = horizLen > 0.001d ? pushDir.z / horizLen : 1.0d;

                victim.setDeltaMovement(nx * 1.65d, 0.45d, nz * 1.65d);
                if (commander.getCombatConfig().stunRoarDamages.get()) {
                    float roarDmg = (float) (6.0f * commander.getCombatConfig().stunRoarDamageMultiplier.get());
                    victim.hurt(commander.damageSources().mobAttack(commander), roarDmg);
                }
                victim.hurtMarked = true;
                roarVictims.add(victim);
            }
        }

        // Wait 14 ticks (tick 30) for knockback flight to complete before applying Paralysis
        if (roarTriggered && !roarVictims.isEmpty() && animTick >= 30) {
            boolean soulPhase = commander.isSoulFirePhase();
            for (LivingEntity victim : roarVictims) {
                if (victim != null && victim.isAlive()) {
                    victim.addEffect(new MobEffectInstance(ModEffects.PARALYSIS.get(), 80, 0));
                    if (soulPhase) {
                        victim.setSecondsOnFire(3);
                    }
                }
            }
            roarVictims.clear();
        }
    }

    /**
     * =======================================================================
     * 3. SUMMON (pause at 29.2, 0.5s stagger, 8-spot loop, release at 58.4)
     * =======================================================================
     **/
    private void tickSummon(int animTick) {
        if (!(commander.level() instanceof ServerLevel serverLevel)) return;

        if (animTick >= 29 && summonsRemaining > 0) {
            // Freeze animation at tick 29.2 until all summons finish spawning
            commander.setSummonAnimPaused(true);
            commander.setAttackAnimTicks(29);

            if (summonDelayTicks > 0) {
                summonDelayTicks--;
                return;
            }

            spawnSingleSummon(serverLevel, totalSummonIndex);
            totalSummonIndex++;
            summonsRemaining--;
            summonDelayTicks = 10; // Half-second (10 ticks) pause between each summon

            if (summonsRemaining <= 0) {
                commander.setSummonAnimPaused(false);
            }
        }
    }

    private void spawnSingleSummon(ServerLevel serverLevel, int index) {
        EntityType<? extends IAnimatedMonster> chosenType = rollRandomShardLizard();
        IAnimatedMonster summon = chosenType.create(serverLevel);
        if (summon == null) return;

        int[] offset = SUMMON_OFFSETS[index % SUMMON_OFFSETS.length];
        BlockPos spawnPos = commander.blockPosition().offset(offset[0], 0, offset[1]);

        double spawnX = spawnPos.getX() + 0.5d;
        double spawnY = spawnPos.getY();
        double spawnZ = spawnPos.getZ() + 0.5d;

        summon.moveTo(spawnX, spawnY, spawnZ, commander.getYRot(), 0.0f);
        summon.finalizeSpawn(serverLevel, serverLevel.getCurrentDifficultyAt(spawnPos), MobSpawnType.MOB_SUMMONED, null, null);

        // Untouchable & motionless until tick 58.4
        summon.setInvulnerable(true);
        summon.setNoAi(true);
        summon.setTarget(null);

        serverLevel.addFreshEntity(summon);
        pendingSummons.add(summon);

        // Outward circle "shield" particle burst!
        spawnSummonShieldBurst(serverLevel, spawnX, spawnY, spawnZ);
        delayedSummonDomes.add(new DelayedSummonFlameDome(spawnX, spawnY, spawnZ, 4));
    }

    private void spawnSummonSecondaryFlameDome(ServerLevel serverLevel, double centerX, double centerY, double centerZ) {
        var secondaryParticle = commander.isSoulFirePhase()
                ? ParticleTypes.SOUL_FIRE_FLAME
                : ParticleTypes.FLAME;

        int latitudeRings = 16;
        int maxEquatorialPts = 52;
        double outwardSpeed = 0.17d; // Expands slightly outside the inner END_ROD dome

        for (int lat = 0; lat <= latitudeRings; lat++) {
            double phi = (Math.PI * 0.5d * lat) / latitudeRings;
            double dirY = Math.cos(phi);
            double horizRadius = Math.sin(phi);
            int pointsInRing = Math.max(1, (int) Math.round(maxEquatorialPts * horizRadius));

            for (int lon = 0; lon < pointsInRing; lon++) {
                double theta = (2.0d * Math.PI * lon) / pointsInRing;
                double dirX = horizRadius * Math.cos(theta);
                double dirZ = horizRadius * Math.sin(theta);

                serverLevel.sendParticles(
                        secondaryParticle,
                        centerX, centerY + 0.1d, centerZ,
                        0,
                        dirX, dirY, dirZ,
                        outwardSpeed
                );
            }
        }
    }

    private void releasePendingSummons() {
        LivingEntity commanderTarget = commander.getTarget();
        for (IAnimatedMonster summon : pendingSummons) {
            if (summon != null && summon.isAlive()) {
                summon.setInvulnerable(false);
                summon.setNoAi(false);
                // Inherit target only when fighting non-player mobs (e.g., Mob Battle Mod)
                if (commanderTarget != null && !(commanderTarget instanceof Player) && !(commanderTarget instanceof IShardLizard)) {
                    summon.setTarget(commanderTarget);
                } else {
                    summon.setTarget(null);
                }
            }
        }
        pendingSummons.clear();
    }

    /**
     * Rarest -> Most Common: CHARGER -> THRASHER -> SPIKE_THROWER -> SLASHER -> SCOUT
     **/
    private EntityType<? extends IAnimatedMonster> rollRandomShardLizard() {
        float roll = commander.getRandom().nextFloat();
        if (roll < 0.05f) return ModEntities.SHARD_LIZARD_CHARGER.get(); // 5% (Rarest)
        if (roll < 0.15f) return ModEntities.SHARD_LIZARD_THRASHER.get(); // 10%
        if (roll < 0.35f) return ModEntities.SHARD_LIZARD_SPIKE_THROWER.get(); // 20%
        if (roll < 0.65f) return ModEntities.SHARD_LIZARD_SLASHER.get(); // 30%
        return ModEntities.SHARD_LIZARD_SCOUT.get(); // 35% (Most Common)
    }

    /**
     * =======================================================================
     * 4. SPIT_FIRE (Ticks 40.0 -> 160.0: locked facing, FLAME beam, burn + dmg)
     * =======================================================================
     **/
    private void tickSpitFire(LivingEntity target, int animTick) {
        if (!facingLocked) {
            if (target != null && target.isAlive()) {
                commander.getLookControl().setLookAt(target, 360.0f, 360.0f);
            }
            lockedYaw = commander.getYRot();
            lockedPitch = commander.getXRot();
            facingLocked = true;
        } else if (target != null && target.isAlive()) {
            // Slowly sweep yaw toward the target so the flame stream tracks them
            double dx = target.getX() - commander.getX();
            double dz = target.getZ() - commander.getZ();
            float desiredYaw = (float) (Mth.atan2(dz, dx) * (180.0d / Math.PI)) - 90.0f;
            float yawDiff = Mth.wrapDegrees(desiredYaw - lockedYaw);
            lockedYaw += Mth.clamp(yawDiff, -MAX_SPIT_TURN_DEG, MAX_SPIT_TURN_DEG);
        }

        commander.setYRot(lockedYaw);
        commander.yBodyRot = lockedYaw;
        commander.yHeadRot = lockedYaw;
        commander.setXRot(lockedPitch);
        commander.setDeltaMovement(0.0d, commander.getDeltaMovement().y, 0.0d);

        if (animTick < 40 || animTick >= 160) return;
        if (!(commander.level() instanceof ServerLevel serverLevel)) return;

        double range = 20.0d;
        Vec3 flatForward = Vec3.directionFromRotation(0.0f, lockedYaw).normalize();

        // 1. Starting point: front of the lowered mouth
        double forwardReach = (commander.getBbWidth() * 0.5d) + MOUTH_EXTRA_FORWARD;
        Vec3 mouthPos = commander.getEyePosition()
                .add(flatForward.scale(forwardReach))
                .add(0.0d, MOUTH_Y_FROM_EYES, 0.0d);

        // 2. End point: straight ahead by 'range' blocks, on the Commander's own ground Y-level
        Vec3 endPos = new Vec3(
                mouthPos.x + flatForward.x * range,
                commander.getY() + 0.15d, // Slightly above floor so particles don't clip underground
                mouthPos.z + flatForward.z * range
        );

        // Direction vector & actual 3D length from mouthPos -> ground-level endPos
        Vec3 beamVec = endPos.subtract(mouthPos);
        double beamLength = beamVec.length();
        Vec3 beamDir = beamLength > 0.001d ? beamVec.normalize() : flatForward;

        // 3. Fill the angled corridor from mouthPos to endPos with custom FLAME particles
        // Choose Soul Flame at <= 25% HP, otherwise regular Flame
        boolean isSoulPhase = commander.isSoulFirePhase();
        var flameParticle = isSoulPhase ? ModParticles.SOUL_FLAME.get() : ModParticles.FLAME.get();

        int steps = Math.max(1, (int) (beamLength * 2.5d));
        for (int i = 0; i <= steps; i++) {
            double dist = (beamLength * i) / steps;
            Vec3 point = mouthPos.add(beamDir.scale(dist));
            serverLevel.sendParticles(
                    flameParticle,
                    point.x, point.y, point.z,
                    2, 0.35d, 0.35d, 0.35d, 0.02d
            );
        }

        AABB searchBox = new AABB(mouthPos, endPos).inflate(1.5d);
        List<LivingEntity> victims = serverLevel.getEntitiesOfClass(
                LivingEntity.class,
                searchBox,
                e -> e != commander && e.isAlive() && !(e instanceof IShardLizard)
        );

        // Damage & ignite any non-Shard-Lizard entity inside the flame corridor
        float soulDamageMult = isSoulPhase ? 2.0f : 1.0f;

        for (LivingEntity victim : victims) {
            if (isInsideFlameCorridor(victim, mouthPos, beamDir, beamLength, 1.35d)) {
                victim.setSecondsOnFire(4);
                if (animTick % 5 == 0) {
                    float fireDmg = (float) (4.0f * commander.getCombatConfig().spitFireDamageMultiplier.get() * soulDamageMult);
                    victim.hurt(ModDamageTypes.customFireDamage(serverLevel, commander), fireDmg);
                }
            }
        }
    }

    private boolean isInsideFlameCorridor(LivingEntity entity, Vec3 origin, Vec3 dir, double maxDist, double radius) {
        Vec3 toEntity = entity.getBoundingBox().getCenter().subtract(origin);
        double along = toEntity.dot(dir);
        if (along < 0.0d || along > maxDist) return false;
        Vec3 closestPoint = origin.add(dir.scale(along));
        return entity.getBoundingBox().inflate(radius).contains(closestPoint);
    }

    /**
     * =======================================================================
     * 4. VENGEANCE (175 lift -> 220 invisible -> 230 TP -> 313.4 strike + shake)
     * =======================================================================
     **/
    private void tickVengeance(int animTick) {
        if (!(commander.level() instanceof ServerLevel serverLevel)) return;

        float[] effectTicks = commander.getEffectTicks(); // {175.0f, 220.0f, 230.0f, 240.0f}
        float liftStartTick   = effectTicks[0];
        float liftEndTick     = effectTicks[1];
        float tpInvisibleTick = effectTicks[2];
        float reappearTick    = effectTicks[3];

        // 175.0 -> 220.0: Lift ~5 blocks into the air
        if (animTick >= liftStartTick && animTick < liftEndTick) {
            if (!liftStarted) {
                liftStarted = true;
                liftStartY = commander.getY();
                commander.setNoGravity(true);
            }
            float progress = Mth.clamp((animTick - liftStartTick) / (liftEndTick - liftStartTick), 0.0f, 1.0f);
            double targetY = liftStartY + (5.0d * progress);
            commander.setDeltaMovement(0.0d, (targetY - commander.getY()) * 0.4d, 0.0d);
        }

        // 220.0 -> 230.0: Stop lifting and hover
        if (animTick >= liftEndTick && animTick < tpInvisibleTick) {
            commander.setDeltaMovement(Vec3.ZERO);
        }

        // 230.0: Go invisible and teleport to HOME
        if (animTick >= tpInvisibleTick && !wentInvisible) {
            wentInvisible = true;
            commander.setDeltaMovement(Vec3.ZERO);
            commander.setNoGravity(false);
            commander.setInvisible(true);

            BlockPos home = commander.getHomePos();
            if (home != null) {
                commander.teleportTo(home.getX() + 0.5d, home.getY(), home.getZ() + 0.5d);
            }
        }

        // 240.0: Become visible once more at HOME
        if (animTick >= reappearTick && !becameVisible) {
            becameVisible = true;
            commander.setInvisible(false);

            LivingEntity lookTarget = commander.getTarget();
            if (lookTarget != null && lookTarget.isAlive()) {
                double dx = lookTarget.getX() - commander.getX();
                double dz = lookTarget.getZ() - commander.getZ();
                float faceYaw = (float) (Mth.atan2(dz, dx) * (180.0d / Math.PI)) - 90.0f;
                commander.setYRot(faceYaw);
                commander.yBodyRot = faceYaw;
                commander.yHeadRot = faceYaw;
            }
        }

        // 250.8 (Action Tick): 30-block Soul Fire floor + giant hemisphere + violent screen shake + 10 true damage to all non-Shard-Lizards
        float actionTick = commander.getAttackDamageTick()[0]; // 250.8f
        if (hitIndex == 0 && animTick >= actionTick) {
            hitIndex++;
            commander.setInvisible(false);
            commander.setNoGravity(false);

            double blastRadius = 30.0d;
            double blastRadiusSqr = blastRadius * blastRadius;

            // 1. Violent Screen Shake for all players within 45 blocks
            float shakeRadius = 45.0f;
            List<Player> nearbyPlayers = serverLevel.getEntitiesOfClass(
                    Player.class,
                    commander.getBoundingBox().inflate(shakeRadius),
                    p -> p.isAlive() && commander.distanceToSqr(p) <= shakeRadius * shakeRadius
            );
            for (Player player : nearbyPlayers) {
                CameraShakeEntity.cameraShake(
                        serverLevel,
                        player.position(),
                        shakeRadius,
                        3.2f, // Violent magnitude
                        30,   // 1.5s full intensity
                        15    // 0.75s smooth fadeout
                );
            }

            // 2. Spawn 30-block Soul Fire ground carpet + giant Soul Fire hemisphere dome
            spawnVengeanceNova(serverLevel, commander.getX(), commander.getY(), commander.getZ(), blastRadius);

            // 3. Deal 10.0 true damage to EVERY non-Shard-Lizard entity within 30 blocks
            List<LivingEntity> victims = serverLevel.getEntitiesOfClass(
                    LivingEntity.class,
                    commander.getBoundingBox().inflate(blastRadius),
                    e -> e != commander && e.isAlive() && !(e instanceof IShardLizard)
                            && !(e instanceof Player p && (p.isCreative() || p.isSpectator()))
                            && commander.distanceToSqr(e) <= blastRadiusSqr
            );

            float dmg = commander.getCurrentAttackDamage()[0]; // Flat 10.0f
            for (LivingEntity victim : victims) {
                victim.setSecondsOnFire(5);
                victim.hurt(ModDamageTypes.vengeanceDamage(serverLevel, commander), dmg);
            }

            commander.clearVengeanceTracking();
        }
    }

    private void spawnVengeanceNova(ServerLevel serverLevel, double centerX, double centerY, double centerZ, double radius) {
        var novaParticle = commander.isSoulFirePhase()
                ? ModParticles.SOUL_FLAME.get()
                : ModParticles.FLAME.get();

        // Part A: Fill the 30-block circular arena floor at the Commander's Y-level
        int radialRings = 20;
        for (int rStep = 1; rStep <= radialRings; rStep++) {
            double r = (radius * rStep) / radialRings;
            int circumferencePoints = Math.max(14, (int) Math.round(2.0d * Math.PI * r * 0.95d));
            for (int i = 0; i < circumferencePoints; i++) {
                double angle = (2.0d * Math.PI * i) / circumferencePoints;
                double px = centerX + Math.cos(angle) * r;
                double pz = centerZ + Math.sin(angle) * r;
                serverLevel.sendParticles(
                        novaParticle,
                        px, centerY + 0.15d, pz,
                        1, 0.15d, 0.05d, 0.15d, 0.01d
                );
            }
        }

        // Part B: Dense, massive expanding hemisphere dome centered on the Commander
        int latitudeRings = 30;
        int maxEquatorialPts = 104;
        double domeOutwardSpeed = 0.85d;

        for (int lat = 0; lat <= latitudeRings; lat++) {
            double phi = (Math.PI * 0.5d * lat) / latitudeRings;
            double dirY = Math.cos(phi);
            double horizRadius = Math.sin(phi);
            int pointsInRing = Math.max(1, (int) Math.round(maxEquatorialPts * horizRadius));

            for (int lon = 0; lon < pointsInRing; lon++) {
                double theta = (2.0d * Math.PI * lon) / pointsInRing;
                double dirX = horizRadius * Math.cos(theta);
                double dirZ = horizRadius * Math.sin(theta);

                serverLevel.sendParticles(
                        novaParticle,
                        centerX, centerY + 0.2d, centerZ,
                        0,
                        dirX, dirY, dirZ,
                        domeOutwardSpeed
                );
            }
        }
    }

    // =======================================================================
    // HELPERS
    // =======================================================================
    private boolean isExemptFromVengeanceInterrupt(int type) {
        return type == ShardLizardCommander.STUN_ROAR
                || type == ShardLizardCommander.SPIT_FIRE
                || type == ShardLizardCommander.SUMMON;
    }

    private boolean isUninterruptibleOrRangedSpecial(int type) {
        return type == ShardLizardCommander.STUN_ROAR
                || type == ShardLizardCommander.SUMMON
                || type == ShardLizardCommander.VENGEANCE
                || type == ShardLizardCommander.SPIT_FIRE;
    }

    private boolean isStationaryAttack(int type) {
        return type == ShardLizardCommander.STUN_ROAR
                || type == ShardLizardCommander.SUMMON
                || type == ShardLizardCommander.VENGEANCE
                || type == ShardLizardCommander.SPIT_FIRE;
    }

    private double getMeleeReachSqr(LivingEntity target) {
        double reach = (commander.getBbWidth() * 0.75d) + target.getBbWidth() + 1.2d;
        return reach * reach;
    }

    private void spawnSummonShieldBurst(ServerLevel serverLevel, double centerX, double centerY, double centerZ) {
        int latitudeRings = 14;     // 14 vertical rings from the top pole down to ground level (top hemisphere only)
        int maxEquatorialPts = 44;  // 44 particles around the base ring (~350+ total particles per dome)
        double outwardSpeed = 0.14d; // Expands outward and settles ~1.0 block away from the summon

        for (int lat = 0; lat <= latitudeRings; lat++) {
            // phi goes from 0 (straight up) to PI/2 (ground horizon) -> top half of sphere only!
            double phi = (Math.PI * 0.5d * lat) / latitudeRings;
            double dirY = Math.cos(phi);
            double horizRadius = Math.sin(phi);

            // Scale horizontal point count by ring circumference so density stays even from pole to ground
            int pointsInRing = Math.max(1, (int) Math.round(maxEquatorialPts * horizRadius));

            for (int lon = 0; lon < pointsInRing; lon++) {
                double theta = (2.0d * Math.PI * lon) / pointsInRing;
                double dirX = horizRadius * Math.cos(theta);
                double dirZ = horizRadius * Math.sin(theta);

                // Spawn slightly above ground (centerY + 0.1) so horizon particles don't clip into floor blocks
                serverLevel.sendParticles(
                        ParticleTypes.END_ROD,
                        centerX, centerY + 0.1d, centerZ,
                        0,
                        dirX, dirY, dirZ,
                        outwardSpeed
                );
            }
        }
    }

    private int countNearbyShardLizards() {
        return commander.level().getEntitiesOfClass(
                LivingEntity.class,
                commander.getBoundingBox().inflate(32.0d),
                e -> e != commander && e.isAlive() && e instanceof IShardLizard
        ).size();
    }
}