package com.more_recipes.even_more_recipes.postal.frog;

import com.more_recipes.even_more_recipes.compressed_frogport.CompressedFrogportBlock;
import com.simibubi.create.content.logistics.packagePort.frogport.FrogportBlockEntity;

import net.minecraft.world.level.block.entity.BlockEntityType;

/**
 * A frogport of the Postal frogport family (Long-Tongue tiers, Painted Frogports). Extending the Compressed Frogport keeps every
 * widened frogport check (chain targets, placement reach, packager placement); {@link #skin()} names the recoloured partials the
 * renderer and visual mixins swap in (the block id, which is also the model folder).
 */
public class PostalFrogportBlock extends CompressedFrogportBlock {

    private final String skin;
    private final int reach;

    /** @param reach placement reach in blocks; 0 keeps Create's {@code packagePortRange} (Painted Frogports). */
    public PostalFrogportBlock(Properties properties, String skin, int reach) {
        super(properties);
        this.skin = skin;
        this.reach = reach;
    }

    public String skin() {
        return skin;
    }

    @Override
    public int reach() {
        return reach;
    }

    @Override
    public BlockEntityType<? extends FrogportBlockEntity> getBlockEntityType() {
        return PostalFrogs.FROGPORT_BE.get();
    }
}
