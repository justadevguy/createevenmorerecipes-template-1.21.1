package com.more_recipes.even_more_recipes.fluids2.fracking;

import java.util.List;

import com.more_recipes.even_more_recipes.fluids.crude.OilDeposit;
import com.more_recipes.even_more_recipes.fluids.crude.OilDeposits;
import com.more_recipes.even_more_recipes.fluids.crude.WellheadBlockEntity;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.chunk.LevelChunk;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

/**
 * Fluid Expansion II X5 (Line 12): the Wellhead frack boost. While the Wellhead's Fracking Fluid tank has fluid
 * ({@value #FLUID_MB_PER_10S} mB per 10 s, charged per pump cycle) the Pumpjack drains the deposit {@value #DRAIN_FACTOR}x
 * as fast and every drained mB yields {@value #YIELD} mB; Proppant Slurry ({@value #PROPPANT_MB_PER_10S} mB per 10 s)
 * raises the yield to {@value #PROPPANT_YIELD}x and spares the deposit. The first time a chunk is frack-drained without
 * proppant, its remaining oil is cut by {@value #BUDGET_CUT_PERCENT}% once (remembered in {@link FrackedChunks}).
 * Hook: one call in {@code PumpjackBlockEntity#tick}; the tanks live in the Wellhead.
 */
public final class Fracking {

    public static final int TANK_CAPACITY = 1000;
    public static final int FLUID_MB_PER_10S = 100;
    public static final int PROPPANT_MB_PER_10S = 50;
    public static final double DRAIN_FACTOR = 2.0;
    public static final double YIELD = 1.5;
    public static final double PROPPANT_YIELD = 2.0;
    public static final int BUDGET_CUT_PERCENT = 25;

    private Fracking() {}

    /**
     * Charges one pump cycle of {@code interval} ticks and returns the yield multiplier (0 if the Wellhead is not
     * fracking). Applies the one-time budget cut. Server only.
     */
    public static double boost(ServerLevel level, WellheadBlockEntity well, LevelChunk chunk, int interval) {
        FluidTank frack = well.frackTank();
        if (frack.isEmpty())
            return 0;
        FluidTank proppant = well.proppantTank();
        boolean withProppant = !proppant.isEmpty();
        double debt = well.frackDebt() + interval * FLUID_MB_PER_10S / 200.0;
        int whole = (int) debt;
        debt -= whole;
        if (whole > 0)
            frack.drain(whole, IFluidHandler.FluidAction.EXECUTE);
        if (withProppant) {
            int p = Math.max(1, interval * PROPPANT_MB_PER_10S / 200);
            proppant.drain(p, IFluidHandler.FluidAction.EXECUTE);
        }
        well.setFrackDebt(debt);
        if (!withProppant) {
            FrackedChunks fracked = FrackedChunks.get(level);
            if (fracked.markIfNew(chunk.getPos())) {
                OilDeposit deposit = OilDeposits.get(level, chunk);
                if (deposit.exists() && deposit.remainingMb() > 0)
                    OilDeposits.set(level, chunk, deposit.withRemaining(deposit.remainingMb() * (100 - BUDGET_CUT_PERCENT) / 100));
            }
        }
        return withProppant ? PROPPANT_YIELD : YIELD;
    }

    /** Goggle lines of the Wellhead for the two tanks (only when one has fluid). */
    public static void goggleLines(List<Component> tooltip, FluidTank frack, FluidTank proppant) {
        if (frack.isEmpty() && proppant.isEmpty())
            return;
        tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.fluids.wellhead.frack",
            frack.getFluidAmount(), proppant.getFluidAmount())).withStyle(ChatFormatting.AQUA));
    }
}
