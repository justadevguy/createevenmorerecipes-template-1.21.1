package com.more_recipes.even_more_recipes.gemworks;

import java.util.function.Supplier;

import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlock;

import net.minecraft.core.BlockPos;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;

import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * A Gemworks lab machine block (HPHT Press, CVD Reactor; the block entity class and type are passed in). Turned by a
 * shaft on its TOP, because the heater it reads sits directly below (as with the Autoclave and the Growth Chamber).
 */
public class GemMachineBlock<BE extends GemMachineBlockEntity<?>> extends WorkshopMachineBlock<BE> {

    private final Class<BE> beClass;
    private final Supplier<? extends BlockEntityType<? extends BE>> type;

    public GemMachineBlock(Properties properties, Class<BE> beClass, Supplier<? extends BlockEntityType<? extends BE>> type) {
        super(properties, false);
        this.beClass = beClass;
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
            withBlockEntityDo(level, pos, GemMachineBlockEntity::requestHeatScan);
    }

    @Override
    public Class<BE> getBlockEntityClass() {
        return beClass;
    }

    @Override
    public BlockEntityType<? extends BE> getBlockEntityType() {
        // A Compressed / Supercompressed twin answers its own type (the block entity class stays the plain machine's)
        return WorkshopMachines.typeOf(this, type.get());
    }
}
