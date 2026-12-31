package com.more_recipes.even_more_recipes.steelvariants;

import java.util.function.Supplier;

import com.more_recipes.even_more_recipes.util.MetalDecorSet;
import com.simibubi.create.content.kinetics.simpleRelays.SimpleKineticBlockEntity;
import com.simibubi.create.content.kinetics.simpleRelays.encased.EncasedCogwheelBlock;

import net.minecraft.world.level.block.entity.BlockEntityType;

/** Create's Encased Cogwheel / Large Cogwheel under one of the variant casings, with its set's own block entity types. */
public class AlloyEncasedCogwheelBlock extends EncasedCogwheelBlock {

    private final Supplier<MetalDecorSet<AlloyEncasedShaftBlock, AlloyEncasedCogwheelBlock>> set;

    public AlloyEncasedCogwheelBlock(Properties properties, boolean large,
                                     Supplier<MetalDecorSet<AlloyEncasedShaftBlock, AlloyEncasedCogwheelBlock>> set) {
        super(properties, large, () -> set.get().casing.get());
        this.set = set;
    }

    @Override
    public BlockEntityType<? extends SimpleKineticBlockEntity> getBlockEntityType() {
        return isLarge ? set.get().largeCogwheelBe.get() : set.get().cogwheelBe.get();
    }
}
