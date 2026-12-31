package com.more_recipes.even_more_recipes.workshop.screening;

import com.more_recipes.even_more_recipes.workshop.meshes.MeshRackBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import com.more_recipes.even_more_recipes.workshop.sifter.SifterBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;

/** A Mesh Rack that also changes the meshes of the Sifters touching it (see SifterBlockEntity#changeMeshes). */
public class MeshChangerBlockEntity extends MeshRackBlockEntity {

    public MeshChangerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        setLazyTickRate(10);
    }

    @Override
    public void lazyTick() {
        super.lazyTick();
        if (level == null || level.isClientSide)
            return;
        for (Direction side : Direction.values())
            if (level.getBlockEntity(worldPosition.relative(side)) instanceof SifterBlockEntity sifter)
                sifter.changeMeshes(inventory);
    }
}
