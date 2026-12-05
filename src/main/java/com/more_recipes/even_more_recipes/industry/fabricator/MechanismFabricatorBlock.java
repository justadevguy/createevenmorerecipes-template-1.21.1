package com.more_recipes.even_more_recipes.industry.fabricator;

import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlock;

import net.minecraft.world.level.block.entity.BlockEntityType;

/** The Mechanism Fabricator (see {@link MechanismFabricatorBlockEntity}). */
public class MechanismFabricatorBlock extends WorkshopMachineBlock<MechanismFabricatorBlockEntity> {

    public MechanismFabricatorBlock(Properties properties) {
        super(properties, false);
    }

    @Override
    public Class<MechanismFabricatorBlockEntity> getBlockEntityClass() {
        return MechanismFabricatorBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends MechanismFabricatorBlockEntity> getBlockEntityType() {
        return Fabricators.FABRICATOR.type().get();
    }
}
