package com.more_recipes.even_more_recipes.pyro.fireworks;

import java.util.List;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.Fireworks;

/**
 * An Aerial Shell (I, II or III): a firework charge for a Mortar Tube or Rack, rolled on the Rocket Roller. It carries the vanilla
 * {@code minecraft:fireworks} component (flight duration = the tier, up to {@link #maxStars} stars). It cannot be launched by hand.
 */
public class ShellItem extends Item {

    private final int tier;
    private final int maxStars;

    public ShellItem(Properties properties, int tier, int maxStars) {
        super(properties.stacksTo(16).component(DataComponents.FIREWORKS, new Fireworks(tier, List.of())));
        this.tier = tier;
        this.maxStars = maxStars;
    }

    public int tier() {
        return tier;
    }

    /** How many firework stars this shell holds at most. */
    public int maxStars() {
        return maxStars;
    }

    public static boolean isShell(ItemStack stack) {
        return stack.getItem() instanceof ShellItem;
    }
}
