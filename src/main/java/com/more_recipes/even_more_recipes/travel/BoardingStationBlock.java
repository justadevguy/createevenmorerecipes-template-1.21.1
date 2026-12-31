package com.more_recipes.even_more_recipes.travel;

import com.more_recipes.even_more_recipes.trolley.RailPartBlock;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.VoxelShape;

/** The Boarding Station: a rail part that opens the destination picker (empty hand or a seat) and stocks seats. */
public class BoardingStationBlock extends RailPartBlock<BoardingStationBlockEntity> {

    private static final VoxelShape CORE = Block.box(3, 3, 3, 13, 13, 13);

    public BoardingStationBlock(Properties properties) {
        super(properties);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return withConnections(defaultBlockState(), context.getLevel(), context.getClickedPos());
    }

    @Override
    protected VoxelShape coreShape(BlockState state) {
        return CORE;
    }

    /** Empty hand: pick a destination; sneaking: take a spare seat. A held seat goes through {@link RiderSeatItem}. */
    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level.getBlockEntity(pos) instanceof BoardingStationBlockEntity station && player instanceof ServerPlayer server) {
            if (player.isShiftKeyDown())
                station.giveTo(player);
            else
                RiderPackets.openPicker(server, station);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public Class<BoardingStationBlockEntity> getBlockEntityClass() {
        return BoardingStationBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends BoardingStationBlockEntity> getBlockEntityType() {
        return Travel.BOARDING_BE.get();
    }
}
