package com.more_recipes.even_more_recipes.hardware.wiring;

import java.util.HashSet;

import com.more_recipes.even_more_recipes.hardware.Hardware;
import com.more_recipes.even_more_recipes.redstone.hardware.RedAlloy;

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
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Overhead wire insulator post: links point-to-point with Copper, Gold, or Red Alloy Wire
 * to carry Redstone signals across up to 24 blocks.
 */
public class WirePostBlock extends Block implements EntityBlock {

    private static final VoxelShape SHAPE = Block.box(5, 0, 5, 11, 14, 11);

    public WirePostBlock(Properties properties) {
        super(properties);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new WirePostBlockEntity(pos, state);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    private static boolean isWire(ItemStack stack) {
        return stack.is(Hardware.COPPER_WIRE.get())
            || stack.is(Hardware.GOLD_WIRE.get())
            || stack.is(RedAlloy.RED_ALLOY_WIRE.get());
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
            Player player, InteractionHand hand, BlockHitResult hitResult) {
        if (!isWire(stack)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (level.isClientSide) {
            return ItemInteractionResult.SUCCESS;
        }
        BlockPos pending = stack.get(HardwareWiring.WIRE_LINK_POS.get());
        if (pending == null) {
            stack.set(HardwareWiring.WIRE_LINK_POS.get(), pos);
            player.displayClientMessage(Component.translatable("createevenmorerecipes.hardware.wire_start"), true);
            level.playSound(null, pos, SoundEvents.LEASH_KNOT_PLACE, SoundSource.BLOCKS, 0.7f, 1.2f);
            return ItemInteractionResult.SUCCESS;
        }
        stack.remove(HardwareWiring.WIRE_LINK_POS.get());
        if (pending.equals(pos)) {
            return ItemInteractionResult.SUCCESS;
        }
        if (level.getBlockEntity(pos) instanceof WirePostBlockEntity target
                && level.getBlockEntity(pending) instanceof WirePostBlockEntity source) {
            if (source.addLink(pos) && target.addLink(pending)) {
                if (!player.isCreative()) {
                    stack.shrink(1);
                }
                target.recomputeNetwork(level, new HashSet<>());
                level.playSound(null, pos, SoundEvents.LEASH_KNOT_PLACE, SoundSource.BLOCKS, 0.8f, 0.9f);
                player.displayClientMessage(Component.translatable("createevenmorerecipes.hardware.wire_linked"), true);
            } else {
                source.removeLink(pos);
                target.removeLink(pending);
                player.displayClientMessage(Component.translatable("createevenmorerecipes.hardware.wire_failed"), true);
            }
        }
        return ItemInteractionResult.SUCCESS;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
            BlockHitResult hitResult) {
        if (player.isShiftKeyDown() && !level.isClientSide
                && level.getBlockEntity(pos) instanceof WirePostBlockEntity be) {
            be.clearLinks(level);
            level.playSound(null, pos, SoundEvents.LEASH_KNOT_BREAK, SoundSource.BLOCKS, 0.7f, 1.0f);
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.PASS;
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock()) && !level.isClientSide
                && level.getBlockEntity(pos) instanceof WirePostBlockEntity be) {
            be.clearLinks(level);
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighborBlock,
            BlockPos neighborPos, boolean isMoving) {
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof WirePostBlockEntity be) {
            be.recomputeNetwork(level, new HashSet<>());
        }
    }

    @Override
    protected boolean isSignalSource(BlockState state) {
        return true;
    }

    @Override
    protected int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        if (level.getBlockEntity(pos) instanceof WirePostBlockEntity be) {
            return be.networkPower();
        }
        return 0;
    }
}
