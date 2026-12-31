package com.more_recipes.even_more_recipes.travel.zip;

import com.more_recipes.even_more_recipes.travel.wear.Wearables;
import com.mojang.serialization.MapCodec;
import com.more_recipes.even_more_recipes.util.Rotations;
import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** An eye bolt that cables run between. Sneak with an empty hand takes its cables down. */
public class CableAnchorBlock extends DirectionalBlock implements IBE<CableAnchorBlockEntity>, IWrenchable {

    public static final MapCodec<CableAnchorBlock> CODEC = simpleCodec(CableAnchorBlock::new);

    public CableAnchorBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.UP));
    }

    @Override
    protected MapCodec<? extends DirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public BlockState rotate(BlockState state, Rotation rotation) {
        return Rotations.facing(state, FACING, rotation);
    }

    @Override
    public BlockState mirror(BlockState state, Mirror mirror) {
        return Rotations.facing(state, FACING, mirror);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getClickedFace());
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return switch (state.getValue(FACING)) {
            case UP -> Block.box(4, 0, 4, 12, 11, 12);
            case DOWN -> Block.box(4, 5, 4, 12, 16, 12);
            case NORTH -> Block.box(4, 4, 5, 12, 12, 16);
            case SOUTH -> Block.box(4, 4, 0, 12, 12, 11);
            case WEST -> Block.box(5, 4, 4, 16, 12, 12);
            case EAST -> Block.box(0, 4, 4, 11, 12, 12);
        };
    }

    /** A held item (cable, pulley) gets the click; only an empty hand reaches {@link #useWithoutItem}. */
    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
            InteractionHand hand, BlockHitResult hit) {
        return stack.isEmpty() ? ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION
            : ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof CableAnchorBlockEntity anchor))
            return InteractionResult.PASS;
        if (!level.isClientSide) {
            if (player.isShiftKeyDown()) {
                int refund = anchor.cutAll();
                player.displayClientMessage(Component.translatable(Ziplines.TEXT + "cut", refund), true);
            } else if (!grind(level, pos, player)) {
                player.displayClientMessage(Component.translatable(Ziplines.TEXT + "links", anchor.links().size(),
                    anchor.maxLinks()), true);
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    /** Worn Rail Grinders hook the wearer's boots over the cable. */
    private static boolean grind(Level level, BlockPos pos, Player player) {
        ItemStack boots = player.getItemBySlot(EquipmentSlot.FEET);
        if (!boots.is(Wearables.RAIL_GRINDERS.get()) || !Ziplines.ride(level, pos, player, boots, false))
            return false;
        boots.hurtAndBreak(1, player, EquipmentSlot.FEET);
        return true;
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean moved) {
        if (!level.isClientSide && !state.is(newState.getBlock())
                && level.getBlockEntity(pos) instanceof CableAnchorBlockEntity anchor)
            anchor.cutAll();
        IBE.onRemove(state, level, pos, newState);
    }

    @Override
    public Class<CableAnchorBlockEntity> getBlockEntityClass() {
        return CableAnchorBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends CableAnchorBlockEntity> getBlockEntityType() {
        return Ziplines.ANCHOR_BE.get();
    }
}
