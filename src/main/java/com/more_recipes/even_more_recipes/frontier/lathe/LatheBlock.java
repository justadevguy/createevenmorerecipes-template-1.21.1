package com.more_recipes.even_more_recipes.frontier.lathe;

import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlock;

import net.minecraft.world.level.block.entity.BlockEntityType;

/** The Brass Lathe (see {@link LatheBlockEntity}); there is no Compressed version. */
public class LatheBlock extends WorkshopMachineBlock<LatheBlockEntity> {

    public LatheBlock(Properties properties) {
        super(properties, false);
    }

    @Override
    public Class<LatheBlockEntity> getBlockEntityClass() {
        return LatheBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends LatheBlockEntity> getBlockEntityType() {
        return Lathes.LATHE.type().get();
    }
}
