package com.more_recipes.even_more_recipes.trolley;

import com.more_recipes.even_more_recipes.millworks.pneumatic.PneumaticNodeBlockEntity;
import com.simibubi.create.content.equipment.wrench.IWrenchable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Base of the rail switches that have one marked exit (the Rail Switch, Overflow Switch and Ratio Switch): {@code OUTPUT}
 * is the side a wrench click on a face marks, {@code POWERED} follows redstone. What the marked exit means is the block
 * entity's {@code exitMask}.
 */
public abstract class ExitSwitchBlock<T extends RailPartBlockEntity> extends RailPartBlock<T> {

    public static final DirectionProperty OUTPUT = DirectionProperty.create("output");
    private static final VoxelShape CORE = Block.box(3, 3, 3, 13, 13, 13);

    protected ExitSwitchBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(OUTPUT, Direction.NORTH).setValue(POWERED, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(OUTPUT, POWERED);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState state = defaultBlockState().setValue(OUTPUT, context.getHorizontalDirection().getOpposite())
            .setValue(POWERED, context.getLevel().hasNeighborSignal(context.getClickedPos()));
        return withConnections(state, context.getLevel(), context.getClickedPos());
    }

    /** A wrench click marks the clicked face as the output. */
    @Override
    public InteractionResult onWrenched(BlockState state, UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        Direction face = context.getClickedFace();
        if (state.getValue(OUTPUT) == face)
            return InteractionResult.PASS;
        if (!level.isClientSide) {
            level.setBlockAndUpdate(pos, state.setValue(OUTPUT, face));
            withBlockEntityDo(level, pos, PneumaticNodeBlockEntity::invalidateNetwork);
            IWrenchable.playRotateSound(level, pos);
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    protected VoxelShape coreShape(BlockState state) {
        return CORE;
    }
}
