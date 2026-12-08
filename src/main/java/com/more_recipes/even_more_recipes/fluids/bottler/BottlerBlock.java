package com.more_recipes.even_more_recipes.fluids.bottler;

import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlock;

import net.minecraft.world.level.block.entity.BlockEntityType;

/** The Bottling Machine (see {@link BottlerBlockEntity}). */
public class BottlerBlock extends WorkshopMachineBlock<BottlerBlockEntity> {

    public BottlerBlock(Properties properties) {
        super(properties, false);
    }

    @Override
    public Class<BottlerBlockEntity> getBlockEntityClass() {
        return BottlerBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends BottlerBlockEntity> getBlockEntityType() {
        return Bottlers.BOTTLER.type().get();
    }
}
