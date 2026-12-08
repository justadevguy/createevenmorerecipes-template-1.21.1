package com.more_recipes.even_more_recipes.quartz.onyx;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Lists its position in a {@link PosRegistry} from {@code onLoad} until it is removed or its chunk unloads. A
 * client-only marker (the Sound Dampener) registers only on the logical client, a server one (the Onyx Ward) only on
 * the server, so an integrated server never mixes the two.
 */
public class MarkerBlockEntity extends BlockEntity {

    private final PosRegistry registry;
    private final boolean clientSide;

    public MarkerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, PosRegistry registry, boolean clientSide) {
        super(type, pos, state);
        this.registry = registry;
        this.clientSide = clientSide;
    }

    @Override
    public void onLoad() {
        super.onLoad();
        if (level != null && level.isClientSide == clientSide)
            registry.add(level, worldPosition);
    }

    @Override
    public void setRemoved() {
        super.setRemoved();
        if (level != null)
            registry.remove(level, worldPosition);
    }

    @Override
    public void onChunkUnloaded() {
        super.onChunkUnloaded();
        if (level != null)
            registry.remove(level, worldPosition);
    }
}
