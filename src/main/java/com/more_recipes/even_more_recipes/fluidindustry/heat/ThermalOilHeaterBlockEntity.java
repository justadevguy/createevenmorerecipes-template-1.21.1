package com.more_recipes.even_more_recipes.fluidindustry.heat;

import java.util.List;

import com.more_recipes.even_more_recipes.fluidindustry.plumbing.PlumbingText;
import com.more_recipes.even_more_recipes.industry.exchanger.HeatDemander;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;
import com.simibubi.create.content.processing.recipe.HeatCondition;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

/**
 * Turns {@value #RATE} mB of Thermal Oil a tick (Compressed: {@value #COMPRESSED_RATE}; lagged: a quarter more) into Hot
 * Thermal Oil over a heated block, or Scalding Thermal Oil over a superheated one. A Heat Jacket underneath does not
 * count, or the loop would heat itself for free.
 */
public class ThermalOilHeaterBlockEntity extends LoopBlockEntity implements HeatDemander {

    public static final int RATE = 20;
    public static final int COMPRESSED_RATE = 40;
    public static final int CAPACITY = 4000;

    public final FluidTank cold;
    public final FluidTank hot;
    private final boolean compressed;

    public ThermalOilHeaterBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, boolean compressed) {
        super(type, pos, state);
        this.compressed = compressed;
        int capacity = compressed ? CAPACITY * 8 : CAPACITY;
        cold = newTank(capacity, f -> f.is(HeatLoops.THERMAL_OIL.source().get()));
        hot = newTank(capacity, f -> true);
    }

    public IFluidHandler fluidHandler() {
        return new LoopFluidHandler(cold, hot);
    }

    @Override
    protected List<FluidTank> tanks() {
        return List.of(cold, hot);
    }

    private int rate() {
        int rate = compressed ? COMPRESSED_RATE : RATE;
        return getBlockState().getValue(LoopBlock.LAGGED) ? rate + rate / 4 : rate;
    }

    private HeatLevel heatBelow() {
        BlockState below = level.getBlockState(worldPosition.below());
        return below.getBlock() instanceof HeatJacketBlock ? HeatLevel.NONE : BlazeBurnerBlock.getHeatLevelOf(below);
    }

    @Override
    public HeatCondition heatDemand() {
        return cold.isEmpty() || hot.getSpace() == 0 ? HeatCondition.NONE : HeatCondition.HEATED;
    }

    @Override
    protected void serverTick() {
        if (cold.isEmpty())
            return;
        HeatLevel heat = heatBelow();
        if (!heat.isAtLeast(HeatLevel.FADING))
            return;
        var grade = heat == HeatLevel.SEETHING ? HeatLoops.SCALDING_THERMAL_OIL : HeatLoops.HOT_THERMAL_OIL;
        int moved = hot.fill(new FluidStack(grade.source().get(), Math.min(rate(), cold.getFluidAmount())),
            IFluidHandler.FluidAction.EXECUTE);
        if (moved > 0)
            cold.drain(moved, IFluidHandler.FluidAction.EXECUTE);
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        PlumbingText.line(tooltip, getBlockState().getBlock().getName(), ChatFormatting.WHITE);
        boolean heated = level != null && heatBelow().isAtLeast(HeatLevel.FADING);
        PlumbingText.line(tooltip, Component.translatable("createevenmorerecipes.heat_loop." + (heated ? "heating" : "cold_below")),
            heated ? ChatFormatting.GOLD : ChatFormatting.GRAY);
        if (getBlockState().getValue(LoopBlock.LAGGED))
            PlumbingText.line(tooltip, Component.translatable("createevenmorerecipes.heat_loop.lagged"), ChatFormatting.GRAY);
        PlumbingText.tank(tooltip, cold);
        PlumbingText.tank(tooltip, hot);
        return true;
    }
}
