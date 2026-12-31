package com.more_recipes.even_more_recipes.fluids.plastics;

import java.util.function.Supplier;

import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlock;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopRecipeType;

import net.minecraft.world.level.block.entity.BlockEntityType;

/** A plastics machine; {@link #recipes} tells the shared block entity which recipes it runs. */
public class PlasticBlock extends WorkshopMachineBlock<PlasticBlockEntity> {

    private final Supplier<? extends BlockEntityType<? extends PlasticBlockEntity>> type;
    final Supplier<WorkshopRecipeType> recipes;

    public PlasticBlock(Properties properties, boolean compressed,
                        Supplier<? extends BlockEntityType<? extends PlasticBlockEntity>> type,
                        Supplier<WorkshopRecipeType> recipes) {
        super(properties, compressed);
        this.type = type;
        this.recipes = recipes;
    }

    @Override
    public Class<PlasticBlockEntity> getBlockEntityClass() {
        return PlasticBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends PlasticBlockEntity> getBlockEntityType() {
        return WorkshopMachines.typeOf(this, type.get());
    }
}
