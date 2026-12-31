package com.more_recipes.even_more_recipes.nature.farm;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.compressed_kinetics.CompressionTier;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines.Machine;

import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

/**
 * A farm or animal machine with its Compressed and Supercompressed versions from one line (tools/tables/farm_table.py writes it):
 * shaft below, reach and speed as the other farm machines ({@link CropAreaBlockEntity}).
 */
public final class FarmKit {

    public record Tiers(Machine<CropAreaBlock<FarmWorkBlockEntity>, FarmWorkBlockEntity> plain,
                        Machine<CropAreaBlock<FarmWorkBlockEntity>, FarmWorkBlockEntity> compressed,
                        Machine<CropAreaBlock<FarmWorkBlockEntity>, FarmWorkBlockEntity> supercompressed) {
        public List<Machine<CropAreaBlock<FarmWorkBlockEntity>, FarmWorkBlockEntity>> machines() {
            return List.of(plain, compressed, supercompressed);
        }
    }

    private static final List<Tiers> ALL = new ArrayList<>();

    private FarmKit() {}

    public static Tiers machine(String id, FarmWork work, MapColor colour) {
        Tiers tiers = new Tiers(register(id, CompressionTier.NONE, work, colour),
            register("compressed_" + id, CompressionTier.COMPRESSED, work, colour),
            register("supercompressed_" + id, CompressionTier.SUPER, work, colour));
        ALL.add(tiers);
        return tiers;
    }

    private static Machine<CropAreaBlock<FarmWorkBlockEntity>, FarmWorkBlockEntity> register(String id, CompressionTier tier,
                                                                                            FarmWork work, MapColor colour) {
        @SuppressWarnings("unchecked")
        Machine<CropAreaBlock<FarmWorkBlockEntity>, FarmWorkBlockEntity>[] machine = new Machine[1];
        java.util.function.Function<net.minecraft.world.level.block.state.BlockBehaviour.Properties, CropAreaBlock<FarmWorkBlockEntity>> block =
            props -> new CropAreaBlock<>(props, FarmWorkBlockEntity.class, () -> machine[0].type().get());
        WorkshopMachines.BlockEntityFactory<FarmWorkBlockEntity> entity =
            (type, pos, state) -> new FarmWorkBlockEntity(type, pos, state, tier.isCompressed(), work);
        machine[0] = tier == CompressionTier.SUPER
            ? WorkshopMachines.registerSuper(id, block, entity, WorkshopMachines.properties(colour))
            : WorkshopMachines.register(id, block, entity, WorkshopMachines.properties(colour));
        return machine[0];
    }

    public static List<Tiers> all() {
        return ALL;
    }

    public static void commonSetup() {
        for (Tiers tiers : ALL) {
            WorkshopMachines.stress(tiers.plain().block(), CropAreaBlockEntity.STRESS_IMPACT, false);
            WorkshopMachines.stress(tiers.compressed().block(), CropAreaBlockEntity.STRESS_IMPACT, true);
            WorkshopMachines.stressSuper(tiers.supercompressed().block(), CropAreaBlockEntity.STRESS_IMPACT);
        }
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        for (Tiers tiers : ALL)
            for (var machine : tiers.machines())
                event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, machine.type().get(),
                    (be, side) -> side == Direction.DOWN ? null : be.handler());
    }

    public static List<ItemStack> tabItems() {
        List<ItemStack> items = new ArrayList<>();
        for (Tiers tiers : ALL)
            tiers.machines().forEach(machine -> items.add(machine.stack()));
        return items;
    }
}
