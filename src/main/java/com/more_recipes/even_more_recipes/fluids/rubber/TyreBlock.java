package com.more_recipes.even_more_recipes.fluids.rubber;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** A placeable tyre wheel (axis = its axle); a fall onto it hurts half as much. Builds wheels on contraptions. */
public class TyreBlock extends RotatedPillarBlock {

    private final VoxelShape x, y, z;

    public TyreBlock(Properties properties, int radius, int width) {
        super(properties);
        double lo = 8 - radius, hi = 8 + radius, a = 8 - width / 2.0, b = 8 + width / 2.0;
        x = Block.box(a, lo, lo, b, hi, hi);
        y = Block.box(lo, a, lo, hi, b, hi);
        z = Block.box(lo, lo, a, hi, hi, b);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        Direction.Axis axis = state.getValue(AXIS);
        return axis == Direction.Axis.X ? x : axis == Direction.Axis.Y ? y : z;
    }

    @Override
    public void fallOn(Level level, BlockState state, BlockPos pos, Entity entity, float fallDistance) {
        entity.causeFallDamage(fallDistance, 0.5f, level.damageSources().fall());
    }
}
