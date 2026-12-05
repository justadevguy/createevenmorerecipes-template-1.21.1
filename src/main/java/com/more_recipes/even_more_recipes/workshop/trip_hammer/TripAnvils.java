package com.more_recipes.even_more_recipes.workshop.trip_hammer;

import javax.annotation.Nullable;

import com.more_recipes.even_more_recipes.growing.FanAdvancements;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.content.kinetics.belt.BeltBlock;
import com.simibubi.create.content.kinetics.belt.BeltBlockEntity;
import com.simibubi.create.content.kinetics.belt.BeltPart;
import com.simibubi.create.content.kinetics.belt.BeltSlope;
import com.simibubi.create.content.kinetics.belt.behaviour.TransportedItemStackHandlerBehaviour;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * Trip Anvils: the standalone block ({@link TripAnvilBlock}) and the anvil built into a belt segment
 * ({@link TripAnvilBelt}, on Create's {@code BeltBlockEntity} through a mixin).
 * <p>
 * An anvil only goes into a flat MIDDLE belt segment (the space a pulley shaft takes in START/END/PULLEY segments).
 * It stays while the belt runs; it drops as a Trip Anvil item when the segment is broken (directly or with the rest of
 * its chain), when a wrench click takes it out (before Create's belt slicing gets the click), and when the segment
 * stops being a flat middle segment (slicing, a shaft clicked in; checked each server tick by the mixin).
 */
public final class TripAnvils {

    private TripAnvils() {}

    /** Whether a hammer two blocks above this transport inventory (a belt segment or depot) has an anvil under it. */
    public static boolean isAnvil(@Nullable TransportedItemStackHandlerBehaviour handler) {
        if (handler == null)
            return false;
        BlockEntity be = handler.blockEntity;
        if (be.getType() == TripHammers.TRIP_ANVIL_BE.get())
            return true;
        return be instanceof BeltBlockEntity belt && hasAnvil(belt);
    }

    /** Whether a belt segment can take a Trip Anvil (flat, middle, no pulley). */
    public static boolean canHoldAnvil(BlockState state) {
        return AllBlocks.BELT.has(state) && state.getValue(BeltBlock.SLOPE) == BeltSlope.HORIZONTAL
            && state.getValue(BeltBlock.PART) == BeltPart.MIDDLE;
    }

    public static boolean hasAnvil(@Nullable BlockEntity be) {
        return be instanceof TripAnvilBelt belt && belt.createevenmorerecipes$hasTripAnvil();
    }

    /** Builds an anvil into a belt segment (server); false if it can't take one. */
    public static boolean insert(BeltBlockEntity belt) {
        if (hasAnvil(belt) || !canHoldAnvil(belt.getBlockState()))
            return false;
        set(belt, true);
        Level level = belt.getLevel();
        if (level != null) {
            level.playSound(null, belt.getBlockPos(), SoundEvents.ANVIL_PLACE, SoundSource.BLOCKS, .35f, 1.3f);
            if (level instanceof ServerLevel server)
                FanAdvancements.awardNear(server, Vec3.atCenterOf(belt.getBlockPos()), "workshop/belt_anvil");
        }
        return true;
    }

    /** Takes the anvil out of a belt segment into the player's inventory (server); false if it has none. */
    public static boolean takeOut(BeltBlockEntity belt, @Nullable Player player) {
        if (!hasAnvil(belt))
            return false;
        set(belt, false);
        Level level = belt.getLevel();
        if (player == null || !player.isCreative()) {
            if (player != null)
                player.getInventory().placeItemBackInInventory(TripHammers.TRIP_ANVIL_ITEM.toStack());
            else if (level != null)
                Block.popResource(level, belt.getBlockPos(), TripHammers.TRIP_ANVIL_ITEM.toStack());
        }
        if (level != null)
            level.playSound(null, belt.getBlockPos(), SoundEvents.ANVIL_HIT, SoundSource.BLOCKS, .3f, 1.4f);
        return true;
    }

    /** Drops the anvil of the belt segment at {@code pos} as an item, if it has one (server). */
    public static void drop(Level level, BlockPos pos) {
        if (level.isClientSide || !(level.getBlockEntity(pos) instanceof BeltBlockEntity belt) || !hasAnvil(belt))
            return;
        ((TripAnvilBelt) belt).createevenmorerecipes$setTripAnvil(false);
        Block.popResource(level, pos, TripHammers.TRIP_ANVIL_ITEM.toStack());
    }

    private static void set(BeltBlockEntity belt, boolean anvil) {
        ((TripAnvilBelt) belt).createevenmorerecipes$setTripAnvil(anvil);
        belt.setChanged();
        belt.sendData();
    }
}
