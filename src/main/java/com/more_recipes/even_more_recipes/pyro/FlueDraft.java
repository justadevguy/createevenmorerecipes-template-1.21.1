package com.more_recipes.even_more_recipes.pyro;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;

/**
 * The draft of a Flue Pipe column above an open fire (Fire Pit, Bonfire, Fireplace, Brazier): every pipe straight above the host
 * (at most {@value #CAP}) saves {@value #SAVE_PERCENT} percent of the fuel it burns. The Smokestack's own draft ({@code
 * SmokestackDraft}, Cast Iron) is separate and stronger; nothing here touches the boiler, kilns or multiblocks.
 */
public final class FlueDraft {

    public static final int CAP = 6;
    public static final int SAVE_PERCENT = 4;
    public static final int RECOUNT = 40;

    private FlueDraft() {}

    /** Fuel burn multiplier of {@code segments} pipes: 1 - 4 percent each. */
    public static float fuelMultiplier(int segments) {
        return 1f - SAVE_PERCENT / 100f * segments;
    }

    /** Counts the contiguous Flue Pipes straight above {@code host}. */
    public static int segments(Level level, BlockPos host) {
        int n = 0;
        BlockPos.MutableBlockPos pos = host.above().mutable();
        while (n < CAP && level.isLoaded(pos) && level.getBlockState(pos).is(Pyro.FLUE_PIPE.get())) {
            n++;
            pos.move(Direction.UP);
        }
        return n;
    }

    /** What a host keeps between ticks: the cached count (recounted every {@value #RECOUNT} ticks) and the fuel fraction carried. */
    public static final class Burner {
        private int segments = -1;
        private float carry;

        /** Fuel ticks to take off the fuel this tick: {@code rate} (1 = normal) times the draft saving, fractions carried. */
        public int step(Level level, BlockPos pos, float rate) {
            if (segments < 0 || (level.getGameTime() + Math.floorMod(pos.hashCode(), RECOUNT)) % RECOUNT == 0)
                segments = FlueDraft.segments(level, pos);
            carry += rate * fuelMultiplier(segments);
            int whole = (int) carry;
            carry -= whole;
            return whole;
        }

        public int segments() {
            return Math.max(segments, 0);
        }
    }
}
