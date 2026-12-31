package com.more_recipes.even_more_recipes.trades.fine;

import net.minecraft.world.item.ItemStack;

/**
 * The six tunes of the Barrel Organ. A note is a semitone from 0 (pitch 0.5) to 24 (pitch 2.0), 12 is the middle C of a note block
 * (pitch 1.0), -1 is a rest. The names are the lang keys {@code createevenmorerecipes.trades.tune.<name>}; the generator
 * {@code tools/trades/gen_trades_fine.py} holds the same list (order matters).
 */
public final class OrganTunes {

    public static final String[] NAMES = {"march", "waltz", "lullaby", "hymn", "jig", "ballad"};

    private static final int[][] NOTES = {
        // march
        {12, 12, 16, 16, 19, -1, 19, 16, 14, 14, 17, 17, 21, -1, 21, 17, 12, 16, 19, 24, 19, 16, 12, -1, 14, 17, 21, 17, 14, 19, 12, -1},
        // waltz
        {12, 16, 19, 14, 17, 21, 16, 19, 23, 12, 16, 19, 7, 11, 14, 12, -1, -1, 9, 12, 16, 11, 14, 17, 12, 16, 19, 12, -1, -1},
        // lullaby
        {16, 14, 12, 14, 16, 16, 16, -1, 14, 14, 14, -1, 16, 19, 19, -1, 16, 14, 12, 14, 16, 16, 16, 16, 14, 14, 16, 14, 12, -1, -1, -1},
        // hymn
        {16, 16, 17, 19, 19, 17, 16, 14, 12, 12, 14, 16, 16, -1, 14, 14, -1, 16, 16, 17, 19, 19, 17, 16, 14, 12, 12, 14, 16, 14, -1, 12, 12},
        // jig
        {12, 16, 19, 16, 19, 24, 19, 16, 19, 16, 12, 16, 14, 17, 21, 17, 21, 24, 21, 17, 19, 16, 19, 14, 12, -1, 12, 16, 19, -1},
        // ballad
        {9, 12, 16, 12, 9, 12, 16, 19, 17, 16, 12, 9, 11, 14, 17, 14, 11, 14, 17, 21, 19, 17, 14, 11, 9, -1, -1, -1},
    };

    private OrganTunes() {}

    /** The notes of the roll in the stack, or null when it is not a music roll. */
    public static int[] of(ItemStack stack) {
        return stack.getItem() instanceof MusicRollItem roll ? NOTES[roll.tune()] : null;
    }

    public static String name(ItemStack stack) {
        return stack.getItem() instanceof MusicRollItem roll ? NAMES[roll.tune()] : "";
    }
}
