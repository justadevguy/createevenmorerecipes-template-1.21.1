package com.more_recipes.even_more_recipes.fluids2.soulstill;

import java.util.List;

import com.more_recipes.even_more_recipes.fluids2.Fluids2;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

/** The lantern's 4000 mB Soul Oil tank; the lazy tick (every 10 s) burns 1 mB and sets the LIT state. */
public class SoulOilLanternBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation {

    public static final int CAPACITY = 4000;
    /** Ticks between two mB of oil burnt (10 s). */
    public static final int BURN_INTERVAL = 200;

    private final FluidTank tank = new FluidTank(CAPACITY, stack -> stack.getFluid() == Fluids2.SOUL_OIL.source().get()) {
        @Override
        protected void onContentsChanged() {
            setChanged();
        }
    };

    public SoulOilLanternBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        setLazyTickRate(BURN_INTERVAL);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {}

    public IFluidHandler fluidHandler() {
        return tank;
    }

    @Override
    public void lazyTick() {
        super.lazyTick();
        if (level == null || level.isClientSide)
            return;
        if (!tank.isEmpty())
            tank.drain(1, IFluidHandler.FluidAction.EXECUTE);
        refreshLit();
    }

    /** Sets LIT to whether any oil is left. */
    public void refreshLit() {
        if (level == null || level.isClientSide)
            return;
        boolean lit = !tank.isEmpty();
        BlockState state = getBlockState();
        if (state.getValue(SoulOilLanternBlock.LIT) != lit)
            level.setBlock(worldPosition, state.setValue(SoulOilLanternBlock.LIT, lit), 3);
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(getBlockState().getBlock().getName()));
        containedFluidTooltip(tooltip, isPlayerSneaking, tank);
        return true;
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.put("Tank", tank.writeToNBT(registries, new CompoundTag()));
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        tank.readFromNBT(registries, tag.getCompound("Tank"));
    }
}
