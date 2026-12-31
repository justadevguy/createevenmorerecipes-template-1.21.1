package com.more_recipes.even_more_recipes.workshop.machine;

import com.more_recipes.even_more_recipes.compressed_kinetics.CompressionTier;

/**
 * The sizes of a {@link WorkshopMachineBlockEntity}: its inventories, tanks, runs per cycle and minimum speed. A machine
 * keeps two constants, one per tier, and passes the right one to the base constructor:
 * <pre>{@code
 * static final MachineLayout LAYOUT = MachineLayout.items(1, 9).withOutputTanks(1, 4000);
 * static final MachineLayout COMPRESSED_LAYOUT = LAYOUT.compressed(); // 8x tanks, 2x output slots, 16 runs
 * }</pre>
 *
 * @param inputSlots        item input slots (funnels, chutes, belts, arms insert here; 0 for none)
 * @param outputSlots       item output buffer slots (extract only; 0 for none)
 * @param inputTankCapacity mB of the one input tank, 0 for no input tank
 * @param outputTanks       number of output tanks (0 to 4)
 * @param outputTankCapacity mB of each output tank
 * @param maxRuns           how many runs one finished cycle may complete (whole-stack batching; 1 for one at a time)
 * @param minRpm            the machine makes no progress below this speed (0: any speed above 0)
 * @param secondTankCapacity mB of a second input tank for recipes with two fluids, 0 for none (needs an input tank)
 * @param heated            recipes may ask for heat from the block below (MachineKit machines; their shaft is on top)
 * @param cooled            recipes may ask for a Cold Plate on any side (MachineKit machines)
 */
public record MachineLayout(int inputSlots, int outputSlots, int inputTankCapacity, int outputTanks,
                            int outputTankCapacity, int maxRuns, float minRpm, int secondTankCapacity, boolean heated,
                            boolean cooled) {

    /** Runs per cycle of a Compressed machine made by {@link #compressed()}. */
    public static final int COMPRESSED_RUNS = 16;
    /** Runs per cycle of a Calloy machine made by {@link #calloy()}. */
    public static final int CALLOY_RUNS = 4;
    /** Tank size factor of a Compressed machine made by {@link #compressed()} (4000 mB becomes 32000 mB). */
    public static final int COMPRESSED_TANK_MULTIPLIER = 8;

    public MachineLayout {
        if (inputSlots < 0 || outputSlots < 0 || outputTanks < 0 || outputTanks > 4 || maxRuns < 1
            || secondTankCapacity > 0 && inputTankCapacity == 0)
            throw new IllegalArgumentException("Bad machine layout");
    }

    /** One input tank at most, no heat. */
    public MachineLayout(int inputSlots, int outputSlots, int inputTankCapacity, int outputTanks, int outputTankCapacity,
                         int maxRuns, float minRpm) {
        this(inputSlots, outputSlots, inputTankCapacity, outputTanks, outputTankCapacity, maxRuns, minRpm, 0, false, false);
    }

    /** Items only: input and output slots, one run per cycle, no tanks. */
    public static MachineLayout items(int inputSlots, int outputSlots) {
        return new MachineLayout(inputSlots, outputSlots, 0, 0, 0, 1, 0);
    }

    public MachineLayout withInputTank(int capacity) {
        return new MachineLayout(inputSlots, outputSlots, capacity, outputTanks, outputTankCapacity, maxRuns, minRpm, secondTankCapacity, heated, cooled);
    }

    public MachineLayout withOutputTanks(int count, int capacity) {
        return new MachineLayout(inputSlots, outputSlots, inputTankCapacity, count, capacity, maxRuns, minRpm, secondTankCapacity, heated, cooled);
    }

    /** A second input tank: recipes may take two fluids (each finds its own tank). */
    public MachineLayout withSecondTank(int capacity) {
        return new MachineLayout(inputSlots, outputSlots, inputTankCapacity, outputTanks, outputTankCapacity, maxRuns, minRpm, capacity, heated, cooled);
    }

    /** Recipes may need heat from a Blaze Burner below; the shaft moves to the top (MachineKit machines only). */
    public MachineLayout withHeat() {
        return new MachineLayout(inputSlots, outputSlots, inputTankCapacity, outputTanks, outputTankCapacity, maxRuns, minRpm, secondTankCapacity, true, cooled);
    }

    /** Recipes may need a Cold Plate of a level touching any side (MachineKit machines only). */
    public MachineLayout withCold() {
        return new MachineLayout(inputSlots, outputSlots, inputTankCapacity, outputTanks, outputTankCapacity, maxRuns, minRpm, secondTankCapacity,
            heated, true);
    }

    public MachineLayout withMaxRuns(int runs) {
        return new MachineLayout(inputSlots, outputSlots, inputTankCapacity, outputTanks, outputTankCapacity, runs, minRpm, secondTankCapacity, heated, cooled);
    }

    public MachineLayout withMinRpm(float rpm) {
        return new MachineLayout(inputSlots, outputSlots, inputTankCapacity, outputTanks, outputTankCapacity, maxRuns, rpm, secondTankCapacity, heated, cooled);
    }

    /**
     * The usual Compressed version of this layout: 8x tank capacity, twice the output slots and up to
     * {@value #COMPRESSED_RUNS} runs per cycle. (The 2x speed and 8x stress come from the {@code compressed} flag.)
     */
    public MachineLayout compressed() {
        return new MachineLayout(inputSlots, outputSlots * 2, inputTankCapacity * COMPRESSED_TANK_MULTIPLIER, outputTanks,
            outputTankCapacity * COMPRESSED_TANK_MULTIPLIER, COMPRESSED_RUNS, minRpm, secondTankCapacity * COMPRESSED_TANK_MULTIPLIER, heated, cooled);
    }

    /**
     * The Supercompressed version of a Compressed layout (this one must come from {@link #compressed()}): 4x the tank
     * capacity and twice the batch ({@code CompressionTier.SUPER_*}); the output slots double again.
     */
    public MachineLayout supercompressed() {
        return new MachineLayout(inputSlots, outputSlots * CompressionTier.SUPER_SLOT_FACTOR,
            inputTankCapacity * CompressionTier.SUPER_TANK_FACTOR, outputTanks,
            outputTankCapacity * CompressionTier.SUPER_TANK_FACTOR, maxRuns * CompressionTier.SUPER_BATCH_FACTOR, minRpm, secondTankCapacity * CompressionTier.SUPER_TANK_FACTOR, heated, cooled);
    }

    /**
     * The Calloy version of this (plain) layout: half as many output slots again, twice the tank capacity and up to
     * {@value #CALLOY_RUNS} runs per cycle (the Calloy Jaw Crusher's numbers). The 1.5x speed and 2x stress come from the tier.
     */
    public MachineLayout calloy() {
        return new MachineLayout(inputSlots, (outputSlots * 3 + 1) / 2, inputTankCapacity * 2, outputTanks,
            outputTankCapacity * 2, Math.max(maxRuns, CALLOY_RUNS), minRpm, secondTankCapacity * 2, heated, cooled);
    }

    public boolean hasTanks() {
        return inputTankCapacity > 0 || outputTanks > 0;
    }
}
