package com.more_recipes.even_more_recipes.fluidindustry.heat;

import java.util.List;

import com.more_recipes.even_more_recipes.fluidindustry.plumbing.PlumbingText;
import com.more_recipes.even_more_recipes.industry.exchanger.HeatDemander;
import com.more_recipes.even_more_recipes.thermal.HeatDemand;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;
import com.simibubi.create.content.processing.recipe.HeatCondition;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

/**
 * While the machine above wants heat that the oil in it can give, the jacket counts as that heat and turns
 * {@value #USE} mB a tick (lagged: {@value #LAGGED_USE}) back into cold Thermal Oil.
 */
public class HeatJacketBlockEntity extends LoopBlockEntity {

    public static final int USE = 10;
    public static final int LAGGED_USE = 8;
    public static final int CAPACITY = 4000;
    private static final int CHECK_INTERVAL = 10;

    public final FluidTank hot = newTank(CAPACITY, HeatJacketBlockEntity::isHotOil);
    public final FluidTank cold = newTank(CAPACITY, f -> true);

    private HeatCondition demand = HeatCondition.NONE;
    private int checkCooldown;

    public HeatJacketBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public static boolean isHotOil(FluidStack fluid) {
        return levelOf(fluid) != HeatLevel.NONE;
    }

    /** The heat an oil gives. */
    public static HeatLevel levelOf(FluidStack fluid) {
        if (fluid.is(HeatLoops.HOT_THERMAL_OIL.source().get()))
            return HeatLevel.KINDLED;
        return fluid.is(HeatLoops.SCALDING_THERMAL_OIL.source().get()) ? HeatLevel.SEETHING : HeatLevel.NONE;
    }

    public IFluidHandler fluidHandler() {
        return new LoopFluidHandler(hot, cold);
    }

    @Override
    protected List<FluidTank> tanks() {
        return List.of(hot, cold);
    }

    private HeatCondition demandAbove() {
        BlockEntity above = level.getBlockEntity(worldPosition.above());
        // A heater on a jacket would only reheat the oil the jacket uses.
        if (above instanceof ThermalOilHeaterBlockEntity)
            return HeatCondition.NONE;
        return above instanceof HeatDemander machine ? machine.heatDemand()
            : HeatDemand.required(level, worldPosition);
    }

    @Override
    protected void serverTick() {
        HeatLevel heat = levelOf(hot.getFluid());
        if (heat != HeatLevel.NONE && checkCooldown-- <= 0) {
            checkCooldown = CHECK_INTERVAL - 1;
            demand = demandAbove();
        }
        boolean heating = heat != HeatLevel.NONE && demand != HeatCondition.NONE && HeatDemand.satisfied(demand, heat)
            && cold.getSpace() > 0;
        BlockState state = getBlockState();
        HeatLevel shown = heating ? heat : HeatLevel.NONE;
        if (state.getValue(BlazeBurnerBlock.HEAT_LEVEL) != shown)
            level.setBlock(worldPosition, state.setValue(BlazeBurnerBlock.HEAT_LEVEL, shown), 3);
        if (!heating)
            return;
        int use = state.getValue(LoopBlock.LAGGED) ? LAGGED_USE : USE;
        int moved = cold.fill(new FluidStack(HeatLoops.THERMAL_OIL.source().get(), Math.min(use, hot.getFluidAmount())),
            IFluidHandler.FluidAction.EXECUTE);
        hot.drain(moved, IFluidHandler.FluidAction.EXECUTE);
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        PlumbingText.line(tooltip, getBlockState().getBlock().getName(), ChatFormatting.WHITE);
        boolean heating = getBlockState().getValue(BlazeBurnerBlock.HEAT_LEVEL) != HeatLevel.NONE;
        PlumbingText.line(tooltip, Component.translatable("createevenmorerecipes.heat_loop." + (heating ? "giving" : "idle")),
            heating ? ChatFormatting.GOLD : ChatFormatting.GRAY);
        if (getBlockState().getValue(LoopBlock.LAGGED))
            PlumbingText.line(tooltip, Component.translatable("createevenmorerecipes.heat_loop.lagged"), ChatFormatting.GRAY);
        PlumbingText.tank(tooltip, hot);
        PlumbingText.tank(tooltip, cold);
        return true;
    }
}
