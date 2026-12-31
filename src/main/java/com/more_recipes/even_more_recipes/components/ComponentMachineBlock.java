package com.more_recipes.even_more_recipes.components;

import com.more_recipes.even_more_recipes.bitsbobs.BitsMachineBlock;
import com.more_recipes.even_more_recipes.bitsbobs.BitsMachineBlockEntity;

import net.minecraft.world.level.block.entity.BlockEntityType;

/** A component machine (Component Assembler, Precision Assembler): a Bits &amp; Bobs machine block with its own block entity type. */
public class ComponentMachineBlock extends BitsMachineBlock {

    private final String machineId;

    public ComponentMachineBlock(Properties properties, String id) {
        super(properties, id);
        this.machineId = id;
    }

    @Override
    public BlockEntityType<? extends BitsMachineBlockEntity> getBlockEntityType() {
        return Components.MACHINES.get(machineId).type().get();
    }
}
