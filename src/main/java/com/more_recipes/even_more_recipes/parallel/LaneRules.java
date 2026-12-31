package com.more_recipes.even_more_recipes.parallel;

import java.util.function.Function;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;

/**
 * Shared rules of a parallel machine's lane blocks (the side blocks beside a master block): where the master is, losing it,
 * breaking it together with a lane, and what middle-click picks. Each lane block keeps its own class (it extends its
 * machine's block) and holds one {@code LaneRules} built from its own {@code ROW} / {@code POSITIVE} properties and master type.
 */
public final class LaneRules {

    private final Function<BlockState, Direction.Axis> rowAxis;
    private final BooleanProperty positive;
    private final Class<? extends Block> masterType;

    public LaneRules(EnumProperty<Direction.Axis> row, BooleanProperty positive, Class<? extends Block> masterType) {
        this(state -> state.getValue(row), positive, masterType);
    }

    /** For a master whose row axis is derived from its state instead of a plain property. */
    public LaneRules(Function<BlockState, Direction.Axis> rowAxis, BooleanProperty positive, Class<? extends Block> masterType) {
        this.rowAxis = rowAxis;
        this.positive = positive;
        this.masterType = masterType;
    }

    /** The master sits one block along the row, on the side opposite the lane's {@code positive} flag. */
    public BlockPos masterPos(BlockState state, BlockPos pos) {
        return pos.relative(rowAxis.apply(state), state.getValue(positive) ? -1 : 1);
    }

    public boolean hasMaster(LevelReader level, BlockState state, BlockPos pos) {
        return masterType.isInstance(level.getBlockState(masterPos(state, pos)).getBlock());
    }

    /** True when the changed neighbour is the master's position and no longer holds a master (the lane then removes itself). */
    public boolean masterLost(BlockState state, BlockPos pos, BlockPos neighborPos, BlockState neighborState) {
        return neighborPos.equals(masterPos(state, pos)) && !masterType.isInstance(neighborState.getBlock());
    }

    /** Server side: breaking a lane takes its master with it (no drop in creative). */
    public void removeMaster(Level level, BlockPos pos, BlockState state, Player player) {
        if (!level.isClientSide && hasMaster(level, state, pos)) {
            BlockPos master = masterPos(state, pos);
            if (player.isCreative())
                level.removeBlock(master, false);
            else
                level.destroyBlock(master, true, player);
        }
    }

    /** Middle-click picks the master block. */
    public ItemStack masterStack(LevelReader level, BlockPos pos, BlockState state) {
        return new ItemStack(level.getBlockState(masterPos(state, pos)).getBlock());
    }
}
