package com.more_recipes.even_more_recipes.millworks.pneumatic;

import java.util.List;

import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.CenteredSideValueBoxTransform;
import com.simibubi.create.foundation.blockEntity.behaviour.filtering.FilteringBehaviour;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** A Pneumatic Tube Junction: one filter slot on the top face; the route planner reads it, the stacks pass through. */
public class PneumaticJunctionBlockEntity extends PneumaticNodeBlockEntity {

    private FilteringBehaviour filtering;

    public PneumaticJunctionBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        filtering = new FilteringBehaviour(this, new CenteredSideValueBoxTransform((state, side) -> side == Direction.UP));
        behaviours.add(filtering);
    }

    public boolean hasFilter() {
        return filtering != null && !filtering.getFilter().isEmpty();
    }

    public boolean matches(ItemStack stack) {
        return filtering != null && filtering.test(stack);
    }

    public ItemStack filter() {
        return filtering == null ? ItemStack.EMPTY : filtering.getFilter();
    }
}
