package com.more_recipes.even_more_recipes.gemworks;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.gemworks.cvd.CvdGrowing;
import com.more_recipes.even_more_recipes.gemworks.cvd.CvdReactorBlockEntity;
import com.more_recipes.even_more_recipes.gemworks.hpht.HphtPressBlockEntity;
import com.more_recipes.even_more_recipes.gemworks.hpht.HphtPressing;
import com.more_recipes.even_more_recipes.gemworks.lapidary.Faceting;
import com.more_recipes.even_more_recipes.gemworks.lapidary.LapidaryBenchBlockEntity;
import com.more_recipes.even_more_recipes.gemworks.verneuil.FlameFusion;
import com.more_recipes.even_more_recipes.gemworks.verneuil.VerneuilFurnaceBlockEntity;
import com.more_recipes.even_more_recipes.ore_processing.OreProcessing;
import com.more_recipes.even_more_recipes.workshop.Workshop;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines.Machine;
import com.simibubi.create.api.behaviour.display.DisplaySource;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.event.ModifyDefaultComponentsEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * Gemworks (lab gems): the renewable lab-diamond line and, in later chats, the lab-only new gems, the Lapidary Bench
 * and the gem decor. This holder registers the items, the CVD Feed Gas and the two machines of chat 1 and carries the
 * hooks the mod calls once each (constructor, bus, commonSetup, capabilities, creative tab). Rules every lab gem copies
 * (guide {@code systems/gemworks.md}): no ore, no Tailings, no metal; no gem, grit or cut turns back into dust, grit or
 * graphite; lab rough gems are distinct items that the ore line's Autoclave Grow never accepts.
 */
public final class Gemworks {

    /** Create's sandpaper has 8 uses; the Diamond Sandpaper has 8x. */
    public static final int DIAMOND_SANDPAPER_DURABILITY = 64;

    // ---- Items --------------------------------------------------------------------------------------------------

