package com.more_recipes.even_more_recipes.frontier2.mining;

import java.util.List;

import com.more_recipes.even_more_recipes.canister.Canisters;
import com.more_recipes.even_more_recipes.frontier2.Frontier2Fluids;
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
 * The Safety Lamp's 1000 mB tank (Lamp Oil only). While it holds oil the block is lit and burns 1 mB every
 * {@link #TICKS_PER_MB} ticks (one bucket lasts 10 minutes); nothing else runs, and the tank syncs only when it changes.
 * The oil travels on the item as the Canisters' {@code fluid_content} component, like the Wooden Barrel.
 */
public class SafetyLampBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation {

    public static final int CAPACITY = 1000;
    public static final int TICKS_PER_MB = 12;
    private static final int SYNC_INTERVAL = 5;

    private final FluidTank tank = new FluidTank(CAPACITY, SafetyLampBlockEntity::accepts) {
        @Override
        protected void onContentsChanged() {
            onFluidChanged();
        }
    };
    private int lastSignal;
    private boolean syncDirty;

    public SafetyLampBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    /** Lamp Oil, nothing else. */
    public static boolean accepts(FluidStack stack) {
        return stack.getFluid().isSame(Frontier2Fluids.LAMP_OIL.source().get());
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
        syncLit();
        int signal = signal();
        if (signal != lastSignal) {
            lastSignal = signal;
            level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
        }
    }

    /** The block is lit exactly while it holds oil (also after the oil came with the placed item). */
    private void syncLit() {
        boolean lit = !tank.isEmpty();
        BlockState state = getBlockState();
        if (state.getValue(SafetyLampBlock.LIT) != lit)
            level.setBlock(worldPosition, state.setValue(SafetyLampBlock.LIT, lit), 3);
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide)
            return;
        long time = level.getGameTime();
        if (time % TICKS_PER_MB == 0 && !tank.isEmpty())
            tank.drain(1, net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction.EXECUTE);
        if (time % SYNC_INTERVAL == 0)
            syncLit();
        if (syncDirty && time % SYNC_INTERVAL == 0) {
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
        tooltip.add(Component.literal("    ").append(Component.translatable("block.createevenmorerecipes.safety_lamp")));
        containedFluidTooltip(tooltip, isPlayerSneaking, tank);
        return true;
    }
}
