package com.more_recipes.even_more_recipes.steelvariants;

import java.util.function.Supplier;

import com.mojang.serialization.MapCodec;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.items.ItemHandlerHelper;

/** The Ember Oven and Heat Recovery Grate: a brick in by hand or automation, the finished brick out. */
public class HeatBrickBlock extends Block implements IBE<HeatBrickBlockEntity> {

    public static final BooleanProperty LIT = BlockStateProperties.LIT;

    private final Supplier<BlockEntityType<HeatBrickBlockEntity>> type;

    public HeatBrickBlock(Properties properties, Supplier<BlockEntityType<HeatBrickBlockEntity>> type) {
        super(properties);
        this.type = type;
        registerDefaultState(defaultBlockState().setValue(LIT, false));
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return simpleCodec(p -> new HeatBrickBlock(p, type));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder.add(LIT));
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof HeatBrickBlockEntity be) || !be.accepts(stack))
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (!level.isClientSide) {
            ItemStack left = ItemHandlerHelper.insertItem(be.itemHandler(), stack.copy(), false);
            if (!player.isCreative())
                stack.shrink(stack.getCount() - left.getCount());
        }
        return ItemInteractionResult.SUCCESS;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
                                               BlockHitResult hit) {
        if (!player.getMainHandItem().isEmpty())
            return InteractionResult.PASS;
        if (!level.isClientSide)
            withBlockEntityDo(level, pos, be -> {
                ItemStack taken = be.takeByHand();
                if (!taken.isEmpty())
                    player.getInventory().placeItemBackInInventory(taken);
            });
        return InteractionResult.SUCCESS;
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean moving) {
        IBE.onRemove(state, level, pos, newState);
    }

    @Override
    public Class<HeatBrickBlockEntity> getBlockEntityClass() {
        return HeatBrickBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends HeatBrickBlockEntity> getBlockEntityType() {
        return type.get();
    }
}
