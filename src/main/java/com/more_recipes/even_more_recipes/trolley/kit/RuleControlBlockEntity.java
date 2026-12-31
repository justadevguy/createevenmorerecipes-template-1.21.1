package com.more_recipes.even_more_recipes.trolley.kit;

import com.more_recipes.even_more_recipes.millworks.pneumatic.TubeItem;
import com.more_recipes.even_more_recipes.trolley.RailPartBlock;
import com.more_recipes.even_more_recipes.trolley.RailPartBlockEntity;
import com.more_recipes.even_more_recipes.trolley.Trolleys;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import com.more_recipes.even_more_recipes.supply.tracking.PackageLedger;
import com.more_recipes.even_more_recipes.supply.tracking.Tracking;
import com.more_recipes.even_more_recipes.trolley.TrolleyItem;
import com.simibubi.create.content.logistics.box.PackageItem;
import net.minecraft.world.item.ItemStack;

public class RuleControlBlockEntity extends RailPartBlockEntity {

    private long darkAt;

    public RuleControlBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    private RuleControlBlock block() {
        return (RuleControlBlock) getBlockState().getBlock();
    }

    private boolean powered() {
        return getBlockState().getValue(RailPartBlock.POWERED);
    }

    @Override
    protected void onEnter(TubeItem item) {
        super.onEnter(item);
        if (!block().rule().test(item.stack, powered()))
            return;
        switch (block().does()) {
            case PULSE -> flash();
            case SCAN -> {
                for (ItemStack box : TrolleyItem.cargo(item.stack))
                    if (PackageItem.isPackage(box))
                        Tracking.record(level, box, "scanned", Tracking.place(level, worldPosition),
                            PackageLedger.Status.IN_TRANSIT);
                flash();
            }
            case HOLD -> {
                if (!powered()) {
                    hold(item);
                    flash();
                }
            }
            case BRAKE -> {
                if (!powered() && item.speed > Trolleys.BRAKE_SPEED) {
                    item.speed = Trolleys.BRAKE_SPEED;
                    resend(item);
                    flash();
                }
            }
            case BOOST -> {
                float rail = localCap();
                float cap = Trolleys.conditioned(level, rail, Trolleys.effectiveCap(rail, item.stack), item.stack);
                if (!powered() && item.speed < cap) {
                    item.speed = Math.min(cap, item.speed + Trolleys.BOOST);
                    resend(item);
                    flash();
                }
            }
        }
    }

    @Override
    protected boolean canRelease(TubeItem item) {
        return block().does() != RuleControlBlock.Does.HOLD || powered();
    }

    private void flash() {
        darkAt = level.getGameTime() + Trolleys.PULSE;
        light(true);
    }

    private void light(boolean lit) {
        BlockState state = getBlockState();
        if (state.getValue(RuleControlBlock.LIT) != lit) {
            level.setBlock(worldPosition, state.setValue(RuleControlBlock.LIT, lit), 3);
            level.updateNeighborsAt(worldPosition, state.getBlock());
        }
    }

    @Override
    protected void serverTick() {
        super.serverTick();
        if (level.getGameTime() >= darkAt && getBlockState().getValue(RuleControlBlock.LIT)
            && items.stream().noneMatch(item -> item.speed <= 0))
            light(false);
    }
}
