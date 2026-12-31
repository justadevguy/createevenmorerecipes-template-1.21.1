package com.more_recipes.even_more_recipes.fluids3;

import java.util.ArrayList;
import java.util.List;

import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.content.redstone.displayLink.DisplayLinkContext;
import com.simibubi.create.content.redstone.displayLink.target.DisplayTargetStats;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

/**
 * What a Display Link on a Fluid Expansion III machine (Rain Catcher / Barrel, Atmospheric Water Generator, Spa Bath, Ozone
 * Generator, the turbines, the Redox pair, the Heat Pump) shows: one line per tank, "Fluid: amount / capacity mB" or "Empty".
 * It reads the machine's fluid handler, so it works for every block entity that registers one.
 */
public class FluidMachineDisplaySource extends DisplaySource {

    private static final String KEY = "createevenmorerecipes.display_source.fluid_machine.";

    @Override
    public List<MutableComponent> provideText(DisplayLinkContext context, DisplayTargetStats stats) {
        BlockEntity be = context.getSourceBlockEntity();
        if (be == null || be.getLevel() == null)
            return EMPTY;
        IFluidHandler handler = be.getLevel().getCapability(Capabilities.FluidHandler.BLOCK, be.getBlockPos(), null);
        if (handler == null)
            return EMPTY;
        List<MutableComponent> lines = new ArrayList<>();
        for (int tank = 0; tank < handler.getTanks(); tank++) {
            FluidStack stack = handler.getFluidInTank(tank);
            lines.add(stack.isEmpty()
                ? Component.translatable(KEY + "empty", tank + 1)
                : Component.translatable(KEY + "tank", tank + 1, stack.getHoverName(), stack.getAmount(), handler.getTankCapacity(tank)));
        }
        return lines;
    }
}
