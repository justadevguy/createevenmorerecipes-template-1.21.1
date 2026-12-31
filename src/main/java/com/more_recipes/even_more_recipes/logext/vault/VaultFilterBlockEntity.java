package com.more_recipes.even_more_recipes.logext.vault;

import java.util.List;

import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.ValueBoxTransform;
import com.simibubi.create.foundation.blockEntity.behaviour.filtering.FilteringBehaviour;
import com.more_recipes.even_more_recipes.logext.LogExtBlock;

import net.createmod.catnip.math.VecHelper;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * Vault Filter: a ghost filter slot on the plate. The vault then only takes in what the filter lets through (Create's item,
 * list and attribute filters all work). An empty filter takes everything; several Filters on one vault add up (an item has
 * to pass any of them). It only guards what goes in: items already inside stay.
 */
public class VaultFilterBlockEntity extends VaultExtBlockEntity {

    /** The value box sits on the plate's outer face. */
    public static class PlateSlot extends ValueBoxTransform.Sided {
        private final double y;

        public PlateSlot() {
            this(8);
        }

        /** A box higher or lower on the plate (a plate with two boxes: a filter and a number). */
        public PlateSlot(double y) {
            this.y = y;
        }

        @Override
        protected Vec3 getSouthLocation() {
            return VecHelper.voxelSpace(8, y, 2.5);
        }

        @Override
        protected boolean isSideActive(BlockState state, Direction direction) {
            return state.hasProperty(LogExtBlock.FACING) && direction == state.getValue(LogExtBlock.FACING).getOpposite();
        }
    }

    private FilteringBehaviour filtering;

    public VaultFilterBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        filtering = new FilteringBehaviour(this, new PlateSlot());
        filtering.withCallback(filter -> onStateChanged());
        behaviours.add(filtering);
    }

    public ItemStack filter() {
        return filtering == null ? ItemStack.EMPTY : filtering.getFilter();
    }

    @Override
    public boolean isFilter() {
        return true;
    }

    @Override
    public boolean filterAccepts(ItemStack stack) {
        return filtering == null || filtering.test(stack);
    }

    @Override
    public List<MutableComponent> readout() {
        ItemStack filter = filter();
        return List.of(filter.isEmpty() ? Component.translatable(KEY + "filter.any")
            : Component.translatable(KEY + "filter.item", filter.getHoverName()));
    }

    @Override
    protected void addDetails(List<Component> tooltip) {
        ItemStack filter = filter();
        tooltip.add(line(filter.isEmpty() ? Component.translatable(KEY + "filter.any")
            : Component.translatable(KEY + "filter.item", filter.getHoverName()), ChatFormatting.GREEN));
    }
}
