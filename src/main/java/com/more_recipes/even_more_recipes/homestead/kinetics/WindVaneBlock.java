package com.more_recipes.even_more_recipes.homestead.kinetics;

import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Roof-mounted wind vane that outputs a comparator signal (0-15) matching local wind strength.
 */
public class WindVaneBlock extends Block implements IBE<WindVaneBlockEntity> {

    private static final VoxelShape SHAPE = Block.box(5, 0, 5, 11, 16, 11);

    public WindVaneBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        BlockEntity be = level.getBlockEntity(pos);
        return be instanceof WindVaneBlockEntity vane ? vane.getWindStrength() : 0;
    }

    @Override
    public Class<WindVaneBlockEntity> getBlockEntityClass() {
        return WindVaneBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends WindVaneBlockEntity> getBlockEntityType() {
        return HomesteadKinetics.WIND_VANE_BE.get();
    }

    @Override
    public <S extends BlockEntity> BlockEntityTicker<S> getTicker(Level level, BlockState state, BlockEntityType<S> type) {
        if (level.isClientSide) return null;
        return (lvl, p, st, be) -> {
            if (be instanceof WindVaneBlockEntity vane) vane.serverTick();
        };
    }
}
