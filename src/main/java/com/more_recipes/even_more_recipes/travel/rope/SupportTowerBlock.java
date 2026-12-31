package com.more_recipes.even_more_recipes.travel.rope;

import com.mojang.serialization.MapCodec;
import com.more_recipes.even_more_recipes.travel.zip.CableAnchorBlock;
import com.more_recipes.even_more_recipes.travel.zip.CableAnchorBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** The mast head that carries a ropeway cable. Click it with an empty hand to board. */
public class SupportTowerBlock extends CableAnchorBlock {

    public static final MapCodec<SupportTowerBlock> TOWER_CODEC = simpleCodec(SupportTowerBlock::new);

    public SupportTowerBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends DirectionalBlock> codec() {
        return TOWER_CODEC;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, Direction.UP);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return Block.box(3, 0, 3, 13, 11, 13);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!player.isShiftKeyDown() && level.getBlockEntity(pos) instanceof SupportTowerBlockEntity tower
                && tower.drive() != null) {
            if (!level.isClientSide)
                tower.drive().requestBoarding(player, pos);
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        return super.useWithoutItem(state, level, pos, player, hit);
    }

    @Override
    public BlockEntityType<? extends CableAnchorBlockEntity> getBlockEntityType() {
        return Ropeways.TOWER_BE.get();
    }
}
