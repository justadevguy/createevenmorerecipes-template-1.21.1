package com.more_recipes.even_more_recipes.travel;

import com.more_recipes.even_more_recipes.util.Rotations;
import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** A wall button next to a Boarding Station: brings an empty seat over from another station on the line. */
public class RiderCallButtonBlock extends DirectionalBlock {

    public static final MapCodec<RiderCallButtonBlock> CODEC = simpleCodec(RiderCallButtonBlock::new);

    public RiderCallButtonBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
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
            case UP -> Block.box(4, 0, 4, 12, 3, 12);
            case DOWN -> Block.box(4, 13, 4, 12, 16, 12);
            case NORTH -> Block.box(4, 4, 13, 12, 12, 16);
            case SOUTH -> Block.box(4, 4, 0, 12, 12, 3);
            case WEST -> Block.box(13, 4, 4, 16, 12, 12);
            case EAST -> Block.box(0, 4, 4, 3, 12, 12);
        };
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (player instanceof ServerPlayer server) {
            level.playSound(null, pos, SoundEvents.STONE_BUTTON_CLICK_ON, SoundSource.BLOCKS, 0.6f, 1.2f);
            for (Direction dir : Direction.values())
                if (level.getBlockEntity(pos.relative(dir)) instanceof BoardingStationBlockEntity station) {
                    Rides.call(server, station);
                    return InteractionResult.CONSUME;
                }
            Rides.say(server, "no_station");
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
