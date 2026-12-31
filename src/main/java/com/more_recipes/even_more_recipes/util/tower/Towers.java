package com.more_recipes.even_more_recipes.util.tower;

import java.util.concurrent.atomic.AtomicReference;

import com.more_recipes.even_more_recipes.util.BlockKit;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import net.minecraft.world.level.material.MapColor;

/** Registers a tank or store of tools/tables/towers_table.py with its own block entity type. */
public final class Towers {

    private Towers() {}

    public static void fluid(TowerSpec spec, MapColor colour) {
        AtomicReference<BlockKit<TowerBlock<FluidTowerBlockEntity>, FluidTowerBlockEntity>> kit = new AtomicReference<>();
        kit.set(BlockKit.block(spec.id(), p -> new TowerBlock<>(p, spec, FluidTowerBlockEntity.class, () -> kit.get().type()),
                WorkshopMachines.properties(colour))
            .entity(FluidTowerBlockEntity::new)
            .fluids(be -> be.fluidHandler())
            .tab());
    }

    public static void items(TowerSpec spec, MapColor colour) {
        items(spec, colour, -1);
    }

    /** As {@link #items(TowerSpec, MapColor)} with its own blast resistance (negative: the default). */
    public static void items(TowerSpec spec, MapColor colour, float resistance) {
        AtomicReference<BlockKit<TowerBlock<ItemTowerBlockEntity>, ItemTowerBlockEntity>> kit = new AtomicReference<>();
        kit.set(BlockKit.block(spec.id(), p -> new TowerBlock<>(p, spec, ItemTowerBlockEntity.class, () -> kit.get().type()),
                resistance < 0 ? WorkshopMachines.properties(colour)
                : WorkshopMachines.properties(colour).explosionResistance(resistance))
            .entity(ItemTowerBlockEntity::new)
            .items(be -> be.itemHandler())
            .tab());
    }
}
