package com.more_recipes.even_more_recipes.steelvariants;

import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.neoforge.registries.DeferredBlock;
import com.more_recipes.even_more_recipes.trades.TradeBlockEntity;
import com.more_recipes.even_more_recipes.fluids.ExpansionFluid;
import com.more_recipes.even_more_recipes.fluids.ExpansionFluids;
import com.more_recipes.even_more_recipes.tiered_fluids.FluidSet;
import com.more_recipes.even_more_recipes.tiered_fluids.FluidTier;
import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.trades.TradeBlock;
import com.more_recipes.even_more_recipes.util.MetalDecorSet;
import com.more_recipes.even_more_recipes.workshop.Workshop;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines.Machine;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopRecipeType;
import com.simibubi.create.api.behaviour.display.DisplaySource;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * Steel Variants: the casing / decor sets of the alloy side-grades (Stainless Steel included), the Alloy Annealer and the one
 * signature part it makes from each alloy. The alloys' ingots and hardware are {@code UtilityMetal} entries; recipes, assets and
 * lang come from {@code tools/steelvariants/}; see {@code guide/systems/steel-variants.md}.
 */
public final class SteelVariants {

    public static final WorkshopRecipeType ANNEALING = WorkshopRecipeType.create("annealing", AnnealingRecipe::new);

    /** Stress per RPM of the Alloy Annealer. */
    public static final double ANNEALER_STRESS = 6;

    public static final Machine<TradeBlock, AlloyAnnealerBlockEntity> ALLOY_ANNEALER = WorkshopMachines.register("alloy_annealer",
        p -> new TradeBlock(p, () -> SteelVariants.ALLOY_ANNEALER.type().get()), AlloyAnnealerBlockEntity::new,
        WorkshopMachines.properties(MapColor.METAL));

    public static final WorkshopRecipeType PASTEURISING = WorkshopRecipeType.create("pasteurising", PasteurisingRecipe::new);
    public static final WorkshopRecipeType HYGIENIC_MIXING = WorkshopRecipeType.create("hygienic_mixing", HygienicMixingRecipe::new);
    public static final WorkshopRecipeType CIP_WASHING = WorkshopRecipeType.create("cip_washing", CipWashingRecipe::new);
    public static final WorkshopRecipeType ACID_PICKLING = WorkshopRecipeType.create("acid_pickling", AcidPicklingRecipe::new);

    public static final WorkshopRecipeType MAGNETIC_SEPARATING =
        WorkshopRecipeType.create("magnetic_separating", MagneticSeparatingRecipe::new);

    /** The Stainless tank, pipes, pumps and valve (FluidTier.STAINLESS). */
    public static final FluidSet FLUIDS = new FluidSet(FluidTier.STAINLESS, CreateEvenMoreRecipes.BLOCKS,
        CreateEvenMoreRecipes.ITEMS, CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES);
    /** Milk after the Pasteuriser; only the Hygienic Mixer uses it. */
    public static final ExpansionFluid PASTEURISED_MILK = ExpansionFluids.def("pasteurised_milk:WATERY:F8F6E8");

    public static final Machine<TradeBlock, PasteuriserBlockEntity> PASTEURISER = WorkshopMachines.register("pasteuriser",
        p -> new TradeBlock(p, () -> SteelVariants.PASTEURISER.type().get()), PasteuriserBlockEntity::new,
        WorkshopMachines.properties(MapColor.METAL));
    public static final Machine<TradeBlock, HygienicMixerBlockEntity> HYGIENIC_MIXER = WorkshopMachines.register("hygienic_mixer",
        p -> new TradeBlock(p, () -> SteelVariants.HYGIENIC_MIXER.type().get()), HygienicMixerBlockEntity::new,
        WorkshopMachines.properties(MapColor.METAL));
    public static final Machine<TradeBlock, CipWasherBlockEntity> CIP_WASHER = WorkshopMachines.register("cip_washer",
        p -> new TradeBlock(p, () -> SteelVariants.CIP_WASHER.type().get()), CipWasherBlockEntity::new,
        WorkshopMachines.properties(MapColor.METAL));
    public static final Machine<TradeBlock, PicklingBathBlockEntity> PICKLING_BATH = WorkshopMachines.register("pickling_bath",
        p -> new TradeBlock(p, () -> SteelVariants.PICKLING_BATH.type().get()), PicklingBathBlockEntity::new,
        WorkshopMachines.properties(MapColor.METAL));

    public static final Machine<TradeBlock, MagneticSeparatorBlockEntity> MAGNETIC_SEPARATOR = WorkshopMachines.register("magnetic_separator",
        p -> new TradeBlock(p, () -> SteelVariants.MAGNETIC_SEPARATOR.type().get()), MagneticSeparatorBlockEntity::new,
        WorkshopMachines.properties(MapColor.METAL));

    /** Stress per RPM, in the order of {@link #machines()} (the Annealer first). */
    private static final double[] MACHINE_STRESS = {ANNEALER_STRESS, 6, 8, 6, 4, 8};

    /** The signature parts, in the order of the alloys (Stainless, Electrical, Weathering, Armour, White Iron, Silal). */
    public static final List<DeferredItem<Item>> PARTS = List.of(
        part("polished_stainless_sheet"), part("electrical_lamination"), part("weathering_cladding_sheet"),
        part("armour_plate"), part("white_iron_grinding_ball"), part("silal_grate_bar"));

