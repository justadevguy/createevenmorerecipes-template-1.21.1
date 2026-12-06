package com.more_recipes.even_more_recipes.hardware.coil;

import java.util.function.Supplier;

import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlock;

import net.minecraft.world.level.block.entity.BlockEntityType;

/** A Coil Winder block (any tier: the block entity type is passed in). See {@link CoilWinderBlockEntity}. */
public class CoilWinderBlock extends WorkshopMachineBlock<CoilWinderBlockEntity> {

    private final Supplier<? extends BlockEntityType<? extends CoilWinderBlockEntity>> type;

    public CoilWinderBlock(Properties properties, boolean compressed,
                           Supplier<? extends BlockEntityType<? extends CoilWinderBlockEntity>> type) {
        super(properties, compressed);
        this.type = type;
    }

    @Override
    public Class<CoilWinderBlockEntity> getBlockEntityClass() {
        return CoilWinderBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends CoilWinderBlockEntity> getBlockEntityType() {
        return type.get();
    }
}
