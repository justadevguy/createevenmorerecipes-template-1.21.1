package com.more_recipes.even_more_recipes.millworks.water;

import com.simibubi.create.content.kinetics.base.HorizontalKineticBlock;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/**
 * The Pitcher Pump. FACING is the way the spout points; a shaft goes into the back (the opposite face). Right-click
 * pumps by hand (needs a water spot, see {@link PitcherPumpBlockEntity#isWaterSpot}).
 */
public class PitcherPumpBlock extends HorizontalKineticBlock implements IBE<PitcherPumpBlockEntity> {

    public PitcherPumpBlock(Properties properties) {
        super(properties);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        boolean sneaking = context.getPlayer() != null && context.getPlayer().isShiftKeyDown();
        Direction preferred = getPreferredHorizontalFacing(context);
        if (preferred != null && !sneaking)
            return defaultBlockState().setValue(HORIZONTAL_FACING, preferred.getOpposite());
        Direction look = context.getHorizontalDirection();
        return defaultBlockState().setValue(HORIZONTAL_FACING, sneaking ? look.getOpposite() : look);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hit) {
        if (!stack.is(Items.BUCKET))
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        PitcherPumpBlockEntity be = getBlockEntity(level, pos);
        if (be == null || !be.isWaterSpot())
            return ItemInteractionResult.FAIL;
        if (!level.isClientSide) {
            level.playSound(null, pos, SoundEvents.BUCKET_FILL, SoundSource.BLOCKS, 1, 1);
            player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, new ItemStack(Items.WATER_BUCKET)));
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        PitcherPumpBlockEntity be = getBlockEntity(level, pos);
        if (be == null)
            return InteractionResult.PASS;
        if (level.isClientSide)
            return InteractionResult.SUCCESS;
        be.pumpByHand();
        return InteractionResult.CONSUME;
    }

    @Override
    public boolean hasShaftTowards(LevelReader world, BlockPos pos, BlockState state, Direction face) {
        return face == state.getValue(HORIZONTAL_FACING).getOpposite();
    }

    @Override
    public Direction.Axis getRotationAxis(BlockState state) {
        return state.getValue(HORIZONTAL_FACING).getAxis();
    }

    @Override
    public Class<PitcherPumpBlockEntity> getBlockEntityClass() {
        return PitcherPumpBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends PitcherPumpBlockEntity> getBlockEntityType() {
        return WaterWorks.PITCHER_PUMP.type().get();
    }
}
