package com.more_recipes.even_more_recipes.fluids3;

import com.more_recipes.even_more_recipes.compressed_kinetics.CompressedMachine;
import com.more_recipes.even_more_recipes.compressed_kinetics.CompressionTier;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;

import net.minecraft.world.level.block.state.BlockState;

/**
 * Marks the block of a Fluid Expansion III machine that has a Compressed twin (chat 4). A block entity asks its own block
 * ({@link #scale}) in a field initialiser, so one class serves both tiers: a Compressed machine has {@value #FACTOR} times the tank,
 * and does {@value #FACTOR} times the work per tick for {@value #FACTOR} times the stress, the same efficiency in an eighth of
 * the space (the Redox Charger and Discharger still give back 70%).
 * <p>A Supercompressed twin (a block registered by {@code WorkshopMachines.registerSuper}, built with the Compressed flag) has
 * {@value #SUPER_TANKS} times the plain tank and does {@value #SUPER_FLOW} times the work per tick: 4x the Compressed tanks, and
 * 3x the Compressed throughput (1.5x speed times 2x batch, like every other Supercompressed machine) for 4x the Compressed stress.
 */
public interface Tiered {

    /** Tank size, throughput and stress of a Compressed machine compared to the plain one ({@link CompressedMachine#STRESS_MULTIPLIER}). */
    int FACTOR = (int) CompressedMachine.STRESS_MULTIPLIER;

    /** Tank size of a Supercompressed machine compared to the plain one ({@link CompressionTier#SUPER_TANK_FACTOR} times the Compressed tank). */
    int SUPER_TANKS = FACTOR * CompressionTier.SUPER_TANK_FACTOR;
    /** Throughput of a Supercompressed machine compared to the plain one (Compressed times speed 1.5 times batch 2). */
    int SUPER_FLOW = (int) (FACTOR * CompressionTier.SUPER_SPEED_FACTOR * CompressionTier.SUPER_BATCH_FACTOR);

    boolean compressedTier();

    /** True when the block at {@code state} is the Compressed twin. */
    static boolean is(BlockState state) {
        return state.getBlock() instanceof Tiered tiered && tiered.compressedTier();
    }

    /** The tier of the machine block at {@code state}. */
    static CompressionTier tier(BlockState state) {
        return WorkshopMachines.tierOf(is(state), state);
    }

    /** Throughput multiplier: 1 for a plain machine, {@link #FACTOR} for a Compressed one, {@link #SUPER_FLOW} for a Supercompressed one. */
    static int scale(BlockState state) {
        return switch (tier(state)) {
            case NONE, CALLOY -> 1;
            case COMPRESSED -> FACTOR;
            case SUPER -> SUPER_FLOW;
        };
    }

    /** Tank multiplier: 1, {@link #FACTOR} or {@link #SUPER_TANKS}. */
    static int tanks(BlockState state) {
        return switch (tier(state)) {
            case NONE, CALLOY -> 1;
            case COMPRESSED -> FACTOR;
            case SUPER -> SUPER_TANKS;
        };
    }
}
