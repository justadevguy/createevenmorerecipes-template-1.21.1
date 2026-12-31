package com.more_recipes.even_more_recipes.util.board;

import java.util.function.Supplier;

import com.mojang.serialization.MapCodec;
import com.more_recipes.even_more_recipes.supply.control.RulesBlock;
import com.more_recipes.even_more_recipes.supply.control.RulesBlockEntity;
import com.more_recipes.even_more_recipes.supply.control.SchedulerBlockEntity;
import com.more_recipes.even_more_recipes.util.screen.ScreenPackets;
import com.simibubi.create.foundation.block.IBE;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/** An alarm or order board of tools/tables/boards_table.py, linked to a stock network like the Stock Alarm Panel. */
public class BoardBlock extends RulesBlock implements IBE<RulesBlockEntity> {

    public final BoardSpec spec;
    private final Supplier<BlockEntityType<? extends RulesBlockEntity>> type;
    private final MapCodec<BoardBlock> codec;

    public BoardBlock(Properties properties, BoardSpec spec, Supplier<BlockEntityType<? extends RulesBlockEntity>> type) {
        super(properties);
        this.spec = spec;
        this.type = type;
        this.codec = simpleCodec(p -> new BoardBlock(p, spec, type));
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return codec;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (player instanceof ServerPlayer server && level.getBlockEntity(pos) instanceof BoardPress host && host.mayUse(player))
            ScreenPackets.open(server, pos, host);
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos fromPos, boolean moving) {
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof SchedulerBlockEntity be)
            be.redstone(level.hasNeighborSignal(pos));
    }

    @Override
    protected boolean isSignalSource(BlockState state) {
        return !spec.orders();
    }

    @Override
    protected int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return level.getBlockEntity(pos) instanceof AlarmBoardBlockEntity be ? be.signal() : 0;
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return !spec.orders();
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof AlarmBoardBlockEntity be ? Math.min(15, be.alarms()) : 0;
    }

    @Override
    public Class<RulesBlockEntity> getBlockEntityClass() {
        return RulesBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends RulesBlockEntity> getBlockEntityType() {
        return type.get();
    }
}
