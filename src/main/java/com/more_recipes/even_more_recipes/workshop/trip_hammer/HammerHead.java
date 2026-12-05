package com.more_recipes.even_more_recipes.workshop.trip_hammer;

import java.util.List;

import javax.annotation.Nullable;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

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

    /** The item that fits this head onto a hammer (given back by a wrench click, dropped when the hammer breaks). */
    default ItemStack headItem() {
        return ItemStack.EMPTY;
    }

    /** Server: the effects of a strike at {@code at} (the anvil face). Return true to replace the default ones. */
    default boolean strikeEffects(ServerLevel level, Vec3 at, ItemStack struck, boolean oiled) {
        return false;
    }

    /** Extra goggle lines (already indented by the caller's {@code line} helper style: plain components). */
    default void addGoggleInfo(TripHammerBlockEntity hammer, List<Component> lines) {}
}
