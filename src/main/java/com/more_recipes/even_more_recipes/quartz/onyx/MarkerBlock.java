package com.more_recipes.even_more_recipes.quartz.onyx;

import java.util.function.Supplier;

import org.jetbrains.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** A block whose only job is to be listed in a {@link PosRegistry} while loaded (Sound Dampener, Onyx Ward). */
public class MarkerBlock extends Block implements EntityBlock {

    private final Supplier<BlockEntityType<? extends MarkerBlockEntity>> type;

    public MarkerBlock(Properties properties, Supplier<BlockEntityType<? extends MarkerBlockEntity>> type) {
        super(properties);
        this.type = type;
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return type.get().create(pos, state);
    }
}
