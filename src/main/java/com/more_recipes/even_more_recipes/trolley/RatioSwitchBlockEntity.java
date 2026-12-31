package com.more_recipes.even_more_recipes.trolley;

import java.util.List;

import com.more_recipes.even_more_recipes.millworks.pneumatic.PneumaticNetwork;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Exit rule of the Ratio Switch: every {@code ratio}th trolley that is routed through it takes the marked exit, the others
 * the main exits (every other connection). {@link #onRouted} counts a trolley only when a route through the switch was
 * really chosen (the planner asks {@code exitMask} also for routes it throws away). When the exit that is due leads to no
 * station that would take the trolley, the other one is used, so a full side line never jams the main line. Powered: every
 * trolley takes the marked exit.
 */
public class RatioSwitchBlockEntity extends RailPartBlockEntity implements IHaveGoggleInformation {

    /** Ratios a click steps through. */
    public static final int[] RATIOS = {2, 3, 4, 5, 8, 10};

    private int ratioIndex = 1;
    private int counted;

    public RatioSwitchBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {}

    public int ratio() {
        return RATIOS[ratioIndex];
    }

    /** Steps to the next ratio; returns it. */
    int cycleRatio() {
        ratioIndex = (ratioIndex + 1) % RATIOS.length;
        counted = 0;
        setChanged();
        notifyUpdate();
        return ratio();
    }

    /** Whether the next trolley is due out of the marked exit. */
    private boolean due() {
        return (counted + 1) % ratio() == 0;
    }

    @Override
    protected int exitMask(ItemStack stack, Direction from) {
        int mask = super.exitMask(stack, from);
        BlockState state = getBlockState();
        int sideBit = 1 << state.getValue(ExitSwitchBlock.OUTPUT).get3DDataValue();
        int main = mask & ~sideBit;
        if ((mask & sideBit) == 0 || main == 0)
            return mask;
        if (state.getValue(RailPartBlock.POWERED))
            return sideBit;
        PneumaticNetwork network = network();
        Direction side = state.getValue(ExitSwitchBlock.OUTPUT);
        boolean sideOpen = network.reaches(level, worldPosition, side, stack);
        if (due())
            return sideOpen ? sideBit : main;
        for (Direction dir : Direction.values())
            if ((main & (1 << dir.get3DDataValue())) != 0 && network.reaches(level, worldPosition, dir, stack))
                return main;
        return sideOpen ? sideBit : main;
    }

    @Override
    protected boolean advancesRoundRobin() {
        return true;
    }

    @Override
    protected void onRouted() {
        counted = (counted + 1) % ratio();
        setChanged();
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(getBlockState().getBlock().getName()));
        tooltip.add(Component.literal("    ").append(Component.translatable(
            getBlockState().getValue(RailPartBlock.POWERED) ? "createevenmorerecipes.trolley.ratio.forced"
                : "createevenmorerecipes.trolley.ratio.goggles", ratio(), getBlockState().getValue(ExitSwitchBlock.OUTPUT).getName()))
            .withStyle(ChatFormatting.AQUA));
        return true;
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putInt("RatioIndex", ratioIndex);
        tag.putInt("Counted", counted);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        ratioIndex = Math.floorMod(tag.contains("RatioIndex") ? tag.getInt("RatioIndex") : 1, RATIOS.length);
        counted = Math.floorMod(tag.getInt("Counted"), ratio());
    }
}
