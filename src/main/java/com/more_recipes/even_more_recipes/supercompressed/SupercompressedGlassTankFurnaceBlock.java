package com.more_recipes.even_more_recipes.supercompressed;

import java.util.function.Supplier;

import com.more_recipes.even_more_recipes.fluids.glass.GlassTankFurnaceBlock;
import com.more_recipes.even_more_recipes.fluids.glass.GlassTankFurnaceBlockEntity;

import net.minecraft.world.level.block.entity.BlockEntityType;

/** The Supercompressed Glass Tank Furnace's block: the plain furnace block answering its own block entity type. */
public class SupercompressedGlassTankFurnaceBlock extends GlassTankFurnaceBlock {

    private final Supplier<BlockEntityType<? extends GlassTankFurnaceBlockEntity>> type;

    public SupercompressedGlassTankFurnaceBlock(Properties properties, Supplier<BlockEntityType<? extends GlassTankFurnaceBlockEntity>> type) {
        super(properties);
        this.type = type;
    }

    @Override
    public BlockEntityType<? extends GlassTankFurnaceBlockEntity> getBlockEntityType() {
        return type.get();
    }
}
