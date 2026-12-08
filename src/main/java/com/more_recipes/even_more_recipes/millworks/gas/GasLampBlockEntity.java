package com.more_recipes.even_more_recipes.millworks.gas;

import java.util.List;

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
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

/**
 * The tank of a Gas Lamp or of the bottom block of a Gas Street Light. Every {@link #interval()} ticks a burning (or
 * leaking) lamp uses {@value #GAS_PER_BURN} mB. {@link #refresh()} sets the blockstate at once on a fill, a neighbour change
 * (redstone) or after a burn, so a lamp never waits for its timer.
 */
public class GasLampBlockEntity extends BlockEntity implements IHaveGoggleInformation {

    /** Tank size in mB (the info page quotes it). */
    public static final int CAPACITY = 250;
    /** A Gas Lamp burns 1 mB every {@value} ticks; the Street Light every {@value #STREET_INTERVAL}. */
    public static final int LAMP_INTERVAL = 40;
    public static final int STREET_INTERVAL = 20;
    public static final int GAS_PER_BURN = 1;

    private final GasTank tank = new GasTank(CAPACITY, this::onTankChanged);
    private final IFluidHandler handler = new GasTank.FillOnly(tank);
    private final int offset;

    public GasLampBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        offset = Math.floorMod(pos.hashCode(), 20);
    }

    public IFluidHandler fluidHandler() {
        return handler;
    }

    public int interval() {
        return getBlockState().getBlock() instanceof GasStreetLightBlock ? STREET_INTERVAL : LAMP_INTERVAL;
    }

    private void onTankChanged() {
        setChanged();
        if (level != null && !level.isClientSide)
            refresh();
    }

    public void serverTick() {
        if (level == null)
            return;
        BlockState state = getBlockState();
        boolean active = isLit(state) || isLeaking(state);
        if (active && level.getGameTime() % interval() == offset % interval())
            tank.drain(GAS_PER_BURN, IFluidHandler.FluidAction.EXECUTE);
    }

    private static boolean isLit(BlockState state) {
        return state.hasProperty(GasLampBlock.LIT) && state.getValue(GasLampBlock.LIT);
    }

    private static boolean isLeaking(BlockState state) {
        return state.hasProperty(GasLampBlock.LEAKING) && state.getValue(GasLampBlock.LEAKING);
    }

    /** Recomputes lit / leaking from the gas, the water and the redstone. */
    public void refresh() {
        if (level == null || level.isClientSide)
            return;
        BlockState state = getBlockState();
        boolean gas = !tank.isEmpty();
        if (state.getBlock() instanceof GasStreetLightBlock) {
            GasStreetLightBlock.setLit(level, worldPosition, state, gas && !GasStreetLightBlock.isPowered(level, worldPosition));
        } else if (state.getBlock() instanceof GasLampBlock) {
            boolean leaking = gas && state.getValue(GasLampBlock.WATERLOGGED);
            boolean lit = gas && !leaking && !level.hasNeighborSignal(worldPosition);
            if (lit != state.getValue(GasLampBlock.LIT) || leaking != state.getValue(GasLampBlock.LEAKING))
                level.setBlock(worldPosition, state.setValue(GasLampBlock.LIT, lit).setValue(GasLampBlock.LEAKING, leaking),
                    Block.UPDATE_ALL);
        }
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
        String name = getBlockState().getBlock() instanceof GasStreetLightBlock ? "gas_street_light" : "gas_lamp";
        tooltip.add(Component.literal("    ").append(Component.translatable("block.createevenmorerecipes." + name)));
        tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.millworks.gas.tank",
            tank.getFluidAmount(), CAPACITY).withStyle(ChatFormatting.GOLD)));
        if (!tank.isEmpty())
            tooltip.add(Component.literal("    ").append(tank.getFluid().getHoverName().copy().withStyle(ChatFormatting.GRAY)));
        return true;
    }
}
