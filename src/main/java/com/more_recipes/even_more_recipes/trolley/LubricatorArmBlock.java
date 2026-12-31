package com.more_recipes.even_more_recipes.trolley;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.fluids.FluidUtil;

/**
 * The Lubricator Arm: a rail part with a small oil tank (fill it with pipes or a bucket) that oils the trolleys running
 * through it, for a speed bonus over a number of blocks. Redstone turns it off.
 */
public class LubricatorArmBlock extends RailPartBlock<LubricatorArmBlockEntity> {

    private static final VoxelShape CORE = Block.box(3, 3, 3, 13, 13, 13);

    public LubricatorArmBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(POWERED, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(POWERED);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState state = defaultBlockState().setValue(POWERED, context.getLevel().hasNeighborSignal(context.getClickedPos()));
        return withConnections(state, context.getLevel(), context.getClickedPos());
    }

    @Override
    protected VoxelShape coreShape(BlockState state) {
        return CORE;
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hit) {
        if (FluidUtil.getFluidHandler(stack).isPresent() && level.getBlockEntity(pos) instanceof LubricatorArmBlockEntity arm) {
            if (level.isClientSide || FluidUtil.interactWithFluidHandler(player, hand, arm.fluidHandler()))
                return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        return super.useItemOn(stack, state, level, pos, player, hand, hit);
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    /** Comparator: how full the oil tank is. */
    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return getBlockEntityOptional(level, pos).map(LubricatorArmBlockEntity::tankSignal).orElse(0);
    }

    @Override
    public Class<LubricatorArmBlockEntity> getBlockEntityClass() {
        return LubricatorArmBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends LubricatorArmBlockEntity> getBlockEntityType() {
        return Trolleys.LUBRICATOR_BE.get();
    }
}
