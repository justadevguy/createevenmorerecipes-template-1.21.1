package com.more_recipes.even_more_recipes.pyro.safety;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** No data and no ticker: it only exists so the Firebreak registers itself in {@link Firebreaks} when its chunk loads. */
public class FirebreakBlockEntity extends BlockEntity {

    public FirebreakBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void onLoad() {
        super.onLoad();
        if (level != null)
            Firebreaks.add(level, worldPosition);
    }

    @Override
    public void setRemoved() {
        if (level != null)
            Firebreaks.remove(level, worldPosition);
        super.setRemoved();
    }

    @Override
    public void onChunkUnloaded() {
        if (level != null)
            Firebreaks.remove(level, worldPosition);
        super.onChunkUnloaded();
    }
}
