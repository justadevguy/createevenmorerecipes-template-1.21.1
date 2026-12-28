package com.more_recipes.even_more_recipes.ruins;

import com.simibubi.create.foundation.block.IBE;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/** The centre of the Proving Grounds: strike it to fight the waves it holds. Its waves are saved in its block entity. */
public class WarDrumBlock extends Block implements IBE<WarDrumBlockEntity> {
    public WarDrumBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level.isClientSide)
            return InteractionResult.SUCCESS;
        withBlockEntityDo(level, pos, drum -> drum.strike(player));
        return InteractionResult.CONSUME;
    }

    @Override
    public Class<WarDrumBlockEntity> getBlockEntityClass() {
        return WarDrumBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends WarDrumBlockEntity> getBlockEntityType() {
        return Ruins.WAR_DRUM.type();
    }
}
