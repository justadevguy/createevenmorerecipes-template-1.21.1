package com.more_recipes.even_more_recipes.netkit;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.util.BlockKit;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;
import com.more_recipes.even_more_recipes.deepfreeze.ColdManifoldBlock;
import com.more_recipes.even_more_recipes.deepfreeze.DeepFreeze;
import com.more_recipes.even_more_recipes.pyro.heat.HeatConduitBlock;
import com.more_recipes.even_more_recipes.pyro.heat.HeatVentBlock;
import com.more_recipes.even_more_recipes.pyro.heat.HeatVentBlockEntity;
import com.more_recipes.even_more_recipes.pyro.heat.PyroHeat;
import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.api.boiler.BoilerHeater;

/** Conduit networks, one line each: tools/tables/networks_table.py writes {@link GeneratedNetworks}. */
public final class NetKit {

    private static final List<DeferredItem<BlockItem>> CONDUITS = new ArrayList<>();
    private static final List<BlockKit<KitHeatVentBlock, HeatVentBlockEntity>> VENTS = new ArrayList<>();
    private static final List<DeferredBlock<ColdManifoldBlock>> MANIFOLDS = new ArrayList<>();
    private static volatile int generation;

    private NetKit() {}

    /** Every port looks its network up again at its next move. */
    static void changed() {
        generation++;
    }

    static int generation() {
        return generation;
    }

    public static void network(String conduitId, String portId, NetSpec spec, MapColor colour) {
        DeferredBlock<ConduitBlock> conduit = CreateEvenMoreRecipes.BLOCKS.registerBlock(conduitId, ConduitBlock::new,
            WorkshopMachines.properties(colour).strength(1.5f, 6f));
        CONDUITS.add(CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(conduit));
        List<BlockKit<PortBlock, PortBlockEntity>> self = new ArrayList<>(1);
        self.add(BlockKit.block(portId, props -> new PortBlock(props, spec, conduit, () -> self.get(0).type()),
            WorkshopMachines.properties(colour).strength(1.5f, 6f)).entity(PortBlockEntity::new).tab());
    }

    /** A heat line: the conduit and the vent that gives the heat of the burner under its far end to a basin above. */
    public static void heat(String conduitId, String ventId, int reach, int superheat, MapColor colour) {
        DeferredBlock<HeatConduitBlock> conduit = CreateEvenMoreRecipes.BLOCKS.registerBlock(conduitId,
            props -> new HeatConduitBlock(props, reach), WorkshopMachines.properties(colour).strength(2f, 6f).noOcclusion());
        CONDUITS.add(CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(conduit));
        List<BlockKit<KitHeatVentBlock, HeatVentBlockEntity>> self = new ArrayList<>(1);
        self.add(BlockKit.block(ventId, props -> new KitHeatVentBlock(props, superheat, () -> self.get(0).type()),
            WorkshopMachines.properties(colour).strength(3.5f, 6f).noOcclusion().lightLevel(HeatVentBlock::light))
            .entity(HeatVentBlockEntity::new).tab());
        VENTS.add(self.get(0));
    }

    /** A cold line: a manifold that carries the level of a cold source {@code reach} blocks. */
    public static void cold(String id, int reach, MapColor colour) {
        DeferredBlock<ColdManifoldBlock> manifold = CreateEvenMoreRecipes.BLOCKS.registerBlock(id,
            props -> new ColdManifoldBlock(props, reach), WorkshopMachines.properties(colour).strength(2f, 6f));
        CONDUITS.add(CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(manifold));
        MANIFOLDS.add(manifold);
    }

    public static void commonSetup() {
        for (BlockKit<KitHeatVentBlock, HeatVentBlockEntity> vent : VENTS)
            BoilerHeater.REGISTRY.register(vent.block().get(), (level, pos, state) -> PyroHeat.boilerHeat(state));
        for (DeferredBlock<ColdManifoldBlock> manifold : MANIFOLDS)
            DisplaySource.BY_BLOCK.add(manifold.get(), DeepFreeze.MANIFOLD_DISPLAY_SOURCE.get());
    }

    public static List<ItemStack> tabItems() {
        return CONDUITS.stream().map(DeferredItem::toStack).toList();
    }

    public static void init() {
        GeneratedNetworks.init();
    }
}