    /** The casing + decor sets, in the order of {@link #PARTS}; each casing is made from its alloy's part. */
    public static final List<MetalDecorSet<AlloyEncasedShaftBlock, AlloyEncasedCogwheelBlock>> SETS = List.of(
        set("stainless_steel", MapColor.METAL, 6.0f, 8.5f),
        set("electrical_steel", MapColor.COLOR_LIGHT_BLUE, 5.5f, 7.0f),
        set("weathering_steel", MapColor.TERRACOTTA_ORANGE, 5.5f, 8.0f),
        set("armour_steel", MapColor.TERRACOTTA_GREEN, 7.0f, 12.0f),
        set("white_iron", MapColor.QUARTZ, 6.5f, 7.0f),
        set("silal", MapColor.TERRACOTTA_BROWN, 6.0f, 8.0f));

    public static final DeferredBlock<KitchenBlock> COUNTER = kitchen("stainless_steel_counter", KitchenBlock.Kind.COUNTER);
    public static final DeferredBlock<KitchenBlock> SHELVING = kitchen("stainless_steel_shelving", KitchenBlock.Kind.SHELVING);
    public static final DeferredBlock<KitchenBlock> FOOD_CONVEYOR_COVER = kitchen("food_conveyor_cover", KitchenBlock.Kind.COVER);
    public static final List<DeferredBlock<KitchenBlock>> KITCHEN = List.of(COUNTER, SHELVING, FOOD_CONVEYOR_COVER);

    static {
        for (Machine<TradeBlock, ? extends TradeBlockEntity> machine : machines())
            WorkshopMachines.armPoint(machine.block().getId().getPath(), machine.block());
    }

    private SteelVariants() {}

    /** The Workshop-base machines of this update. */
    public static List<Machine<TradeBlock, ? extends TradeBlockEntity>> machines() {
        return List.of(ALLOY_ANNEALER, PASTEURISER, HYGIENIC_MIXER, CIP_WASHER, PICKLING_BATH, MAGNETIC_SEPARATOR);
    }

    private static DeferredBlock<KitchenBlock> kitchen(String id, KitchenBlock.Kind kind) {
        DeferredBlock<KitchenBlock> block = CreateEvenMoreRecipes.BLOCKS.registerBlock(id, p -> new KitchenBlock(p, kind),
            BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).mapColor(MapColor.METAL).strength(4.0f, 6.0f).noOcclusion());
        CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(block);
        return block;
    }

    private static DeferredItem<Item> part(String id) {
        return CreateEvenMoreRecipes.ITEMS.registerSimpleItem(id);
    }

    private static MetalDecorSet<AlloyEncasedShaftBlock, AlloyEncasedCogwheelBlock> set(String id, MapColor color, float hardness,
                                                                                        float resistance) {
        // The encased blocks ask their own set for casing and block entity types, so they hold its index.
        @SuppressWarnings("unchecked")
        MetalDecorSet<AlloyEncasedShaftBlock, AlloyEncasedCogwheelBlock>[] self = new MetalDecorSet[1];
        self[0] = new MetalDecorSet<>(id, color, hardness, resistance,
            p -> new AlloyEncasedShaftBlock(p, () -> self[0]),
            (p, large) -> new AlloyEncasedCogwheelBlock(p, large, () -> self[0]));
        return self[0];
    }

    /** Loading the class registers everything above. */
    public static void init() {
        Electrical.init();
        WeatheringSteel.init();
        WhiteIron.init();
        Silal.init();
        Armour.init();
    }

    /** In {@code commonSetup}'s {@code enqueueWork}: stress, Display Source and the encasing variants. */
    public static void commonSetup() {
        for (int i = 0; i < machines().size(); i++) {
            Machine<TradeBlock, ? extends TradeBlockEntity> machine = machines().get(i);
            WorkshopMachines.stress(machine.block(), MACHINE_STRESS[i], false);
            DisplaySource.BY_BLOCK.add(machine.block().get(), Workshop.MACHINE_DISPLAY_SOURCE.get());
        }
        SETS.forEach(MetalDecorSet::commonSetup);
        Electrical.commonSetup();
        WhiteIron.commonSetup();
        Silal.commonSetup();
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        WorkshopMachineBlockEntity.registerCapabilities(event, ALLOY_ANNEALER.type().get());
        WorkshopMachineBlockEntity.registerCapabilities(event, PASTEURISER.type().get());
        WorkshopMachineBlockEntity.registerCapabilities(event, HYGIENIC_MIXER.type().get());
        WorkshopMachineBlockEntity.registerCapabilities(event, CIP_WASHER.type().get());
        WorkshopMachineBlockEntity.registerCapabilities(event, PICKLING_BATH.type().get());
        WorkshopMachineBlockEntity.registerCapabilities(event, MAGNETIC_SEPARATOR.type().get());
        WeatheringSteel.registerCapabilities(event);
        WhiteIron.registerCapabilities(event);
        Silal.registerCapabilities(event);
    }

    public static List<ItemStack> tabItems() {
        List<ItemStack> items = new ArrayList<>();
        machines().forEach(machine -> items.add(machine.stack()));
        FLUIDS.items().forEach(i -> items.add(new ItemStack(i.get())));
        PARTS.forEach(p -> items.add(p.toStack()));
        KITCHEN.forEach(b -> items.add(new ItemStack(b.get())));
        SETS.forEach(s -> items.addAll(s.tabItems()));
        items.addAll(Electrical.tabItems());
        items.addAll(WeatheringSteel.tabItems());
        items.addAll(WhiteIron.tabItems());
        items.addAll(Silal.tabItems());
        items.addAll(Armour.tabItems());
        return items;
    }
}
