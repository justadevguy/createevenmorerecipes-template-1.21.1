package com.more_recipes.even_more_recipes.steelvariants;

import com.mojang.serialization.MapCodec;
import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.foundation.block.IBE;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** The Magnetic Belt Puller: sits two blocks above a belt or depot and lifts magnetic items into the inventory it faces. */
public class BeltPullerBlock extends HorizontalDirectionalBlock implements IBE<BeltPullerBlockEntity>, IWrenchable {

    public static final MapCodec<BeltPullerBlock> CODEC = simpleCodec(BeltPullerBlock::new);
    private static final VoxelShape SHAPE = Block.box(0, 4, 0, 16, 16, 16);

    public BeltPullerBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    /** A click on the side of an inventory points the output at it. */
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction face = context.getClickedFace();
        return defaultBlockState().setValue(FACING,
            face.getAxis().isHorizontal() ? face.getOpposite() : context.getHorizontalDirection());
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public Class<BeltPullerBlockEntity> getBlockEntityClass() {
        return BeltPullerBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends BeltPullerBlockEntity> getBlockEntityType() {
        return Electrical.BELT_PULLER_BE.get();
    }
}
