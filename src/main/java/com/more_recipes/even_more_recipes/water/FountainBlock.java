package com.more_recipes.even_more_recipes.water;

import java.util.function.Supplier;

import com.more_recipes.even_more_recipes.util.device.DeviceBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/** A Fountain or Cooler: an empty hand takes a drink from its tank. */
public class FountainBlock extends DeviceBlock<FountainBlockEntity> {
    public FountainBlock(Properties properties, Supplier<BlockEntityType<? extends FountainBlockEntity>> type) {
        super(properties, FountainBlockEntity.class, type);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level.getBlockEntity(pos) instanceof FountainBlockEntity fountain && fountain.drink(player))
            return InteractionResult.sidedSuccess(level.isClientSide);
        return super.useWithoutItem(state, level, pos, player, hit);
    }
}
