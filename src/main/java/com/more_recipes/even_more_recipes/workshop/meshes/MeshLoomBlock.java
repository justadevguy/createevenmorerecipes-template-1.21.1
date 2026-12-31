package com.more_recipes.even_more_recipes.workshop.meshes;

import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlock;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;

import net.minecraft.world.level.block.entity.BlockEntityType;

/** The Mesh Loom (see {@link MeshLoomBlockEntity}). */
public class MeshLoomBlock extends WorkshopMachineBlock<MeshLoomBlockEntity> {

    public MeshLoomBlock(Properties properties) {
        super(properties, false);
    }

    @Override
    public Class<MeshLoomBlockEntity> getBlockEntityClass() {
        return MeshLoomBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends MeshLoomBlockEntity> getBlockEntityType() {
        return WorkshopMachines.typeOf(this, MeshUpkeep.LOOM.type().get());
    }
}
