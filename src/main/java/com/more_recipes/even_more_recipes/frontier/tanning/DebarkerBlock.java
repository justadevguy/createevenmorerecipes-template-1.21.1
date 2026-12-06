package com.more_recipes.even_more_recipes.frontier.tanning;

import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlock;

import net.minecraft.world.level.block.entity.BlockEntityType;

/** The Debarker (see {@link DebarkerBlockEntity}). */
public class DebarkerBlock extends WorkshopMachineBlock<DebarkerBlockEntity> {

    public DebarkerBlock(Properties properties) {
        super(properties, false);
    }

    @Override
    public Class<DebarkerBlockEntity> getBlockEntityClass() {
        return DebarkerBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends DebarkerBlockEntity> getBlockEntityType() {
        return Tanning.DEBARKER.type().get();
    }
}
