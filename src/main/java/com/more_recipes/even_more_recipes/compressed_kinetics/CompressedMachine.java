package com.more_recipes.even_more_recipes.compressed_kinetics;

/**
 * A block entity that may run at the compressed tier: the Compressed machines always do, the Parallel machines when
 * they are the Compressed Parallel variant. Mixins test this instead of concrete classes.
 */
public interface CompressedMachine {

    /** Stress per RPM of a compressed machine compared to the machine it compresses. */
    double STRESS_MULTIPLIER = 8;
    /** Working speed of a compressed machine compared to the machine it compresses, at the same RPM. */
    int SPEED_MULTIPLIER = 2;

    boolean isCompressed();

    static boolean isCompressed(Object blockEntity) {
        return blockEntity instanceof CompressedMachine machine && machine.isCompressed();
    }
}
