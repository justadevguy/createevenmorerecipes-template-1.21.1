package com.more_recipes.even_more_recipes.travel.launch;

import com.more_recipes.even_more_recipes.util.Rotations;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** A spring pad that flings forward (the way it was placed) and up. R-Click changes the strength. */
public class AngledLaunchPadBlock extends Block {

    public static final IntegerProperty STRENGTH = IntegerProperty.create("strength", 1, 3);
    private static final VoxelShape SHAPE = Block.box(1, 0, 1, 15, 6, 15);
    /** Forward and upward speed for strength 1, 2, 3 (blocks per tick). */
    private static final double[][] THROW = { { 0.6, 0.8 }, { 1.1, 1.0 }, { 1.8, 1.3 } };

    /** {sideways, up} speed of the three strengths. */
    private final double[][] throwSpeeds;

    public AngledLaunchPadBlock(Properties properties) {
        this(properties, THROW);
    }

    public AngledLaunchPadBlock(Properties properties, double[][] throwSpeeds) {
        super(properties);
        this.throwSpeeds = throwSpeeds;
        registerDefaultState(defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, Direction.NORTH)
            .setValue(STRENGTH, 2));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(HorizontalDirectionalBlock.FACING, STRENGTH);
    }

    @Override
    public BlockState rotate(BlockState state, Rotation rotation) {
        return Rotations.facing(state, HorizontalDirectionalBlock.FACING, rotation);
    }

    @Override
    public BlockState mirror(BlockState state, Mirror mirror) {
        return Rotations.facing(state, HorizontalDirectionalBlock.FACING, mirror);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, context.getHorizontalDirection());
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
                                               BlockHitResult hit) {
        if (!level.isClientSide) {
            BlockState next = state.cycle(STRENGTH);
            level.setBlock(pos, next, Block.UPDATE_ALL);
            player.displayClientMessage(Component.translatable(Launchers.TEXT + "strength", next.getValue(STRENGTH)), true);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public void fallOn(Level level, BlockState state, BlockPos pos, Entity entity, float fallDistance) {}

    @Override
    public void stepOn(Level level, BlockPos pos, BlockState state, Entity entity) {
        double[] speed = throwSpeeds[state.getValue(STRENGTH) - 1];
        if (entity.isSuppressingBounce() || entity.getDeltaMovement().y >= speed[1] * 0.5)
            return;
        Vec3 forward = Vec3.atLowerCornerOf(state.getValue(HorizontalDirectionalBlock.FACING).getNormal());
        entity.setDeltaMovement(forward.x * speed[0], speed[1], forward.z * speed[0]);
        entity.resetFallDistance();
        if (!level.isClientSide) {
            Launchers.softLanding(entity);
            level.playSound(null, pos, SoundEvents.PISTON_EXTEND, SoundSource.BLOCKS, 0.6f, 1.2f);
        }
    }
}
