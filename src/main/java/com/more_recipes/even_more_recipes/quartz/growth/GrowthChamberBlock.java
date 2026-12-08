package com.more_recipes.even_more_recipes.quartz.growth;

import java.util.function.Supplier;

import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlock;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * A Crystal Growth Chamber block (any tier: the block entity type is passed in). Turned by a shaft on its TOP, because
 * the heater it reads sits directly below (as with the Autoclave and the Sand Caster).
 */
public class GrowthChamberBlock extends WorkshopMachineBlock<GrowthChamberBlockEntity> {

    private final Supplier<? extends BlockEntityType<? extends GrowthChamberBlockEntity>> type;

    public GrowthChamberBlock(Properties properties, boolean compressed,
                              Supplier<? extends BlockEntityType<? extends GrowthChamberBlockEntity>> type) {
        super(properties, compressed);
        this.type = type;
    }

    @Override
    public boolean hasShaftTowards(LevelReader world, BlockPos pos, BlockState state, Direction face) {
        return face == Direction.UP;
    }

    /** The heater below may have changed its heat: look again on the next tick. */
    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos fromPos, boolean isMoving) {
        super.neighborChanged(state, level, pos, block, fromPos, isMoving);
        if (!level.isClientSide)
            withBlockEntityDo(level, pos, GrowthChamberBlockEntity::requestHeatScan);
    }

    @Override
    public Class<GrowthChamberBlockEntity> getBlockEntityClass() {
        return GrowthChamberBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends GrowthChamberBlockEntity> getBlockEntityType() {
        return type.get();
    }
}
