package com.more_recipes.even_more_recipes.millworks.pneumatic;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.shapes.VoxelShape;

import com.simibubi.create.content.equipment.wrench.IWrenchable;

/**
 * The Pneumatic Tube Junction: a hub that sends the stacks matching its filter out of the {@code output} side (marked
 * with a wrench click) and the others on through its other connections.
 */
public class PneumaticJunctionBlock extends PneumaticBlock<PneumaticJunctionBlockEntity> {

    public static final DirectionProperty OUTPUT = DirectionProperty.create("output");
    private static final VoxelShape CORE = Block.box(4, 4, 4, 12, 12, 12);

    public PneumaticJunctionBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(OUTPUT, Direction.NORTH));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(OUTPUT);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return withConnections(defaultBlockState().setValue(OUTPUT, context.getHorizontalDirection().getOpposite()),
            context.getLevel(), context.getClickedPos());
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

    @Override
    public Class<PneumaticJunctionBlockEntity> getBlockEntityClass() {
        return PneumaticJunctionBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends PneumaticJunctionBlockEntity> getBlockEntityType() {
        return Pneumatics.JUNCTION_BE.get();
    }
}
