package net.tobias.neo_prism.item;

import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.*;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import net.tobias.neo_prism.NeoPrism;
import net.tobias.neo_prism.PrismColor;
import net.tobias.neo_prism.config.ModConfigHandler;
import net.tobias.neo_prism.item.custom.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ModItems {

    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, NeoPrism.MOD_ID);

    private static final List<String> PARTS_COMPLETE = List.of(
            "wheat","bread","shattered_shard","shard","gem",
            "helmet","chestplate","leggings","boots","sword","pickaxe","axe","shovel","hoe"
    );
    private static final List<String> PRISMATIC_PARTS_COMPLETE = List.of(
            "gem","helmet","chestplate","leggings","boots","sword","pickaxe","axe","shovel","hoe"
    );

    private static final List<String> PARTS_WIP = null;
    private static final List<String> PRISMATIC_PARTS_WIP = null;

    private static final List<String> NONCOLOR_ITEMS_COMPLETE = null;
    private static final List<String> NONCOLOR_ITEMS_WIP = List.of(
            "raw_lizard_meat","cooked_lizard_meat","lizard_scale","lizard_scale_helmet",
            "lizard_scale_chestplate","lizard_scale_leggings","lizard_scale_boots","lizard_tail_thwacker",
            "lizard_teeth","lizard_claw","lizard_tail"
    );


    private static final Map<String, FoodProperties> FOOD_TYPES = new HashMap<>();
    private static final Map<String, Tier> MODDED_TIERS = new HashMap<>();
    private static final Map<String, ModArmorMaterials> ARMOR_MATERIALS = new HashMap<>();
    private static final Map<String, ArmorItem.Type> ARMOR_TYPES = new HashMap<>();
    protected static final Map<String, RegistryObject<Item>> ARMOR_ITEMS = new HashMap<>();
    protected static final Map<String, RegistryObject<Item>> MODDED_TIER_MATERIALS = new HashMap<>();
    private static final Map<String, Integer> MAX_STACK_SIZE = new HashMap<>();
    private static final Map<String, Boolean> MOD_TIERS_ISFR = new HashMap<>();
    private static final Map<String, Float> FLOAT_ATTACK_DAMAGE_MODIFIERS = new HashMap<>();
    private static final Map<String, Integer> INT_ATTACK_DAMAGE_MODIFIERS = new HashMap<>();
    private static final Map<String, Rarity> ITEM_RARITIES = new HashMap<>();
    private static void setUpMaps() {
        foodTypes();
        moddedTiers();
        armorMaterials();
        armorTypes();
        maxStackSize();
        modTiersISFR();
        floatAttackDamageModifiers();
        intAttackDamageModifiers();
        itemRarities();
    }

    private static void foodTypes() {
        FOOD_TYPES.put("bread", ModFoods.PRISM_COLOR_BREAD);
        FOOD_TYPES.put("raw_lizard_meat", ModFoods.RAW_LIZARD_MEAT);
        FOOD_TYPES.put("cooked_lizard_meat", ModFoods.COOKED_LIZARD_MEAT);
    }
    private static void moddedTiers() {
        MODDED_TIERS.put("prismatic_sword", ModToolTiers.PRISMATIC);
        MODDED_TIERS.put("prismatic_pickaxe", ModToolTiers.PRISMATIC);
        MODDED_TIERS.put("prismatic_axe", ModToolTiers.PRISMATIC);
        MODDED_TIERS.put("prismatic_shovel", ModToolTiers.PRISMATIC);
        MODDED_TIERS.put("prismatic_hoe", ModToolTiers.PRISMATIC);
        MODDED_TIERS.put("lizard_tail_thwacker", ModToolTiers.LIZARD);
        MODDED_TIERS.put("red_sword", ModToolTiers.RED);
        MODDED_TIERS.put("red_pickaxe", ModToolTiers.RED);
        MODDED_TIERS.put("red_axe", ModToolTiers.RED);
        MODDED_TIERS.put("red_shovel", ModToolTiers.RED);
        MODDED_TIERS.put("red_hoe", ModToolTiers.RED);
        MODDED_TIERS.put("orange_sword", ModToolTiers.ORANGE);
        MODDED_TIERS.put("orange_pickaxe", ModToolTiers.ORANGE);
        MODDED_TIERS.put("orange_axe", ModToolTiers.ORANGE);
        MODDED_TIERS.put("orange_shovel", ModToolTiers.ORANGE);
        MODDED_TIERS.put("orange_hoe", ModToolTiers.ORANGE);
        MODDED_TIERS.put("yellow_sword", ModToolTiers.YELLOW);
        MODDED_TIERS.put("yellow_pickaxe", ModToolTiers.YELLOW);
        MODDED_TIERS.put("yellow_axe", ModToolTiers.YELLOW);
        MODDED_TIERS.put("yellow_shovel", ModToolTiers.YELLOW);
        MODDED_TIERS.put("yellow_hoe", ModToolTiers.YELLOW);
        MODDED_TIERS.put("green_sword", ModToolTiers.GREEN);
        MODDED_TIERS.put("green_pickaxe", ModToolTiers.GREEN);
        MODDED_TIERS.put("green_axe", ModToolTiers.GREEN);
        MODDED_TIERS.put("green_shovel", ModToolTiers.GREEN);
        MODDED_TIERS.put("green_hoe", ModToolTiers.GREEN);
        MODDED_TIERS.put("blue_sword", ModToolTiers.BLUE);
        MODDED_TIERS.put("blue_pickaxe", ModToolTiers.BLUE);
        MODDED_TIERS.put("blue_axe", ModToolTiers.BLUE);
        MODDED_TIERS.put("blue_shovel", ModToolTiers.BLUE);
        MODDED_TIERS.put("blue_hoe", ModToolTiers.BLUE);
        MODDED_TIERS.put("cyan_sword", ModToolTiers.CYAN);
        MODDED_TIERS.put("cyan_pickaxe", ModToolTiers.CYAN);
        MODDED_TIERS.put("cyan_axe", ModToolTiers.CYAN);
        MODDED_TIERS.put("cyan_shovel", ModToolTiers.CYAN);
        MODDED_TIERS.put("cyan_hoe", ModToolTiers.CYAN);
        MODDED_TIERS.put("purple_sword", ModToolTiers.PURPLE);
        MODDED_TIERS.put("purple_pickaxe", ModToolTiers.PURPLE);
        MODDED_TIERS.put("purple_axe", ModToolTiers.PURPLE);
        MODDED_TIERS.put("purple_shovel", ModToolTiers.PURPLE);
        MODDED_TIERS.put("purple_hoe", ModToolTiers.PURPLE);
        MODDED_TIERS.put("pink_sword", ModToolTiers.PINK);
        MODDED_TIERS.put("pink_pickaxe", ModToolTiers.PINK);
        MODDED_TIERS.put("pink_axe", ModToolTiers.PINK);
        MODDED_TIERS.put("pink_shovel", ModToolTiers.PINK);
        MODDED_TIERS.put("pink_hoe", ModToolTiers.PINK);
        MODDED_TIERS.put("white_sword", ModToolTiers.WHITE);
        MODDED_TIERS.put("white_pickaxe", ModToolTiers.WHITE);
        MODDED_TIERS.put("white_axe", ModToolTiers.WHITE);
        MODDED_TIERS.put("white_shovel", ModToolTiers.WHITE);
        MODDED_TIERS.put("white_hoe", ModToolTiers.WHITE);
    }
    private static void armorMaterials() {
        ARMOR_MATERIALS.put("red_helmet", ModArmorMaterials.RED);
        ARMOR_MATERIALS.put("red_chestplate", ModArmorMaterials.RED);
        ARMOR_MATERIALS.put("red_leggings", ModArmorMaterials.RED);
        ARMOR_MATERIALS.put("red_boots", ModArmorMaterials.RED);
        ARMOR_MATERIALS.put("orange_helmet", ModArmorMaterials.ORANGE);
        ARMOR_MATERIALS.put("orange_chestplate", ModArmorMaterials.ORANGE);
        ARMOR_MATERIALS.put("orange_leggings", ModArmorMaterials.ORANGE);
        ARMOR_MATERIALS.put("orange_boots", ModArmorMaterials.ORANGE);
        ARMOR_MATERIALS.put("yellow_helmet", ModArmorMaterials.YELLOW);
        ARMOR_MATERIALS.put("yellow_chestplate", ModArmorMaterials.YELLOW);
        ARMOR_MATERIALS.put("yellow_leggings", ModArmorMaterials.YELLOW);
        ARMOR_MATERIALS.put("yellow_boots", ModArmorMaterials.YELLOW);
        ARMOR_MATERIALS.put("green_helmet", ModArmorMaterials.GREEN);
        ARMOR_MATERIALS.put("green_chestplate", ModArmorMaterials.GREEN);
        ARMOR_MATERIALS.put("green_leggings", ModArmorMaterials.GREEN);
        ARMOR_MATERIALS.put("green_boots", ModArmorMaterials.GREEN);
        ARMOR_MATERIALS.put("blue_helmet", ModArmorMaterials.BLUE);
        ARMOR_MATERIALS.put("blue_chestplate", ModArmorMaterials.BLUE);
        ARMOR_MATERIALS.put("blue_leggings", ModArmorMaterials.BLUE);
        ARMOR_MATERIALS.put("blue_boots", ModArmorMaterials.BLUE);
        ARMOR_MATERIALS.put("cyan_helmet", ModArmorMaterials.CYAN);
        ARMOR_MATERIALS.put("cyan_chestplate", ModArmorMaterials.CYAN);
        ARMOR_MATERIALS.put("cyan_leggings", ModArmorMaterials.CYAN);
        ARMOR_MATERIALS.put("cyan_boots", ModArmorMaterials.CYAN);
        ARMOR_MATERIALS.put("purple_helmet", ModArmorMaterials.PURPLE);
        ARMOR_MATERIALS.put("purple_chestplate", ModArmorMaterials.PURPLE);
        ARMOR_MATERIALS.put("purple_leggings", ModArmorMaterials.PURPLE);
        ARMOR_MATERIALS.put("purple_boots", ModArmorMaterials.PURPLE);
        ARMOR_MATERIALS.put("pink_helmet", ModArmorMaterials.PINK);
        ARMOR_MATERIALS.put("pink_chestplate", ModArmorMaterials.PINK);
        ARMOR_MATERIALS.put("pink_leggings", ModArmorMaterials.PINK);
        ARMOR_MATERIALS.put("pink_boots", ModArmorMaterials.PINK);
        ARMOR_MATERIALS.put("white_helmet", ModArmorMaterials.WHITE);
        ARMOR_MATERIALS.put("white_chestplate", ModArmorMaterials.WHITE);
        ARMOR_MATERIALS.put("white_leggings", ModArmorMaterials.WHITE);
        ARMOR_MATERIALS.put("white_boots", ModArmorMaterials.WHITE);
        ARMOR_MATERIALS.put("prismatic_helmet", ModArmorMaterials.PRISMATIC);
        ARMOR_MATERIALS.put("prismatic_chestplate", ModArmorMaterials.PRISMATIC);
        ARMOR_MATERIALS.put("prismatic_leggings", ModArmorMaterials.PRISMATIC);
        ARMOR_MATERIALS.put("prismatic_boots", ModArmorMaterials.PRISMATIC);
        ARMOR_MATERIALS.put("lizard_scale_helmet", ModArmorMaterials.LIZARD_SCALE);
        ARMOR_MATERIALS.put("lizard_scale_chestplate", ModArmorMaterials.LIZARD_SCALE);
        ARMOR_MATERIALS.put("lizard_scale_leggings", ModArmorMaterials.LIZARD_SCALE);
        ARMOR_MATERIALS.put("lizard_scale_boots", ModArmorMaterials.LIZARD_SCALE);
    }
    private static void armorTypes() {
        ARMOR_TYPES.put("helmet", ArmorItem.Type.HELMET);
        ARMOR_TYPES.put("chestplate", ArmorItem.Type.CHESTPLATE);
        ARMOR_TYPES.put("leggings", ArmorItem.Type.LEGGINGS);
        ARMOR_TYPES.put("boots", ArmorItem.Type.BOOTS);
        ARMOR_TYPES.put("lizard_scale_helmet", ArmorItem.Type.HELMET);
        ARMOR_TYPES.put("lizard_scale_chestplate", ArmorItem.Type.CHESTPLATE);
        ARMOR_TYPES.put("lizard_scale_leggings", ArmorItem.Type.LEGGINGS);
        ARMOR_TYPES.put("lizard_scale_boots", ArmorItem.Type.BOOTS);
    }
    private static void maxStackSize() {
        MAX_STACK_SIZE.put("bread", 64);
        MAX_STACK_SIZE.put("raw_lizard_meat", 64);
        MAX_STACK_SIZE.put("cooked_lizard_meat", 64);
        MAX_STACK_SIZE.put("lizard_scale", 64);
        MAX_STACK_SIZE.put("lizard_claw", 64);
        MAX_STACK_SIZE.put("lizard_teeth", 64);
        MAX_STACK_SIZE.put("lizard_tail", 64);
        MAX_STACK_SIZE.put("gem", 64);
        MAX_STACK_SIZE.put("shattered_shard", 64);
        MAX_STACK_SIZE.put("shard", 64);
        MAX_STACK_SIZE.put("wheat", 64);
        MAX_STACK_SIZE.put("helmet", 1);
        MAX_STACK_SIZE.put("chestplate", 1);
        MAX_STACK_SIZE.put("leggings", 1);
        MAX_STACK_SIZE.put("boots", 1);
        MAX_STACK_SIZE.put("sword", 1);
        MAX_STACK_SIZE.put("pickaxe", 1);
        MAX_STACK_SIZE.put("axe", 1);
        MAX_STACK_SIZE.put("shovel", 1);
        MAX_STACK_SIZE.put("hoe", 1);
        MAX_STACK_SIZE.put("lizard_scale_helmet", 1);
        MAX_STACK_SIZE.put("lizard_scale_chestplate", 1);
        MAX_STACK_SIZE.put("lizard_scale_leggings", 1);
        MAX_STACK_SIZE.put("lizard_scale_boots", 1);
        MAX_STACK_SIZE.put("lizard_tail_thwacker", 1);
    }
    private static void modTiersISFR() {
        MOD_TIERS_ISFR.put("prismatic_sword", true);
        MOD_TIERS_ISFR.put("prismatic_pickaxe", true);
        MOD_TIERS_ISFR.put("prismatic_axe", true);
        MOD_TIERS_ISFR.put("prismatic_shovel", true);
        MOD_TIERS_ISFR.put("prismatic_hoe", true);
        MOD_TIERS_ISFR.put("lizard_tail_thwacker", false);
        MOD_TIERS_ISFR.put("red_sword", false);
        MOD_TIERS_ISFR.put("red_pickaxe", false);
        MOD_TIERS_ISFR.put("red_axe", false);
        MOD_TIERS_ISFR.put("red_shovel", false);
        MOD_TIERS_ISFR.put("red_hoe", false);
        MOD_TIERS_ISFR.put("orange_sword", false);
        MOD_TIERS_ISFR.put("orange_pickaxe", false);
        MOD_TIERS_ISFR.put("orange_axe", false);
        MOD_TIERS_ISFR.put("orange_shovel", false);
        MOD_TIERS_ISFR.put("orange_hoe", false);
        MOD_TIERS_ISFR.put("yellow_sword", false);
        MOD_TIERS_ISFR.put("yellow_pickaxe", false);
        MOD_TIERS_ISFR.put("yellow_axe", false);
        MOD_TIERS_ISFR.put("yellow_shovel", false);
        MOD_TIERS_ISFR.put("yellow_hoe", false);
        MOD_TIERS_ISFR.put("green_sword", false);
        MOD_TIERS_ISFR.put("green_pickaxe", false);
        MOD_TIERS_ISFR.put("green_axe", false);
        MOD_TIERS_ISFR.put("green_shovel", false);
        MOD_TIERS_ISFR.put("green_hoe", false);
        MOD_TIERS_ISFR.put("blue_sword", false);
        MOD_TIERS_ISFR.put("blue_pickaxe", false);
        MOD_TIERS_ISFR.put("blue_axe", false);
        MOD_TIERS_ISFR.put("blue_shovel", false);
        MOD_TIERS_ISFR.put("blue_hoe", false);
        MOD_TIERS_ISFR.put("cyan_sword", false);
        MOD_TIERS_ISFR.put("cyan_pickaxe", false);
        MOD_TIERS_ISFR.put("cyan_axe", false);
        MOD_TIERS_ISFR.put("cyan_shovel", false);
        MOD_TIERS_ISFR.put("cyan_hoe", false);
        MOD_TIERS_ISFR.put("purple_sword", false);
        MOD_TIERS_ISFR.put("purple_pickaxe", false);
        MOD_TIERS_ISFR.put("purple_axe", false);
        MOD_TIERS_ISFR.put("purple_shovel", false);
        MOD_TIERS_ISFR.put("purple_hoe", false);
        MOD_TIERS_ISFR.put("pink_sword", false);
        MOD_TIERS_ISFR.put("pink_pickaxe", false);
        MOD_TIERS_ISFR.put("pink_axe", false);
        MOD_TIERS_ISFR.put("pink_shovel", false);
        MOD_TIERS_ISFR.put("pink_hoe", false);
        MOD_TIERS_ISFR.put("white_sword", false);
        MOD_TIERS_ISFR.put("white_pickaxe", false);
        MOD_TIERS_ISFR.put("white_axe", false);
        MOD_TIERS_ISFR.put("white_shovel", false);
        MOD_TIERS_ISFR.put("white_hoe", false);
    }
    private static void floatAttackDamageModifiers() {
        FLOAT_ATTACK_DAMAGE_MODIFIERS.put("axe", 6.1f);
        FLOAT_ATTACK_DAMAGE_MODIFIERS.put("shovel", 2.6f);
    }
    private static void intAttackDamageModifiers() {
        INT_ATTACK_DAMAGE_MODIFIERS.put("sword", 5);
        INT_ATTACK_DAMAGE_MODIFIERS.put("pickaxe", 3);
        INT_ATTACK_DAMAGE_MODIFIERS.put("hoe", -5);
        INT_ATTACK_DAMAGE_MODIFIERS.put("lizard_tail_thwacker", 5);
    }
    private static void itemRarities() {
        ITEM_RARITIES.put("prismatic_gem", Rarity.EPIC);
        ITEM_RARITIES.put("bread", Rarity.COMMON);
        ITEM_RARITIES.put("raw_lizard_meat", Rarity.COMMON);
        ITEM_RARITIES.put("cooked_lizard_meat", Rarity.COMMON);
        ITEM_RARITIES.put("lizard_tail_thwacker", Rarity.UNCOMMON);
        ITEM_RARITIES.put("helmet", Rarity.COMMON);
        ITEM_RARITIES.put("chestplate", Rarity.COMMON);
        ITEM_RARITIES.put("leggings", Rarity.COMMON);
        ITEM_RARITIES.put("boots", Rarity.COMMON);
        ITEM_RARITIES.put("prismatic_helmet", Rarity.EPIC);
        ITEM_RARITIES.put("prismatic_chestplate", Rarity.EPIC);
        ITEM_RARITIES.put("prismatic_leggings", Rarity.EPIC);
        ITEM_RARITIES.put("prismatic_boots", Rarity.EPIC);
        ITEM_RARITIES.put("lizard_scale_helmet", Rarity.RARE);
        ITEM_RARITIES.put("lizard_scale_chestplate", Rarity.RARE);
        ITEM_RARITIES.put("lizard_scale_leggings", Rarity.RARE);
        ITEM_RARITIES.put("lizard_scale_boots", Rarity.RARE);
        ITEM_RARITIES.put("sword", Rarity.COMMON);
        ITEM_RARITIES.put("pickaxe", Rarity.COMMON);
        ITEM_RARITIES.put("axe", Rarity.COMMON);
        ITEM_RARITIES.put("shovel", Rarity.COMMON);
        ITEM_RARITIES.put("hoe", Rarity.COMMON);
        ITEM_RARITIES.put("prismatic_sword", Rarity.EPIC);
        ITEM_RARITIES.put("prismatic_pickaxe", Rarity.EPIC);
        ITEM_RARITIES.put("prismatic_axe", Rarity.EPIC);
        ITEM_RARITIES.put("prismatic_shovel", Rarity.EPIC);
        ITEM_RARITIES.put("prismatic_hoe", Rarity.EPIC);
        ITEM_RARITIES.put("shattered_shard", Rarity.COMMON);
        ITEM_RARITIES.put("shard", Rarity.COMMON);
        ITEM_RARITIES.put("gem", Rarity.COMMON);
        ITEM_RARITIES.put("wheat", Rarity.COMMON);
        ITEM_RARITIES.put("lizard_scale", Rarity.COMMON);
        ITEM_RARITIES.put("lizard_teeth", Rarity.COMMON);
        ITEM_RARITIES.put("lizard_claw", Rarity.COMMON);
        ITEM_RARITIES.put("lizard_tail", Rarity.COMMON);
//        ITEM_RARITIES.put("", Rarity.);
    }


    public static final Map<String, RegistryObject<Item>> ALL = new HashMap<>();
    public static final List<String> SORTED_ORDER_COMPLETE = new ArrayList<>();
    public static final List<String> SORTED_ORDER_WIP = new ArrayList<>();

    private static void registerCOMPLETE(String id, int maxStackSize, Rarity rarity) {
        RegistryObject<Item> obj = ITEMS.register(id, () -> new Item(new Item.Properties().stacksTo(maxStackSize).rarity(rarity)));
        ALL.put(id, obj);
        SORTED_ORDER_COMPLETE.add(id);
        String[] itemType = id.split("_");
        if (id.equals("lizard_scale") || itemType[1].equals("shard") || id.equals("prismatic_gem")) {
            ARMOR_ITEMS.put(id, obj);
            if (id.equals("prismatic_gem") || itemType[1].equals("shard")) {
                MODDED_TIER_MATERIALS.put(id, obj);
                registerUpgradeTemplates(id);
            }
        }
        if (id.equals("lizard_tail")) {
            MODDED_TIER_MATERIALS.put(id, obj);
        }
    }
    private static void registerWIP(String id, int maxStackSize, Rarity rarity) {
        RegistryObject<Item> obj = ITEMS.register(id, () -> new Item(new Item.Properties().stacksTo(maxStackSize).rarity(rarity)));
        ALL.put(id, obj);
        SORTED_ORDER_WIP.add(id);
        String[] itemType = id.split("_");
            if (id.equals("lizard_scale") || itemType[1].equals("shard") || id.equals("prismatic_gem")) {
                ARMOR_ITEMS.put(id, obj);
                if (id.equals("prismatic_gem") || itemType[1].equals("shard")) {
                    MODDED_TIER_MATERIALS.put(id, obj);
                    registerUpgradeTemplates(id);
                }
            }
        if (id.equals("lizard_tail")) {
            MODDED_TIER_MATERIALS.put(id, obj);
        }
    }
    private static void registerFoodCOMPLETE(String id, FoodProperties foodType, int maxStackSize, Rarity rarity) {
        RegistryObject<Item> obj = ITEMS.register(id, () -> new Item(new Item.Properties().food(foodType).stacksTo(maxStackSize).rarity(rarity)));
        ALL.put(id, obj);
        SORTED_ORDER_COMPLETE.add(id);
    }
    private static void registerFoodWIP(String id, FoodProperties foodType, int maxStackSize, Rarity rarity) {
        RegistryObject<Item> obj = ITEMS.register(id, () -> new Item(new Item.Properties().food(foodType).stacksTo(maxStackSize).rarity(rarity)));
        ALL.put(id, obj);
        SORTED_ORDER_WIP.add(id);
    }
    private static void registerSwordCOMPLETE(String id, Tier moddedTier, int attackDamageModifier, float attackSpeedModifier, boolean isFireResistant, Rarity rarity) {
        RegistryObject<Item> obj;
        if (moddedTier != null) {
            if (isFireResistant) {
                obj = ITEMS.register(id, () -> new SwordItem(moddedTier, attackDamageModifier,
                        attackSpeedModifier, new Item.Properties().fireResistant().rarity(rarity)));
            } else {
                obj = ITEMS.register(id, () -> new SwordItem(moddedTier, attackDamageModifier,
                        attackSpeedModifier, new Item.Properties().rarity(rarity)));
            }
            ALL.put(id, obj);
            SORTED_ORDER_COMPLETE.add(id);
        }
    }
    private static void registerSwordWIP(String id, Tier moddedTier, int attackDamageModifier, float attackSpeedModifier, boolean isFireResistant, Rarity rarity) {
        RegistryObject<Item> obj;
        if (moddedTier != null) {
            if (isFireResistant) {
                obj = ITEMS.register(id, () -> new SwordItem(moddedTier, attackDamageModifier,
                        attackSpeedModifier, new Item.Properties().fireResistant().rarity(rarity)));
            } else {
                obj = ITEMS.register(id, () -> new SwordItem(moddedTier, attackDamageModifier,
                        attackSpeedModifier, new Item.Properties().rarity(rarity)));
            }
            ALL.put(id, obj);
            SORTED_ORDER_WIP.add(id);
        }
    }
    private static void registerPickaxeCOMPLETE(String id, Tier moddedTier, int attackDamageModifier, float attackSpeedModifier, boolean isFireResistant, Rarity rarity) {
        RegistryObject<Item> obj;
        if (moddedTier != null) {
            if (isFireResistant) {
                obj = ITEMS.register(id, () -> new PickaxeItem(moddedTier, attackDamageModifier,
                        attackSpeedModifier, new Item.Properties().fireResistant().rarity(rarity)));
            } else {
                obj = ITEMS.register(id, () -> new PickaxeItem(moddedTier, attackDamageModifier,
                        attackSpeedModifier, new Item.Properties().rarity(rarity)));
            }
            ALL.put(id, obj);
            SORTED_ORDER_COMPLETE.add(id);
        }
    }
    private static void registerPickaxeWIP(String id, Tier moddedTier, int attackDamageModifier, float attackSpeedModifier, boolean isFireResistant, Rarity rarity) {
        RegistryObject<Item> obj;
        if (moddedTier != null) {
            if (isFireResistant) {
                obj = ITEMS.register(id, () -> new PickaxeItem(moddedTier, attackDamageModifier,
                        attackSpeedModifier, new Item.Properties().fireResistant().rarity(rarity)));
            } else {
                obj = ITEMS.register(id, () -> new PickaxeItem(moddedTier, attackDamageModifier,
                        attackSpeedModifier, new Item.Properties().rarity(rarity)));
            }
            ALL.put(id, obj);
            SORTED_ORDER_WIP.add(id);
        }
    }
    private static void registerAxeCOMPLETE(String id, Tier moddedTier, float attackDamageModifier, float attackSpeedModifier, boolean isFireResistant, Rarity rarity) {
        RegistryObject<Item> obj;
        if (moddedTier != null) {
            if (isFireResistant) {
                obj = ITEMS.register(id, () -> new AxeItem(moddedTier, attackDamageModifier,
                        attackSpeedModifier, new Item.Properties().fireResistant().rarity(rarity)));
            } else {
                obj = ITEMS.register(id, () -> new AxeItem(moddedTier, attackDamageModifier,
                        attackSpeedModifier, new Item.Properties().rarity(rarity)));
            }
            ALL.put(id, obj);
            SORTED_ORDER_COMPLETE.add(id);
        }
    }
    private static void registerAxeWIP(String id, Tier moddedTier, float attackDamageModifier, float attackSpeedModifier, boolean isFireResistant, Rarity rarity) {
        RegistryObject<Item> obj;
        if (moddedTier != null) {
            if (isFireResistant) {
                obj = ITEMS.register(id, () -> new AxeItem(moddedTier, attackDamageModifier,
                        attackSpeedModifier, new Item.Properties().fireResistant().rarity(rarity)));
            } else {
                obj = ITEMS.register(id, () -> new AxeItem(moddedTier, attackDamageModifier,
                        attackSpeedModifier, new Item.Properties().rarity(rarity)));
            }
            ALL.put(id, obj);
            SORTED_ORDER_WIP.add(id);
        }
    }
    private static void registerShovelCOMPLETE(String id, Tier moddedTier, float attackDamageModifier, float attackSpeedModifier, boolean isFireResistant, Rarity rarity) {
        RegistryObject<Item> obj;
        if (moddedTier != null) {
            if (isFireResistant) {
                obj = ITEMS.register(id, () -> new ShovelItem(moddedTier, attackDamageModifier,
                        attackSpeedModifier, new Item.Properties().fireResistant().rarity(rarity)));
            } else {
                obj = ITEMS.register(id, () -> new ShovelItem(moddedTier, attackDamageModifier,
                        attackSpeedModifier, new Item.Properties().rarity(rarity)));
            }
            ALL.put(id, obj);
            SORTED_ORDER_COMPLETE.add(id);
        }
    }
    private static void registerShovelWIP(String id, Tier moddedTier, float attackDamageModifier, float attackSpeedModifier, boolean isFireResistant, Rarity rarity) {
        RegistryObject<Item> obj;
        if (moddedTier != null) {
            if (isFireResistant) {
                obj = ITEMS.register(id, () -> new ShovelItem(moddedTier, attackDamageModifier,
                        attackSpeedModifier, new Item.Properties().fireResistant().rarity(rarity)));
            } else {
                obj = ITEMS.register(id, () -> new ShovelItem(moddedTier, attackDamageModifier,
                        attackSpeedModifier, new Item.Properties().rarity(rarity)));
            }
            ALL.put(id, obj);
            SORTED_ORDER_WIP.add(id);
        }
    }
    private static void registerHoeCOMPLETE(String id, Tier moddedTier, int attackDamageModifier, float attackSpeedModifier, boolean isFireResistant, Rarity rarity) {
        RegistryObject<Item> obj;
        if (moddedTier != null) {
            if (isFireResistant) {
                obj = ITEMS.register(id, () -> new HoeItem(moddedTier, attackDamageModifier,
                        attackSpeedModifier, new Item.Properties().fireResistant().rarity(rarity)));
            } else {
                obj = ITEMS.register(id, () -> new HoeItem(moddedTier, attackDamageModifier,
                        attackSpeedModifier, new Item.Properties().rarity(rarity)));
            }
            ALL.put(id, obj);
            SORTED_ORDER_COMPLETE.add(id);
        }
    }
    private static void registerHoeWIP(String id, Tier moddedTier, int attackDamageModifier, float attackSpeedModifier, boolean isFireResistant, Rarity rarity) {
        RegistryObject<Item> obj;
        if (moddedTier != null) {
            if (isFireResistant) {
                obj = ITEMS.register(id, () -> new HoeItem(moddedTier, attackDamageModifier,
                        attackSpeedModifier, new Item.Properties().fireResistant().rarity(rarity)));
            } else {
                obj = ITEMS.register(id, () -> new HoeItem(moddedTier, attackDamageModifier,
                        attackSpeedModifier, new Item.Properties().rarity(rarity)));
            }
            ALL.put(id, obj);
            SORTED_ORDER_WIP.add(id);
        }
    }
    private static void registerArmorCOMPLETE(String id, ModArmorMaterials armorMaterial, ArmorItem.Type armorType, Rarity rarity) {
        RegistryObject<Item> obj = ITEMS.register(id, () -> new ArmorItem(armorMaterial, armorType, new Item.Properties().rarity(rarity)));
        ALL.put(id, obj);
        SORTED_ORDER_COMPLETE.add(id);
    }
    private static void registerArmorWIP(String id, ModArmorMaterials armorMaterial, ArmorItem.Type armorType, Rarity rarity) {
        RegistryObject<Item> obj = ITEMS.register(id, () -> new ArmorItem(armorMaterial, armorType, new Item.Properties().rarity(rarity)));
        ALL.put(id, obj);
        SORTED_ORDER_WIP.add(id);
    }

    static {
        setUpMaps();
        if (PARTS_COMPLETE != null) {
            for (PrismColor c : PrismColor.values()) {
                String prefix = c.name().toLowerCase();
                for (String part : PARTS_COMPLETE) {
                    String id = prefix + "_" + part;
                    int maxStackSize = MAX_STACK_SIZE.get(part);
                    FoodProperties foodType = FOOD_TYPES.get(part);
                    Rarity rarity = ITEM_RARITIES.get(part);
                    if (foodType != null) {
                        registerFoodCOMPLETE(id, foodType, maxStackSize, rarity);
                    } else {
                        Tier tierType = MODDED_TIERS.get(id);
                        if (tierType != null) {
                            boolean isFireResistant = MOD_TIERS_ISFR.get(id);
                            float floatAttackDamageModifier;
                            int intAttackDamageModifier;
                            switch (part) {
                                case "sword":
                                    intAttackDamageModifier = INT_ATTACK_DAMAGE_MODIFIERS.get(part);
                                    registerSwordCOMPLETE(id, tierType, intAttackDamageModifier, -2.3F, isFireResistant, rarity);
                                    break;
                                case "pickaxe":
                                    intAttackDamageModifier = INT_ATTACK_DAMAGE_MODIFIERS.get(part);
                                    registerPickaxeCOMPLETE(id, tierType, intAttackDamageModifier, -2.7F, isFireResistant, rarity);
                                    break;
                                case "axe":
                                    floatAttackDamageModifier = FLOAT_ATTACK_DAMAGE_MODIFIERS.get(part);
                                    registerAxeCOMPLETE(id, tierType, floatAttackDamageModifier, -2.9F, isFireResistant, rarity);
                                    break;
                                case "shovel":
                                    floatAttackDamageModifier = FLOAT_ATTACK_DAMAGE_MODIFIERS.get(part);
                                    registerShovelCOMPLETE(id, tierType, floatAttackDamageModifier, -2.9F, isFireResistant, rarity);
                                    break;
                                case "hoe":
                                    intAttackDamageModifier = INT_ATTACK_DAMAGE_MODIFIERS.get(part);
                                    registerHoeCOMPLETE(id, tierType, intAttackDamageModifier, -0.0F, isFireResistant, rarity);
                                    break;
                                default:
                                    throw new IllegalToolException("'" + id + "' is not a valid tool or armor!");
                            }
                        } else {
                            ModArmorMaterials armorMaterial = ARMOR_MATERIALS.get(id);
                            ArmorItem.Type armorType = ARMOR_TYPES.get(part);
                            if (armorMaterial != null && armorType != null) {
                                registerArmorCOMPLETE(id, armorMaterial, armorType, rarity);
                            } else {
                                registerCOMPLETE(id, maxStackSize, rarity);
                            }
                        }
                    }
                }
            }
        }
        if (PRISMATIC_PARTS_COMPLETE != null) {
            for (String part : PRISMATIC_PARTS_COMPLETE) {
                String id = "prismatic_" + part;
                int maxStackSize = MAX_STACK_SIZE.get(part);
                Tier tierType = MODDED_TIERS.get(id);
                Rarity rarity = ITEM_RARITIES.get(id);
                if (tierType != null) {
                    boolean isFireResistant = MOD_TIERS_ISFR.get(id);
                    float floatAttackDamageModifier;
                    int intAttackDamageModifier;
                    switch (part) {
                        case "sword":
                            intAttackDamageModifier = INT_ATTACK_DAMAGE_MODIFIERS.get(part);
                            registerSwordCOMPLETE(id, tierType, intAttackDamageModifier, -2.3F, isFireResistant, rarity);
                            break;
                        case "pickaxe":
                            intAttackDamageModifier = INT_ATTACK_DAMAGE_MODIFIERS.get(part);
                            registerPickaxeCOMPLETE(id, tierType, intAttackDamageModifier, -2.7F, isFireResistant, rarity);
                            break;
                        case "axe":
                            floatAttackDamageModifier = FLOAT_ATTACK_DAMAGE_MODIFIERS.get(part);
                            registerAxeCOMPLETE(id, tierType, floatAttackDamageModifier, -2.9F, isFireResistant, rarity);
                            break;
                        case "shovel":
                            floatAttackDamageModifier = FLOAT_ATTACK_DAMAGE_MODIFIERS.get(part);
                            registerShovelCOMPLETE(id, tierType, floatAttackDamageModifier, -2.9F, isFireResistant, rarity);
                            break;
                        case "hoe":
                            intAttackDamageModifier = INT_ATTACK_DAMAGE_MODIFIERS.get(part);
                            registerHoeCOMPLETE(id, tierType, intAttackDamageModifier, -0.0F, isFireResistant, rarity);
                            break;
                        default:
                            throw new IllegalToolException("'" + id + "' is not a valid tool or armor!");
                    }
                } else {
                    ModArmorMaterials armorMaterial = ARMOR_MATERIALS.get(id);
                    ArmorItem.Type armorType = ARMOR_TYPES.get(part);
                    if (armorMaterial != null && armorType != null) {
                        registerArmorCOMPLETE(id, armorMaterial, armorType, rarity);
                    } else {
                        registerCOMPLETE(id, maxStackSize, rarity);
                    }
                }
            }
        }
        if (NONCOLOR_ITEMS_COMPLETE != null) {
            for (String id : NONCOLOR_ITEMS_COMPLETE) {
                int maxStackSize = MAX_STACK_SIZE.get(id);
                FoodProperties foodType = FOOD_TYPES.get(id);
                Rarity rarity = ITEM_RARITIES.get(id);
                if (foodType != null) {
                    registerFoodCOMPLETE(id, foodType, maxStackSize, rarity);
                } else {
                    ModArmorMaterials armorMaterial = ARMOR_MATERIALS.get(id);
                    ArmorItem.Type armorType = ARMOR_TYPES.get(id);
                    if (armorMaterial != null && armorType != null) {
                        registerArmorCOMPLETE(id, armorMaterial, armorType, rarity);
                    } else {
                        Tier tier = MODDED_TIERS.get(id);
                        if (tier != null) {
                            boolean isFireResistant = MOD_TIERS_ISFR.get(id);
                            int intAttackDamageModifier = INT_ATTACK_DAMAGE_MODIFIERS.get(id);
                            registerSwordCOMPLETE(id, tier, intAttackDamageModifier, -3.5f, isFireResistant, rarity);
                        } else {
                            registerCOMPLETE(id, maxStackSize, rarity);
                        }
                    }
                }
            }
        }



        if (PARTS_WIP != null) {
            for (PrismColor c : PrismColor.values()) {
                String prefix = c.name().toLowerCase();
                for (String part : PARTS_WIP) {
                    String id = prefix + "_" + part;
                    int maxStackSize = MAX_STACK_SIZE.get(part);
                    FoodProperties foodType = FOOD_TYPES.get(part);
                    Rarity rarity = ITEM_RARITIES.get(part);
                    if (foodType != null) {
                        registerFoodWIP(id, foodType, maxStackSize, rarity);
                    } else {
                        Tier tierType = MODDED_TIERS.get(id);
                        if (tierType != null) {
                            boolean isFireResistant = MOD_TIERS_ISFR.get(id);
                            float floatAttackDamageModifier;
                            int intAttackDamageModifier;
                            switch (part) {
                                case "sword":
                                    intAttackDamageModifier = INT_ATTACK_DAMAGE_MODIFIERS.get(part);
                                    registerSwordWIP(id, tierType, intAttackDamageModifier, -2.3F, isFireResistant, rarity);
                                    break;
                                case "pickaxe":
                                    intAttackDamageModifier = INT_ATTACK_DAMAGE_MODIFIERS.get(part);
                                    registerPickaxeWIP(id, tierType, intAttackDamageModifier, -2.7F, isFireResistant, rarity);
                                    break;
                                case "axe":
                                    floatAttackDamageModifier = FLOAT_ATTACK_DAMAGE_MODIFIERS.get(part);
                                    registerAxeWIP(id, tierType, floatAttackDamageModifier, -2.9F, isFireResistant, rarity);
                                    break;
                                case "shovel":
                                    floatAttackDamageModifier = FLOAT_ATTACK_DAMAGE_MODIFIERS.get(part);
                                    registerShovelWIP(id, tierType, floatAttackDamageModifier, -2.9F, isFireResistant, rarity);
                                    break;
                                case "hoe":
                                    intAttackDamageModifier = INT_ATTACK_DAMAGE_MODIFIERS.get(part);
                                    registerHoeWIP(id, tierType, intAttackDamageModifier, -0.0F, isFireResistant, rarity);
                                    break;
                                default:
                                    throw new IllegalToolException("'" + id + "' is not a valid tool or armor!");
                            }
                        } else {
                            ModArmorMaterials armorMaterial = ARMOR_MATERIALS.get(id);
                            ArmorItem.Type armorType = ARMOR_TYPES.get(part);
                            if (armorMaterial != null && armorType != null) {
                                registerArmorWIP(id, armorMaterial, armorType, rarity);
                            } else {
                                registerWIP(id, maxStackSize, rarity);
                            }
                        }
                    }
                }
            }
        }
        if (PRISMATIC_PARTS_WIP != null) {
            for (String part : PRISMATIC_PARTS_WIP) {
                String id = "prismatic_" + part;
                int maxStackSize = MAX_STACK_SIZE.get(part);
                Tier tierType = MODDED_TIERS.get(id);
                Rarity rarity = ITEM_RARITIES.get(id);
                if (tierType != null) {
                    boolean isFireResistant = MOD_TIERS_ISFR.get(id);
                    float floatAttackDamageModifier;
                    int intAttackDamageModifier;
                    switch (part) {
                        case "sword":
                            intAttackDamageModifier = INT_ATTACK_DAMAGE_MODIFIERS.get(part);
                            registerSwordWIP(id, tierType, intAttackDamageModifier, -2.3F, isFireResistant, rarity);
                            break;
                        case "pickaxe":
                            intAttackDamageModifier = INT_ATTACK_DAMAGE_MODIFIERS.get(part);
                            registerPickaxeWIP(id, tierType, intAttackDamageModifier, -2.7F, isFireResistant, rarity);
                            break;
                        case "axe":
                            floatAttackDamageModifier = FLOAT_ATTACK_DAMAGE_MODIFIERS.get(part);
                            registerAxeWIP(id, tierType, floatAttackDamageModifier, -2.9F, isFireResistant, rarity);
                            break;
                        case "shovel":
                            floatAttackDamageModifier = FLOAT_ATTACK_DAMAGE_MODIFIERS.get(part);
                            registerShovelWIP(id, tierType, floatAttackDamageModifier, -2.9F, isFireResistant, rarity);
                            break;
                        case "hoe":
                            intAttackDamageModifier = INT_ATTACK_DAMAGE_MODIFIERS.get(part);
                            registerHoeWIP(id, tierType, intAttackDamageModifier, -0.0F, isFireResistant, rarity);
                            break;
                        default:
                            throw new IllegalToolException("'" + id + "' is not a valid tool or armor!");
                    }
                } else {
                    ModArmorMaterials armorMaterial = ARMOR_MATERIALS.get(id);
                    ArmorItem.Type armorType = ARMOR_TYPES.get(part);
                    if (armorMaterial != null && armorType != null) {
                        registerArmorWIP(id, armorMaterial, armorType, rarity);
                    } else {
                        registerWIP(id, maxStackSize, rarity);
                    }
                }
            }
        }
        registerAncientRepstoneKey();
        if (NONCOLOR_ITEMS_WIP != null) {
            for (String id : NONCOLOR_ITEMS_WIP) {
                int maxStackSize = MAX_STACK_SIZE.get(id);
                FoodProperties foodType = FOOD_TYPES.get(id);
                Rarity rarity = ITEM_RARITIES.get(id);
                if (foodType != null) {
                    registerFoodWIP(id, foodType, maxStackSize, rarity);
                } else {
                    ModArmorMaterials armorMaterial = ARMOR_MATERIALS.get(id);
                    ArmorItem.Type armorType = ARMOR_TYPES.get(id);
                    if (armorMaterial != null && armorType != null) {
                        registerArmorWIP(id, armorMaterial, armorType, rarity);
                    } else {
                        Tier tier = MODDED_TIERS.get(id);
                        if (tier != null) {
                            boolean isFireResistant = MOD_TIERS_ISFR.get(id);
                            int intAttackDamageModifier = INT_ATTACK_DAMAGE_MODIFIERS.get(id);
                            registerSwordWIP(id, tier, intAttackDamageModifier, -3.5f, isFireResistant, rarity);
                        } else {
                            registerWIP(id, maxStackSize, rarity);
                        }
                    }
                }
            }
        }
        registerLizardTailSpike();
        registerPrismLighter();
    }

    public static RegistryObject<Item> get(String id) {
        return ALL.get(id);
    }
    public static List<Item> getShards() {
        return List.of(ALL.get("red_shard").get(),
                ALL.get("orange_shard").get(),
                ALL.get("yellow_shard").get(),
                ALL.get("green_shard").get(),
                ALL.get("blue_shard").get(),
                ALL.get("cyan_shard").get(),
                ALL.get("purple_shard").get(),
                ALL.get("pink_shard").get(),
                ALL.get("white_shard").get()
        );
    }

    public static void register(IEventBus bus) {
        ITEMS.register(bus);
    }

    private static void registerPrismLighter() {
        RegistryObject<Item> obj = ITEMS.register("prism_lighter", () -> new PrismLighterItem(new Item.Properties().rarity(Rarity.EPIC)));
        ALL.put("prism_lighter", obj);
        SORTED_ORDER_WIP.add("prism_lighter");
    }
    private static void registerLizardTailSpike() {
        RegistryObject<Item> obj = ITEMS.register("lizard_tail_spike", () -> new LizardTailSpikeItem(new Item.Properties().stacksTo(16).rarity(Rarity.COMMON)));
        ALL.put("lizard_tail_spike", obj);
        SORTED_ORDER_WIP.add("lizard_tail_spike");
    }
    private static void registerUpgradeTemplates(String referenceID) {
        if (!referenceID.isEmpty()) {
            if (referenceID.equals("prismatic_gem")) {
                RegistryObject<Item> PRISMATIC_UST = ITEMS.register("prismatic_upgrade_smithing_template", ModSmithingTemplates::createPrismaticUpgradeTemplate);
                ALL.put("prismatic_upgrade_smithing_template", PRISMATIC_UST);
                SORTED_ORDER_COMPLETE.add("prismatic_upgrade_smithing_template");
            }
        }
    }
    private static void registerAncientRepstoneKey() {
        RegistryObject<Item> obj = ITEMS.register("ancient_repstone_key", () -> new AncientRepstoneKeyItem(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC), 1));
        ALL.put("ancient_repstone_key", obj);
        SORTED_ORDER_WIP.add("ancient_repstone_key");
    }
}