package com.more_recipes.even_more_recipes.workshop.trip_hammer;

import javax.annotation.Nullable;

import net.minecraft.world.item.ItemStack;

/**
 * What a Trip Hammer's strikes do: the "mode" of the hammer. The block entity keeps one ({@code Head} in its NBT,
 * looked up by id in {@link HammerHeads}); the default is {@link HammerHeads#HAMMER} (repair, merge, prior-work
 * reset, then {@code hammering} recipes). A later head (the Grinding Wheel) registers itself with
 * {@link HammerHeads#register} and is set on the block entity with {@link TripHammerBlockEntity#setHead}.
 */
public interface HammerHead {

    /** Saved id. */
    String id();

    /**
     * The work this head would do on the stack lying on the anvil, using the hammer's supply slot, or null. Must not
     * change anything: it runs every tick an unworked item waits on a Trip Anvil depot.
     */
    @Nullable
    AnvilWork find(TripHammerBlockEntity hammer, ItemStack onAnvil);
}
