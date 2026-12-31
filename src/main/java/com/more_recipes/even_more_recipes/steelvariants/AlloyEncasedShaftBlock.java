package com.more_recipes.even_more_recipes.steelvariants;

import java.util.function.Supplier;

import com.more_recipes.even_more_recipes.util.MetalDecorSet;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.content.kinetics.simpleRelays.encased.EncasedShaftBlock;

import net.minecraft.world.level.block.entity.BlockEntityType;

/** Create's Encased Shaft under one of the variant casings, with its set's own block entity type. */
public class AlloyEncasedShaftBlock extends EncasedShaftBlock {

    private final Supplier<MetalDecorSet<AlloyEncasedShaftBlock, AlloyEncasedCogwheelBlock>> set;

    public AlloyEncasedShaftBlock(Properties properties, Supplier<MetalDecorSet<AlloyEncasedShaftBlock, AlloyEncasedCogwheelBlock>> set) {
        super(properties, () -> set.get().casing.get());
        this.set = set;
    }

    @Override
    public BlockEntityType<? extends KineticBlockEntity> getBlockEntityType() {
        return set.get().shaftBe.get();
    }
}
