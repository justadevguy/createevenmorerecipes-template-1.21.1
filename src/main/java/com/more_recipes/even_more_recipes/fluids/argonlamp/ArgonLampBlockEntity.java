package com.more_recipes.even_more_recipes.fluids.argonlamp;

import java.util.List;

import com.more_recipes.even_more_recipes.fluids.ExpansionFluids;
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
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

/**
 * The tank of an Argon Lamp: {@value #CAPACITY} mB, Argon only, fill only. A lit lamp burns {@value #GAS_PER_BURN} mB every
 * {@value #INTERVAL} ticks. {@link #refresh()} sets the blockstate at once on a fill, a neighbour change (redstone) or after a burn.
 */
public class ArgonLampBlockEntity extends BlockEntity implements IHaveGoggleInformation {

    /** Tank size in mB and burn rate (the info page quotes them). */
    public static final int CAPACITY = 100;
    public static final int INTERVAL = 600;
    public static final int GAS_PER_BURN = 1;

    private final FluidTank tank;
    private final IFluidHandler handler;
    private final int offset;

    public ArgonLampBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        tank = new FluidTank(CAPACITY, ArgonLampBlockEntity::isArgon) {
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

    static boolean isArgon(FluidStack stack) {
        return stack.getFluid() == ExpansionFluids.ARGON.source().get() || stack.getFluid() == ExpansionFluids.ARGON.flowing().get();
    }

    public IFluidHandler fluidHandler() {
        return handler;
    }

    public FluidTank tank() {
        return tank;
    }

    public void serverTick() {
        if (level == null)
            return;
        BlockState state = getBlockState();
        if (state.getValue(ArgonLampBlock.LIT) && level.getGameTime() % INTERVAL == offset)
            tank.drain(GAS_PER_BURN, IFluidHandler.FluidAction.EXECUTE);
    }

    /** Recomputes lit from the Argon and the redstone. */
    public void refresh() {
        if (level == null || level.isClientSide)
            return;
        BlockState state = getBlockState();
        boolean lit = !tank.isEmpty() && !level.hasNeighborSignal(worldPosition);
        if (lit != state.getValue(ArgonLampBlock.LIT))
            level.setBlock(worldPosition, state.setValue(ArgonLampBlock.LIT, lit), Block.UPDATE_ALL);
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
        tooltip.add(Component.literal("    ").append(Component.translatable("block.createevenmorerecipes.argon_lamp")));
        tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.millworks.gas.tank",
            tank.getFluidAmount(), CAPACITY).withStyle(ChatFormatting.GOLD)));
        if (!tank.isEmpty())
            tooltip.add(Component.literal("    ").append(tank.getFluid().getHoverName().copy().withStyle(ChatFormatting.GRAY)));
        return true;
    }
}
