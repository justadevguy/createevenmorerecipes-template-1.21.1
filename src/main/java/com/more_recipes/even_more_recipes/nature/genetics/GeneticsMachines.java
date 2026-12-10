package com.more_recipes.even_more_recipes.nature.genetics;

import java.util.List;

import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines.Machine;

import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

/** Nature stage 5: the Seed Sorter and the Cross-breeder, base and Compressed. See {@link Genetics} and {@link GeneticsBlockEntity}. */
public final class GeneticsMachines {

    public static final Machine<GeneticsBlock, GeneticsBlockEntity> SORTER = machine("seed_sorter", false, false, MapColor.COLOR_GREEN);
    public static final Machine<GeneticsBlock, GeneticsBlockEntity> COMPRESSED_SORTER = machine("compressed_seed_sorter", false, true, MapColor.PLANT);
    public static final Machine<GeneticsBlock, GeneticsBlockEntity> BREEDER = machine("cross_breeder", true, false, MapColor.COLOR_PINK);
    public static final Machine<GeneticsBlock, GeneticsBlockEntity> COMPRESSED_BREEDER = machine("compressed_cross_breeder", true, true, MapColor.CRIMSON_NYLIUM);

    private GeneticsMachines() {}

    private static Machine<GeneticsBlock, GeneticsBlockEntity> machine(String id, boolean breeder, boolean compressed, MapColor colour) {
        Machine<GeneticsBlock, GeneticsBlockEntity>[] self = new Machine[1];
        self[0] = WorkshopMachines.register(id, props -> new GeneticsBlock(props, () -> self[0].type().get()),
            (type, pos, state) -> new GeneticsBlockEntity(type, pos, state, breeder, compressed), WorkshopMachines.properties(colour));
        return self[0];
    }

    public static List<Machine<GeneticsBlock, GeneticsBlockEntity>> all() {
        return List.of(SORTER, COMPRESSED_SORTER, BREEDER, COMPRESSED_BREEDER);
    }

    public static void init() {}

    public static void commonSetup() {
        WorkshopMachines.stress(SORTER.block(), GeneticsBlockEntity.STRESS_IMPACT, false);
        WorkshopMachines.stress(BREEDER.block(), GeneticsBlockEntity.STRESS_IMPACT, false);
        WorkshopMachines.stress(COMPRESSED_SORTER.block(), GeneticsBlockEntity.STRESS_IMPACT, true);
        WorkshopMachines.stress(COMPRESSED_BREEDER.block(), GeneticsBlockEntity.STRESS_IMPACT, true);
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        for (Machine<GeneticsBlock, GeneticsBlockEntity> machine : all())
            event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, machine.type().get(),
                (be, side) -> side == Direction.DOWN ? null : be.handler());
    }

    public static List<ItemStack> tabItems() {
        return all().stream().map(Machine::stack).toList();
    }
}
