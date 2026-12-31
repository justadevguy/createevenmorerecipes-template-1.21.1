package com.more_recipes.even_more_recipes.postal.mail;

import java.util.Map;

import com.more_recipes.even_more_recipes.indlog.floor.FloorShapes;
import com.more_recipes.even_more_recipes.postal.bell.DeliveryBellBlock;
import com.more_recipes.even_more_recipes.util.Rotations;
import com.simibubi.create.content.logistics.box.PackageItem;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;

/**
 * A wall plate with a slot: right-click it with a package and the package goes into whatever inventory sits behind it
 * (a Frogport, Postbox, Package Crate, Mailbox, chest...). No block entity, nothing ticks.
 */
public class MailSlotBlock extends Block {

    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    /** A thin plate at the back of the cell, drawn facing north (the opening looks to the north, the wall is south). */
    private static final Map<Direction, VoxelShape> SHAPES = FloorShapes.horizontal(Block.box(2, 4, 12, 14, 12, 16));

    public MailSlotBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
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
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPES.get(state.getValue(FACING));
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hit) {
        if (!PackageItem.isPackage(stack))
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (!level.isClientSide()) {
            Direction facing = state.getValue(FACING);
            IItemHandler behind = level.getCapability(Capabilities.ItemHandler.BLOCK, pos.relative(facing.getOpposite()), facing);
            String result;
            if (behind == null) {
                result = "nothing";
            } else {
                ItemStack one = stack.copyWithCount(1);
                if (!ItemHandlerHelper.insertItemStacked(behind, one, true).isEmpty()) {
                    result = "full";
                } else {
                    ItemHandlerHelper.insertItemStacked(behind, one, false);
                    if (!player.getAbilities().instabuild)
                        stack.shrink(1);
                    level.playSound(null, pos, SoundEvents.BARREL_CLOSE, SoundSource.BLOCKS, 0.8F, 1.5F);
                    DeliveryBellBlock.ringAround(level, pos);
                    result = "posted";
                }
            }
            player.displayClientMessage(Component.translatable("createevenmorerecipes.postal.slot." + result), true);
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide());
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide())
            player.displayClientMessage(Component.translatable("createevenmorerecipes.postal.slot.hint"), true);
        return InteractionResult.sidedSuccess(level.isClientSide());
    }
}
