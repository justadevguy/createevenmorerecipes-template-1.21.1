package com.more_recipes.even_more_recipes.postal.shelf;

import java.util.Map;

import com.more_recipes.even_more_recipes.indlog.floor.FloorShapes;
import com.more_recipes.even_more_recipes.postal.PostalMail;
import com.more_recipes.even_more_recipes.util.Rotations;
import com.simibubi.create.content.logistics.box.PackageItem;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * A wall-high shelf for up to six packages. Right-click a spot with a package to put it there (or in the next free one), right-click
 * a filled spot with an empty hand to take it. The comparator reads the fill level.
 */
public class PackageShelfBlock extends Block implements EntityBlock {

    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    /** Back panel and two boards, drawn facing north (the front is the north side). */
    private static final Map<Direction, VoxelShape> SHAPES = FloorShapes.horizontal(Shapes.or(
        Block.box(0, 0, 12, 16, 16, 16), Block.box(0, 0, 4, 16, 2, 12), Block.box(0, 8, 4, 16, 10, 12)));

    public PackageShelfBlock(Properties properties) {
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
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new PackageShelfBlockEntity(PostalMail.PACKAGE_SHELF_BE.get(), pos, state);
    }

    /** Which of the six spots a click hit: columns left to right as seen from the front, bottom row first. */
    static int spotAt(BlockState state, BlockPos pos, Vec3 hit) {
        Direction facing = state.getValue(FACING);
        Direction right = facing.getCounterClockWise();
        double along = (hit.x - pos.getX() - 0.5) * right.getStepX() + (hit.z - pos.getZ() - 0.5) * right.getStepZ() + 0.5;
        int column = Math.max(0, Math.min(2, (int) (along * 3)));
        return (hit.y - pos.getY() >= 0.5 ? 3 : 0) + column;
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hit) {
        if (!PackageItem.isPackage(stack))
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (!level.isClientSide() && level.getBlockEntity(pos) instanceof PackageShelfBlockEntity shelf) {
            int slot = shelf.freeSlot(spotAt(state, pos, hit.getLocation()));
            if (slot >= 0) {
                shelf.setItem(slot, stack.copyWithCount(1));
                if (!player.getAbilities().instabuild)
                    stack.shrink(1);
                level.playSound(null, pos, SoundEvents.BARREL_CLOSE, SoundSource.BLOCKS, 0.6F, 1.6F);
            }
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide());
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide() && level.getBlockEntity(pos) instanceof PackageShelfBlockEntity shelf) {
            int slot = shelf.filledSlot(spotAt(state, pos, hit.getLocation()));
            if (slot >= 0) {
                ItemStack taken = shelf.removeItemNoUpdate(slot);
                shelf.setChanged();
                player.getInventory().placeItemBackInInventory(taken);
                level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 0.4F, 1.2F);
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide());
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof PackageShelfBlockEntity shelf)
            Containers.dropContents(level, pos, shelf);
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof PackageShelfBlockEntity shelf
            ? AbstractContainerMenu.getRedstoneSignalFromContainer(shelf) : 0;
    }
}
