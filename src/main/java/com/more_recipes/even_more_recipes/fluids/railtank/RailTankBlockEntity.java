package com.more_recipes.even_more_recipes.fluids.railtank;

import java.util.List;

import com.more_recipes.even_more_recipes.canister.Canisters;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.SimpleFluidContent;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

/**
 * A Rail Tank's tank: one fluid, capacity from the block (64,000 mB, Compressed 512,000 mB). The fluid travels on the item as
 * the Canisters' {@code fluid_content} data component (the loot table copies it from the block entity), so a broken tank keeps
 * its fluid and a placed one gets it back.
 */
public class RailTankBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation {

    /** Ticks between updates sent to the client while the fluid changes. */
    private static final int SYNC_INTERVAL = 5;

    private final int capacity;
    private final FluidTank tank;
    private int lastSignal;
    private boolean syncDirty;

    public RailTankBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        capacity = state.getBlock() instanceof RailTankBlock block ? block.capacity() : RailTanks.CAPACITY;
        tank = new FluidTank(capacity) {
            @Override
            protected void onContentsChanged() {
                onFluidChanged();
            }
        };
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {}

    public FluidTank tank() {
        return tank;
    }

    public int capacity() {
        return capacity;
    }

    /** Comparator output: fill level, 0 to 15. */
    public int signal() {
        return tank.isEmpty() ? 0 : Mth.clamp(Mth.lerpDiscrete(tank.getFluidAmount() / (float) capacity, 0, 15), 1, 15);
    }

    /** Call after setting the fluid directly (FluidTank.setFluid does not notify). */
    public void onFluidChanged() {
        setChanged();
        if (level == null || level.isClientSide)
            return;
        syncDirty = true;
        int signal = signal();
        if (signal != lastSignal) {
            lastSignal = signal;
            level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (syncDirty && level != null && !level.isClientSide && level.getGameTime() % SYNC_INTERVAL == 0) {
            syncDirty = false;
            sendData();
        }
    }

    @Override
    protected void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(compound, registries, clientPacket);
        compound.put("Tank", tank.writeToNBT(registries, new CompoundTag()));
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(compound, registries, clientPacket);
        tank.readFromNBT(registries, compound.getCompound("Tank"));
        lastSignal = signal();
    }

    @Override
    protected void collectImplicitComponents(DataComponentMap.Builder components) {
        super.collectImplicitComponents(components);
        if (!tank.isEmpty())
            components.set(Canisters.FLUID_CONTENT.get(), SimpleFluidContent.copyOf(tank.getFluid()));
    }

    @Override
    protected void applyImplicitComponents(DataComponentInput componentInput) {
        super.applyImplicitComponents(componentInput);
        SimpleFluidContent content = componentInput.get(Canisters.FLUID_CONTENT.get());
        if (content != null)
            tank.setFluid(content.copy());
    }

    @Override
    public void removeComponentsFromTag(CompoundTag tag) {
        super.removeComponentsFromTag(tag);
        tag.remove("Tank");
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(getBlockState().getBlock().getName()));
        containedFluidTooltip(tooltip, isPlayerSneaking, tank);
        return true;
    }

    public FluidStack fluid() {
        return tank.getFluid();
    }
}
