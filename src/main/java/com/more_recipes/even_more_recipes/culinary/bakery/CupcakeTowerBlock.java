package com.more_recipes.even_more_recipes.culinary.bakery;

import org.jetbrains.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;

/**
 * The Cupcake Tower (Bakery chat 3): a three-tier stand that holds up to 12 cupcakes (one per slot, {@code #createevenmorerecipes:cupcakes}
 * only). Right click with a cupcake to add it, with an empty hand to list what is on it, sneaking with an empty hand to take one off.
 * Hoppers and pipes work like on any inventory. {@code fill} 0 to 3 only drives the model (1 to 6 cupcakes show the lower tier, 7 to 10
 * the middle one too, 11 and 12 the top). The comparator reads how full it is. Same handler pattern as the Spice Rack.
 */
public class CupcakeTowerBlock extends Block implements EntityBlock {

    public static final IntegerProperty FILL = IntegerProperty.create("fill", 0, 3);

    private static final VoxelShape SHAPE = Shapes.or(Block.box(1, 0, 1, 15, 3, 15), Block.box(6.5, 3, 6.5, 9.5, 13, 9.5),
        Block.box(3, 7, 3, 13, 9, 13), Block.box(4, 13, 4, 12, 14, 12));

    public CupcakeTowerBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FILL, 0));
    }

    /** The model step of {@code count} cupcakes. */
    public static int fillOf(int count) {
        return count == 0 ? 0 : count <= 6 ? 1 : count <= 10 ? 2 : 3;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FILL);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    @Nullable
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new CupcakeTowerBlockEntity(BakeryShowpieces.CUPCAKE_TOWER_BE.get(), pos, state);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hit) {
        if (!stack.is(BakeryShowpieces.CUPCAKES) || !(level.getBlockEntity(pos) instanceof CupcakeTowerBlockEntity be))
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (!level.isClientSide) {
            ItemStack left = ItemHandlerHelper.insertItem(be.handler(), stack.copyWithCount(1), false);
            if (left.isEmpty() && !player.getAbilities().instabuild)
                stack.shrink(1);
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level.isClientSide)
            return InteractionResult.SUCCESS;
        if (!(level.getBlockEntity(pos) instanceof CupcakeTowerBlockEntity be))
            return InteractionResult.PASS;
        IItemHandler inv = be.handler();
        if (player.isShiftKeyDown()) {
            for (int slot = inv.getSlots() - 1; slot >= 0; slot--) {
                ItemStack out = inv.extractItem(slot, 1, false);
                if (!out.isEmpty()) {
                    ItemHandlerHelper.giveItemToPlayer(player, out);
                    break;
                }
            }
            return InteractionResult.CONSUME;
        }
        MutableComponent list = Component.empty();
        boolean any = false;
        for (int slot = 0; slot < inv.getSlots(); slot++) {
            ItemStack stack = inv.getStackInSlot(slot);
            if (stack.isEmpty())
                continue;
            if (any)
                list.append(Component.literal(", "));
            list.append(stack.getHoverName());
            any = true;
        }
        player.displayClientMessage(any ? Component.translatable("createevenmorerecipes.cupcake_tower.contents", be.count(), list)
            : Component.translatable("createevenmorerecipes.cupcake_tower.empty"), true);
        return InteractionResult.CONSUME;
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        if (!(level.getBlockEntity(pos) instanceof CupcakeTowerBlockEntity be))
            return 0;
        int count = be.count();
        return count == 0 ? 0 : 1 + count * 14 / CupcakeTowerBlockEntity.SLOTS;
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean moving) {
        if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof CupcakeTowerBlockEntity be) {
            IItemHandler inv = be.handler();
            for (int i = 0; i < inv.getSlots(); i++)
                Containers.dropItemStack(level, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, inv.getStackInSlot(i));
            level.updateNeighbourForOutputSignal(pos, this);
        }
        super.onRemove(state, level, pos, newState, moving);
    }
}
