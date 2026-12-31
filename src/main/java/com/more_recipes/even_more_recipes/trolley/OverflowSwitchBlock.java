package com.more_recipes.even_more_recipes.trolley;

import net.minecraft.world.level.block.entity.BlockEntityType;

/**
 * The Overflow Switch: trolleys keep to the main line (every exit but the marked one) as long as a station beyond it
 * would take them, and use the marked overflow exit when the main line is full or reserved. Redstone forces the overflow.
 */
public class OverflowSwitchBlock extends ExitSwitchBlock<OverflowSwitchBlockEntity> {

    public OverflowSwitchBlock(Properties properties) {
        super(properties);
    }

    @Override
    public Class<OverflowSwitchBlockEntity> getBlockEntityClass() {
        return OverflowSwitchBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends OverflowSwitchBlockEntity> getBlockEntityType() {
        return Trolleys.OVERFLOW_BE.get();
    }
}
