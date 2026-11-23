package net.tobias.neo_prism.client.durability_tooltip;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.tobias.neo_prism.config.ModConfigHandler;

import java.util.List;

public enum TooltipStyle {
    BAR, NUMBERS, TEXT;

    public void appendTooltip(List<Component> tooltips, int durability, int maxDurability) {
        boolean showHint = ModConfigHandler.CLIENT.durabilityTooltip.displayHint.get();
        ChatFormatting baseColor = ModConfigHandler.CLIENT.durabilityTooltip.baseTooltipColor.get();
        TooltipColorStyle colorStyle = ModConfigHandler.CLIENT.durabilityTooltip.tooltipColorStyle.get();
        ChatFormatting reactiveColor = colorStyle.getColorForDurability(baseColor, durability, maxDurability);

        switch (this) {
            case BAR:
                if (showHint) {
                    tooltips.add(Component.translatable("neo_prism.tooltip.info.dt.bar.hint").withStyle(baseColor));
                }
                int fullCharacters = Math.round(10f * durability / maxDurability);
                MutableComponent innerBar = Component.literal("");
                for (int character = 0; character < 10; character++) {
                    innerBar.append(Component.translatable(character < fullCharacters ? "neo_prism.tooltip.info.dt.bar.full_symbol" : "neo_prism.tooltip.info.dt.bar.empty_symbol").withStyle(reactiveColor));
                }
                Component bar = Component.translatable("neo_prism.tooltip.info.dt.bar.bar_line", innerBar).withStyle(baseColor);
                tooltips.add(bar);
                break;
            case NUMBERS:
                Component durabilityComponent = Component.literal(Integer.toString(durability)).withStyle(reactiveColor);
                Component maxDurabilityComponent = Component.literal(Integer.toString(maxDurability)).withStyle(colorStyle == TooltipColorStyle.VARYING ? baseColor : reactiveColor);
                Component numbers;
                if (durability == maxDurability) {
                    numbers = Component.translatable("neo_prism.tooltip.info.dt.numbers.full", maxDurabilityComponent).withStyle(baseColor);
                } else {
                    numbers = Component.translatable("neo_prism.tooltip.info.dt.numbers.damaged", durabilityComponent, maxDurabilityComponent).withStyle(baseColor);
                }
                if (showHint) {
                    numbers = Component.translatable("neo_prism.tooltip.info.dt.numbers.hint", numbers).withStyle(baseColor);
                }
                tooltips.add(numbers);
                break;
            case TEXT:
                String translationKey = durability == maxDurability ? "neo_prism.tooltip.info.dt.text.full"
                        : durability >= 0.4f * maxDurability ? "neo_prism.tooltip.info.dt.text.damaged"
                        : durability >= 0.1f * maxDurability ? "neo_prism.tooltip.info.dt.text.severely_damaged"
                        : durability >= 0.0f ? "neo_prism.tooltip.info.dt.text.nearly_broken"
                        : "neo_prism.tooltip.info.dt.text.broken";
                Component tooltip = Component.translatable(translationKey).withStyle(reactiveColor);
                if (showHint) {
                    tooltip = Component.translatable("neo_prism.tooltip.info.dt.text.hint", tooltip).withStyle(baseColor);
                }
                tooltips.add(tooltip);
                break;
        }
    }
}