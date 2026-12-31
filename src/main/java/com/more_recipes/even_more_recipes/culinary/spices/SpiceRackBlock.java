package com.more_recipes.even_more_recipes.culinary.spices;

import com.more_recipes.even_more_recipes.util.HorizontalFacingBlock;
import org.jetbrains.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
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
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;

/**
 * The Spice Rack: a wall shelf of jars that stores spices (nine slots, spices only). A right click with spices in hand puts
 * them in; an empty hand lists the contents; sneaking with an empty hand takes the last stack out. Hoppers, pipes and Create
 * belts can fill and empty it like any inventory. It faces away from the wall it hangs on.
 */
public class SpiceRackBlock extends HorizontalFacingBlock implements EntityBlock {


    private static final VoxelShape NORTH = Block.box(0, 2, 11, 16, 14, 16);
    private static final VoxelShape SOUTH = Block.box(0, 2, 0, 16, 14, 5);
    private static final VoxelShape EAST = Block.box(0, 2, 0, 5, 14, 16);
    private static final VoxelShape WEST = Block.box(11, 2, 0, 16, 14, 16);

    public SpiceRackBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return switch (state.getValue(FACING)) {
            case SOUTH -> SOUTH;
            case EAST -> EAST;
            case WEST -> WEST;
            default -> NORTH;
        };
    }

    @Override
    @Nullable
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new SpiceRackBlockEntity(Spices.SPICE_RACK_BE.get(), pos, state);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hit) {
        if (!stack.is(Spices.SPICES) || !(level.getBlockEntity(pos) instanceof SpiceRackBlockEntity be))
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (!level.isClientSide) {
            ItemStack left = ItemHandlerHelper.insertItem(be.handler(), stack.copy(), false);
            if (left.getCount() != stack.getCount() && !player.getAbilities().instabuild)
                stack.setCount(left.getCount());
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level.isClientSide)
            return InteractionResult.SUCCESS;
        if (!(level.getBlockEntity(pos) instanceof SpiceRackBlockEntity be))
            return InteractionResult.PASS;
        IItemHandler inv = be.handler();
        if (player.isShiftKeyDown()) {
            for (int slot = inv.getSlots() - 1; slot >= 0; slot--) {
                ItemStack out = inv.extractItem(slot, inv.getStackInSlot(slot).getCount(), false);
                if (!out.isEmpty()) {
                    ItemHandlerHelper.giveItemToPlayer(player, out);
                    break;
                }
            }
            return InteractionResult.CONSUME;
        }
        net.minecraft.network.chat.MutableComponent list = Component.empty();
        boolean any = false;
        for (int slot = 0; slot < inv.getSlots(); slot++) {
            ItemStack stack = inv.getStackInSlot(slot);
            if (stack.isEmpty())
                continue;
            if (any)
                list.append(Component.literal(", "));
            list.append(Component.literal(stack.getCount() + " ")).append(stack.getHoverName());
            any = true;
        }
        player.displayClientMessage(any ? Component.translatable("createevenmorerecipes.spice_rack.contents", list)
            : Component.translatable("createevenmorerecipes.spice_rack.empty"), true);
        return InteractionResult.CONSUME;
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        if (!(level.getBlockEntity(pos) instanceof SpiceRackBlockEntity be))
            return 0;
        IItemHandler inv = be.handler();
        float fill = 0;
        for (int i = 0; i < inv.getSlots(); i++) {
            ItemStack stack = inv.getStackInSlot(i);
            if (!stack.isEmpty())
                fill += (float) stack.getCount() / Math.min(stack.getMaxStackSize(), inv.getSlotLimit(i));
        }
        fill /= inv.getSlots();
        return Mth.floor(fill * 14.0f) + (fill > 0 ? 1 : 0);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean moving) {
        if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof SpiceRackBlockEntity be) {
            IItemHandler inv = be.handler();
            for (int i = 0; i < inv.getSlots(); i++)
                Containers.dropItemStack(level, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, inv.getStackInSlot(i));
            level.updateNeighbourForOutputSignal(pos, this);
        }
        super.onRemove(state, level, pos, newState, moving);
    }
}
