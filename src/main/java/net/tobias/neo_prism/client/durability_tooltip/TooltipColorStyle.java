package net.tobias.neo_prism.client.durability_tooltip;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.TextColor;

public enum TooltipColorStyle {
    BASE, GOLD, VARYING;

    public ChatFormatting getColorForDurability(ChatFormatting baseColor, int durability, int maxDurability) {
        switch (this) {
            case BASE -> {
                return baseColor;
            }
            case GOLD -> {
                return ChatFormatting.GOLD;
            }
            case VARYING -> {
                if (maxDurability <= 0) {
                    return baseColor;
                }

                float durabilityRatio = (float) durability / (float) maxDurability;
                durabilityRatio = Math.max(0.0F, Math.min(1.0F, durabilityRatio));

                int red = Math.round(255.0F * (1.0F - durabilityRatio));
                int green = Math.round(255.0F * durabilityRatio);
                int rgb = (red << 16) | (green << 8);
                return ChatFormatting.valueOf(String.valueOf(TextColor.fromRgb(rgb)));
            }
        }
        return null;
    }
}