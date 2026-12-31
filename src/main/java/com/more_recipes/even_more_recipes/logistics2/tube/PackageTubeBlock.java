package com.more_recipes.even_more_recipes.logistics2.tube;

import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.VoxelShape;

/** A Package Tube (Bronze, Steel, Titanium or Cargo; see {@link TubeTier}). */
public class PackageTubeBlock extends PackagePartBlock<PackageTubeBlockEntity> {

    private static final VoxelShape CORE = Block.box(4, 4, 4, 12, 12, 12);

    public final TubeTier tier;

    public PackageTubeBlock(Properties properties, TubeTier tier) {
        super(properties);
        this.tier = tier;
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
    public Class<PackageTubeBlockEntity> getBlockEntityClass() {
        return PackageTubeBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends PackageTubeBlockEntity> getBlockEntityType() {
        return PackageTubes.TUBE_BE.get();
    }
}
