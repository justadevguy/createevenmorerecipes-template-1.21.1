package com.more_recipes.even_more_recipes.compressed_kinetics;

import java.util.List;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;

/**
 * How far a machine is upgraded: Create's own (NONE), the Compressed tier or the Supercompressed tier above it.
 * The Supercompressed factors are relative to the Compressed machine they upgrade, so the numbers of a
 * Supercompressed machine are the Compressed ones times these (see guide/systems/compressed.md).
 */
public enum CompressionTier {
    NONE("none", ChatFormatting.GRAY),
    COMPRESSED("compressed", ChatFormatting.GOLD),
    SUPER("supercompressed", ChatFormatting.AQUA),
    /** The Frontier tier between plain and Compressed (Workshop-base machines only, see {@code WorkshopMachines.registerTwin}). */
    CALLOY("calloy", ChatFormatting.DARK_AQUA);

    /** Stress per RPM of a Supercompressed machine compared to its Compressed one. */
    public static final double SUPER_STRESS_FACTOR = 4;
    /** Tank capacity of a Supercompressed machine compared to its Compressed one. */
    public static final int SUPER_TANK_FACTOR = 4;
    /** Inventory slots of a Supercompressed machine compared to its Compressed one. */
    public static final int SUPER_SLOT_FACTOR = 2;
    /** Working speed of a Supercompressed machine compared to its Compressed one. */
    public static final double SUPER_SPEED_FACTOR = 1.5;
    /** Batch size (items or runs per cycle) of a Supercompressed machine compared to its Compressed one. */
    public static final int SUPER_BATCH_FACTOR = 2;

    /** Working speed of a Calloy machine compared to the plain machine (as the Calloy Jaw Crusher). */
    public static final float CALLOY_SPEED_FACTOR = 1.5f;
    /** Stress per RPM of a Calloy machine compared to the plain machine. */
    public static final double CALLOY_STRESS_FACTOR = 2;

    private final String id;
    private final ChatFormatting colour;

    CompressionTier(String id, ChatFormatting colour) {
        this.id = id;
        this.colour = colour;
    }

    /** Working speed of a machine of this tier compared to Create's (1, 2, 3). */
    public float speedFactor() {
        return switch (this) {
            case NONE -> 1;
            case COMPRESSED -> CompressedMachine.SPEED_MULTIPLIER;
            case SUPER -> (float) (CompressedMachine.SPEED_MULTIPLIER * SUPER_SPEED_FACTOR);
            case CALLOY -> CALLOY_SPEED_FACTOR;
        };
    }

    /** Stress per RPM of a machine of this tier compared to Create's (1, 8, 32; Calloy 2). */
    public double stressFactor() {
        return switch (this) {
            case NONE -> 1;
            case COMPRESSED -> CompressedMachine.STRESS_MULTIPLIER;
            case SUPER -> CompressedMachine.STRESS_MULTIPLIER * SUPER_STRESS_FACTOR;
            case CALLOY -> CALLOY_STRESS_FACTOR;
        };
    }

    /** True for the Compressed and the Supercompressed tier (what {@link CompressedMachine#isCompressed()} means). */
    public boolean isCompressed() {
        return this == COMPRESSED || this == SUPER;
    }

    /** A Compressed machine's tank capacity at this tier (4x at SUPER). */
    public int tanks(int compressedCapacity) {
        return this == SUPER ? compressedCapacity * SUPER_TANK_FACTOR : compressedCapacity;
    }

    /** A Compressed machine's slot count at this tier (2x at SUPER). */
    public int slots(int compressedSlots) {
        return this == SUPER ? compressedSlots * SUPER_SLOT_FACTOR : compressedSlots;
    }

    /** A Compressed machine's batch size (runs or items per cycle) at this tier (2x at SUPER). */
    public int batch(int compressedBatch) {
        return this == SUPER ? compressedBatch * SUPER_BATCH_FACTOR : compressedBatch;
    }

    public Component displayName() {
        return Component.translatable("createevenmorerecipes.compression_tier." + id).withStyle(colour);
    }

    /** The tier of a block entity: its {@link CompressedMachine#compressionTier()}, or NONE. */
    public static CompressionTier of(Object blockEntity) {
        return blockEntity instanceof CompressedMachine machine ? machine.compressionTier() : NONE;
    }

    /** Adds the "Tier: ..." goggles line for a compressed machine (nothing for NONE). */
    public void addGoggleLine(List<Component> tooltip) {
        if (this != NONE)
            tooltip.add(Component.literal("    ").append(
                Component.translatable("createevenmorerecipes.goggles.compression_tier", displayName())
                    .withStyle(ChatFormatting.GRAY)));
    }
}
