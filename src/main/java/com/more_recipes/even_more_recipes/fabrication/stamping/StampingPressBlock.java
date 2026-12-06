package com.more_recipes.even_more_recipes.fabrication.stamping;

import com.simibubi.create.AllItems;
import com.simibubi.create.AllShapes;
import com.simibubi.create.content.kinetics.base.HorizontalKineticBlock;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.EntityCollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * The Stamping Press block: shaped and turned like a Mechanical Press (shaft along its facing axis). Clicking it with
 * a Stamping Die fits the die (swapping out the one that is fitted); sneak-clicking with an empty hand takes the die
 * out. A click on one of the two side faces (not the shaft ends, top or bottom, so cogs and funnels still place there)
 * swaps any other held item with the supply slot, like a Deployer's hand; sneak-click to place against those faces.
 */
public class StampingPressBlock extends HorizontalKineticBlock implements IBE<StampingPressBlockEntity> {

    public StampingPressBlock(Properties properties) {
        super(properties);
    }

    /** Whether a click on {@code face} swaps the held item with the supply slot (the two side faces). */
    protected boolean isSupplyFace(BlockState state, Direction face) {
        return face.getAxis().isHorizontal() && face.getAxis() != getRotationAxis(state);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        if (context instanceof EntityCollisionContext entity && entity.getEntity() instanceof Player)
            return AllShapes.CASING_14PX.get(Direction.DOWN);
        return AllShapes.MECHANICAL_PROCESSOR_SHAPE;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction preferred = getPreferredHorizontalFacing(context);
        if (preferred != null)
            return defaultBlockState().setValue(HORIZONTAL_FACING, preferred);
        return super.getStateForPlacement(context);
    }

    @Override
    public Axis getRotationAxis(BlockState state) {
        return state.getValue(HORIZONTAL_FACING).getAxis();
    }

    @Override
    public boolean hasShaftTowards(LevelReader level, BlockPos pos, BlockState state, Direction face) {
        return face.getAxis() == state.getValue(HORIZONTAL_FACING).getAxis();
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hitResult) {
        if (!player.mayBuild() || AllItems.WRENCH.isIn(stack))
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;

        // Dies: a die in hand is fitted (the fitted one comes back), an empty hand takes it out when sneaking.
        boolean fitDie = StampingPresses.isDie(stack);
        boolean takeDie = stack.isEmpty() && player.isShiftKeyDown();
        if (fitDie || takeDie) {
            if (level.isClientSide)
                return ItemInteractionResult.SUCCESS;
            withBlockEntityDo(level, pos, press -> {
                ItemStack fitted = press.die();
                if (takeDie && fitted.isEmpty())
                    return;
                if (fitDie) {
                    press.setDie(stack.copyWithCount(1));
                    if (!player.isCreative())
                        stack.shrink(1);
                } else {
                    press.setDie(ItemStack.EMPTY);
                }
                if (!fitted.isEmpty()) {
                    if (stack.isEmpty() && !player.isCreative())
                        player.setItemInHand(hand, fitted.copy());
                    else
                        player.getInventory().placeItemBackInInventory(fitted.copy());
                }
                level.playSound(null, pos, SoundEvents.ARMOR_EQUIP_IRON.value(), SoundSource.BLOCKS, .6f, 1.2f);
            });
            return ItemInteractionResult.SUCCESS;
        }

        Direction face = hitResult.getDirection();
        if (player.isShiftKeyDown() || !isSupplyFace(state, face))
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (level.isClientSide)
            return ItemInteractionResult.SUCCESS;
        withBlockEntityDo(level, pos, press -> {
            ItemStackHandler supply = press.supplyInventory();
            ItemStack inSupply = supply.getStackInSlot(0);
            if (stack.isEmpty() && inSupply.isEmpty())
                return;
            if (!stack.isEmpty() && ItemStack.isSameItemSameComponents(stack, inSupply)) {
                // Top up rather than swap.
                ItemStack remainder = supply.insertItem(0, stack.copy(), false);
                player.setItemInHand(hand, remainder);
            } else {
                player.setItemInHand(hand, inSupply.copy());
                supply.setStackInSlot(0, stack.copy());
            }
            level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, .2f, 1f + level.random.nextFloat());
        });
        return ItemInteractionResult.SUCCESS;
    }

    @Override
    public Class<StampingPressBlockEntity> getBlockEntityClass() {
        return StampingPressBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends StampingPressBlockEntity> getBlockEntityType() {
        return StampingPresses.STAMPING_PRESS_BE.get();
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }
}
