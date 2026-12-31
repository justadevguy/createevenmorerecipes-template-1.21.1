package com.more_recipes.even_more_recipes.fluidindustry.heat;

import java.util.List;

import com.more_recipes.even_more_recipes.fluidindustry.plumbing.PlumbingText;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidUtil;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

/** Holds cold Thermal Oil and lets up to {@value #FEED} mB a tick fall into the block below. */
public class ExpansionTankBlockEntity extends LoopBlockEntity {

    public static final int CAPACITY = 16000;
    public static final int FEED = 40;

    public final FluidTank tank = newTank(CAPACITY, f -> f.is(HeatLoops.THERMAL_OIL.source().get()));

    public ExpansionTankBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public int signal() {
        return tank.isEmpty() ? 0 : 1 + 14 * tank.getFluidAmount() / CAPACITY;
    }

    @Override
    protected List<FluidTank> tanks() {
        return List.of(tank);
    }

    @Override
    protected void serverTick() {
        if (tank.isEmpty())
            return;
        // One lookup a tick for each tank that holds oil: too cheap to keep a capability cache for.
        IFluidHandler below = level.getCapability(Capabilities.FluidHandler.BLOCK, worldPosition.below(), Direction.UP); // perf-ok
        if (below != null)
            FluidUtil.tryFluidTransfer(below, tank, FEED, true);
    }

    @Override
    protected void contentsSynced() {
        level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        PlumbingText.line(tooltip, getBlockState().getBlock().getName(), ChatFormatting.WHITE);
        PlumbingText.tank(tooltip, tank);
        return true;
    }
}
