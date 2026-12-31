package com.more_recipes.even_more_recipes.pyro.upgrades;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** A plain Pyro decoration block; the shapes mirror the models of {@code tools/pyro/gen_pyro_chat10.py}. */
public class DecorBlock extends Block {

    public enum Shape {
        CUBE(Shapes.block()),
        GRATE(Block.box(0, 0, 0, 16, 3, 16)),
        ANDIRONS(Block.box(1, 0, 3, 15, 10, 13)),
        PIPE(Block.box(4, 0, 4, 12, 16, 12)),
        HEARTH(Block.box(0, 0, 0, 16, 6, 16));

        private final VoxelShape shape;

        Shape(VoxelShape shape) {
            this.shape = shape;
        }
    }

    private final Shape shape;

    public DecorBlock(Properties properties, Shape shape) {
        super(properties);
        this.shape = shape;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return shape.shape;
    }
}
