package net.weirdninja9.neo_prism.item.custom;

import net.minecraft.world.item.Item;

public class AncientRepstoneKeyItem extends Item implements KeyItem {
    private final int level;

    public AncientRepstoneKeyItem(Properties properties, int level) {
        super(properties);
        this.level = level;
    }

    @Override
    public int getKeyLevel() {
        return level;
    }
}