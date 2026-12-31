package com.more_recipes.even_more_recipes.indlog.andon;

import java.util.List;

import com.more_recipes.even_more_recipes.network.port.ProductionPortBlockEntity;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Andon Tower: shows the worst state of the Production Ports (Line Feeders, Fluid Production Ports) it touches:
 * green when they are running, amber when one is starved for stock, red when one is blocked (its output has waited
 * for the Frogport) or cannot run at all. Dark with no port next to it. It reads up to six neighbours every
 * {@link #REFRESH} ticks and only rewrites its block state when the colour changes.
 */
public class AndonTowerBlockEntity extends SmartBlockEntity {

    public static final int REFRESH = 10;

    private int timer;

    public AndonTowerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        timer = Math.floorMod(pos.hashCode(), REFRESH);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {}

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide || ++timer < REFRESH)
            return;
        timer = 0;
        AndonLight light = AndonLight.OFF;
        for (Direction side : Direction.values())
            if (level.getBlockEntity(worldPosition.relative(side)) instanceof ProductionPortBlockEntity port)
                light = worse(light, of(port));
        BlockState state = getBlockState();
        if (state.getValue(AndonTowerBlock.LIGHT) != light)
            level.setBlock(worldPosition, state.setValue(AndonTowerBlock.LIGHT, light), 3);
    }

    /** The lamp for one port. */
    public static AndonLight of(ProductionPortBlockEntity port) {
        if (port.isOutputBlocked())
            return AndonLight.RED;
        return switch (port.status()) {
            case NO_MACHINE, NO_PRODUCT, NO_RECIPE, NO_FROGPORT -> AndonLight.RED;
            case MISSING -> AndonLight.AMBER;
            case STOCKED, REQUESTED, PAUSED, OUTPUT_ONLY -> AndonLight.GREEN;
        };
    }

    private static AndonLight worse(AndonLight a, AndonLight b) {
        return a.ordinal() >= b.ordinal() ? a : b;
    }
}
