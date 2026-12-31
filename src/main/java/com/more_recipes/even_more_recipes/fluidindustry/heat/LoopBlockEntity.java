package com.more_recipes.even_more_recipes.fluidindustry.heat;

import java.util.List;
import java.util.function.Predicate;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

/** Base of the heat loop block entities: tanks that sync to the client at most twice a second. */
public abstract class LoopBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation {

    private boolean dirty;

    protected LoopBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    protected FluidTank newTank(int capacity, Predicate<FluidStack> filter) {
        return new FluidTank(capacity, filter) {
            @Override
            protected void onContentsChanged() {
                dirty = true;
                setChanged();
            }
        };
    }

    /** The tanks to save, in a fixed order. */
    protected abstract List<FluidTank> tanks();

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {}

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide)
            return;
        serverTick();
        if (dirty && level.getGameTime() % 10 == 0) {
            dirty = false;
            contentsSynced();
            sendData();
        }
    }

    protected void serverTick() {}

    /** At most twice a second, after a tank changed. */
    protected void contentsSynced() {}

    @Override
    public void invalidate() {
        super.invalidate();
        invalidateCapabilities();
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        List<FluidTank> tanks = tanks();
        for (int i = 0; i < tanks.size(); i++)
            tag.put("Tank" + i, tanks.get(i).writeToNBT(registries, new CompoundTag()));
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        List<FluidTank> tanks = tanks();
        for (int i = 0; i < tanks.size(); i++)
            tanks.get(i).readFromNBT(registries, tag.getCompound("Tank" + i));
    }
}
