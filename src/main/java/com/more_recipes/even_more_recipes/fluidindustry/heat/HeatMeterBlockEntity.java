package com.more_recipes.even_more_recipes.fluidindustry.heat;

import java.util.List;

import com.more_recipes.even_more_recipes.fluidindustry.plumbing.PlumbingText;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

/**
 * Reads the block it is mounted on every {@value #INTERVAL} ticks: the hotter of the block's own heat and the oil in its
 * tanks. Comparator: 0 cold, {@value #HEATED_SIGNAL} heated, 15 superheated.
 */
public class HeatMeterBlockEntity extends LoopBlockEntity {

    public static final int INTERVAL = 10;
    public static final int HEATED_SIGNAL = 8;

    private int signal;
    private int thermalOil;

    public HeatMeterBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public int signal() {
        return signal;
    }

    /** "Heat: heated" for the goggles and Display Links. */
    public MutableComponent heatLine() {
        String key = signal >= 15 ? "superheated" : signal > 0 ? "heated" : "none";
        return Component.translatable("createevenmorerecipes.display_source.heat_exchanger.heat",
            Component.translatable("createevenmorerecipes.crucible.heat." + key));
    }

    public MutableComponent oilLine() {
        return Component.translatable("createevenmorerecipes.heat_loop.oil", thermalOil);
    }

    private static int signalOf(HeatLevel heat) {
        return heat == HeatLevel.SEETHING ? 15 : heat.isAtLeast(HeatLevel.FADING) ? HEATED_SIGNAL : 0;
    }

    @Override
    protected List<FluidTank> tanks() {
        return List.of();
    }

    @Override
    protected void serverTick() {
        if ((level.getGameTime() + worldPosition.hashCode()) % INTERVAL != 0)
            return;
        Direction facing = getBlockState().getValue(HeatMeterBlock.FACING);
        BlockPos target = worldPosition.relative(facing.getOpposite());
        int newSignal = signalOf(BlazeBurnerBlock.getHeatLevelOf(level.getBlockState(target)));
        int oil = 0;
        IFluidHandler handler = level.getCapability(Capabilities.FluidHandler.BLOCK, target, facing);
        if (handler != null)
            for (int i = 0; i < handler.getTanks(); i++) {
                FluidStack fluid = handler.getFluidInTank(i);
                HeatLevel heat = HeatJacketBlockEntity.levelOf(fluid);
                if (heat != HeatLevel.NONE || fluid.is(HeatLoops.THERMAL_OIL.source().get()))
                    oil += fluid.getAmount();
                newSignal = Math.max(newSignal, signalOf(heat));
            }
        if (newSignal == signal && oil == thermalOil)
            return;
        boolean changed = newSignal != signal;
        signal = newSignal;
        thermalOil = oil;
        sendData();
        if (changed)
            level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
    }

    @Override
    protected void write(net.minecraft.nbt.CompoundTag tag, net.minecraft.core.HolderLookup.Provider registries,
            boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putInt("Signal", signal);
        tag.putInt("Oil", thermalOil);
    }

    @Override
    protected void read(net.minecraft.nbt.CompoundTag tag, net.minecraft.core.HolderLookup.Provider registries,
            boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        signal = tag.getInt("Signal");
        thermalOil = tag.getInt("Oil");
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        PlumbingText.line(tooltip, getBlockState().getBlock().getName(), ChatFormatting.WHITE);
        PlumbingText.line(tooltip, heatLine(), signal > 0 ? ChatFormatting.GOLD : ChatFormatting.GRAY);
        PlumbingText.line(tooltip, oilLine(), ChatFormatting.AQUA);
        return true;
    }
}
