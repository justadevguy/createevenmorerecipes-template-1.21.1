package com.more_recipes.even_more_recipes.frontier.tanning;

import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlock;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;

import net.minecraft.world.level.block.entity.BlockEntityType;

/** The Tanning Vat (see {@link TanningVatBlockEntity}). */
public class TanningVatBlock extends WorkshopMachineBlock<TanningVatBlockEntity> {

    public TanningVatBlock(Properties properties) {
        super(properties, false);
    }

    @Override
    public Class<TanningVatBlockEntity> getBlockEntityClass() {
        return TanningVatBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends TanningVatBlockEntity> getBlockEntityType() {
        return WorkshopMachines.typeOf(this, Tanning.TANNING_VAT.type().get());
    }
}
