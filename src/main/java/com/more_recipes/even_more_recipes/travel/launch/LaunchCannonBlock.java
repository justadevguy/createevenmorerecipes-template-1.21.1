package com.more_recipes.even_more_recipes.travel.launch;

import com.simibubi.create.content.kinetics.base.HorizontalKineticBlock;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;

/** A kinetic cannon that lobs riders to its Launch Marker. */
public class LaunchCannonBlock extends HorizontalKineticBlock implements IBE<LaunchCannonBlockEntity> {

    public static final BooleanProperty POWERED = BlockStateProperties.POWERED;
    private final CannonTier tier;

    public LaunchCannonBlock(Properties properties, CannonTier tier) {
        super(properties);
        this.tier = tier;
        registerDefaultState(defaultBlockState().setValue(POWERED, false));
    }

    public CannonTier tier() {
        return tier;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder.add(POWERED));
    }

    @Override
    public Direction.Axis getRotationAxis(BlockState state) {
        return state.getValue(HORIZONTAL_FACING).getAxis();
    }

    @Override
    public boolean hasShaftTowards(LevelReader world, BlockPos pos, BlockState state, Direction face) {
        return face.getAxis() == getRotationAxis(state);
    }

    /** Sneak: forget the target. With a marker picked: aim at it. Otherwise: fly. */
    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
                                               BlockHitResult hit) {
        if (level.isClientSide)
            return InteractionResult.SUCCESS;
        withBlockEntityDo(level, pos, cannon -> {
            BlockPos picked = LaunchMarkerBlock.picked(player);
            String message;
            if (player.isShiftKeyDown()) {
                cannon.setTarget(null);
                message = "cleared";
            } else if (picked != null) {
                message = cannon.refusal(picked);
                if (message == null) {
                    cannon.setTarget(picked);
                    message = "aimed";
                }
                LaunchMarkerBlock.forget(player);
            } else {
                message = cannon.launch(player);
            }
            if (message != null)
                player.displayClientMessage(Component.translatable(Launchers.TEXT + message), true);
        });
        return InteractionResult.CONSUME;
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos from, boolean moving) {
        super.neighborChanged(state, level, pos, block, from, moving);
        if (level.isClientSide)
            return;
        boolean powered = level.hasNeighborSignal(pos);
        if (powered == state.getValue(POWERED))
            return;
        level.setBlock(pos, state.setValue(POWERED, powered), Block.UPDATE_CLIENTS);
        if (powered)
            withBlockEntityDo(level, pos, LaunchCannonBlockEntity::launchStanding);
    }

    @Override
    public Class<LaunchCannonBlockEntity> getBlockEntityClass() {
        return LaunchCannonBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends LaunchCannonBlockEntity> getBlockEntityType() {
        return Launchers.CANNON_BE.get();
    }
}
