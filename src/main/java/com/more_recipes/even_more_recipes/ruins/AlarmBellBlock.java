package com.more_recipes.even_more_recipes.ruins;

import com.simibubi.create.foundation.block.IBE;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** An alarm bell of the Iron Legion: it calls soldiers while players are near. Break it to stop the reinforcements. */
public class AlarmBellBlock extends Block implements IBE<AlarmBellBlockEntity> {
    private static final VoxelShape SHAPE = Block.box(2, 0, 2, 14, 16, 14);

    public AlarmBellBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        if (player instanceof ServerPlayer server && !server.isCreative())
            Ruins.award(server, "war_ruins/silence");
        return super.playerWillDestroy(level, pos, state, player);
    }

    @Override
    public Class<AlarmBellBlockEntity> getBlockEntityClass() {
        return AlarmBellBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends AlarmBellBlockEntity> getBlockEntityType() {
        return Ruins.ALARM_BELL.type();
    }
}
