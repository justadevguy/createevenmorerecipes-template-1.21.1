package com.more_recipes.even_more_recipes.trolley;

import java.util.List;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.CenteredSideValueBoxTransform;
import com.simibubi.create.foundation.blockEntity.behaviour.filtering.FilteringBehaviour;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * A Rail Switch with one filter slot on the top face. Powered by redstone, every trolley leaves through {@code output}.
 * Otherwise a trolley whose cargo holds something the filter accepts leaves through {@code output} only, and every
 * other trolley (an empty slot matches nothing) through the other sides.
 */
public class RailSwitchBlockEntity extends RailPartBlockEntity implements IHaveGoggleInformation {

    private FilteringBehaviour filtering;

    public RailSwitchBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        filtering = new FilteringBehaviour(this, new CenteredSideValueBoxTransform((state, side) -> side == Direction.UP))
            .withCallback(stack -> invalidateNetwork());
        behaviours.add(filtering);
    }

    public boolean hasFilter() {
        return filtering != null && !filtering.getFilter().isEmpty();
    }

    /** Whether any item in the trolley's cargo passes the filter. */
    public boolean matches(ItemStack trolley) {
        if (!hasFilter())
            return false;
        for (ItemStack stack : TrolleyItem.cargo(trolley))
            if (!stack.isEmpty() && filtering.test(stack))
                return true;
        return false;
    }

    @Override
    protected int exitMask(ItemStack stack, Direction from) {
        int mask = super.exitMask(stack, from);
        BlockState state = getBlockState();
        int output = 1 << state.getValue(RailSwitchBlock.OUTPUT).get3DDataValue();
        if (state.getValue(RailPartBlock.POWERED) || matches(stack))
            return mask & output;
        return mask & ~output;
    }

    @Override
    protected boolean advancesRoundRobin() {
        return true;
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(getBlockState().getBlock().getName()));
        tooltip.add(Component.literal("    ").append(Component.translatable(
            getBlockState().getValue(RailPartBlock.POWERED) ? "createevenmorerecipes.trolley.switch.powered"
                : hasFilter() ? "createevenmorerecipes.trolley.switch.filter" : "createevenmorerecipes.trolley.switch.straight"))
            .withStyle(ChatFormatting.AQUA));
        return true;
    }
}
