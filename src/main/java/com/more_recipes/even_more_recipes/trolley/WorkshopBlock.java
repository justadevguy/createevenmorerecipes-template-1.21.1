package com.more_recipes.even_more_recipes.trolley;

import java.util.function.Supplier;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The block of the workshop machines (assembler, painter, programmer, dumper, loader, inserter, ejector): a Loading
 * Station with its own block entity type. A fixed mode, when given, cannot be wrenched into the other one.
 */
public class WorkshopBlock extends LoadingStationBlock {

    private final Supplier<BlockEntityType<? extends LoadingStationBlockEntity>> type;
    private final boolean toggles;

    public WorkshopBlock(Properties properties, StationMode mode, boolean toggles,
                         Supplier<BlockEntityType<? extends LoadingStationBlockEntity>> type) {
        super(properties);
        this.type = type;
        this.toggles = toggles;
        registerDefaultState(defaultBlockState().setValue(MODE, mode));
    }

    @Override
    public InteractionResult onWrenched(BlockState state, UseOnContext context) {
        return toggles ? super.onWrenched(state, context) : InteractionResult.PASS;
    }

    @Override
    public BlockEntityType<? extends LoadingStationBlockEntity> getBlockEntityType() {
        return type.get();
    }
}
