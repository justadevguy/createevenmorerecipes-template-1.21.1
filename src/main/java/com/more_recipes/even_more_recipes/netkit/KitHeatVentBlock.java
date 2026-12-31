package com.more_recipes.even_more_recipes.netkit;

import java.util.function.Supplier;

import com.more_recipes.even_more_recipes.pyro.heat.HeatVentBlock;
import com.more_recipes.even_more_recipes.pyro.heat.HeatVentBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;

/** The vent of a heat line from networks_table.py, with its own superheat reach. */
public class KitHeatVentBlock extends HeatVentBlock {

    private final int superheat;
    private final Supplier<? extends BlockEntityType<? extends HeatVentBlockEntity>> type;

    public KitHeatVentBlock(Properties properties, int superheat, Supplier<? extends BlockEntityType<? extends HeatVentBlockEntity>> type) {
        super(properties);
        this.superheat = superheat;
        this.type = type;
    }

    @Override
    public int superheatReach() {
        return superheat;
    }

    @Override
    public BlockEntityType<? extends HeatVentBlockEntity> getBlockEntityType() {
        return type.get();
    }
}
