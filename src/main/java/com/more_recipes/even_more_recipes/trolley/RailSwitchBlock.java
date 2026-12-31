package com.more_recipes.even_more_recipes.trolley;

import net.minecraft.world.level.block.entity.BlockEntityType;

/**
 * The Rail Switch: trolleys leave it through its other connections, or through the {@code output} side (a wrench click
 * on a face marks it) when redstone powers it or its filter matches something in the trolley's cargo.
 */
public class RailSwitchBlock extends ExitSwitchBlock<RailSwitchBlockEntity> {

    public RailSwitchBlock(Properties properties) {
        super(properties);
    }

    @Override
    public Class<RailSwitchBlockEntity> getBlockEntityClass() {
        return RailSwitchBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends RailSwitchBlockEntity> getBlockEntityType() {
        return Trolleys.SWITCH_BE.get();
    }
}
