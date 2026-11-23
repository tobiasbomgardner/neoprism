package net.tobias.neo_prism.item;

import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.SmithingTemplateItem;
import net.tobias.neo_prism.NeoPrism;

import java.util.List;

public class ModSmithingTemplates {
    private static final ChatFormatting TITLE_FORMAT = ChatFormatting.LIGHT_PURPLE;
    private static final ChatFormatting DESCRIPTION_FORMAT = ChatFormatting.DARK_PURPLE;
    private static final ResourceLocation EMPTY_SLOT_INGOT = new ResourceLocation("item/empty_slot_ingot");
    private static final ResourceLocation EMPTY_SLOT_DIAMOND = new ResourceLocation("item/empty_slot_diamond");
    private static final ResourceLocation EMPTY_SLOT_GEM = new ResourceLocation(NeoPrism.MOD_ID, "textures/item/empty_slot_gem");
    private static final ResourceLocation EMPTY_SLOT_HELMET = new ResourceLocation("item/empty_armor_slot_helmet");
    private static final ResourceLocation EMPTY_SLOT_CHESTPLATE = new ResourceLocation("item/empty_armor_slot_chestplate");
    private static final ResourceLocation EMPTY_SLOT_LEGGINGS = new ResourceLocation("item/empty_armor_slot_leggings");
    private static final ResourceLocation EMPTY_SLOT_BOOTS = new ResourceLocation("item/empty_armor_slot_boots");
    private static final ResourceLocation EMPTY_SLOT_HOE = new ResourceLocation("item/empty_slot_hoe");
    private static final ResourceLocation EMPTY_SLOT_AXE = new ResourceLocation("item/empty_slot_axe");
    private static final ResourceLocation EMPTY_SLOT_SWORD = new ResourceLocation("item/empty_slot_sword");
    private static final ResourceLocation EMPTY_SLOT_SHOVEL = new ResourceLocation("item/empty_slot_shovel");
    private static final ResourceLocation EMPTY_SLOT_PICKAXE = new ResourceLocation("item/empty_slot_pickaxe");
    private static final Component NETHERITE_UPGRADE_APPLIES_TO = Component.translatable(Util.makeDescriptionId("item", new ResourceLocation(NeoPrism.MOD_ID, "smithing_template.netherite_upgrade.applies_to"))).withStyle(DESCRIPTION_FORMAT);

    private static final Component PRISMATIC_UPGRADE_UPGRADE = Component.translatable(Util.makeDescriptionId("upgrade", new ResourceLocation(NeoPrism.MOD_ID, "prismatic"))).withStyle(TITLE_FORMAT);
    private static final Component PRISMATIC_UPGRADE_INGREDIENTS = Component.translatable(Util.makeDescriptionId("item", new ResourceLocation(NeoPrism.MOD_ID, "smithing_template.prismatic.ingredients"))).withStyle(DESCRIPTION_FORMAT);
    private static final Component PRISMATIC_UPGRADE_BASE_SLOT_DESCRIPTION = Component.translatable(Util.makeDescriptionId("item", new ResourceLocation(NeoPrism.MOD_ID, "smithing_template.prismatic.base_slot_description")));
    private static final Component PRISMATIC_UPGRADE_ADDITIONS_SLOT_DESCRIPTION = Component.translatable(Util.makeDescriptionId("item", new ResourceLocation(NeoPrism.MOD_ID, "smithing_template.prismatic.additions_slot_description")));

    public static SmithingTemplateItem createPrismaticUpgradeTemplate() {
        return new SmithingTemplateItem(NETHERITE_UPGRADE_APPLIES_TO, PRISMATIC_UPGRADE_INGREDIENTS, PRISMATIC_UPGRADE_UPGRADE,
                PRISMATIC_UPGRADE_BASE_SLOT_DESCRIPTION, PRISMATIC_UPGRADE_ADDITIONS_SLOT_DESCRIPTION,
                List.of(EMPTY_SLOT_HELMET, EMPTY_SLOT_CHESTPLATE, EMPTY_SLOT_LEGGINGS, EMPTY_SLOT_BOOTS), List.of(EMPTY_SLOT_DIAMOND));
    }
}