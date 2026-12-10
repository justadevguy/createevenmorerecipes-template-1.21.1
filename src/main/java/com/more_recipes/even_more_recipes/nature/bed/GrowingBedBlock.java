package com.more_recipes.even_more_recipes.nature.bed;

import java.util.function.Supplier;

import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlock;

import net.minecraft.world.level.block.entity.BlockEntityType;

/** Mushroom Cellar, Kelp Tank and their Compressed versions (see {@link GrowingBedBlockEntity}). */
public class GrowingBedBlock extends WorkshopMachineBlock<GrowingBedBlockEntity> {

    private final Supplier<BlockEntityType<? extends GrowingBedBlockEntity>> type;

    public GrowingBedBlock(Properties properties, boolean compressed, Supplier<BlockEntityType<? extends GrowingBedBlockEntity>> type) {
        super(properties, compressed);
        this.type = type;
    }

    @Override
    public Class<GrowingBedBlockEntity> getBlockEntityClass() {
        return GrowingBedBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends GrowingBedBlockEntity> getBlockEntityType() {
        return type.get();
    }
}
