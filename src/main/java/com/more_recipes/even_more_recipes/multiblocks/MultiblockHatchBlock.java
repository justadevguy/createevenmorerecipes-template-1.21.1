package com.more_recipes.even_more_recipes.multiblocks;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.logistics2.orders.OrderSlips;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;

/**
 * Shared hatch/port block for all 33 Grand Multiblocks. Has a {@link HatchTier} property so players
 * can upgrade hatches in place with a {@link HatchUpgradeItem} without rebuilding the structure.
 * Passive: NO ticker — capabilities delegate straight to the linked controller.
 */
public class MultiblockHatchBlock extends Block implements EntityBlock {

    public static final EnumProperty<HatchTier> TIER = EnumProperty.create("tier", HatchTier.class);

    public final HatchRole role;

    public MultiblockHatchBlock(Properties properties, HatchRole role) {
        super(properties);
        this.role = role;
        registerDefaultState(stateDefinition.any().setValue(TIER, HatchTier.CAST_IRON));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(TIER);
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new MultiblockHatchBlockEntity(GrandMultiblocks.HATCH_BE.get(role).get(), pos, state, role);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock())) {
            BlockEntity be = level.getBlockEntity(pos);
            if (be instanceof MultiblockHatchBlockEntity hatch) {
                hatch.notifyControllerDirty();
                Block.popResource(level, pos, hatch.box.getStackInSlot(0));
            }
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    /**
     * Supply and Dispatch Hatches take their address from a Name Tag or Order Slip; a Recipe Card or Fluid Marker on any
     * of them picks what the structure makes.
     */
    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
            InteractionHand hand, net.minecraft.world.phys.BlockHitResult hit) {
        if (!role.automated() || !(level.getBlockEntity(pos) instanceof MultiblockHatchBlockEntity hatch))
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        String address = null;
        if (stack.is(Items.NAME_TAG) && stack.has(DataComponents.CUSTOM_NAME))
            address = stack.getHoverName().getString();
        else if (OrderSlips.isSlip(stack) && OrderSlips.data(stack) != null)
            address = OrderSlips.data(stack).address();
        if (address != null) {
            if (!level.isClientSide) {
                hatch.setAddress(address);
                player.displayClientMessage(Component.translatable("createevenmorerecipes.gm.supply.address", address), true);
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        if (MultiblockControllerBlock.isChooser(stack)) {
            if (!level.isClientSide) {
                MultiblockControllerBlockEntity controller = hatch.controller();
                if (controller == null)
                    player.displayClientMessage(Component.translatable("createevenmorerecipes.gm.lock.unformed")
                        .withStyle(ChatFormatting.RED), true);
                else
                    controller.choose(stack, player);
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    /** Recipe Lock Hatch: an empty hand locks the controller to its current recipe, sneaking clears the lock. */
    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
            net.minecraft.world.phys.BlockHitResult hit) {
        if (role.automated() && player.getMainHandItem().isEmpty()
                && level.getBlockEntity(pos) instanceof MultiblockHatchBlockEntity hatch) {
            if (!level.isClientSide) {
                MultiblockControllerBlockEntity controller = hatch.controller();
                if (player.isShiftKeyDown() && controller != null) {
                    controller.clearChoice();
                    player.displayClientMessage(Component.translatable("createevenmorerecipes.gm.supply.choice_cleared"), true);
                } else if (role == HatchRole.DISPATCH && !hatch.box.getStackInSlot(0).isEmpty()) {
                    player.getInventory().placeItemBackInInventory(hatch.box.extractItem(0, 1, false));
                } else {
                    player.displayClientMessage(hatch.statusLine(), true);
                }
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        if (role == HatchRole.LINK_BUS && player.getMainHandItem().isEmpty()) {
            if (!level.isClientSide && level.getBlockEntity(pos) instanceof MultiblockHatchBlockEntity hatch) {
                BlockPos target = hatch.linkTarget();
                player.displayClientMessage(target == null
                    ? net.minecraft.network.chat.Component.translatable("createevenmorerecipes.gm.link.none")
                    : net.minecraft.network.chat.Component.translatable("createevenmorerecipes.gm.link.to",
                        target.getX(), target.getY(), target.getZ()), true);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        if (role != HatchRole.RECIPE_LOCK || !player.getMainHandItem().isEmpty())
            return InteractionResult.PASS;
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof MultiblockHatchBlockEntity hatch) {
            MultiblockControllerBlockEntity controller = hatch.controller();
            if (controller == null || !controller.isFormed()) {
                player.displayClientMessage(net.minecraft.network.chat.Component
                    .translatable("createevenmorerecipes.gm.lock.unformed")
                    .withStyle(net.minecraft.ChatFormatting.RED), true);
            } else if (player.isShiftKeyDown()) {
                controller.clearRecipeLock();
                player.displayClientMessage(net.minecraft.network.chat.Component
                    .translatable("createevenmorerecipes.gm.lock.cleared"), true);
            } else {
                controller.lockToCurrentRecipe(player);
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighborBlock, BlockPos neighborPos,
            boolean movedByPiston) {
        super.neighborChanged(state, level, pos, neighborBlock, neighborPos, movedByPiston);
        if (role.redstone && !level.isClientSide) {
            BlockEntity be = level.getBlockEntity(pos);
            if (be instanceof MultiblockHatchBlockEntity hatch)
                hatch.updateRedstoneSignal(level.getBestNeighborSignal(pos));
        }
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return role.redstone || role.automated();
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        if (role.automated()) {
            if (!(level.getBlockEntity(pos) instanceof MultiblockHatchBlockEntity hatch))
                return 0;
            if (role == HatchRole.DISPATCH)
                return hatch.box.getStackInSlot(0).isEmpty() ? 0 : 15;
            return hatch.status() == FactorySupply.Status.MISSING ? 15 : 0;
        }
        if (!role.redstone)
            return 0;
        BlockEntity be = level.getBlockEntity(pos);
        if (be instanceof MultiblockHatchBlockEntity hatch) {
            MultiblockControllerBlockEntity controller = hatch.controller();
            if (controller != null)
                return controller.comparatorOutput();
        }
        return 0;
    }
}
