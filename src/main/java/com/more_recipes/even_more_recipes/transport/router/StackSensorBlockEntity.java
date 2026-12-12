package com.more_recipes.even_more_recipes.transport.router;

import java.util.List;

import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.CenteredSideValueBoxTransform;
import com.simibubi.create.foundation.blockEntity.behaviour.filtering.FilteringBehaviour;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.items.IItemHandler;

public class StackSensorBlockEntity extends SmartBlockEntity {

    private FilteringBehaviour filtering;
    private int cooldown;

    public StackSensorBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        filtering = new FilteringBehaviour(this, new CenteredSideValueBoxTransform((state, side) -> {
            if (!state.hasProperty(StackSensorBlock.FACING))
                return false;
            Direction facing = state.getValue(StackSensorBlock.FACING);
            return side == facing.getOpposite();
        }));
        behaviours.add(filtering);
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide || --cooldown > 0)
            return;
        cooldown = 10;
        BlockState state = getBlockState();
        Direction facing = state.getValue(StackSensorBlock.FACING);
        IItemHandler inv = level.getCapability(Capabilities.ItemHandler.BLOCK, worldPosition.relative(facing), facing.getOpposite());
        int power = 0;
        if (inv != null) {
            float stacks = 0;
            for (int slot = 0; slot < inv.getSlots(); slot++) {
                ItemStack stack = inv.getStackInSlot(slot);
                if (!stack.isEmpty() && (filtering.getFilter().isEmpty() || filtering.test(stack)))
                    stacks += (float) stack.getCount() / stack.getMaxStackSize();
            }
            power = Math.min(15, (int) stacks);
        }
        if (power != state.getValue(StackSensorBlock.POWER))
            level.setBlock(worldPosition, state.setValue(StackSensorBlock.POWER, power), Block.UPDATE_ALL);
    }
}
