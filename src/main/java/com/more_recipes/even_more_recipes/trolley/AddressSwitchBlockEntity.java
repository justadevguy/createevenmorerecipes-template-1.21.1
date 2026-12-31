package com.more_recipes.even_more_recipes.trolley;

import java.util.List;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.content.logistics.box.PackageItem;
import com.simibubi.create.content.logistics.filter.PackageFilterItem;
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
 * Powered by redstone, every trolley leaves through {@code output}. Otherwise a trolley whose address (its own, or one
 * of its packages') matches the address of the top slot leaves through {@code output} only, every other one through the
 * other sides.
 */
public class AddressSwitchBlockEntity extends RailPartBlockEntity implements IHaveGoggleInformation {

    private FilteringBehaviour filtering;

    public AddressSwitchBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        filtering = new FilteringBehaviour(this, new CenteredSideValueBoxTransform((state, side) -> side == Direction.UP))
            .withPredicate(stack -> stack.getItem() instanceof PackageFilterItem || stack.getItem() instanceof OrderTicketItem)
            .withCallback(stack -> invalidateNetwork());
        behaviours.add(filtering);
    }

    /** The address pattern sorted out ("" = nothing). */
    public String address() {
        ItemStack filter = filtering == null ? ItemStack.EMPTY : filtering.getFilter();
        if (filter.isEmpty())
            return "";
        return filter.getItem() instanceof OrderTicketItem ? OrderTicketItem.address(filter) : PackageItem.getAddress(filter);
    }

    public boolean matches(ItemStack trolley) {
        String pattern = address();
        if (pattern.isEmpty())
            return false;
        String own = TrolleyItem.address(trolley);
        if (!own.isEmpty() && PackageItem.matchAddress(own, pattern))
            return true;
        for (ItemStack cargo : TrolleyItem.cargo(trolley))
            if (!cargo.isEmpty()) {
                String address = TrolleyItem.cargoAddress(trolley, cargo);
                if (!address.isEmpty() && PackageItem.matchAddress(address, pattern))
                    return true;
            }
        return false;
    }

    @Override
    protected int exitMask(ItemStack stack, Direction from) {
        int mask = super.exitMask(stack, from);
        BlockState state = getBlockState();
        int output = 1 << state.getValue(ExitSwitchBlock.OUTPUT).get3DDataValue();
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
        String pattern = address();
        tooltip.add(Component.literal("    ").append(getBlockState().getValue(RailPartBlock.POWERED)
            ? Component.translatable("createevenmorerecipes.trolley.switch.powered")
            : pattern.isEmpty() ? Component.translatable("createevenmorerecipes.trolley.switch.straight")
            : Component.translatable("createevenmorerecipes.logistics2.tube.address", pattern)).withStyle(ChatFormatting.AQUA));
        return true;
    }
}
