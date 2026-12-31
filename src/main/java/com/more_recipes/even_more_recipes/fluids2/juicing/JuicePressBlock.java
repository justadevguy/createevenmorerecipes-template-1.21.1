package com.more_recipes.even_more_recipes.fluids2.juicing;

import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlock;

import net.minecraft.world.level.block.entity.BlockEntityType;

/** Juice Press and Compressed Juice Press (see {@link JuicePressBlockEntity}). */
public class JuicePressBlock extends WorkshopMachineBlock<JuicePressBlockEntity> {

    public JuicePressBlock(Properties properties, boolean compressed) {
        super(properties, compressed);
    }

    @Override
    public Class<JuicePressBlockEntity> getBlockEntityClass() {
        return JuicePressBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends JuicePressBlockEntity> getBlockEntityType() {
        return WorkshopMachines.typeOf(this, isCompressed() ? Juicing.COMPRESSED_PRESS.type().get() : Juicing.PRESS.type().get());
    }
}
