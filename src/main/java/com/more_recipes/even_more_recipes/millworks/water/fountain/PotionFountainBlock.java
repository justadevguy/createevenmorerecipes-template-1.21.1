package com.more_recipes.even_more_recipes.millworks.water.fountain;

import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** The Potion Fountain: a Bronze basin on a pedestal that sprinkles a fed potion onto everyone nearby. */
public class PotionFountainBlock extends Block implements IBE<PotionFountainBlockEntity> {

    private static final VoxelShape SHAPE = Shapes.or(Block.box(4, 0, 4, 12, 2, 12), Block.box(6, 2, 6, 10, 8, 10),
        Block.box(1, 8, 1, 15, 13, 15));

    public PotionFountainBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public Class<PotionFountainBlockEntity> getBlockEntityClass() {
        return PotionFountainBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends PotionFountainBlockEntity> getBlockEntityType() {
        return FountainWorks.POTION_FOUNTAIN.type().get();
    }
}
