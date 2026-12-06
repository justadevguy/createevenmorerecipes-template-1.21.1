package com.more_recipes.even_more_recipes.frontier.jaw_crusher;

import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlock;

import net.minecraft.world.level.block.entity.BlockEntityType;

/** Jaw Crusher and Compressed Jaw Crusher (see {@link JawCrusherBlockEntity}). */
public class JawCrusherBlock extends WorkshopMachineBlock<JawCrusherBlockEntity> {

    public JawCrusherBlock(Properties properties, boolean compressed) {
        super(properties, compressed);
    }

    @Override
    public Class<JawCrusherBlockEntity> getBlockEntityClass() {
        return JawCrusherBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends JawCrusherBlockEntity> getBlockEntityType() {
        return isCompressed() ? JawCrushers.COMPRESSED_CRUSHER.type().get() : JawCrushers.CRUSHER.type().get();
    }
}
