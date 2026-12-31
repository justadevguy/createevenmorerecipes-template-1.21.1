package com.more_recipes.even_more_recipes.infrastructure.signals;

import com.more_recipes.even_more_recipes.util.Rotations;
import com.mojang.serialization.MapCodec;
import com.more_recipes.even_more_recipes.quartz.citrine.Citrine;
import com.more_recipes.even_more_recipes.quartz.citrine.CitrineLensItem;
import com.more_recipes.even_more_recipes.quartz.citrine.FloodlightLensBlockEntity;

import net.createmod.catnip.math.VoxelShaper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * A lamp on any face with a fixed light of 15 at the block (no beam). Right-click toggles LIT; a redstone signal (POWERED)
 * forces it on, and the lamp goes out when the signal ends.
 */
public class FloodlightBlock extends DirectionalBlock implements EntityBlock {

    public static final MapCodec<FloodlightBlock> CODEC = simpleCodec(FloodlightBlock::new);
    public static final BooleanProperty LIT = BlockStateProperties.LIT;
    public static final BooleanProperty POWERED = BlockStateProperties.POWERED;
    public static final int LIGHT = 15;

    private static final VoxelShaper SHAPE = VoxelShaper.forDirectional(Block.box(3, 0, 3, 13, 7, 13), Direction.UP);

    public FloodlightBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.UP).setValue(LIT, false).setValue(POWERED, false));
    }

    @Override
    protected MapCodec<? extends DirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, LIT, POWERED);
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
        boolean powered = context.getLevel().hasNeighborSignal(context.getClickedPos());
        return defaultBlockState().setValue(FACING, context.getClickedFace()).setValue(POWERED, powered).setValue(LIT, powered);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE.get(state.getValue(FACING));
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos fromPos, boolean isMoving) {
        if (level.isClientSide)
            return;
        boolean powered = level.hasNeighborSignal(pos);
        if (powered != state.getValue(POWERED)) {
            level.setBlock(pos, state.setValue(POWERED, powered).setValue(LIT, powered), Block.UPDATE_ALL);
            refreshBeam(level, pos);
        }
    }

    // Quartz Q7a (Citrine Lens): the block entity, lens fitting / removal and the beam hooks below. See guide/systems/infrastructure.md.
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return Citrine.FLOODLIGHT_BE.get().create(pos, state);
    }

    private static void refreshBeam(Level level, BlockPos pos) {
        if (level.getBlockEntity(pos) instanceof FloodlightLensBlockEntity be)
            be.refresh();
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              net.minecraft.world.InteractionHand hand, BlockHitResult hit) {
        if (stack.getItem() instanceof CitrineLensItem && level.getBlockEntity(pos) instanceof FloodlightLensBlockEntity be
            && !be.hasLens()) {
            if (!level.isClientSide) {
                be.fitLens(stack);
                if (!player.getAbilities().instabuild)
                    stack.shrink(1);
                level.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, .8f, 1.2f);
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        if (!state.is(newState.getBlock()) && !level.isClientSide && level.getBlockEntity(pos) instanceof FloodlightLensBlockEntity be)
            be.onBroken();
        super.onRemove(state, level, pos, newState, isMoving);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        // Sneak + empty hand takes the lens out.
        if (player.isShiftKeyDown() && level.getBlockEntity(pos) instanceof FloodlightLensBlockEntity be && be.hasLens()) {
            if (!level.isClientSide)
                player.getInventory().placeItemBackInInventory(be.removeLens());
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        if (state.getValue(POWERED))
            return InteractionResult.PASS;
        boolean lit = !state.getValue(LIT);
        if (!level.isClientSide) {
            level.setBlock(pos, state.setValue(LIT, lit), Block.UPDATE_ALL);
            refreshBeam(level, pos);
            level.playSound(null, pos, SoundEvents.LEVER_CLICK, SoundSource.BLOCKS, .4f, lit ? 1.2f : .9f);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
