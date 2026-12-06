package com.more_recipes.even_more_recipes.foundry.stove;

import com.more_recipes.even_more_recipes.foundry.heat.HotBlastTarget;
import com.mojang.serialization.MapCodec;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.fluids.FluidUtil;

/**
 * The Hot Blast Stove. FACING is the side it blows out of (any of the six); Bellows blow into any other side. It is
 * placed facing away from the player, or against a {@link HotBlastTarget} (a Tuyere, a Converter, a Coke Firebox)
 * to face it. LIT is the glow variant while it burns.
 */
public class HotBlastStoveBlock extends Block implements IBE<HotBlastStoveBlockEntity> {

    public static final MapCodec<HotBlastStoveBlock> CODEC = simpleCodec(HotBlastStoveBlock::new);
    public static final DirectionProperty FACING = BlockStateProperties.FACING;
    public static final BooleanProperty LIT = BlockStateProperties.LIT;

    public HotBlastStoveBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH).setValue(LIT, false));
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder.add(FACING, LIT));
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        boolean sneaking = context.getPlayer() != null && context.getPlayer().isShiftKeyDown();
        if (!sneaking) {
            Level level = context.getLevel();
            BlockPos pos = context.getClickedPos();
            // The clicked block first, then any other target touching this spot (sideways first).
            Direction towardsClicked = context.getClickedFace().getOpposite();
            if (isTarget(level, pos.relative(towardsClicked)))
                return defaultBlockState().setValue(FACING, towardsClicked);
            for (Direction direction : Direction.values())
                if (direction.getAxis().isHorizontal() && isTarget(level, pos.relative(direction)))
                    return defaultBlockState().setValue(FACING, direction);
            for (Direction direction : Direction.values())
                if (direction.getAxis().isVertical() && isTarget(level, pos.relative(direction)))
                    return defaultBlockState().setValue(FACING, direction);
        }
        return defaultBlockState().setValue(FACING, context.getNearestLookingDirection());
    }

    private static boolean isTarget(Level level, BlockPos pos) {
        BlockEntity be = level.getBlockEntity(pos);
        return be instanceof HotBlastTarget;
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
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos fromPos, boolean isMoving) {
        if (!level.isClientSide)
            withBlockEntityDo(level, pos, HotBlastStoveBlockEntity::onNeighbourChanged);
    }

    /** Pour fuel gas in from a container, or hand Coke in. An empty hand takes the Coke back. */
    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hit) {
        if (stack.isEmpty())
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (FluidUtil.interactWithFluidHandler(player, hand, level, pos, hit.getDirection()))
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        if (HotBlastStoveBlockEntity.isCoke(stack)) {
            if (level.isClientSide)
                return ItemInteractionResult.SUCCESS;
            withBlockEntityDo(level, pos, stove -> {
                ItemStack rest = stove.insertCoke(stack.copy());
                if (rest.getCount() != stack.getCount() && !player.getAbilities().instabuild)
                    player.setItemInHand(hand, rest);
            });
            return ItemInteractionResult.SUCCESS;
        }
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level.isClientSide)
            return InteractionResult.SUCCESS;
        withBlockEntityDo(level, pos, stove -> {
            ItemStack taken = stove.takeCoke();
            if (!taken.isEmpty())
                player.getInventory().placeItemBackInInventory(taken);
        });
        return InteractionResult.SUCCESS;
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        IBE.onRemove(state, level, pos, newState);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (!state.getValue(LIT))
            return;
        Direction front = state.getValue(FACING);
        if (random.nextInt(5) == 0)
            level.addParticle(ParticleTypes.SMOKE, pos.getX() + 0.5 + front.getStepX() * 0.6,
                pos.getY() + 0.5 + front.getStepY() * 0.6, pos.getZ() + 0.5 + front.getStepZ() * 0.6,
                front.getStepX() * 0.03, front.getStepY() * 0.03 + 0.01, front.getStepZ() * 0.03);
        if (random.nextInt(8) == 0 && level.getBlockState(pos.above()).getCollisionShape(level, pos.above()).isEmpty())
            level.addParticle(ParticleTypes.FLAME, pos.getX() + 0.35 + random.nextDouble() * 0.3, pos.getY() + 1.0,
                pos.getZ() + 0.35 + random.nextDouble() * 0.3, 0, 0.02, 0);
    }

    @Override
    public Class<HotBlastStoveBlockEntity> getBlockEntityClass() {
        return HotBlastStoveBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends HotBlastStoveBlockEntity> getBlockEntityType() {
        return HotBlastStoves.HOT_BLAST_STOVE_BE.get();
    }
}
