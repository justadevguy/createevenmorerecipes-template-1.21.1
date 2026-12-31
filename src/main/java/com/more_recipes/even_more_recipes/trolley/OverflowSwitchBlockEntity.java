package com.more_recipes.even_more_recipes.trolley;

import java.util.List;

import com.more_recipes.even_more_recipes.millworks.pneumatic.PneumaticNetwork;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Exit rule of the Overflow Switch, decided while a route is planned (so only when a trolley launches): the main exits
 * are every connection but the marked {@code OUTPUT}; a trolley goes main while {@link PneumaticNetwork#reaches} finds a
 * station beyond one of them that would take it now (full, busy and reserved stations do not), else out of the overflow
 * exit. Powered, every trolley takes the overflow exit. A trolley that came in through the overflow exit may go anywhere else.
 */
public class OverflowSwitchBlockEntity extends RailPartBlockEntity implements IHaveGoggleInformation {

    public OverflowSwitchBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {}

    @Override
    protected int exitMask(ItemStack stack, Direction from) {
        int mask = super.exitMask(stack, from);
        BlockState state = getBlockState();
        Direction overflow = state.getValue(ExitSwitchBlock.OUTPUT);
        int overflowBit = 1 << overflow.get3DDataValue();
        int main = mask & ~overflowBit;
        if ((mask & overflowBit) == 0 || main == 0)
            return mask;
        if (state.getValue(RailPartBlock.POWERED))
            return overflowBit;
        return mainOpen(stack, main) ? main : overflowBit;
    }

    /** Whether a station beyond any of the {@code main} exits takes the stack now. */
    private boolean mainOpen(ItemStack stack, int main) {
        PneumaticNetwork network = network();
        for (Direction dir : Direction.values())
            if ((main & (1 << dir.get3DDataValue())) != 0 && network.reaches(level, worldPosition, dir, stack))
                return true;
        return false;
    }

    @Override
    protected boolean advancesRoundRobin() {
        return true;
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(getBlockState().getBlock().getName()));
        tooltip.add(Component.literal("    ").append(Component.translatable(
            getBlockState().getValue(RailPartBlock.POWERED) ? "createevenmorerecipes.trolley.overflow.forced"
                : "createevenmorerecipes.trolley.overflow.auto", getBlockState().getValue(ExitSwitchBlock.OUTPUT).getName()))
            .withStyle(ChatFormatting.AQUA));
        return true;
    }
}
