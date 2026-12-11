package com.more_recipes.even_more_recipes.utility_alloys.hearth;

import com.simibubi.create.content.kinetics.base.KineticBlock;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Alloy Hearth: compact 1-block heated + kinetic alloying basin.
 * Driven by a shaft from above so a Blaze Burner or Kinetic Induction Heater can sit below.
 */
public class AlloyHearthBlock extends KineticBlock implements IBE<AlloyHearthBlockEntity> {

    private final boolean compressed;

    public AlloyHearthBlock(Properties properties, boolean compressed) {
        super(properties);
        this.compressed = compressed;
    }

    public boolean isCompressed() {
        return compressed;
    }

    @Override
    public boolean hasShaftTowards(LevelReader world, BlockPos pos, BlockState state, Direction face) {
        return face == Direction.UP;
    }

    @Override
    public Direction.Axis getRotationAxis(BlockState state) {
        return Direction.Axis.Y;
    }

    @Override
    public Class<AlloyHearthBlockEntity> getBlockEntityClass() {
        return AlloyHearthBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends AlloyHearthBlockEntity> getBlockEntityType() {
        return compressed
            ? AlloyHearths.COMPRESSED_ALLOY_HEARTH_BE.get()
            : AlloyHearths.ALLOY_HEARTH_BE.get();
    }
}
