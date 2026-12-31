package com.more_recipes.even_more_recipes.workshop.screening;

import com.more_recipes.even_more_recipes.workshop.meshes.MeshRackBlock;
import com.more_recipes.even_more_recipes.workshop.meshes.MeshRackBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;

public class MeshChangerBlock extends MeshRackBlock {

    public MeshChangerBlock(Properties properties) {
        super(properties);
    }

    @Override
    public BlockEntityType<? extends MeshRackBlockEntity> getBlockEntityType() {
        return Screening.CHANGER.type();
    }
}
