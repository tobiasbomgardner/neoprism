package net.weirdninja9.neo_prism.item;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraftforge.common.ForgeTier;
import net.minecraftforge.common.TierSortingRegistry;
import net.weirdninja9.neo_prism.NeoPrism;
import net.weirdninja9.neo_prism.init.ModItems;
import net.weirdninja9.neo_prism.util.ModTags;

import java.util.List;

public class ModToolTiers {
    public static final Tier RED = TierSortingRegistry.registerTier(new ForgeTier(3, 1561, 8.0f,
            3.0f, 10, ModTags.Blocks.NEEDS_RED_TOOL,
            () -> Ingredient.of(ModItems.MODDED_TIER_MATERIALS.get("red_shard").get())), new ResourceLocation(NeoPrism.MOD_ID, "red"),
            List.of(Tiers.IRON), List.of(Tiers.NETHERITE));
    public static final Tier ORANGE = TierSortingRegistry.registerTier(new ForgeTier(3, 1561, 8.0f,
                    3.0f, 10, ModTags.Blocks.NEEDS_RED_TOOL,
                    () -> Ingredient.of(ModItems.MODDED_TIER_MATERIALS.get("orange_shard").get())), new ResourceLocation(NeoPrism.MOD_ID, "orange"),
            List.of(Tiers.IRON), List.of(Tiers.NETHERITE));
    public static final Tier YELLOW = TierSortingRegistry.registerTier(new ForgeTier(3, 1561, 8.0f,
                    3.0f, 10, ModTags.Blocks.NEEDS_RED_TOOL,
                    () -> Ingredient.of(ModItems.MODDED_TIER_MATERIALS.get("yellow_shard").get())), new ResourceLocation(NeoPrism.MOD_ID, "yellow"),
            List.of(Tiers.IRON), List.of(Tiers.NETHERITE));
    public static final Tier GREEN = TierSortingRegistry.registerTier(new ForgeTier(3, 1561, 8.0f,
                    3.0f, 10, ModTags.Blocks.NEEDS_RED_TOOL,
                    () -> Ingredient.of(ModItems.MODDED_TIER_MATERIALS.get("green_shard").get())), new ResourceLocation(NeoPrism.MOD_ID, "green"),
            List.of(Tiers.IRON), List.of(Tiers.NETHERITE));
    public static final Tier BLUE = TierSortingRegistry.registerTier(new ForgeTier(3, 1561, 8.0f,
                    3.0f, 10, ModTags.Blocks.NEEDS_RED_TOOL,
                    () -> Ingredient.of(ModItems.MODDED_TIER_MATERIALS.get("blue_shard").get())), new ResourceLocation(NeoPrism.MOD_ID, "blue"),
            List.of(Tiers.IRON), List.of(Tiers.NETHERITE));
    public static final Tier CYAN = TierSortingRegistry.registerTier(new ForgeTier(3, 1561, 8.0f,
                    3.0f, 10, ModTags.Blocks.NEEDS_RED_TOOL,
                    () -> Ingredient.of(ModItems.MODDED_TIER_MATERIALS.get("cyan_shard").get())), new ResourceLocation(NeoPrism.MOD_ID, "cyan"),
            List.of(Tiers.IRON), List.of(Tiers.NETHERITE));
    public static final Tier PURPLE = TierSortingRegistry.registerTier(new ForgeTier(3, 1561, 8.0f,
                    3.0f, 10, ModTags.Blocks.NEEDS_RED_TOOL,
                    () -> Ingredient.of(ModItems.MODDED_TIER_MATERIALS.get("purple_shard").get())), new ResourceLocation(NeoPrism.MOD_ID, "purple"),
            List.of(Tiers.IRON), List.of(Tiers.NETHERITE));
    public static final Tier PINK = TierSortingRegistry.registerTier(new ForgeTier(3, 1561, 8.0f,
                    3.0f, 10, ModTags.Blocks.NEEDS_RED_TOOL,
                    () -> Ingredient.of(ModItems.MODDED_TIER_MATERIALS.get("pink_shard").get())), new ResourceLocation(NeoPrism.MOD_ID, "pink"),
            List.of(Tiers.IRON), List.of(Tiers.NETHERITE));
    public static final Tier WHITE = TierSortingRegistry.registerTier(new ForgeTier(3, 1561, 8.0f,
                    3.0f, 10, ModTags.Blocks.NEEDS_RED_TOOL,
                    () -> Ingredient.of(ModItems.MODDED_TIER_MATERIALS.get("white_shard").get())), new ResourceLocation(NeoPrism.MOD_ID, "white"),
            List.of(Tiers.IRON), List.of(Tiers.NETHERITE));
    public static final Tier LIZARD = TierSortingRegistry.registerTier(new ForgeTier(5, 1600, 3.0f,
                    5.0f, 30, ModTags.Blocks.NEEDS_LIZARD_TOOL,
                    () -> Ingredient.of(ModItems.MODDED_TIER_MATERIALS.get("lizard_tail").get())), new ResourceLocation(NeoPrism.MOD_ID, "lizard"),
            List.of(Tiers.IRON), List.of(Tiers.NETHERITE));
    public static final Tier PRISMATIC = TierSortingRegistry.registerTier(new ForgeTier(5, 2500, 10.0f,
            7.0f, 20, ModTags.Blocks.NEEDS_PRISMATIC_TOOL,
            () -> Ingredient.of(ModItems.MODDED_TIER_MATERIALS.get("prismatic_gem").get())), new ResourceLocation(NeoPrism.MOD_ID, "prismatic"),
            List.of(Tiers.NETHERITE), List.of());
}