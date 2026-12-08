package com.more_recipes.even_more_recipes.millworks.pneumatic;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.VoxelShape;

/** The Pneumatic Tube: a bronze and glass pipe for items; see {@link PneumaticNetwork}. */
public class PneumaticTubeBlock extends PneumaticBlock<PneumaticTubeBlockEntity> {

    private static final VoxelShape CORE = net.minecraft.world.level.block.Block.box(5, 5, 5, 11, 11, 11);

    public PneumaticTubeBlock(Properties properties) {
        super(properties);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return withConnections(defaultBlockState(), context.getLevel(), context.getClickedPos());
    }

    @Override
    protected VoxelShape coreShape(BlockState state) {
        return CORE;
    }

    @Override
    public Class<PneumaticTubeBlockEntity> getBlockEntityClass() {
        return PneumaticTubeBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends PneumaticTubeBlockEntity> getBlockEntityType() {
        return Pneumatics.TUBE_BE.get();
    }
}
