package com.more_recipes.even_more_recipes.fluidindustry.foundry;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.level.BlockGetter;

/**
 * A bell tuned to one of twelve notes. Empty-hand right-click raises it a semitone (sneaking only rings it); each rising
 * redstone signal rings it.
 */
public class AlarmBellBlock extends Block {

    public static final IntegerProperty NOTE = IntegerProperty.create("note", 0, 11);
    public static final BooleanProperty POWERED = BlockStateProperties.POWERED;
    private static final String[] NAMES = { "F#", "G", "G#", "A", "A#", "B", "C", "C#", "D", "D#", "E", "F" };
    private static final VoxelShape SHAPE = Block.box(2, 0, 2, 14, 16, 14);

    public AlarmBellBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(NOTE, 0).setValue(POWERED, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(NOTE, POWERED);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(POWERED, context.getLevel().hasNeighborSignal(context.getClickedPos()));
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    private static void ring(Level level, BlockPos pos, int note) {
        float pitch = (float) Math.pow(2, (note - 6) / 12.0);
        level.playSound(null, pos, SoundEvents.BELL_BLOCK, SoundSource.BLOCKS, 3.0f, pitch);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide) {
            int note = state.getValue(NOTE);
            if (!player.isShiftKeyDown()) {
                note = (note + 1) % 12;
                level.setBlock(pos, state.setValue(NOTE, note), Block.UPDATE_ALL);
            }
            player.displayClientMessage(Component.translatable("createevenmorerecipes.alarm_bell.note", NAMES[note]), true);
            ring(level, pos, note);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos fromPos, boolean moving) {
        if (level.isClientSide)
            return;
        boolean powered = level.hasNeighborSignal(pos);
        if (powered == state.getValue(POWERED))
            return;
        if (powered)
            ring(level, pos, state.getValue(NOTE));
        level.setBlock(pos, state.setValue(POWERED, powered), Block.UPDATE_CLIENTS);
    }
}
