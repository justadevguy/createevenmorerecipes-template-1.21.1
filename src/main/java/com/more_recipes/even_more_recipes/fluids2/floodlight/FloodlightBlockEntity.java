package com.more_recipes.even_more_recipes.fluids2.floodlight;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.fluids2.Fluids2;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

/**
 * The Xenon Floodlight's tank ({@value #CAPACITY} mB, Xenon only, filled from any side) and its burn timer: while the block has a
 * redstone signal and Xenon is left it is {@code lit} and drains {@value #COST} mB every {@value #INTERVAL} ticks.
 */
public class FloodlightBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation {

    public static final int CAPACITY = 4000;
    public static final int COST = 1;
    public static final int INTERVAL = 20;

    private final FluidTank tank = new FluidTank(CAPACITY, fs -> fs.getFluid() == Fluids2.XENON.source().get()) {
        @Override
        protected void onContentsChanged() {
            setChanged();
            if (level != null && !level.isClientSide)
                refresh();
        }
    };
    private int burn;

    public FloodlightBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {}

    public @Nullable IFluidHandler fluidHandler(@Nullable Direction side) {
        return tank;
    }

    public FluidTank tank() {
        return tank;
    }

    /** Re-reads the redstone signal and the tank and lights or darkens the lamp. Server only. */
    public void refresh() {
        if (level == null || level.isClientSide)
            return;
        BlockState state = getBlockState();
        boolean lit = tank.getFluidAmount() >= COST && level.hasNeighborSignal(worldPosition);
        if (state.getValue(FloodlightBlock.LIT) != lit)
            level.setBlock(worldPosition, state.setValue(FloodlightBlock.LIT, lit), 3);
        if (!lit)
            burn = 0;
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide || !getBlockState().getValue(FloodlightBlock.LIT))
            return;
        if (++burn >= INTERVAL) {
            burn = 0;
            tank.drain(COST, IFluidHandler.FluidAction.EXECUTE);
            refresh();
        }
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(compound, registries, clientPacket);
        tank.readFromNBT(registries, compound.getCompound("Tank"));
        burn = compound.getInt("Burn");
    }

    @Override
    protected void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        compound.put("Tank", tank.writeToNBT(registries, new CompoundTag()));
        compound.putInt("Burn", burn);
        super.write(compound, registries, clientPacket);
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(Component.translatable("block.createevenmorerecipes.xenon_floodlight")));
        tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.floodlight.tank",
            tank.getFluidAmount(), CAPACITY).withStyle(ChatFormatting.GOLD)));
        return true;
    }
}