    /** Carbon in sheets, pressed from Coke / Carbon Black / Petroleum Coke. Feeds the HPHT Press. */
    public static final DeferredItem<Item> GRAPHITE = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("graphite");
    public static final DeferredBlock<Block> GRAPHITE_BLOCK = CreateEvenMoreRecipes.BLOCKS.registerSimpleBlock("graphite_block",
        BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).strength(3f, 6f).sound(SoundType.STONE).requiresCorrectToolForDrops());
    public static final DeferredItem<BlockItem> GRAPHITE_BLOCK_ITEM =
        CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(GRAPHITE_BLOCK);
    /** Abrasive grit from the HPHT Press: sandpaper and Lapidary consumable, never a gem and never made back into graphite. */
    public static final DeferredItem<Item> INDUSTRIAL_DIAMOND_GRIT =
        CreateEvenMoreRecipes.ITEMS.registerSimpleItem("industrial_diamond_grit");
    /** A silicon wafer set with grit: the seed the CVD Reactor grows a diamond on. Made from grit, never from gems. */
    public static final DeferredItem<Item> DIAMOND_SEED_PLATE = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("diamond_seed_plate");
    /** The CVD Reactor's output; Create's sandpaper (or Bulk Sanding) polishes it to a Diamond. Distinct from the ore line's Rough Diamond. */
    public static final DeferredItem<Item> LAB_ROUGH_DIAMOND = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("lab_rough_diamond");
    public static final DeferredItem<Item> FLAWLESS_LAB_ROUGH_DIAMOND =
        CreateEvenMoreRecipes.ITEMS.registerSimpleItem("flawless_lab_rough_diamond");
    public static final DeferredItem<DiamondSandpaperItem> DIAMOND_SANDPAPER = CreateEvenMoreRecipes.ITEMS
        .registerItem("diamond_sandpaper", DiamondSandpaperItem::new, new Item.Properties());

    /** CVD Feed Gas: a little Liquid Methane in a lot of Liquid Hydrogen (Mixer). Bucketless, blockless, tinted client side. */
    public static final OreProcessing.Slurry CVD_FEED_GAS = OreProcessing.slurry("cvd_feed_gas", 0xFFC8E4F0, false);

    // ---- Chat 2: New Gems (alumina line, dopants; the gems themselves are in LabGems) ---------------------------------

    /** Refined clay: milled from Clay Balls, leached with acid into Aluminium Hydroxide. */
    public static final DeferredItem<Item> KAOLIN = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("kaolin");
    public static final DeferredItem<Item> ALUMINIUM_HYDROXIDE = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("aluminium_hydroxide");
    /** Calcined aluminium hydroxide, the feed of every ruby and sapphire (and topaz). Never smelts to a metal. */
    public static final DeferredItem<Item> ALUMINA = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("alumina");
    /** Fluorosilicate Solution: Silica Sol and Hydrofluoric Acid (Mixer), the Autoclave's topaz fluid. Bucketless, tinted client side. */
    public static final OreProcessing.Slurry FLUOROSILICATE_SOLUTION = OreProcessing.slurry("fluorosilicate_solution", 0xFFE6E8B4, false);

    // ---- Machines -----------------------------------------------------------------------------------------------

    public static final Machine<GemMachineBlock<HphtPressBlockEntity>, HphtPressBlockEntity> HPHT_PRESS =
        WorkshopMachines.register("hpht_press",
            props -> new GemMachineBlock<>(props, HphtPressBlockEntity.class, () -> Gemworks.HPHT_PRESS.type().get()),
            (type, pos, state) -> new HphtPressBlockEntity(type, pos, state),
            WorkshopMachines.properties(MapColor.COLOR_GRAY));
    public static final Machine<GemMachineBlock<CvdReactorBlockEntity>, CvdReactorBlockEntity> CVD_REACTOR =
        WorkshopMachines.register("cvd_reactor",
            props -> new GemMachineBlock<>(props, CvdReactorBlockEntity.class, () -> Gemworks.CVD_REACTOR.type().get()),
            (type, pos, state) -> new CvdReactorBlockEntity(type, pos, state),
            WorkshopMachines.properties(MapColor.COLOR_LIGHT_BLUE));

    public static final Machine<GemMachineBlock<VerneuilFurnaceBlockEntity>, VerneuilFurnaceBlockEntity> VERNEUIL_FURNACE =
        WorkshopMachines.register("verneuil_furnace",
            props -> new GemMachineBlock<>(props, VerneuilFurnaceBlockEntity.class, () -> Gemworks.VERNEUIL_FURNACE.type().get()),
            (type, pos, state) -> new VerneuilFurnaceBlockEntity(type, pos, state),
            WorkshopMachines.properties(MapColor.COLOR_ORANGE));

    /** Chat 3: cuts the gems (Brass tier, no heat); the cuts, lamps, glass and lenses are in {@link GemUses}. */
    public static final Machine<GemMachineBlock<LapidaryBenchBlockEntity>, LapidaryBenchBlockEntity> LAPIDARY_BENCH =
        WorkshopMachines.register("lapidary_bench",
            props -> new GemMachineBlock<>(props, LapidaryBenchBlockEntity.class, () -> Gemworks.LAPIDARY_BENCH.type().get()),
            (type, pos, state) -> new LapidaryBenchBlockEntity(type, pos, state),
            WorkshopMachines.properties(MapColor.COLOR_CYAN));

    static {
        WorkshopMachines.armPoint("lapidary_bench", LAPIDARY_BENCH.block());
        WorkshopMachines.armPoint("verneuil_furnace", VERNEUIL_FURNACE.block());
        WorkshopMachines.armPoint("hpht_press", HPHT_PRESS.block());
        WorkshopMachines.armPoint("cvd_reactor", CVD_REACTOR.block());
    }

    private Gemworks() {}

    /** Called from the mod constructor: loading the class registers everything above (and the two recipe types). */
    public static void init() {
        HphtPressing.init();
        CvdGrowing.init();
        FlameFusion.init();
        LabGems.init();
        Faceting.init();
        GemUses.init();
        GemTiers.init();
    }

    /** Mod bus hook: the Diamond Sandpaper's durability (Create's constructor fixes 8, so it is patched afterwards). */
    public static void register(IEventBus modEventBus) {
        modEventBus.addListener(Gemworks::modifyDefaultComponents);
    }

    private static void modifyDefaultComponents(ModifyDefaultComponentsEvent event) {
        event.modify(DIAMOND_SANDPAPER.get(),
            builder -> builder.set(net.minecraft.core.component.DataComponents.MAX_DAMAGE, DIAMOND_SANDPAPER_DURABILITY));
    }

    /** In {@code commonSetup}'s {@code enqueueWork}: stress and the Workshop Display Source. */
    public static void commonSetup() {
        WorkshopMachines.stress(HPHT_PRESS.block(), HphtPressBlockEntity.STRESS_IMPACT, false);
        WorkshopMachines.stress(CVD_REACTOR.block(), CvdReactorBlockEntity.STRESS_IMPACT, false);
        WorkshopMachines.stress(VERNEUIL_FURNACE.block(), VerneuilFurnaceBlockEntity.STRESS_IMPACT, false);
        WorkshopMachines.stress(LAPIDARY_BENCH.block(), LapidaryBenchBlockEntity.STRESS_IMPACT, false);
        DisplaySource.BY_BLOCK.add(LAPIDARY_BENCH.block().get(), Workshop.MACHINE_DISPLAY_SOURCE.get());
        DisplaySource.BY_BLOCK.add(HPHT_PRESS.block().get(), Workshop.MACHINE_DISPLAY_SOURCE.get());
        DisplaySource.BY_BLOCK.add(CVD_REACTOR.block().get(), Workshop.MACHINE_DISPLAY_SOURCE.get());
        DisplaySource.BY_BLOCK.add(VERNEUIL_FURNACE.block().get(), Workshop.MACHINE_DISPLAY_SOURCE.get());
        GemTiers.commonSetup();
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        WorkshopMachineBlockEntity.registerCapabilities(event, HPHT_PRESS.type().get());
        WorkshopMachineBlockEntity.registerCapabilities(event, CVD_REACTOR.type().get());
        WorkshopMachineBlockEntity.registerCapabilities(event, VERNEUIL_FURNACE.type().get());
        WorkshopMachineBlockEntity.registerCapabilities(event, LAPIDARY_BENCH.type().get());
        GemTiers.registerCapabilities(event);
    }

    public static List<ItemStack> tabItems() {
        List<ItemStack> out = new java.util.ArrayList<>(List.of(GRAPHITE.toStack(), GRAPHITE_BLOCK_ITEM.toStack(),
            INDUSTRIAL_DIAMOND_GRIT.toStack(), DIAMOND_SEED_PLATE.toStack(), LAB_ROUGH_DIAMOND.toStack(),
            FLAWLESS_LAB_ROUGH_DIAMOND.toStack(), DIAMOND_SANDPAPER.toStack(), HPHT_PRESS.stack(), CVD_REACTOR.stack(),
            KAOLIN.toStack(), ALUMINIUM_HYDROXIDE.toStack(), ALUMINA.toStack(), VERNEUIL_FURNACE.stack()));
        out.addAll(LabGems.tabItems());
        out.add(LAPIDARY_BENCH.stack());
        out.addAll(GemUses.tabItems());
        out.addAll(GemTiers.tabItems());
        return out;
    }
}
