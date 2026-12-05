package com.more_recipes.even_more_recipes.workshop.machine;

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
 */
public record MachineLayout(int inputSlots, int outputSlots, int inputTankCapacity, int outputTanks,
                            int outputTankCapacity, int maxRuns, float minRpm) {

    /** Runs per cycle of a Compressed machine made by {@link #compressed()}. */
    public static final int COMPRESSED_RUNS = 16;
    /** Tank size factor of a Compressed machine made by {@link #compressed()} (4000 mB becomes 32000 mB). */
    public static final int COMPRESSED_TANK_MULTIPLIER = 8;

    public MachineLayout {
        if (inputSlots < 0 || outputSlots < 0 || outputTanks < 0 || outputTanks > 4 || maxRuns < 1)
            throw new IllegalArgumentException("Bad machine layout");
    }

    /** Items only: input and output slots, one run per cycle, no tanks. */
    public static MachineLayout items(int inputSlots, int outputSlots) {
        return new MachineLayout(inputSlots, outputSlots, 0, 0, 0, 1, 0);
    }

    public MachineLayout withInputTank(int capacity) {
        return new MachineLayout(inputSlots, outputSlots, capacity, outputTanks, outputTankCapacity, maxRuns, minRpm);
    }

    public MachineLayout withOutputTanks(int count, int capacity) {
        return new MachineLayout(inputSlots, outputSlots, inputTankCapacity, count, capacity, maxRuns, minRpm);
    }

    public MachineLayout withMaxRuns(int runs) {
        return new MachineLayout(inputSlots, outputSlots, inputTankCapacity, outputTanks, outputTankCapacity, runs, minRpm);
    }

    public MachineLayout withMinRpm(float rpm) {
        return new MachineLayout(inputSlots, outputSlots, inputTankCapacity, outputTanks, outputTankCapacity, maxRuns, rpm);
    }

    /**
     * The usual Compressed version of this layout: 8x tank capacity, twice the output slots and up to
     * {@value #COMPRESSED_RUNS} runs per cycle. (The 2x speed and 8x stress come from the {@code compressed} flag.)
     */
    public MachineLayout compressed() {
        return new MachineLayout(inputSlots, outputSlots * 2, inputTankCapacity * COMPRESSED_TANK_MULTIPLIER, outputTanks,
            outputTankCapacity * COMPRESSED_TANK_MULTIPLIER, COMPRESSED_RUNS, minRpm);
    }

    public boolean hasTanks() {
        return inputTankCapacity > 0 || outputTanks > 0;
    }
}
