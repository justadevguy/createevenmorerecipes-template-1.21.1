package com.more_recipes.even_more_recipes.trades;

import java.util.function.Supplier;

import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlock;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;

import net.minecraft.world.level.block.entity.BlockEntityType;

/** The block of every Trades machine: the Workshop machine block with its own block entity type ({@code typeOf}, so tier twins work). */
public class TradeBlock extends WorkshopMachineBlock<TradeBlockEntity> {

    private final Supplier<? extends BlockEntityType<? extends TradeBlockEntity>> type;

    public TradeBlock(Properties properties, Supplier<? extends BlockEntityType<? extends TradeBlockEntity>> type) {
        super(properties, false);
        this.type = type;
    }

    @Override
    public Class<TradeBlockEntity> getBlockEntityClass() {
        return TradeBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends TradeBlockEntity> getBlockEntityType() {
        return WorkshopMachines.typeOf(this, type.get());
    }
}
