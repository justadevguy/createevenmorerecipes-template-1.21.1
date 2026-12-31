package com.more_recipes.even_more_recipes.indlog.freight;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Supplier;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.compressed_kinetics.CompressionTier;
import com.more_recipes.even_more_recipes.indlog.IndLog;
import com.more_recipes.even_more_recipes.network.crate.CargoCrateItem;
import com.more_recipes.even_more_recipes.network.crate.CargoPackagerBlockEntity;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines.Machine;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * Registers the heavy packages of tools/tables/freight_table.py: a package item, its packager and optionally the Compressed and
 * Supercompressed packager. The calls are in the generated {@link GeneratedFreight}.
 */
public final class FreightKit {

    private static final List<Machine<KitPackagerBlock, KitPackagerBlockEntity>> PACKAGERS = new ArrayList<>();
    private static final List<DeferredItem<FreightPackageItem>> BOXES = new ArrayList<>();

    private FreightKit() {}

    public static void freight(String id, String packager, int slots, boolean singleType, MapColor colour, boolean twins) {
        DeferredItem<FreightPackageItem> box = CreateEvenMoreRecipes.ITEMS.registerItem(id, p -> new FreightPackageItem(p, id, slots),
            new Item.Properties().stacksTo(1));
        BOXES.add(box);
        packager(packager, CompressionTier.NONE, box, singleType, colour);
        if (twins) {
            packager("compressed_" + packager, CompressionTier.COMPRESSED, box, singleType, colour);
            packager("supercompressed_" + packager, CompressionTier.SUPER, box, singleType, colour);
        }
    }

    private static void packager(String id, CompressionTier tier, Supplier<? extends CargoCrateItem> box, boolean singleType,
            MapColor colour) {
        AtomicReference<Machine<KitPackagerBlock, KitPackagerBlockEntity>> self = new AtomicReference<>();
        self.set(WorkshopMachines.register(id,
            p -> new KitPackagerBlock(p, tier, box, singleType, () -> self.get().type().get()),
            KitPackagerBlockEntity::new, IndLog.packager(colour)));
        PACKAGERS.add(self.get());
    }

    public static List<Machine<KitPackagerBlock, KitPackagerBlockEntity>> packagers() {
        return PACKAGERS;
    }

    /** Ids of the packages, for their client models. */
    public static List<String> boxes() {
        return BOXES.stream().map(box -> box.getId().getPath()).toList();
    }

    public static void init() {
        GeneratedFreight.init();
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        PACKAGERS.forEach(m -> CargoPackagerBlockEntity.registerCargoCapabilities(event, m.type().get()));
    }

    public static List<DeferredItem<? extends Item>> tabItems() {
        List<DeferredItem<? extends Item>> items = new ArrayList<>(BOXES);
        PACKAGERS.forEach(m -> items.add(m.item()));
        return items;
    }
}
