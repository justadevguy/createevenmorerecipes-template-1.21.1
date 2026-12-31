package com.more_recipes.even_more_recipes.frontier2.wood;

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
 * The Wooden Barrel's 4000 mB tank (the early game's fluid store). Wood burns and leaks: it refuses fluids hotter than
 * {@link #MAX_TEMPERATURE} K (lava, molten metals) and gases. The fluid travels on the item as the Canisters'
 * {@code fluid_content} data component (the loot table copies it from the block entity), like the Steel Drum.
 */
public class WoodenBarrelBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation {

    public static final int CAPACITY = 4000;
    /** Kelvin; water is 300, lava 1300. */
    public static final int MAX_TEMPERATURE = 450;
    private static final int SYNC_INTERVAL = 5;

    private final FluidTank tank = new FluidTank(CAPACITY, WoodenBarrelBlockEntity::accepts) {
        @Override
        protected void onContentsChanged() {
            onFluidChanged();
        }
    };
    private int lastSignal;
    private boolean syncDirty;

    public WoodenBarrelBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    /** A liquid cool enough for wood. */
    public static boolean accepts(FluidStack stack) {
        return !stack.getFluidType().isLighterThanAir() && stack.getFluidType().getTemperature(stack) <= MAX_TEMPERATURE;
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {}

    public FluidTank tank() {
        return tank;
    }

    /** Comparator output: fill level, 0 to 15. */
    public int signal() {
        return tank.isEmpty() ? 0 : Mth.clamp(Mth.lerpDiscrete(tank.getFluidAmount() / (float) CAPACITY, 0, 15), 1, 15);
    }

    private void onFluidChanged() {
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
        tooltip.add(Component.literal("    ").append(Component.translatable("block.createevenmorerecipes.wooden_barrel")));
        containedFluidTooltip(tooltip, isPlayerSneaking, tank);
        return true;
    }

    public FluidStack fluid() {
        return tank.getFluid();
    }
}
