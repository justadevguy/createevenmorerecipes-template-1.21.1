package com.more_recipes.even_more_recipes.steelvariants;

import com.simibubi.create.content.kinetics.belt.behaviour.BeltProcessingBehaviour;
import com.simibubi.create.content.kinetics.belt.behaviour.BeltProcessingBehaviour.ProcessingResult;
import com.simibubi.create.content.kinetics.belt.behaviour.TransportedItemStackHandlerBehaviour;
import com.simibubi.create.content.kinetics.belt.behaviour.TransportedItemStackHandlerBehaviour.TransportedResult;
import com.simibubi.create.content.kinetics.belt.transport.TransportedItemStack;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;

/** Holds nothing: a magnetic stack goes straight from the belt into the neighbour, or rides on if it does not all fit. */
public class BeltPullerBlockEntity extends SmartBlockEntity {

    public BeltPullerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        behaviours.add(new BeltProcessingBehaviour(this)
            .whenItemEnters((item, handler) -> target(item) != null ? ProcessingResult.HOLD : ProcessingResult.PASS)
            .whileItemHeld(this::pull));
    }

    /** The neighbour that takes the whole stack, or null. Server only; a redstone signal pauses it. */
    private IItemHandler target(TransportedItemStack item) {
        if (level == null || level.isClientSide || !MagneticItems.is(item.stack) || level.hasNeighborSignal(worldPosition))
            return null;
        Direction facing = getBlockState().getValue(BeltPullerBlock.FACING);
        IItemHandler target = level.getCapability(Capabilities.ItemHandler.BLOCK, worldPosition.relative(facing), facing.getOpposite());
        return target != null && ItemHandlerHelper.insertItemStacked(target, item.stack.copy(), true).isEmpty() ? target : null;
    }

    private ProcessingResult pull(TransportedItemStack item, TransportedItemStackHandlerBehaviour handler) {
        IItemHandler target = target(item);
        if (target == null)
            return ProcessingResult.PASS;
        ItemHandlerHelper.insertItemStacked(target, item.stack.copy(), false);
        handler.handleProcessingOnItem(item, TransportedResult.removeItem());
        return ProcessingResult.HOLD;
    }
}
