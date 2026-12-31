package com.more_recipes.even_more_recipes.logistics2.tube;

import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.shapes.VoxelShape;

/** The Tube Booster: an inline part that restarts a package's range; redstone closes it. */
public class TubeBoosterBlock extends PackagePartBlock<TubeBoosterBlockEntity> {

    private static final VoxelShape CORE = Block.box(3, 3, 3, 13, 13, 13);

    public TubeBoosterBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(POWERED, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(POWERED);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return withConnections(defaultBlockState().setValue(POWERED, context.getLevel().hasNeighborSignal(context.getClickedPos())),
            context.getLevel(), context.getClickedPos());
    }

    @Override
    protected VoxelShape coreShape(BlockState state) {
        return CORE;
    }

    @Override
    public Class<TubeBoosterBlockEntity> getBlockEntityClass() {
        return TubeBoosterBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends TubeBoosterBlockEntity> getBlockEntityType() {
        return PackageTubes.BOOSTER_BE.get();
    }
}
