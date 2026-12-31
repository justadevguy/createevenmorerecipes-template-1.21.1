package com.more_recipes.even_more_recipes.fluidindustry.plumbing;

import com.mojang.serialization.MapCodec;
import com.more_recipes.even_more_recipes.util.Rotations;
import com.simibubi.create.content.equipment.wrench.IWrenchable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidUtil;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

/**
 * The Hand Transfer Pump: each right-click moves up to {@value #AMOUNT} mB from the tank behind it to the tank on its
 * outlet (FACING). No power, no storage, no block entity.
 */
public class HandTransferPumpBlock extends DirectionalBlock implements IWrenchable {

    public static final int AMOUNT = 250;

    public HandTransferPumpBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected MapCodec<? extends DirectionalBlock> codec() {
        return simpleCodec(HandTransferPumpBlock::new);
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
        Direction look = context.getNearestLookingDirection();
        boolean sneaking = context.getPlayer() != null && context.getPlayer().isShiftKeyDown();
        return defaultBlockState().setValue(FACING, sneaking ? look.getOpposite() : look);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level.isClientSide)
            return InteractionResult.SUCCESS;
        Direction out = state.getValue(FACING);
        IFluidHandler source = level.getCapability(Capabilities.FluidHandler.BLOCK, pos.relative(out.getOpposite()), out);
        IFluidHandler target = level.getCapability(Capabilities.FluidHandler.BLOCK, pos.relative(out), out.getOpposite());
        FluidStack moved = source == null || target == null ? FluidStack.EMPTY
            : FluidUtil.tryFluidTransfer(target, source, AMOUNT, true);
        if (moved.isEmpty()) {
            player.displayClientMessage(Component.translatable(PlumbingText.KEY + "hand_pump.nothing"), true);
        } else {
            level.playSound(null, pos, SoundEvents.BUCKET_FILL, SoundSource.BLOCKS, 0.6f, 1.2f);
            player.displayClientMessage(
                Component.translatable(PlumbingText.KEY + "hand_pump.moved", moved.getAmount(), moved.getHoverName()), true);
        }
        return InteractionResult.CONSUME;
    }
}
