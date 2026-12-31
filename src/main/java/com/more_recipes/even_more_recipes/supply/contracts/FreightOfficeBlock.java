package com.more_recipes.even_more_recipes.supply.contracts;

import com.mojang.serialization.MapCodec;
import com.simibubi.create.content.equipment.wrench.IWrenchable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.BlockHitResult;

/** Opens the contract offers and the voucher exchange; a clipboard used on it drops that contract. */
public class FreightOfficeBlock extends HorizontalDirectionalBlock implements IWrenchable {

    public static final MapCodec<FreightOfficeBlock> CODEC = simpleCodec(props -> new FreightOfficeBlock(props, 0));
    /** 0 plain, 1 Steel, 2 Titanium: two more offers, one more contract and 15 percent more vouchers per step. */
    public final int tier;

    public FreightOfficeBlock(Properties properties, int tier) {
        super(properties);
        this.tier = tier;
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
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hit) {
        ContractRef ref = stack.getItem() instanceof ContractClipboardItem ? ContractClipboardItem.ref(stack) : null;
        if (ref == null)
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (!level.isClientSide) {
            boolean mine = ref.owner().equals(player.getUUID());
            if (mine || ref.closed()) {
                if (mine)
                    ContractLedger.get(level.getServer()).drop(player.getUUID(), ref.instance());
                stack.shrink(1);
                player.displayClientMessage(Component.translatable("createevenmorerecipes.contract.dropped"), true);
            } else
                player.displayClientMessage(Component.translatable("createevenmorerecipes.contract.not_yours"), true);
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
                                               BlockHitResult hit) {
        if (player instanceof ServerPlayer server)
            ContractPackets.open(server, pos);
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
