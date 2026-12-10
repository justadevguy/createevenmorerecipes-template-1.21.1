package com.more_recipes.even_more_recipes.fluids.utility;

import java.util.List;

import com.more_recipes.even_more_recipes.fluids.ExpansionFluid;
import com.more_recipes.even_more_recipes.fluids.ExpansionFluids;
import com.more_recipes.even_more_recipes.fluids.utility.DischargeLampBlock.GasKind;
import com.more_recipes.even_more_recipes.millworks.gas.GasTank;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

/**
 * Tank of the Multi-Gas Discharge Lamp ({@value #CAPACITY} mB, fill-only, burns {@value #GAS_PER_BURN} mB every
 * {@value #INTERVAL} ticks while lit).
 */
public class DischargeLampBlockEntity extends BlockEntity implements IHaveGoggleInformation {

    public static final int CAPACITY = 200;
    public static final int INTERVAL = 600;
    public static final int GAS_PER_BURN = 1;

    private final FluidTank tank;
    private final IFluidHandler handler;
    private final int offset;

    public DischargeLampBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        tank = new FluidTank(CAPACITY, stack -> kindOf(stack) != GasKind.NONE) {
            @Override
            protected void onContentsChanged() {
                setChanged();
                if (level != null && !level.isClientSide)
                    refresh();
            }
        };
        handler = new GasTank.FillOnly(tank);
        offset = Math.floorMod(pos.hashCode(), INTERVAL);
    }

    public static GasKind kindOf(FluidStack stack) {
        if (stack.isEmpty())
            return GasKind.NONE;
        Fluid f = stack.getFluid();
        if (matches(f, ExpansionFluids.ARGON))
            return GasKind.ARGON;
        if (matches(f, ExpansionFluids.NITROGEN))
            return GasKind.NITROGEN;
        if (matches(f, ExpansionFluids.CHLORINE))
            return GasKind.CHLORINE;
        if (matches(f, ExpansionFluids.AMMONIA))
            return GasKind.AMMONIA;
        if (matches(f, ExpansionFluids.LPG))
            return GasKind.LPG;
        return GasKind.NONE;
    }

    private static boolean matches(Fluid f, ExpansionFluid ef) {
        return f == ef.source().get() || f == ef.flowing().get();
    }

    public IFluidHandler fluidHandler() {
        return handler;
    }

    public void serverTick() {
        if (level == null)
            return;
        BlockState state = getBlockState();
        if (state.getValue(DischargeLampBlock.LIT) && level.getGameTime() % INTERVAL == offset)
            tank.drain(GAS_PER_BURN, IFluidHandler.FluidAction.EXECUTE);
    }

    public void refresh() {
        if (level == null || level.isClientSide)
            return;
        BlockState state = getBlockState();
        GasKind kind = tank.isEmpty() ? GasKind.NONE : kindOf(tank.getFluid());
        boolean lit = kind != GasKind.NONE && !level.hasNeighborSignal(worldPosition);
        if (lit != state.getValue(DischargeLampBlock.LIT) || kind != state.getValue(DischargeLampBlock.GAS))
            level.setBlock(worldPosition, state.setValue(DischargeLampBlock.LIT, lit).setValue(DischargeLampBlock.GAS, kind), Block.UPDATE_ALL);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("Tank", tank.writeToNBT(registries, new CompoundTag()));
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        tank.readFromNBT(registries, tag.getCompound("Tank"));
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(getBlockState().getBlock().getName()));
        tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.millworks.gas.tank",
            tank.getFluidAmount(), CAPACITY).withStyle(ChatFormatting.GOLD)));
        if (!tank.isEmpty())
            tooltip.add(Component.literal("    ").append(tank.getFluid().getHoverName().copy().withStyle(ChatFormatting.GRAY)));
        return true;
    }
}
