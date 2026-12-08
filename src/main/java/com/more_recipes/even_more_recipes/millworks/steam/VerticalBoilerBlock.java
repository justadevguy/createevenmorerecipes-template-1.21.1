package com.more_recipes.even_more_recipes.millworks.steam;

import com.mojang.serialization.MapCodec;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.fluids.FluidUtil;
import net.neoforged.neoforge.items.ItemHandlerHelper;

/**
 * The Vertical Boiler: a Cast Iron boiler two blocks tall (lower half with the fire door and the block entity, upper half
 * the chimney, like a door). It is a steam source for Millworks consumers only (see {@link VerticalBoilerBlockEntity}).
 * The fire door is on the front ({@code FACING}).
 */
public class VerticalBoilerBlock extends HorizontalDirectionalBlock implements IBE<VerticalBoilerBlockEntity> {

    public static final MapCodec<VerticalBoilerBlock> CODEC = simpleCodec(VerticalBoilerBlock::new);
    public static final EnumProperty<DoubleBlockHalf> HALF = BlockStateProperties.DOUBLE_BLOCK_HALF;
    public static final BooleanProperty LIT = BlockStateProperties.LIT;

    /** The chimney half: a short base and the stack. */
    private static final VoxelShape UPPER = Shapes.or(Block.box(2, 0, 2, 14, 4, 14), Block.box(4, 4, 4, 12, 16, 12));

    public VerticalBoilerBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(HALF, DoubleBlockHalf.LOWER)
            .setValue(LIT, false));
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, HALF, LIT);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockPos pos = context.getClickedPos();
        Level level = context.getLevel();
        if (pos.getY() >= level.getMaxBuildHeight() - 1 || !level.getBlockState(pos.above()).canBeReplaced(context))
            return null;
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
        level.setBlock(pos.above(), state.setValue(HALF, DoubleBlockHalf.UPPER), Block.UPDATE_ALL);
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        if (state.getValue(HALF) == DoubleBlockHalf.LOWER)
            return true;
        BlockState below = level.getBlockState(pos.below());
        return below.is(this) && below.getValue(HALF) == DoubleBlockHalf.LOWER;
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction direction, BlockState neighbour, LevelAccessor level,
                                     BlockPos pos, BlockPos neighbourPos) {
        DoubleBlockHalf half = state.getValue(HALF);
        if (direction.getAxis() == Direction.Axis.Y && (half == DoubleBlockHalf.LOWER) == (direction == Direction.UP)) {
            // The other half: gone means this one goes too; otherwise keep facing and lit in step.
            if (neighbour.is(this) && neighbour.getValue(HALF) != half)
                return state.setValue(FACING, neighbour.getValue(FACING)).setValue(LIT, neighbour.getValue(LIT));
            return Blocks.AIR.defaultBlockState();
        }
        return super.updateShape(state, direction, neighbour, level, pos, neighbourPos);
    }

    /** Creative players break the chimney without the lower half dropping a second item. */
    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        if (!level.isClientSide && player.isCreative() && state.getValue(HALF) == DoubleBlockHalf.UPPER) {
            BlockPos below = pos.below();
            BlockState lower = level.getBlockState(below);
            if (lower.is(this) && lower.getValue(HALF) == DoubleBlockHalf.LOWER) {
                level.setBlock(below, Blocks.AIR.defaultBlockState(), Block.UPDATE_SUPPRESS_DROPS | Block.UPDATE_ALL);
                level.levelEvent(player, 2001, below, Block.getId(lower));
            }
        }
        return super.playerWillDestroy(level, pos, state, player);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return state.getValue(HALF) == DoubleBlockHalf.LOWER ? Shapes.block() : UPPER;
    }

    /** The block entity sits in the lower half; either half finds it. */
    public static BlockPos lowerPos(BlockState state, BlockPos pos) {
        return state.getValue(HALF) == DoubleBlockHalf.LOWER ? pos : pos.below();
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hit) {
        if (stack.isEmpty())
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        BlockPos lower = lowerPos(state, pos);
        if (!(level.getBlockEntity(lower) instanceof VerticalBoilerBlockEntity boiler))
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        // Buckets and other water containers (the tank takes water from any side by hand, only pipes can't use the top).
        if (FluidUtil.interactWithFluidHandler(player, hand, boiler.internalTank()))
            return ItemInteractionResult.SUCCESS;
        if (!VerticalBoilerBlockEntity.isFuel(stack))
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (level.isClientSide)
            return ItemInteractionResult.SUCCESS;
        ItemStack rest = ItemHandlerHelper.insertItem(boiler.fuelSlot(), stack.copy(), false);
        if (!player.getAbilities().instabuild)
            player.setItemInHand(hand, rest);
        return ItemInteractionResult.SUCCESS;
    }

    /** An empty hand takes the fuel back out. */
    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        BlockPos lower = lowerPos(state, pos);
        if (!(level.getBlockEntity(lower) instanceof VerticalBoilerBlockEntity boiler))
            return InteractionResult.PASS;
        ItemStack inSlot = boiler.fuelSlot().getStackInSlot(0);
        if (inSlot.isEmpty())
            return InteractionResult.PASS;
        if (!level.isClientSide) {
            player.getInventory().placeItemBackInInventory(inSlot.copy());
            boiler.fuelSlot().setStackInSlot(0, ItemStack.EMPTY);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (!state.getValue(LIT))
            return;
        if (state.getValue(HALF) == DoubleBlockHalf.UPPER) {
            double x = pos.getX() + .5 + (random.nextDouble() - .5) * .15;
            double z = pos.getZ() + .5 + (random.nextDouble() - .5) * .15;
            if (random.nextInt(2) == 0)
                level.addParticle(random.nextInt(4) == 0 ? ParticleTypes.LARGE_SMOKE : ParticleTypes.CAMPFIRE_COSY_SMOKE,
                    x, pos.getY() + 1.05, z, 0, 0.04, 0);
            return;
        }
        if (random.nextInt(20) == 0)
            level.playLocalSound(pos.getX() + .5, pos.getY() + .5, pos.getZ() + .5, SoundEvents.FURNACE_FIRE_CRACKLE,
                SoundSource.BLOCKS, .6f, 1f, false);
        Direction facing = state.getValue(FACING);
        if (random.nextInt(3) == 0)
            level.addParticle(ParticleTypes.FLAME, pos.getX() + .5 + facing.getStepX() * .52 + (random.nextDouble() - .5) * .3 * Math.abs(facing.getStepZ()),
                pos.getY() + .3, pos.getZ() + .5 + facing.getStepZ() * .52 + (random.nextDouble() - .5) * .3 * Math.abs(facing.getStepX()),
                0, 0.005, 0);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        IBE.onRemove(state, level, pos, newState);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return state.getValue(HALF) == DoubleBlockHalf.LOWER ? IBE.super.newBlockEntity(pos, state) : null;
    }

    @Override
    public Class<VerticalBoilerBlockEntity> getBlockEntityClass() {
        return VerticalBoilerBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends VerticalBoilerBlockEntity> getBlockEntityType() {
        return SteamWorks.VERTICAL_BOILER_BE.get();
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }
}
