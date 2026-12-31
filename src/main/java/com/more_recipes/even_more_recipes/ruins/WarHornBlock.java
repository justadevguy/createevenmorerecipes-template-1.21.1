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

/** A War Horn: blow it to call an Iron Legion assault on where it stands. Three horns, three sizes of siege. */
public class WarHornBlock extends Block implements IBE<SiegeHornBlockEntity> {
    public final int tier;

    public WarHornBlock(Properties properties, int tier) {
        super(properties);
        this.tier = tier;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level.isClientSide)
            return InteractionResult.SUCCESS;
        withBlockEntityDo(level, pos, horn -> horn.strike(player));
        return InteractionResult.CONSUME;
    }

    /** Breaking the horn calls the siege off. */
    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState next, boolean moving) {
        IBE.onRemove(state, level, pos, next);
    }

    @Override
    public Class<SiegeHornBlockEntity> getBlockEntityClass() {
        return SiegeHornBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends SiegeHornBlockEntity> getBlockEntityType() {
        return Ruins.HORN_ENTITY.get();
    }
}
