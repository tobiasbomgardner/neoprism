package net.tobias.neo_prism.config;

import net.minecraft.ChatFormatting;
import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.fml.common.Mod;
import net.tobias.neo_prism.NeoPrism;
import net.tobias.neo_prism.client.durability_tooltip.TooltipColorStyle;
import net.tobias.neo_prism.client.durability_tooltip.TooltipStyle;
import net.tobias.neo_prism.util.ConfigUtils;
import net.tobias.neo_prism.util.TranslateUtils;

@Mod.EventBusSubscriber(modid = NeoPrism.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class ModConfigHandler {
    public static final ForgeConfigSpec.Builder COMMON_BUILDER = new ForgeConfigSpec.Builder();
    public static final ForgeConfigSpec.Builder CLIENT_BUILDER = new ForgeConfigSpec.Builder();
    public static final ForgeConfigSpec COMMON_SPEC;
    public static final ForgeConfigSpec CLIENT_SPEC;
    public static final Common COMMON;
    public static final Client CLIENT;
    public static final double MAX_DOUBLE = 1000.0d;
    public static final int MAX_INT = 1000;

    static {
        COMMON = new Common(COMMON_BUILDER);
        CLIENT = new Client(CLIENT_BUILDER);
        COMMON_SPEC = COMMON_BUILDER.build();
        CLIENT_SPEC = CLIENT_BUILDER.build();
    }

    private static String getTranslationKey(String key) {
        return TranslateUtils.simpleConfigText(key, null).getString();
    }

    public static class Common {
        public final Item items;
        public final Block blocks;
        public final Entity entities;
        public final Mob mobs;
        public final Other others;

        public Common(final ForgeConfigSpec.Builder builder) {
            items = new Item(builder);
            blocks = new Block(builder);
            entities = new Entity(builder);
            mobs = new Mob(builder);
            others = new Other(builder);
        }

        public static class Item {
            public final Lizard lizard;
            public final Prismatic prismatic;

            public Item(final ForgeConfigSpec.Builder builder) {
                builder.push("Items");
                lizard = new Lizard(builder);
                prismatic = new Prismatic(builder);
                builder.pop();
            }

            public static class Lizard {
                public final ToolsAndWeapons toolsAndWeapons;

                public Lizard(final ForgeConfigSpec.Builder builder) {
                    builder.push("Lizard");
                    toolsAndWeapons = new ToolsAndWeapons(builder);
                    builder.pop();
                }

                public static class ToolsAndWeapons {
                    public final LizardTailSpike lizardTailSpike;

                    public ToolsAndWeapons(final ForgeConfigSpec.Builder builder) {
                        builder.push("ToolsAndWeapons");
                        lizardTailSpike = new LizardTailSpike(builder);
                        builder.pop();
                    }
                    public static class LizardTailSpike {
                        public final ForgeConfigSpec.BooleanValue isSpikeConsumedOnUse;
                        public final ForgeConfigSpec.IntValue thrownProjectileVariant;
                        public final ForgeConfigSpec.DoubleValue thrownProjectileBaseDamage;

                        public LizardTailSpike(final ForgeConfigSpec.Builder builder) {
                            builder.push("LizardTailSpike");
                            isSpikeConsumedOnUse = ConfigUtils.booleanConfigOption(builder, getTranslationKey("ItemLizaToAnWeapLizTSpiConsumedOnUse"), "Consumed On Use", true, "Whether the Lizard Tail Spike is consumed on use.", "Allowed Values: true, false", "Default: true");
                            thrownProjectileVariant = ConfigUtils.intConfigOption(builder, getTranslationKey("ItemLizaToAnWeapLizTSpiThrownVariant"), "Thrown Variant", 1, 0, 1, "The variant of the projectile thrown by the Lizard Tail Spike.", "Allowed Range: 0 ~ 1", "Default: 1");
                            thrownProjectileBaseDamage = ConfigUtils.doubleConfigOption(builder, getTranslationKey("ItemLizaToAnWeapLizTSpiThrownBaseDamage"), "Thrown Base Damage", 5.0d, 0.0d, MAX_DOUBLE, "The base damage of the thrown projectile.", "Allowed Range 0.0 ~ " + MAX_DOUBLE, "Default: 5.0");
                            builder.pop();
                        }
                    }
                }
            }
            public static class Prismatic {
                public final ToolsAndWeapons toolsAndWeapons;

                public Prismatic(final ForgeConfigSpec.Builder builder) {
                    builder.push("Prismatic");
                    toolsAndWeapons = new ToolsAndWeapons(builder);
                    builder.pop();
                }

                public static class ToolsAndWeapons {
                    public final PrismLighter prismLighter;

                    public ToolsAndWeapons(final ForgeConfigSpec.Builder builder) {
                        builder.push("ToolsAndWeapons");
                        prismLighter = new PrismLighter(builder);
                        builder.pop();
                    }

                    public static class PrismLighter {
                        public ForgeConfigSpec.IntValue maxDurability;
                        public int durability;

                        public PrismLighter(final ForgeConfigSpec.Builder builder) {
                            builder.push("PrismLighter");
                            durability = 0;
                            maxDurability = ConfigUtils.intConfigOption(builder, getTranslationKey("ItemPrisToAnWeapPrisLightPrismLighterDurability"), "Prism Lighter Durability", 150, 1, MAX_INT, "The max durability of the Prism Lighter (Requires Restart).", "Allowed Range 0.0 ~ " + MAX_INT, "Default: 150");
                            builder.pop();
                        }
                    }
                }
            }
        }
        public static class Block {
            public final AncientRepstoneDoorOfKings  ancientRepstoneDoorOfKings;

            public Block(final ForgeConfigSpec.Builder builder) {
                builder.push("Blocks");
                ancientRepstoneDoorOfKings = new AncientRepstoneDoorOfKings(builder);
                builder.pop();
            }

            public static class AncientRepstoneDoorOfKings {
                public final ForgeConfigSpec.BooleanValue requiresKeyToOpen;

                public AncientRepstoneDoorOfKings(final ForgeConfigSpec.Builder builder) {
                    builder.push("AncientRepstoneDoorOfKings");
                    requiresKeyToOpen = ConfigUtils.booleanConfigOption(builder, getTranslationKey("BloAncRepDoOfKsRequiresKey"), "Ancient Repstone Door Of Kings Requires Key", true, "Whether the Ancient Repstone Door Of Kings requires the key to open.", "Allowed Values: true, false", "Default: true");
                    builder.pop();
                }
            }
        }
        public static class Entity {
            public final FallingBlock fallingBlock;

            public Entity(final ForgeConfigSpec.Builder builder) {
                builder.push("Entities");
                fallingBlock = new FallingBlock(builder);
                builder.pop();
            }

            public static class FallingBlock {
                public final ForgeConfigSpec.BooleanValue fallingBlocksSpawn;
                public final ForgeConfigSpec.IntValue downwardBlockDetectionRange;

                public FallingBlock(final ForgeConfigSpec.Builder builder) {
                    builder.push("FallingBlock");
                    fallingBlocksSpawn = ConfigUtils.booleanConfigOption(builder, getTranslationKey("EntFallBloFallingBlocksSpawn"), "Falling Blocks Spawn", true, "Whether Falling Blocks should spawn.", "Allowed Range 0.0 ~ " + MAX_DOUBLE, "Default: true");
                    downwardBlockDetectionRange = ConfigUtils.intConfigOption(builder, getTranslationKey("EntFallBloBelowCheckRange"), "Below Check Range", 3, 1, 10, "Set the maximum range for downward block detection to determine the Y-axis position where the entity spawns", "Allowed Range: 1 ~ 10", "Default: 3");
                    builder.pop();
                }
            }
        }
        public static class Mob {
            public final Projectile projectiles;
            public final ShardLizards shardLizards;

            public Mob(final ForgeConfigSpec.Builder builder) {
                builder.push("Mobs");
                projectiles = new Projectile(builder);
                shardLizards = new ShardLizards(builder);
                builder.pop();
            }

            public static class Projectile {
                public final ShardLizardTailSpike shardLizardTailSpike;

                public Projectile(final ForgeConfigSpec.Builder builder) {
                    builder.push("Projectiles");
                    shardLizardTailSpike = new ShardLizardTailSpike(builder);
                    builder.pop();
                }

                public static class ShardLizardTailSpike {
                    public final ForgeConfigSpec.DoubleValue baseDamage;
                    public final ForgeConfigSpec.DoubleValue paralysisApplicationChance;

                    public ShardLizardTailSpike(final ForgeConfigSpec.Builder builder) {
                        builder.push("ShardLizardTailSpike");
                        baseDamage = ConfigUtils.doubleConfigOption(builder, getTranslationKey("MobProjSLTSBaseDamage"), "Base Damage", 3.0d, 0.0d, MAX_DOUBLE, "The base damage of the projectile.", "Allowed Range 0.0 ~ " + MAX_DOUBLE, "Default: 3.0");
                        paralysisApplicationChance = ConfigUtils.doubleConfigOption(builder, getTranslationKey("MobProjSLTSParalysisApplicationChance"), "Paralysis Application Chance", 0.35d, 0.0d, 1.0d, "The chance of a variant 0 projectile to apply the Paralysis effect.", "Allowed Range: 0.0 ~ 1.0", "Default: 0.35");
                        builder.pop();
                    }
                }
            }
            public static class ShardLizards {
                public final Scout scout;
                public final Charger charger;
                public final Slasher slasher;
                public final Thrasher thrasher;
                public final SpikeThrower spikeThrower;
                public final Commander commander;

                public ShardLizards(final ForgeConfigSpec.Builder builder) {
                    builder.push("ShardLizards");
                    scout = new Scout(builder);
                    charger = new Charger(builder);
                    slasher = new Slasher(builder);
                    thrasher = new Thrasher(builder);
                    spikeThrower = new SpikeThrower(builder);
                    commander = new Commander(builder);
                    builder.pop();
                }

                public static class Scout {
                    public final ForgeConfigSpec.DoubleValue hpMultiplier;
                    public final ForgeConfigSpec.DoubleValue attackMultiplier;
                    public final ForgeConfigSpec.BooleanValue attackFullScaleSet;
                    public final ForgeConfigSpec.BooleanValue alertWhenHurt;
                    public final ForgeConfigSpec.IntValue requiredShardCountForReward;

                    public Scout(final ForgeConfigSpec.Builder builder) {
                        builder.push("Scout");
                        hpMultiplier = ConfigUtils.doubleConfigOption(builder, getTranslationKey("MobSharLizScoutHPMultiplier"), "SLScout HP Multiplier", 1.0d, 0.0d, MAX_DOUBLE, "The Shard Lizard Scout's Health multiplier.", "Allowed Range 0.0 ~ " + MAX_DOUBLE, "Default: 1.0");
                        attackMultiplier = ConfigUtils.doubleConfigOption(builder, getTranslationKey("MobSharLizScoutAttackMultiplier"), "SLScout Attack Multiplier", 1.0d, 0.0d, MAX_DOUBLE, "The Shard Lizard Scout's attack multiplier.", "Allowed Range 0.0 ~ " + MAX_DOUBLE, "Default: 1.0");
                        attackFullScaleSet = ConfigUtils.booleanConfigOption(builder, getTranslationKey("MobSharLizScoutLSAPlayers"), "SLScout Attacks Players With Full Lizard Scale Armor Equipped", false, "Whether the Shard Lizard Scout will attack players with a full set of Lizard Scale Armor equipped.", "Allowed Values: true, false", "Default: false");
                        alertWhenHurt = ConfigUtils.booleanConfigOption(builder, getTranslationKey("MobSharLizScoutAlertWhenHurt"), "SLScout Alerts Other Lizards When Hurt", true, "Whether the Shard Lizard Scout alerts all Shard Lizard mobs when hurt.", "Allowed Values: true, false", "Default: true");
                        requiredShardCountForReward = ConfigUtils.intConfigOption(builder, getTranslationKey("MobSharLizScoutRewardMinimumShardRequirements"), "SLScout Reward Minimum Shard Requirements", 10, 1, MAX_INT, "The minimum amount of Shards the Shard Lizard Scout needs to reward a scale.", "Allowed Range 0.0 ~ " + MAX_INT, "Default: 10");
                        builder.pop();
                    }
                }
                public static class Charger {
                    public final ForgeConfigSpec.DoubleValue hpMultiplier;
                    public final ForgeConfigSpec.DoubleValue biteAttackMultiplier;
                    public final ForgeConfigSpec.DoubleValue dashAttackMultiplier;

                    public Charger(final ForgeConfigSpec.Builder builder) {
                        builder.push("Charger");
                        hpMultiplier = ConfigUtils.doubleConfigOption(builder, getTranslationKey("MobSharLizCharHPMultiplier"), "SLCharger HP Multiplier", 1.0d, 0.0d, MAX_DOUBLE, "The Shard Lizard Charger's Health multiplier.", "Allowed Range 0.0 ~ " + MAX_DOUBLE, "Default: 1.0");
                        biteAttackMultiplier = ConfigUtils.doubleConfigOption(builder, getTranslationKey("MobSharLizCharBiteAttackMultiplier"), "SLCharger Bite Attack Multiplier", 1.0d, 0.0d, MAX_DOUBLE, "The Shard Lizard Charger's Bite attack damage multiplier.", "Allowed Range 0.0 ~ " + MAX_DOUBLE, "Default: 1.0");
                        dashAttackMultiplier = ConfigUtils.doubleConfigOption(builder, getTranslationKey("MobSharLizCharDashAttackMultiplier"), "SLCharger Dash Attack Multiplier", 1.0d, 0.0d, MAX_DOUBLE, "The Shard Lizard Charger's Dash attack damage multiplier.", "Allowed Range 0.0 ~ " + MAX_DOUBLE, "Default: 1.0");
                        builder.pop();
                    }
                }
                public static class Slasher {
                    public final ForgeConfigSpec.DoubleValue hpMultiplier;
                    public final ForgeConfigSpec.DoubleValue rightSlashAttackMultiplier;
                    public final ForgeConfigSpec.DoubleValue leftSlashAttackMultiplier;
                    public final ForgeConfigSpec.DoubleValue slamSlashAttackMultiplier;
                    public final ForgeConfigSpec.DoubleValue comboAttackMultiplier;
                    public final ForgeConfigSpec.BooleanValue comboLocked;

                    public Slasher(final ForgeConfigSpec.Builder builder) {
                        hpMultiplier = ConfigUtils.doubleConfigOption(builder, getTranslationKey("MobSharLizSlaHPMultiplier"), "SLSlasher Hp Multiplier", 1.0d, 0.0d, MAX_DOUBLE, "The Shard Lizard Slasher's Health Multiplier.", "Allowed Range 0.0 ~ " + MAX_DOUBLE, "Default: 1.0");
                        rightSlashAttackMultiplier = ConfigUtils.doubleConfigOption(builder, getTranslationKey("MobSharLizSlaRSAttackMultiplier"), "SLSlasher RS Attack Multiplier", 1.0d, 0.0d, MAX_DOUBLE, "The Shard Lizard Slasher's Right Slash attack damage multiplier.", "Allowed Range 0.0 ~ " + MAX_DOUBLE, "Default: 1.0");
                        leftSlashAttackMultiplier = ConfigUtils.doubleConfigOption(builder, getTranslationKey("MobSharLizSlaLSAttackMultiplier"), "SLSlasher LS Attack Multiplier", 1.0d, 0.0d, MAX_DOUBLE, "The Shard Lizard Slasher's Left Slash attack damage multiplier.", "Allowed Range 0.0 ~ " + MAX_DOUBLE, "Default: 1.0");
                        slamSlashAttackMultiplier = ConfigUtils.doubleConfigOption(builder, getTranslationKey("MobSharLizSlaSlamAttackMultiplier"), "SLSlasher Slam Attack Multiplier", 1.0d, 0.0d, MAX_DOUBLE, "The Shard Lizard Slasher's Slam Slash attack damage multiplier.", "Allowed Range 0.0 ~ " + MAX_DOUBLE, "Default: 1.0");
                        comboAttackMultiplier = ConfigUtils.doubleConfigOption(builder, getTranslationKey("MobSharLizSlaComboAttackMultiplier"), "SLSlasher Combo Attack Multiplier", 1.0d, 0.0d, MAX_DOUBLE, "The Shard Lizard Slasher's Combo attack damage multiplier.", "Allowed Range 0.0 ~ " + MAX_DOUBLE, "Default: 1.0");
                        comboLocked = ConfigUtils.booleanConfigOption(builder, getTranslationKey("MobSharLizSlaComboLocked"), "SLSlasher Combo Paralysis Lock", true, "Whether the Slasher's Combo should be locked behind it's target being under the Paralysis effect.", "Allowed Values: true, false", "Default: true");
                        builder.push("Slasher");
                        builder.pop();
                    }
                }
                public static class Thrasher {
                    public final ForgeConfigSpec.DoubleValue hpMultiplier;
                    public final ForgeConfigSpec.DoubleValue spinAttackMultiplier;
                    public final ForgeConfigSpec.DoubleValue slamAttackMultiplier;
                    public final ForgeConfigSpec.DoubleValue comboAttackMultiplier;
                    public final ForgeConfigSpec.BooleanValue comboAppliesParalysis;
                    public final ForgeConfigSpec.DoubleValue spinParalysisChance;
                    public final ForgeConfigSpec.DoubleValue slamParalysisChance;

                    public Thrasher(final ForgeConfigSpec.Builder builder) {
                        builder.push("Thrasher");
                        hpMultiplier = ConfigUtils.doubleConfigOption(builder, getTranslationKey("MobSharLizThraHPMultiplier"), "SLThrasher Hp Multiplier", 1.0d, 0.0d, MAX_DOUBLE, "The Shard Lizard Thrasher's Health multiplier.", "Allowed Range 0.0 ~ " + MAX_DOUBLE, "Default: 1.0");
                        spinAttackMultiplier = ConfigUtils.doubleConfigOption(builder, getTranslationKey("MobSharLizThraSpinAttackMultiplier"), "SLThrasher Spin Attack Multiplier", 1.0d, 0.0d, MAX_DOUBLE, "The Shard Lizard Thrasher's Spin attack damage multiplier.", "Allowed Range 0.0 ~ " + MAX_DOUBLE, "Default: 1.0");
                        slamAttackMultiplier = ConfigUtils.doubleConfigOption(builder, getTranslationKey("MobSharLizThraSlamAttackMultiplier"), "SLThrasher Slam Attack Multiplier", 1.0d, 0.0d, MAX_DOUBLE, "The Shard Lizard Thrasher's Slam attack damage multiplier.", "Allowed Range 0.0 ~ " + MAX_DOUBLE, "Default: 1.0");
                        comboAttackMultiplier = ConfigUtils.doubleConfigOption(builder, getTranslationKey("MobSharLizThraComboAttackMultiplier"), "SLThrasher Combo Attack Multiplier", 1.0d, 0.0d, MAX_DOUBLE, "The Shard Lizard Thrasher's Combo attack damage multiplier.", "Allowed Range 0.0 ~ " + MAX_DOUBLE, "Default: 1.0");
                        comboAppliesParalysis = ConfigUtils.booleanConfigOption(builder, getTranslationKey("MobSharLizThraComboAppliesParalysis"), "SLThrasher Combo Applies Paralysis", true, "Whether the Thrasher's Combo attack applies Paralysis with last hit.", "Allowed Values: true, false", "Default: true");
                        spinParalysisChance = ConfigUtils.doubleConfigOption(builder, getTranslationKey("MobSharLizThraSpinParalysisChance"), "SLThrasher Spin Paralysis Chance", 0.15d, 0.0d, MAX_DOUBLE, "The chance of Paralysis being applied with the Thrasher's Spin attack", "Allowed Range 0.0 ~ " + MAX_DOUBLE, "Default: 0.10");
                        slamParalysisChance = ConfigUtils.doubleConfigOption(builder, getTranslationKey("MobSharLizThraSlamParalysisChance"), "SLThrasher Slam Paralysis Chance", 0.10d, 0.0d, MAX_DOUBLE, "The chance of Paralysis being applied with the Thrasher's Slam attack.", "Allowed Range 0.0 ~ " + MAX_DOUBLE, "Default: 0.15");
                        builder.pop();
                    }
                }
                public static class SpikeThrower {
                    public final ForgeConfigSpec.DoubleValue hpMultiplier;
                    public final ForgeConfigSpec.DoubleValue attackMultiplier;
                    public final ForgeConfigSpec.DoubleValue attackParalysisChance;

                    public SpikeThrower(final ForgeConfigSpec.Builder builder) {
                        builder.push("SpikeThrower");
                        hpMultiplier = ConfigUtils.doubleConfigOption(builder, getTranslationKey("MobSharLizSpiThroHPMultiplier"), "SLSpikeThrower Hp Multiplier", 1.0d, 0.0d, MAX_DOUBLE, "The Shard Lizard Spike Thrower's Health multiplier.", "Allowed Range 0.0 ~ " + MAX_DOUBLE, "Default: 1.0");
                        attackMultiplier = ConfigUtils.doubleConfigOption(builder, getTranslationKey("MobSharLizSpiThroAttackMultiplier"), "SLSpikeThrower Attack Multiplier", 1.0d, 0.0d, MAX_DOUBLE, "The Shard Lizard Spike Thrower's attack multiplier.", "Allowed Range 0.0 ~ " + MAX_DOUBLE, "Default: 1.0");
                        attackParalysisChance = ConfigUtils.doubleConfigOption(builder, getTranslationKey("MobSharLizSpiThroAttackParalysisChance"), "SLSpikeThrower Attack Paralysis Chance", 0.10d, 0.0d, MAX_DOUBLE, "The chance of Paralysis being applied with the Spike Thrower's attack.", "Allowed Range 0.0 ~ " + MAX_DOUBLE, "Default: 0.10");
                        builder.pop();
                    }

                }
                public static class Commander {
                    public final InActiveRules inActiveRules;
                    public final Combat combat;

                    public Commander(final ForgeConfigSpec.Builder builder) {
                        builder.push("Commander");
                        inActiveRules = new InActiveRules(builder);
                        combat = new Combat(builder);
                        builder.pop();
                    }

                    public static class InActiveRules {
                        public final ForgeConfigSpec.BooleanValue canRegenWithNoTarget;
                        public final ForgeConfigSpec.DoubleValue regenWithNoTargetMultiplier;
                        public final ForgeConfigSpec.BooleanValue remainAwake;
                        public final ForgeConfigSpec.DoubleValue wakeUpDistance;

                        public InActiveRules(final ForgeConfigSpec.Builder builder) {
                            builder.push("InActiveRules");
                            canRegenWithNoTarget = ConfigUtils.booleanConfigOption(builder, getTranslationKey("MobSharLizCommIARCanRegen"), "SLCommander Can Regen With No Target", true, "Whether the Commander should regenerate health when it has no target or is inactive.", "Allowed Values: true, false", "Default: false");
                            regenWithNoTargetMultiplier = ConfigUtils.doubleConfigOption(builder, getTranslationKey("MobSharLizCommIARRegenMultiplier"), "SLCommander Regen Multiplier", 1.0d, 0.0d, MAX_DOUBLE, "Takes effect if 'SLCommander Regen With No Target' is set to 'true'. The Commander's regeneration multiplier.", "Allowed Range 0.0 ~ " + MAX_DOUBLE, "Default: 1.0");
                            remainAwake = ConfigUtils.booleanConfigOption(builder, getTranslationKey("MobSharLizCommIARRemainAwake"), "SLCommander Remains Awake", false, "Whether the Commander should remain active once awakened.", "Allowed Values: true, false", "Default: false");
                            wakeUpDistance = ConfigUtils.doubleConfigOption(builder, getTranslationKey("MobSharLizCommIARWakeRange"), "SLCommander Wakeup Range", 20.0d, 1.0d, MAX_DOUBLE, "How close a eligible target must be to awaken the Commander.", "Allowed Range 0.0 ~ " + MAX_DOUBLE, "Default: 20.0");
                            builder.pop();
                        }
                    }
                    public static class Combat {
                        public final ForgeConfigSpec.DoubleValue hpMultiplier;
                        public final ForgeConfigSpec.DoubleValue biteMultiplier;
                        public final ForgeConfigSpec.DoubleValue whipMultiplier;
                        public final ForgeConfigSpec.DoubleValue heavySlashMultiplier;
                        public final ForgeConfigSpec.DoubleValue doubleWhipMultiplier;
                        public final ForgeConfigSpec.DoubleValue heavySlashesMultiplier;
                        public final ForgeConfigSpec.DoubleValue heavySlashesWithSlamMultiplier;
                        public final ForgeConfigSpec.DoubleValue threeComboMultiplier;
                        public final ForgeConfigSpec.DoubleValue doubleWhipHeavySlashesWithSlamMultiplier;
                        public final ForgeConfigSpec.BooleanValue stunRoarDamages;
                        public final ForgeConfigSpec.DoubleValue stunRoarDamageMultiplier;
                        public final ForgeConfigSpec.DoubleValue spitFireDamageMultiplier;
//                        public final ForgeConfigSpec.DoubleValue spitFireRange;
                        public final VENGEANCE vengeance;

                        public Combat(final ForgeConfigSpec.Builder builder) {
                            builder.push("Combat");
                            hpMultiplier = ConfigUtils.doubleConfigOption(builder, getTranslationKey("MobSharLizCommCombHPMultiplier"), "The Shard Lizard Commander's Health multiplier.", 1.0, 0.0, MAX_DOUBLE, "The Shard Lizard Commander's Health multiplier.", "Allowed Range: 1.0 ~ " + MAX_DOUBLE, "Default: 1.0");
                            biteMultiplier = ConfigUtils.doubleConfigOption(builder, getTranslationKey("MobSharLizCommCombBiteMultiplier"), "SLCommander Bite Attack Multiplier", 1.0, 0.0, MAX_DOUBLE, "The Shard Lizard Commander's Bite attack damage multiplier.", "Allowed Range: 1.0 ~ " + MAX_DOUBLE, "Default: 1.0");
                            whipMultiplier = ConfigUtils.doubleConfigOption(builder, getTranslationKey("MobSharLizCommCombWhipMultiplier"), "SLCommander Whip Attack Multiplier", 1.0, 0.0, MAX_DOUBLE, "The Shard Lizard Commander's Whip attack damage multiplier.", "Allowed Range: 1.0 ~ " + MAX_DOUBLE, "Default: 1.0");
                            heavySlashMultiplier = ConfigUtils.doubleConfigOption(builder, getTranslationKey("MobSharLizCommCombHeavySlashMultiplier"), "SLCommander Heavy Slash Attack Multiplier", 1.0, 0.0, MAX_DOUBLE, "The Shard Lizard Commander's Heavy Slash attack damage multiplier.", "Allowed Range: 1.0 ~ " + MAX_DOUBLE, "Default: 1.0");
                            doubleWhipMultiplier = ConfigUtils.doubleConfigOption(builder, getTranslationKey("MobSharLizCommCombDoubleWhipMultiplier"), "SLCommander Double Whip Attack Multiplier", 1.0, 0.0, MAX_DOUBLE, "The Shard Lizard Commander's Double Whip attack damage multiplier.", "Allowed Range: 1.0 ~ " + MAX_DOUBLE, "Default: 1.0");
                            heavySlashesMultiplier = ConfigUtils.doubleConfigOption(builder, getTranslationKey("MobSharLizCommCombHeavySlashesMultiplier"), "SLCommander Heavy Slashes Attack Multiplier", 1.0, 0.0, MAX_DOUBLE, "The Shard Lizard Commander's Heavy Slashes attack damage multiplier.", "Allowed Range: 1.0 ~ " + MAX_DOUBLE, "Default: 1.0");
                            heavySlashesWithSlamMultiplier = ConfigUtils.doubleConfigOption(builder, getTranslationKey("MobSharLizCommCombHeavySlashesWSlamMultiplier"), "SLCommander Heavy Slashes With Slam Attack Multiplier", 1.0, 0.0, MAX_DOUBLE, "The Shard Lizard Commander's Heavy Slashes with Slam attack damage multiplier.", "Allowed Range: 1.0 ~ " + MAX_DOUBLE, "Default: 1.0");
                            threeComboMultiplier = ConfigUtils.doubleConfigOption(builder, getTranslationKey("MobSharLizCommCombThreeComboMultiplier"), "SLCommander Three Strike Combo Attack Multiplier", 1.0, 0.0, MAX_DOUBLE, "The Shard Lizard Commander's Three Strike Combo attack damage Multiplier.", "Allowed Range: 1.0 ~ " + MAX_DOUBLE, "Default: 1.0");
                            doubleWhipHeavySlashesWithSlamMultiplier = ConfigUtils.doubleConfigOption(builder, getTranslationKey("MobSharLizCommCombDWHSWSCMultiplier"), "SLCommander DWHSWSC Attack Multiplier", 1.0, 0.0, MAX_DOUBLE, "The Shard Lizard Commander's Double Whip + Heavy Slashes With Slam Combo attack damage multiplier.", "Allowed Range: 1.0 ~ " + MAX_DOUBLE, "Default: 1.0");
                            stunRoarDamages = ConfigUtils.booleanConfigOption(builder, getTranslationKey("MobSharLizCommCombStunRoarDealsDamage"), "SLCommander Stun Roar Deals Damage", false, "Whether the Shard Lizard Commander's Stun Roar should deal damage in addition to pushing you away and giving you Paralysis.", "Allowed Values: true, false", "Default: false");
                            stunRoarDamageMultiplier = ConfigUtils.doubleConfigOption(builder, getTranslationKey("MobSharLizCommCombStunRoarMultiplier"), "SLCommander Stun Roar Attack Multiplier", 1.0, 0.0, MAX_DOUBLE, "If the previous option is set to 'true' this is used. The Shard Lizard Commander's Stun Roar attack damage multiplier.", "Allowed Range: 1.0 ~ " + MAX_DOUBLE, "Default: 1.0");
                            spitFireDamageMultiplier = ConfigUtils.doubleConfigOption(builder, getTranslationKey("MobSharLizCommCombSpitFireMultiplier"), "SLCommander Spit Fire Attack Multiplier", 1.0, 0.0, MAX_DOUBLE, "The Shard Lizard Commander's Spit Fire attack damage multiplier.", "Allowed Range: 1.0 ~ " + MAX_DOUBLE, "Default: 1.0");
//                            spitFireRange = ConfigUtils.doubleConfigOption(builder, getTranslationKey("MobSharLizCommCombSpitFireRange"), "SLCommander Spit Fire Range", ?.0, 1.0, MAX_DOUBLE, "How far the Commander's Spit Fire attack reaches.", "Allowed Range: 1.0 ~ " + MAX_DOUBLE, "Default: ?.0");
                            vengeance = new VENGEANCE(builder);
                            builder.pop();
                        }

                        public static class VENGEANCE {
                            public final ForgeConfigSpec.BooleanValue isLocked;
                            public final ForgeConfigSpec.BooleanValue announceMeterStatus;
                            public final ForgeConfigSpec.IntValue vengeanceFireMark;
                            public final ForgeConfigSpec.DoubleValue damageMultiplier;
                            public final ForgeConfigSpec.BooleanValue shouldGainFullHP;
                            public final ForgeConfigSpec.BooleanValue shouldGainHPWithEachLandedStrike;
                            public final ForgeConfigSpec.IntValue eachLandedStrikeHPGain;

                            public VENGEANCE(final ForgeConfigSpec.Builder builder) {
                                builder.push("VENGEANCE");
                                isLocked = ConfigUtils.booleanConfigOption(builder, getTranslationKey("MobSharLizCommCombVENGHPLocked"), "SLCommander VENGEANCE Locked Behind 50% HP", false, "Whether VENGEANCE should be locked behind 50% hp.", "Allowed Values: true, false", "Default: false");
                                announceMeterStatus = ConfigUtils.booleanConfigOption(builder, getTranslationKey("MobSharLizCommCombVENGShouldAnnounceMeterValue"), "SLCommander Announce VENGEANCE METER Value", false, "Whether to announce the Commander's VENGEANCE METER status.", "Allowed Values: true, false", "Default: false");
                                vengeanceFireMark = ConfigUtils.intConfigOption(builder, getTranslationKey("MobSharLizCommCombVENGFireValue"), "SLCommander VENGEANCE Fire Value", 7, 1, 100, "The VENGEANCE METER value to use VENGEANCE at. The VENGEANCE METER goes up 1 everytime the Commander takes damage, or 2 when that damage is ranged. Is goes down by 1 everytime the Commander successfully lands a hit.", "Allowed Range: 0 ~ " + MAX_INT, "Default: 7");
                                damageMultiplier = ConfigUtils.doubleConfigOption(builder, getTranslationKey("MobSharLizCommCombVENGDamageMultiplier"), "SLCommander VENGEANCE Attack Multiplier", 1.0, 0.0, MAX_DOUBLE, "VENGEANCE's attack damage multiplier.", "Allowed Range: 0 ~ " + MAX_DOUBLE, "Default: 1.0");
                                shouldGainFullHP = ConfigUtils.booleanConfigOption(builder, getTranslationKey("MobSharLizCommCombVENGGainFullHP"), "SLCommander Gain Full HP After VENGEANCE", false, "Whether the Commander should gain full health after killing it's target with VENGEANCE.", "Allowed Values: true, false", "Default: false");
                                shouldGainHPWithEachLandedStrike = ConfigUtils.booleanConfigOption(builder, getTranslationKey("MobSharLizCommCombVENGGainHPWithDealtDamage"), "SLCommander Gain HP With VENGEANCE Strikes", true, "Whether the Commander should gain health with every VENGEANCE damage dealt.", "Allowed Values: true, false", "Default: true");
                                eachLandedStrikeHPGain = ConfigUtils.intConfigOption(builder, getTranslationKey("MobSharLizCommCombVENGLandedStrikeRegen"), "SLCommander VENGEANCE Landed Strike Regen Amount", 3, 0, MAX_INT, "How much health the Commander gets from every landed VENGEANCE strike.", "Allowed Range: 0 ~ " + MAX_INT, "Default: 3");
                                builder.pop();
                            }
                        }
                    }
                }
            }
        }
        public static class Other {
            public final General general;
            public final Bosses bosses;

            public Other(final ForgeConfigSpec.Builder builder) {
                builder.push("Others");
                general = new General(builder);
                bosses = new Bosses(builder);
                builder.pop();
            }

            public static class General {
                public final ForgeConfigSpec.BooleanValue dropBlocksByMob;
                public final ForgeConfigSpec.BooleanValue showItemCooldownInTooltip;

                public General(final ForgeConfigSpec.Builder builder) {
                    builder.push("World");
                    dropBlocksByMob = ConfigUtils.booleanConfigOption(builder, getTranslationKey("OthWorDropBlocksByMobGriefing"), "Block Drops Modded By Mob Griefing", false, "Whether blocks should drop items when broken by mobs (to reduce lag).", "Allowed Values: true, false", "Default: false");
                    showItemCooldownInTooltip = ConfigUtils.booleanConfigOption(builder, getTranslationKey("OthWorShowTooltipItemCooldown"), "Show Item Cooldowns In Tooltip", true, "Weather to show item cooldown times in the tooltip.", "Allowed Values: true, false", "Default: true");
                    builder.pop();
                }
            }
            public static class Bosses {
                public final ForgeConfigSpec.BooleanValue displayBossHealthBars;
                public final ForgeConfigSpec.DoubleValue maxBossBarRenderDistance;
                public final ForgeConfigSpec.BooleanValue canUseNatureHeal;
                public final ForgeConfigSpec.BooleanValue canTPHome;
                public final ForgeConfigSpec.BooleanValue canResetPhases;

                public Bosses(final ForgeConfigSpec.Builder builder) {
                    builder.push("Bosses");
                    displayBossHealthBars = ConfigUtils.booleanConfigOption(builder, getTranslationKey("OthBossBossBarsEnabled"), "Boss Bars Enabled", true, "Whether to display a boss's health bar.", "Allowed Values: true, false", "Default: true");
                    maxBossBarRenderDistance = ConfigUtils.doubleConfigOption(builder, getTranslationKey("OthBossMaxBossBarRenderDist"), "Max Boss Bar Render Distance", 48.0d, 32.0d, 128.0d, "How far out a player has to be for a boss bar to stop rendering.", "Allowed Range: 32.0 ~ 128.0", "Default: 48.0");
                    canUseNatureHeal = ConfigUtils.booleanConfigOption(builder, getTranslationKey("OthBossCanNatureHeal"), "Bosses And MiniBosses Can Use Nature Heal", true, "Whether Bosses and MiniBosses should by able to nature heal when they have no target.", "Allowed Values: true, false", "Default: true");
                    canTPHome = ConfigUtils.booleanConfigOption(builder, getTranslationKey("OthBossCanTPHome"), "Bosses And MiniBosses Can Tp Home", true, "Whether Bosses and MiniBosses will can teleport back to their spawn point after too much time to far away from it.", "Allowed Values: true, false", "Default: true");
                    canResetPhases = ConfigUtils.booleanConfigOption(builder, getTranslationKey("OthBossCanResetPhases"), "Bosses And MiniBosses Can Reset Phases", true, "Whether Bosses and MiniBosses can reset their phases as their health heals (via nature heal) when the have no target.", "Allowed Values: true, false", "Default: true");
                    builder.pop();
                }
            }
        }
    }


    public static class Client {
        public final Visual visuals;
        public final BossSettings bossSettings;
        public final DurabilityTooltip durabilityTooltip;

        public Client(final ForgeConfigSpec.Builder builder) {
            visuals = new Visual(builder);
            bossSettings = new BossSettings(builder);
            durabilityTooltip = new DurabilityTooltip(builder);
        }

        public static class Visual {
            public final Camera camera;
            public final Entity entities;

            public Visual(final ForgeConfigSpec.Builder builder) {
                builder.push("Visuals");
                camera = new Camera(builder);
                entities = new Entity(builder);
                builder.pop();
            }

            public static class Camera {
                public final ForgeConfigSpec.BooleanValue cameraShakeEnabled;

                public Camera(final ForgeConfigSpec.Builder builder) {
                    builder.push("Camera");
                    cameraShakeEnabled = ConfigUtils.booleanConfigOption(builder, getTranslationKey("VisCamCameraShake"), "Camera Shake Enabled", true, "Should the world shake when specific events happen (entity attacks mostly)? When set to 'false' Camera Shake won't happen.", "Allowed Values: true, false", "Default: true");
                    builder.pop();
                }
            }
            public static class Entity {
                public final ForgeConfigSpec.BooleanValue renderFallingBlocks;

                public Entity(final ForgeConfigSpec.Builder builder) {
                    builder.push("Entities");
                    renderFallingBlocks = ConfigUtils.booleanConfigOption(builder, getTranslationKey("VisEntRenderFallingBlocks"), "Render Falling Blocks", true, "When set to 'false' Falling Blocks won't render. This may be useful if you are experiencing lag issues with them. They will still be there, so they can still damage you (yes, they can under certain circumstances), but you won't see them. Hitboxs will still display their location. When 'false' Falling Blocks won't render.", "Allowed Values: true, false", "Default: true");
                    builder.pop();
                }
            }
        }
        public static class BossSettings {
            public final ForgeConfigSpec.BooleanValue customBossBarsEnabled;
            public final ForgeConfigSpec.BooleanValue customBossMusicEnabled;

            public BossSettings(final ForgeConfigSpec.Builder builder) {
                builder.push("BossSettings");
                customBossBarsEnabled = ConfigUtils.booleanConfigOption(builder, getTranslationKey("bSCustomBossBars"), "Custom Boss Bars Enabled", true, "When set to 'false' the mod's Custom Boss Bars won't be used. When set to 'false' custom boss bars won't be used.", "Allowed Values: true, false", "Default: true");
                customBossMusicEnabled = ConfigUtils.booleanConfigOption(builder, getTranslationKey("bSCustomBossMusic"), "Custom Boss Music Enabled", true, "When set to 'false' boss fights won't play Custom Boss Music. When set to 'false' boss music won't play.", "Allowed Values: true, false", "Default: true");
                builder.pop();
            }
        }
        public static class DurabilityTooltip {
            public final ForgeConfigSpec.BooleanValue durabilityTooltipsEnabled;
            public final ForgeConfigSpec.ConfigValue<TooltipStyle> tooltipStyle;
            public final ForgeConfigSpec.BooleanValue displayHint;
            public final ForgeConfigSpec.ConfigValue<TooltipColorStyle> tooltipColorStyle;
            public final ForgeConfigSpec.ConfigValue<ChatFormatting> baseTooltipColor;
            public final ForgeConfigSpec.BooleanValue onlyVanilla;
            public final ForgeConfigSpec.BooleanValue showIfNotDamaged;
            public final ForgeConfigSpec.BooleanValue showWhenBroken;

            public DurabilityTooltip(final ForgeConfigSpec.Builder builder) {
                builder.push("DurabilityTooltip");
                durabilityTooltipsEnabled = ConfigUtils.booleanConfigOption(builder, getTranslationKey("dTEnabled"), "Durability Tooltips Enabled", true, "Should the built-in durability tooltip feature be used? When 'false' the mod won't display item durability.", "Allowed Values: true, false", "Default: true");
                tooltipStyle = ConfigUtils.configValueOption(builder, getTranslationKey("dTStyle"), "Tooltip Style", TooltipStyle.NUMBERS, "What should the tooltips style be?. 'NUMBERS' (default) means: 'Durability: 30 / 250', 'TEXT' means 'Durability: untainted/chipped/weathered/shattered', 'BAR' means 'Durability: [███▒▒▒▒▒▒▒]'.", "Allowed Values: NUMBERS, TEXT, BAR", "Default: NUMBERS");
                displayHint = ConfigUtils.booleanConfigOption(builder, getTranslationKey("dTDisplayHint"), "Display Hint", true, "Should 'Durability: ' be displayed on the tooltip?", "Allowed Values: true, false", "Default: true");
                tooltipColorStyle = ConfigUtils.configValueOption(builder, getTranslationKey("dTStyleColor"), "Tooltip Style Color", TooltipColorStyle.VARYING, "What colors should be used for the reactive part (numbers/bar/text) of the tooltip? 'BASE' means use the base color, 'GOLD' means always gold, and 'VARYING' means many color from green at full durability and red at broken.", "Allowed Values: BASE, GOLD, VARYING", "Default: VARYING");
                baseTooltipColor = ConfigUtils.configValueOption(builder, getTranslationKey("dTBaseColor"), "Tooltip Base Color", ChatFormatting.GRAY, "What should be the base text color of the tooltip?", "Allowed values: BLACK, DARK_BLUE, DARK_GREEN, DARK_AQUA, DARK_RED, DARK_PURPLE, GOLD, GRAY, DARK_GRAY, BLUE, GREEN, AQUA, RED, LIGHT_PURPLE, YELLOW, WHITE, OBFUSCATED, BOLD, STRIKETHROUGH, UNDERLINE, ITALIC, RESET", "Default: GRAY");
                onlyVanilla = ConfigUtils.booleanConfigOption(builder, getTranslationKey("dTOnlyVanilla"), "Only Vanilla Tooltips", false, "Should durability be shown only on Vanilla tools/armor?", "Allowed Values: true, false", "Default: false");
                showIfNotDamaged = ConfigUtils.booleanConfigOption(builder, getTranslationKey("dTWhenFull"), "Show DT When Full", true, "Should the durability be shown when the tool/armor isn't damaged?", "Allowed Values: true, false", "Default: true");
                showWhenBroken = ConfigUtils.booleanConfigOption(builder, getTranslationKey("dTWhenBroken"), "Show DT When Broken", true, "Should the durability be shown when the tool/armor is broken, i.e. 0 durability? This is only relevant for mods that allow items to have 0 durability.", "Allowed Values: true, false", "Default: true");
                builder.pop();
            }
        }
    }
}
