package com.more_recipes.even_more_recipes.trolley;

import net.minecraft.world.level.block.entity.BlockEntityType;

/**
 * The Address Switch: a Rail Switch sorting by stock address. Its filter slot takes a Package Filter or an Order Ticket;
 * trolleys addressed to it (Address Plate, name or package) leave through the marked {@code output}, others do not.
 */
public class AddressSwitchBlock extends ExitSwitchBlock<AddressSwitchBlockEntity> {

    public AddressSwitchBlock(Properties properties) {
        super(properties);
    }

    @Override
    public Class<AddressSwitchBlockEntity> getBlockEntityClass() {
        return AddressSwitchBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends AddressSwitchBlockEntity> getBlockEntityType() {
        return Trolleys.ADDRESS_SWITCH_BE.get();
    }
}
