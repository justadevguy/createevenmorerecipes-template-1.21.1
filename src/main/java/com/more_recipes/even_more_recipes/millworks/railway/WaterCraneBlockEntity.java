package com.more_recipes.even_more_recipes.millworks.railway;

import java.util.List;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.content.trains.entity.CarriageContraptionEntity;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

/**
 * A 4000 mB tank (any fluid) fed from pipes into the bottom part. Every {@link #INTERVAL} ticks, with fluid inside, it looks
 * for a carriage 1 to 4 blocks out along FACING and 1 to 3 blocks below the arm; if the train is stopped it pours up to
 * {@link #PER_PULSE} mB into the carriage's mounted fluid storage and shows FILLING on the arm.
 */
public class WaterCraneBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation {

    public static final int CAPACITY = 4000;
    public static final int PER_PULSE = 500;
    public static final int INTERVAL = 10;

    public final FluidTank tank = new FluidTank(CAPACITY) {
        @Override
        protected void onContentsChanged() {
            setChanged();
        }
    };

    public WaterCraneBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {}

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide || level.getGameTime() % INTERVAL != 0)
            return;
        setFilling(!tank.isEmpty() && pour());
    }

    private boolean pour() {
        Direction facing = getBlockState().getValue(HorizontalDirectionalBlock.FACING);
        BlockPos top = worldPosition.above(2);
        AABB box = AABB.encapsulatingFullBlocks(top.relative(facing, 1).below(3), top.relative(facing, 4).below(1));
        box = facing.getAxis() == Direction.Axis.X ? box.inflate(0, 0, 1) : box.inflate(1, 0, 0);
        for (CarriageContraptionEntity carriage : RailUtil.carriages(level, box)) {
            if (!RailUtil.isStopped(RailUtil.train(carriage)))
                continue;
            IFluidHandler target;
            try {
                target = carriage.getContraption().getStorage().getFluids();
            } catch (IllegalStateException e) {
                continue; // storage not set up yet
            }
            FluidStack offer = tank.drain(PER_PULSE, IFluidHandler.FluidAction.SIMULATE);
            int accepted = offer.isEmpty() ? 0 : target.fill(offer, IFluidHandler.FluidAction.SIMULATE);
            if (accepted <= 0)
                continue;
            FluidStack moved = tank.drain(accepted, IFluidHandler.FluidAction.EXECUTE);
            target.fill(moved, IFluidHandler.FluidAction.EXECUTE);
            level.playSound(null, top, SoundEvents.BUCKET_EMPTY, SoundSource.BLOCKS, 0.4f, 0.8f);
            return true;
        }
        return false;
    }

    private void setFilling(boolean filling) {
        BlockPos top = worldPosition.above(2);
        BlockState state = level.getBlockState(top);
        if (state.is(getBlockState().getBlock()) && state.getValue(WaterCraneBlock.FILLING) != filling)
            level.setBlock(top, state.setValue(WaterCraneBlock.FILLING, filling), Block.UPDATE_CLIENTS);
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        return containedFluidTooltip(tooltip, isPlayerSneaking, tank);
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
