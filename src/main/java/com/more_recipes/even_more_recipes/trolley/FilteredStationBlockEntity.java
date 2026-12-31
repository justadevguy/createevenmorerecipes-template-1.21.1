package com.more_recipes.even_more_recipes.trolley;

import java.util.List;

import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.CenteredSideValueBoxTransform;
import com.simibubi.create.foundation.blockEntity.behaviour.filtering.FilteringBehaviour;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * A Filtered Station. Its filter (any Create filter, on the top face; the north face when the station points up or down)
 * decides which items move: Load mode takes only matching stacks out of the inventory, Unload mode puts only matching
 * cargo into it and sends the trolley on when nothing matching is left (the rest of the cargo stays on board). An empty
 * filter matches everything. A trolley whose cargo it does not take passes through ({@link #passThrough}).
 */
public class FilteredStationBlockEntity extends LoadingStationBlockEntity {

    private FilteringBehaviour filtering;

    public FilteredStationBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        filtering = new FilteringBehaviour(this, new CenteredSideValueBoxTransform(
            (state, side) -> side == AddressedStationBlockEntity.filterSide(state))).withCallback(stack -> invalidateNetwork());
        behaviours.add(filtering);
    }

    public boolean hasFilter() {
        return filtering != null && !filtering.getFilter().isEmpty();
    }

    @Override
    protected boolean passThrough() {
        return true;
    }

    @Override
    protected boolean cargoAllowed(ItemStack stack) {
        return filtering == null || filtering.test(stack);
    }

    @Override
    protected boolean unloadsHere(ItemStack trolley, ItemStack cargo) {
        return cargoAllowed(cargo);
    }

    /** Any trolley with matching cargo, addressed or not. */
    @Override
    protected boolean addressAccepted(ItemStack trolley) {
        return true;
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        tooltip.add(Component.literal("    ").append(hasFilter()
            ? Component.translatable("createevenmorerecipes.trolley.station.filter", filtering.getFilter().getHoverName())
            : Component.translatable("createevenmorerecipes.trolley.station.filter_none")).withStyle(ChatFormatting.DARK_GRAY));
        return true;
    }
}
