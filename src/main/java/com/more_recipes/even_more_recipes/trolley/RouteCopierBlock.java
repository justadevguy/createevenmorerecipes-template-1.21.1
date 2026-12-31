package com.more_recipes.even_more_recipes.trolley;

import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * The Route Copier: put a Route Card with a route in as the master (click with it; the old master comes back), then click with
 * paper to get a copy (one paper each) or with a blank Route Card to write the route onto it. An empty sneaking hand takes the
 * master out. Only paper is spent, and the master is never used up. No GUI.
 */
public class RouteCopierBlock extends Block implements IBE<RouteCopierBlockEntity> {

    public static final BooleanProperty FILLED = BooleanProperty.create("filled");
    private static final VoxelShape SHAPE = Block.box(1, 0, 1, 15, 10, 15);

    public RouteCopierBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FILLED, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FILLED);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hit) {
        boolean paper = stack.is(Items.PAPER);
        boolean card = stack.getItem() instanceof RouteCardItem;
        if (!paper && !card)
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (level.isClientSide)
            return ItemInteractionResult.SUCCESS;
        RouteCopierBlockEntity copier = getBlockEntity(level, pos);
        if (copier == null)
            return ItemInteractionResult.FAIL;
        boolean routed = card && Routes.routed(stack);
        if (routed) {
            ItemStack previous = copier.swapMaster(stack.copyWithCount(1));
            if (!player.getAbilities().instabuild)
                stack.shrink(1);
            if (!previous.isEmpty())
                player.getInventory().placeItemBackInInventory(previous);
            level.playSound(null, pos, SoundEvents.BOOK_PAGE_TURN, SoundSource.BLOCKS, 0.8f, 1.0f);
            return ItemInteractionResult.SUCCESS;
        }
        ItemStack copy = copier.copy();
        if (copy.isEmpty()) {
            player.displayClientMessage(Component.translatable("createevenmorerecipes.trolley.copier.no_master"), true);
            return ItemInteractionResult.SUCCESS;
        }
        // Paper or a blank card is turned into one copy.
        if (!player.getAbilities().instabuild)
            stack.shrink(1);
        player.getInventory().placeItemBackInInventory(copy);
        level.playSound(null, pos, SoundEvents.BOOK_PAGE_TURN, SoundSource.BLOCKS, 0.8f, 1.2f);
        return ItemInteractionResult.SUCCESS;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (player.isShiftKeyDown() && player.getMainHandItem().isEmpty()) {
            RouteCopierBlockEntity copier = getBlockEntity(level, pos);
            if (copier != null && copier.hasMaster()) {
                if (!level.isClientSide)
                    player.getInventory().placeItemBackInInventory(copier.swapMaster(ItemStack.EMPTY));
                return InteractionResult.SUCCESS;
            }
        }
        if (!level.isClientSide)
            player.displayClientMessage(Component.translatable("createevenmorerecipes.trolley.copier.help"), true);
        return InteractionResult.SUCCESS;
    }

    @Override
    public Class<RouteCopierBlockEntity> getBlockEntityClass() {
        return RouteCopierBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends RouteCopierBlockEntity> getBlockEntityType() {
        return Trolleys.COPIER_BE.get();
    }
}
