package com.more_recipes.even_more_recipes.infrastructure.signals;

import com.more_recipes.even_more_recipes.util.Rotations;
import org.jetbrains.annotations.Nullable;

import com.mojang.serialization.MapCodec;

import net.createmod.catnip.math.VoxelShaper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DirectionalBlock;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * A 6x7x6 px lamp on any face (FACING is the way it points out). A redstone signal lights it (LIT, light 12); lit, its
 * lens spins (drawn by {@code WarningBeaconRenderer}). A dye changes the COLOR: orange amber, red, lime green, blue.
 */
public class WarningBeaconBlock extends DirectionalBlock implements EntityBlock {

    public static final MapCodec<WarningBeaconBlock> CODEC = simpleCodec(WarningBeaconBlock::new);
    public static final BooleanProperty LIT = BlockStateProperties.LIT;
    public static final EnumProperty<BeaconColor> COLOR = EnumProperty.create("color", BeaconColor.class);
    public static final int LIGHT = 12;

    private static final VoxelShaper SHAPE = VoxelShaper.forDirectional(Block.box(5, 0, 5, 11, 7, 11), Direction.UP);

    public WarningBeaconBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.UP).setValue(LIT, false)
            .setValue(COLOR, BeaconColor.AMBER));
    }

    @Override
    protected MapCodec<? extends DirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, LIT, COLOR);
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
        return defaultBlockState().setValue(FACING, context.getClickedFace())
            .setValue(LIT, context.getLevel().hasNeighborSignal(context.getClickedPos()));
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
        if (powered != state.getValue(LIT))
            level.setBlock(pos, state.setValue(LIT, powered), Block.UPDATE_ALL);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hit) {
        BeaconColor color = BeaconColor.ofDye(stack.getItem());
        if (color == null)
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (color == state.getValue(COLOR))
            return ItemInteractionResult.CONSUME;
        if (!level.isClientSide) {
            level.setBlock(pos, state.setValue(COLOR, color), Block.UPDATE_ALL);
            if (!player.getAbilities().instabuild)
                stack.shrink(1);
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new WarningBeaconBlockEntity(Signals.BEACON_BE.get(), pos, state);
    }
}
