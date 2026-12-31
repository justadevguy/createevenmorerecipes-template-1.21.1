package com.more_recipes.even_more_recipes.culinary.parlour;

import com.more_recipes.even_more_recipes.util.HorizontalFacingBlock;
import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.culinary.pantry.Pantry;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;

/**
 * Sells food out of its owner's stock to players, never to anything else. The front shows four selections, two by two. The owner:
 * a food in hand stocks the clicked selection, sneaking with an item sets the price of one (the whole held stack), sneaking with
 * an empty hand takes the selection back, an empty hand collects the earnings. Anyone else pays with the price item in hand; an
 * empty hand shows the offer. Only the owner can break it.
 */
public class VendingMachineBlock extends HorizontalFacingBlock implements EntityBlock {

    private static final String KEY = "createevenmorerecipes.vending.";

    public VendingMachineBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH));
    }

    @Override
    @Nullable
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new VendingMachineBlockEntity(pos, state);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        if (!level.isClientSide && placer instanceof Player player && level.getBlockEntity(pos) instanceof VendingMachineBlockEntity be)
            be.setOwner(player.getUUID());
    }

    @Override
    protected float getDestroyProgress(BlockState state, Player player, BlockGetter level, BlockPos pos) {
        if (level.getBlockEntity(pos) instanceof VendingMachineBlockEntity be && !be.isOwner(player) && !player.getAbilities().instabuild)
            return 0;
        return super.getDestroyProgress(state, player, level, pos);
    }

    /** 0 top left, 1 top right, 2 bottom left, 3 bottom right as seen from the front; -1 off the front. */
    private static int selection(BlockState state, BlockPos pos, BlockHitResult hit) {
        Direction facing = state.getValue(FACING);
        if (hit.getDirection() != facing)
            return -1;
        Vec3 at = hit.getLocation().subtract(pos.getX(), pos.getY(), pos.getZ());
        double across = switch (facing) {
            case NORTH -> 1 - at.x;
            case SOUTH -> at.x;
            case WEST -> at.z;
            default -> 1 - at.z;
        };
        return (at.y >= 0.5 ? 0 : 2) + (across < 0.5 ? 0 : 1);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hit) {
        int selection = selection(state, pos, hit);
        if (stack.isEmpty() || selection < 0)
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (player instanceof FakePlayer)
            return ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION;
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof VendingMachineBlockEntity be) {
            if (!be.isOwner(player))
                buy(be, stack, selection, level, pos, player);
            else if (player.isSecondaryUseActive()) {
                be.setPrice(selection, stack);
                tell(player, "price_set", stack.getCount(), stack.getHoverName());
            } else
                stockUp(be, stack, selection, player);
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    private static void stockUp(VendingMachineBlockEntity be, ItemStack stack, int selection, Player player) {
        if (!Pantry.isStorable(stack)) {
            tell(player, "food_only");
            return;
        }
        if (be.stock().getStackInSlot(selection).isEmpty())
            be.setProduct(selection, stack);
        if (!be.stock().isItemValid(selection, stack)) {
            tell(player, "other_food", be.product(selection).getHoverName());
            return;
        }
        ItemStack left = be.stock().insertItem(selection, stack.copy(), false);
        if (!player.getAbilities().instabuild)
            stack.shrink(stack.getCount() - left.getCount());
        offer(be, selection, player);
    }

    private static void buy(VendingMachineBlockEntity be, ItemStack money, int selection, Level level, BlockPos pos, Player player) {
        ItemStack price = be.price(selection);
        if (price.isEmpty() || be.stock().getStackInSlot(selection).isEmpty()
                || !ItemStack.isSameItemSameComponents(price, money) || money.getCount() < price.getCount()) {
            offer(be, selection, player);
            return;
        }
        if (!ItemHandlerHelper.insertItemStacked(be.earnings(), price.copy(), true).isEmpty()) {
            tell(player, "full");
            return;
        }
        ItemHandlerHelper.insertItemStacked(be.earnings(), price.copy(), false);
        if (!player.getAbilities().instabuild)
            money.shrink(price.getCount());
        ItemHandlerHelper.giveItemToPlayer(player, be.stock().extractItem(selection, 1, false));
        level.playSound(null, pos, SoundEvents.DISPENSER_DISPENSE, SoundSource.BLOCKS, 0.8f, 1.2f);
    }

    private static void offer(VendingMachineBlockEntity be, int selection, Player player) {
        ItemStack held = be.stock().getStackInSlot(selection);
        ItemStack price = be.price(selection);
        if (held.isEmpty())
            tell(player, "sold_out");
        else if (price.isEmpty())
            tell(player, "no_price", held.getHoverName(), held.getCount());
        else
            tell(player, "offer", held.getHoverName(), price.getCount(), price.getHoverName(), held.getCount());
    }

    private static void tell(Player player, String key, Object... args) {
        player.displayClientMessage(Component.translatable(KEY + key, args), true);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level.isClientSide)
            return InteractionResult.SUCCESS;
        if (!(level.getBlockEntity(pos) instanceof VendingMachineBlockEntity be) || player instanceof FakePlayer)
            return InteractionResult.PASS;
        int selection = selection(state, pos, hit);
        if (!be.isOwner(player)) {
            if (selection >= 0)
                offer(be, selection, player);
        } else if (player.isSecondaryUseActive()) {
            if (selection >= 0) {
                ItemStack back = be.stock().extractItem(selection, 64, false);
                if (!back.isEmpty())
                    ItemHandlerHelper.giveItemToPlayer(player, back);
                if (be.stock().getStackInSlot(selection).isEmpty())
                    be.setProduct(selection, ItemStack.EMPTY);
            }
        } else
            collect(be, player);
        return InteractionResult.CONSUME;
    }

    private static void collect(VendingMachineBlockEntity be, Player player) {
        IItemHandler earnings = be.earnings();
        boolean any = false;
        for (int i = 0; i < earnings.getSlots(); i++) {
            ItemStack out = earnings.extractItem(i, 64, false);
            if (!out.isEmpty()) {
                ItemHandlerHelper.giveItemToPlayer(player, out);
                any = true;
            }
        }
        if (!any)
            tell(player, "no_earnings");
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    /** Full strength with all four selections in stock. */
    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        if (!(level.getBlockEntity(pos) instanceof VendingMachineBlockEntity be))
            return 0;
        int stocked = 0;
        for (int i = 0; i < VendingMachineBlockEntity.SELECTIONS; i++)
            if (!be.stock().getStackInSlot(i).isEmpty())
                stocked++;
        return (stocked * 15 + 3) / VendingMachineBlockEntity.SELECTIONS;
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean moving) {
        if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof VendingMachineBlockEntity be) {
            for (IItemHandler inv : new IItemHandler[] {be.stock(), be.earnings()})
                for (int i = 0; i < inv.getSlots(); i++)
                    Containers.dropItemStack(level, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, inv.getStackInSlot(i));
            level.updateNeighbourForOutputSignal(pos, this);
        }
        super.onRemove(state, level, pos, newState, moving);
    }
}
