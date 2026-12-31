package com.more_recipes.even_more_recipes.measuring.panel;

import com.more_recipes.even_more_recipes.util.ItemWatcher;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * A panel with no link slots that watches the items of the block behind it (the plate sits on a belt, depot, chute,
 * chest or machine). The watcher polls; the reading is rebuilt on the panel's own timer.
 */
public abstract class SensorPanelBlockEntity extends PanelBlockEntity {

    protected final ItemWatcher watcher;

    protected SensorPanelBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, boolean fluids) {
        super(type, pos, state, 0);
        this.watcher = new ItemWatcher(fluids);
    }

    /** Items passed or arrived since the last look. */
    protected void onFlow(ItemStack stack, int count) {}

    protected BlockPos behind() {
        return worldPosition.relative(getBlockState().getValue(PanelBlock.FACING).getOpposite());
    }

    @Override
    public void tick() {
        super.tick();
        if (!(level instanceof ServerLevel server))
            return;
        Direction facing = getBlockState().getValue(PanelBlock.FACING);
        watcher.tick(server, behind(), facing, this::onFlow);
    }
}
