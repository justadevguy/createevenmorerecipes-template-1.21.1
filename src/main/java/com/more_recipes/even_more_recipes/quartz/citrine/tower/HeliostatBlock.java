package com.more_recipes.even_more_recipes.quartz.citrine.tower;

import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** The Heliostat: a mirror on a post. The block entity links it to a Solar Receiver; the renderer turns the mirror. */
public class HeliostatBlock extends Block implements IBE<HeliostatBlockEntity> {

    private static final VoxelShape SHAPE = Block.box(2, 0, 2, 14, 13, 14);

    public HeliostatBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public Class<HeliostatBlockEntity> getBlockEntityClass() {
        return HeliostatBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends HeliostatBlockEntity> getBlockEntityType() {
        return SolarTower.HELIOSTAT_BE.get();
    }
}
