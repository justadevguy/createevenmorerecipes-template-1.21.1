package com.more_recipes.even_more_recipes.fluids.sprayer;

import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.DirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.fluids.FluidUtil;

/**
 * The Liquid Sprayer / Contraption Paver: applies Liquid Concrete, Bitumen (Asphalt), Varnish, or Liquid Fertilizer
 * into the world, either stationary (every 20 ticks) or mounted on a moving contraption. Right-click with a dye to
 * tint poured concrete; empty hand retrieves the dye.
 */
public class LiquidSprayerBlock extends Block implements IBE<LiquidSprayerBlockEntity>, IWrenchable {

    public static final DirectionProperty FACING = DirectionalBlock.FACING;

    public LiquidSprayerBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction dir = context.getPlayer() != null && context.getPlayer().isShiftKeyDown()
            ? context.getNearestLookingDirection().getOpposite()
            : context.getNearestLookingDirection();
        return defaultBlockState().setValue(FACING, dir);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hitResult) {
        if (!stack.isEmpty() && FluidUtil.interactWithFluidHandler(player, hand, level, pos, hitResult.getDirection()))
            return ItemInteractionResult.SUCCESS;
        if (level.isClientSide)
            return stack.isEmpty() || stack.getItem() instanceof DyeItem
                ? ItemInteractionResult.SUCCESS : ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (level.getBlockEntity(pos) instanceof LiquidSprayerBlockEntity sprayer) {
            if (stack.getItem() instanceof DyeItem) {
                ItemStack prev = sprayer.setDye(stack.copyWithCount(1));
                if (!player.getAbilities().instabuild) {
                    stack.shrink(1);
                    if (!prev.isEmpty())
                        player.getInventory().placeItemBackInInventory(prev);
                }
                return ItemInteractionResult.SUCCESS;
            }
            if (stack.isEmpty()) {
                ItemStack prev = sprayer.takeDye();
                if (!prev.isEmpty()) {
                    player.setItemInHand(hand, prev);
                    return ItemInteractionResult.SUCCESS;
                }
            }
        }
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    /** A wrench on the back face toggles "bee safe" (Agro Pesticide); any other face rotates as usual. */ // X4
    @Override
    public InteractionResult onWrenched(BlockState state, UseOnContext context) {
        if (context.getClickedFace() == state.getValue(FACING).getOpposite()) {
            Level level = context.getLevel();
            if (!level.isClientSide && level.getBlockEntity(context.getClickedPos()) instanceof LiquidSprayerBlockEntity sprayer) {
                boolean safe = sprayer.toggleBeeSafe();
                if (context.getPlayer() != null)
                    context.getPlayer().displayClientMessage(Component.translatable(safe
                        ? "createevenmorerecipes.fluids.sprayer.bee_safe" : "createevenmorerecipes.fluids.sprayer.bee_unsafe"), true);
                IWrenchable.playRotateSound(level, context.getClickedPos());
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        return IWrenchable.super.onWrenched(state, context);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        IBE.onRemove(state, level, pos, newState);
    }

    @Override
    public Class<LiquidSprayerBlockEntity> getBlockEntityClass() {
        return LiquidSprayerBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends LiquidSprayerBlockEntity> getBlockEntityType() {
        return LiquidSprayers.BE.get();
    }
}
