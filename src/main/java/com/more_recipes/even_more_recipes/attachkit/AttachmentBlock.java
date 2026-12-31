package com.more_recipes.even_more_recipes.attachkit;

import java.util.function.Supplier;

import com.more_recipes.even_more_recipes.logext.LogExtBlock;
import com.more_recipes.even_more_recipes.logext.LogExtBlockEntity;
import com.more_recipes.even_more_recipes.logext.LogExtKind;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** A thin plate on a host block; a redstone signal pauses it (and is what an "eject" plate waits for). */
public class AttachmentBlock extends LogExtBlock {

    private final boolean signals;

    public AttachmentBlock(Properties properties, LogExtKind kind, boolean signals,
                           Supplier<? extends BlockEntityType<? extends LogExtBlockEntity>> type) {
        super(properties, kind, type);
        this.signals = signals;
    }

    @Override
    protected boolean isSignalSource(BlockState state) {
        return signals;
    }

    @Override
    protected int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        if (!signals || direction == state.getValue(FACING).getOpposite())
            return 0;
        return level.getBlockEntity(pos) instanceof LogExtBlockEntity extension ? extension.redstoneSignal() : 0;
    }
}
