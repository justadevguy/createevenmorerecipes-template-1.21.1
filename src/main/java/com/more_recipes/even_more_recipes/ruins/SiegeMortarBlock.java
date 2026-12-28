package com.more_recipes.even_more_recipes.ruins;

import com.simibubi.create.foundation.block.IBE;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/** A Legion siege mortar: shells players who cross open ground near it. Break it to silence it. */
public class SiegeMortarBlock extends Block implements IBE<SiegeMortarBlockEntity> {
    private static final VoxelShape SHAPE = Block.box(1, 0, 1, 15, 12, 15);

    public SiegeMortarBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        if (player instanceof ServerPlayer server && !server.isCreative())
            Ruins.award(server, "war_ruins/counter_battery");
        return super.playerWillDestroy(level, pos, state, player);
    }

    @Override
    public Class<SiegeMortarBlockEntity> getBlockEntityClass() {
        return SiegeMortarBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends SiegeMortarBlockEntity> getBlockEntityType() {
        return Ruins.SIEGE_MORTAR.type();
    }
}
