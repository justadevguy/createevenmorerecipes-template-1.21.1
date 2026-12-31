package com.more_recipes.even_more_recipes.supply;

import com.simibubi.create.foundation.blockEntity.IMultiBlockEntityContainer;
import com.more_recipes.even_more_recipes.logistics2.fluid.FluidPackagerBlockEntity;
import com.more_recipes.even_more_recipes.logistics2.fluid.TankReadout;
import com.simibubi.create.content.logistics.packagerLink.LogisticallyLinkedBehaviour;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/** The tanks behind a network's Fluid Stock Links, each counted once. */
public final class NetworkTanks {

    private NetworkTanks() {}

    public record Entry(FluidStack fluid, long amount, long capacity) {}

    /** One position per tank: the controller of a multiblock, else the block itself. */
    public static BlockPos key(Level level, BlockPos pos) {
        BlockPos controller = level.getBlockEntity(pos) instanceof IMultiBlockEntityContainer part ? part.getController() : null;
        return controller == null ? pos : controller;
    }

    public static List<IFluidHandler> handlers(Level level, UUID network) {
        List<IFluidHandler> out = new ArrayList<>();
        Set<BlockPos> seen = new HashSet<>();
        for (LogisticallyLinkedBehaviour link : LogisticallyLinkedBehaviour.getAllPresent(network, false)) {
            if (!(link.blockEntity instanceof FluidStockLinkBlockEntity be) || be.getLevel() != level)
                continue;
            FluidPackagerBlockEntity packager = be.fluidPackager();
            IFluidHandler tank = packager == null ? null : packager.tank();
            if (tank != null && seen.add(packager.tankKey()))
                out.add(tank);
        }
        return out;
    }

    /** Totals per fluid, the largest first; empty tanks are left out. */
    public static List<Entry> totals(Level level, UUID network) {
        List<Entry> out = new ArrayList<>();
        for (IFluidHandler tank : handlers(level, network)) {
            TankReadout.Reading reading = TankReadout.read(tank);
            if (reading.fluid().isEmpty())
                continue;
            int found = -1;
            for (int i = 0; i < out.size() && found < 0; i++)
                if (FluidStack.isSameFluidSameComponents(out.get(i).fluid(), reading.fluid()))
                    found = i;
            if (found < 0)
                out.add(new Entry(reading.fluid().copyWithAmount(1), reading.amount(), reading.capacity()));
            else {
                Entry old = out.get(found);
                out.set(found, new Entry(old.fluid(), old.amount() + reading.amount(), old.capacity() + reading.capacity()));
            }
        }
        out.sort((a, b) -> Long.compare(b.amount(), a.amount()));
        return out;
    }
}
