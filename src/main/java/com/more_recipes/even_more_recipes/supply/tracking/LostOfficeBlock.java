package com.more_recipes.even_more_recipes.supply.tracking;

import com.mojang.serialization.MapCodec;
import com.more_recipes.even_more_recipes.supply.SupplyChain;
import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.foundation.block.IBE;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.items.ItemHandlerHelper;

/** Lost Package Office: gathers packages left lying nearby; right-click empty-handed takes one out. */
public class LostOfficeBlock extends HorizontalDirectionalBlock implements IBE<LostOfficeBlockEntity>, IWrenchable {

    public static final MapCodec<LostOfficeBlock> CODEC = simpleCodec(LostOfficeBlock::new);

    public LostOfficeBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder.add(FACING));
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
                                               BlockHitResult hit) {
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof LostOfficeBlockEntity office)
            ItemHandlerHelper.giveItemToPlayer(player, office.takeOne());
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof LostOfficeBlockEntity office ? office.signal() : 0;
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean moving) {
        IBE.onRemove(state, level, pos, newState);
    }

    @Override
    public Class<LostOfficeBlockEntity> getBlockEntityClass() {
        return LostOfficeBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends LostOfficeBlockEntity> getBlockEntityType() {
        return SupplyChain.LOST_OFFICE_BE.get();
    }
}
