package com.more_recipes.even_more_recipes.dread;

import com.simibubi.create.foundation.block.IBE;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** The gate of a Dread Gatehouse: right-click to step into the nearest Dread Sanctum, and again to step back. */
public class DreadWaygateBlock extends Block implements IBE<DreadWaygateBlockEntity> {
    private static final VoxelShape SHAPE = Shapes.or(box(0, 0, 5, 3, 16, 11), box(13, 0, 5, 16, 16, 11), box(3, 13, 5, 13, 16, 11),
        box(3, 0, 7, 13, 13, 9));

    public DreadWaygateBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level instanceof ServerLevel server && player instanceof ServerPlayer traveller
                && level.getBlockEntity(pos) instanceof DreadWaygateBlockEntity gate)
            gate.send(server, traveller);
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public Class<DreadWaygateBlockEntity> getBlockEntityClass() {
        return DreadWaygateBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends DreadWaygateBlockEntity> getBlockEntityType() {
        return DreadSpire.WAYGATE.type();
    }
}
