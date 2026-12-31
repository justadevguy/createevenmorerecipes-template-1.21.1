package com.more_recipes.even_more_recipes.frontier2.wood;

import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.fluids.FluidUtil;

/** A 14x16x14 oak barrel with a 4000 mB tank reachable from every side. Buckets and any fluid item work by hand. */
public class WoodenBarrelBlock extends Block implements IBE<WoodenBarrelBlockEntity> {

    private static final VoxelShape SHAPE = Block.box(1, 0, 1, 15, 16, 15);

    public WoodenBarrelBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hit) {
        if (stack.isEmpty())
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (FluidUtil.interactWithFluidHandler(player, hand, level, pos, hit.getDirection()))
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return getBlockEntityOptional(level, pos).map(WoodenBarrelBlockEntity::signal).orElse(0);
    }

    @Override
    public Class<WoodenBarrelBlockEntity> getBlockEntityClass() {
        return WoodenBarrelBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends WoodenBarrelBlockEntity> getBlockEntityType() {
        return Woodworks.WOODEN_BARREL_BE.get();
    }
}
