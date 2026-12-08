package com.more_recipes.even_more_recipes.fluids.cylinder;

import java.util.List;

import com.more_recipes.even_more_recipes.canister.Canisters;
import com.more_recipes.even_more_recipes.fluids.mechanics.FluidHazards;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.SimpleFluidContent;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

/**
 * A placed Gas Cylinder's tank: gases only, capacity from the block. The gas travels on the item as the Canisters'
 * {@code fluid_content} component (the loot table copies it), like the Rail Tank.
 */
public class GasCylinderBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation {

    private static final int SYNC_INTERVAL = 5;

    private final FluidTank tank;
    private boolean syncDirty;

    public GasCylinderBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        int capacity = state.getBlock() instanceof GasCylinderBlock block ? block.capacity() : GasCylinders.CAPACITY;
        tank = new FluidTank(capacity, FluidHazards::isGas) {
            @Override
            protected void onContentsChanged() {
                setChanged();
                syncDirty = true;
            }
        };
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {}

    public FluidTank tank() {
        return tank;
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
