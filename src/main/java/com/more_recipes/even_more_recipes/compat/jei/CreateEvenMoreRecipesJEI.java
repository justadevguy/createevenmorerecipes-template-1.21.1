package com.more_recipes.even_more_recipes.compat.jei;

import java.util.ArrayList;
import java.util.List;

import javax.annotation.ParametersAreNonnullByDefault;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.supercompressed.Supercompressed;
import com.more_recipes.even_more_recipes.bulk_processing.BulkRecipeTypes;
import com.more_recipes.even_more_recipes.bulk_processing.FluxingRecipe;
import com.more_recipes.even_more_recipes.bulk_processing.MeltingRecipe;
import com.more_recipes.even_more_recipes.extreme_burner.client.UltraBurnerPartials;
import com.more_recipes.even_more_recipes.kinetic.actors.SteelActors;
import com.more_recipes.even_more_recipes.kinetic.heat.KineticHeat;
import com.more_recipes.even_more_recipes.ore_processing.OreProcessing;
import com.more_recipes.even_more_recipes.ore_processing.autoclave.AutoclaveRecipe;
import com.more_recipes.even_more_recipes.ore_processing.autoclave.Autoclaves;
import com.more_recipes.even_more_recipes.ore_processing.centrifuge.Centrifuges;
import com.more_recipes.even_more_recipes.ore_processing.centrifuge.CentrifugingRecipe;
import com.more_recipes.even_more_recipes.ore_processing.flotation.FlotationCells;
import com.more_recipes.even_more_recipes.ore_processing.flotation.FlotationRecipe;
import com.more_recipes.even_more_recipes.parallel.ParallelMachines;
import com.more_recipes.even_more_recipes.growing.Growing;
import com.more_recipes.even_more_recipes.growing.GrowingRecipe;
import com.more_recipes.even_more_recipes.pyro.Pyro;
import com.more_recipes.even_more_recipes.pyro.charring.PyroCharring;
import com.more_recipes.even_more_recipes.sanding.Sanding;
import com.more_recipes.even_more_recipes.sanding.SandingRecipe;
import com.more_recipes.even_more_recipes.sweetening.Sweetening;
import com.more_recipes.even_more_recipes.sweetening.SweeteningRecipe;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.AllItems;
import com.simibubi.create.AllPartialModels;
import com.simibubi.create.compat.jei.category.CreateRecipeCategory;

import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.neoforge.NeoForgeTypes;
import mezz.jei.api.runtime.IIngredientManager;
import mezz.jei.api.runtime.IJeiRuntime;
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;

/**
 * JEI pages for this mod's recipe types (built with Create's own category helpers), and our machines
 * listed on Create's JEI pages for the recipes they also handle.
 */
@JeiPlugin
@ParametersAreNonnullByDefault
public class CreateEvenMoreRecipesJEI implements IModPlugin {

    private static final ResourceLocation ID =
        ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "jei_plugin");

    private final List<CreateRecipeCategory<?>> categories = new ArrayList<>();

    @Override
    public ResourceLocation getPluginUid() {
        return ID;
    }

    /** Each page's title lang key is createevenmorerecipes.recipe.<page name>. */
    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        categories.clear();

        categories.add(new CreateRecipeCategory.Builder<SweeteningRecipe>(SweeteningRecipe.class)
            .addTypedRecipes(Sweetening.TYPE_INFO)
            .catalystStack(() -> namedFan("fan_sweetening"))
            .catalyst(() -> Items.SUGAR_CANE)
            .doubleItemIcon(AllItems.PROPELLER.get(), Items.SUGAR_CANE)
            .emptyBackground(178, 72)
            .build(id("fan_sweetening"), FanSweeteningCategory::new));

        categories.add(new CreateRecipeCategory.Builder<GrowingRecipe>(GrowingRecipe.class)
            .addTypedRecipes(Growing.TYPE_INFO)
            .catalystStack(() -> namedFan("fan_growing"))
            .catalyst(() -> Items.OAK_SAPLING)
            .doubleItemIcon(AllItems.PROPELLER.get(), Items.OAK_SAPLING)
            .emptyBackground(178, 72)
            .build(id("fan_growing"), FanGrowingCategory::new));

        categories.add(new CreateRecipeCategory.Builder<SandingRecipe>(SandingRecipe.class)
            .addTypedRecipes(Sanding.TYPE_INFO)
            .catalystStack(() -> namedFan("fan_sanding"))
            .catalyst(() -> Items.DEAD_BUSH)
            .doubleItemIcon(AllItems.PROPELLER.get(), Items.DEAD_BUSH)
            .emptyBackground(178, 72)
            .build(id("fan_sanding"), FanSandingCategory::new));

        categories.add(new CreateRecipeCategory.Builder<PyroCharring.CharringRecipe>(PyroCharring.CharringRecipe.class)
            .addTypedRecipes(PyroCharring.CHARRING)
            .catalystStack(() -> namedFan("fan_charring"))
            .catalyst(() -> Pyro.FIRE_PIT_ITEM.get())
            .doubleItemIcon(AllItems.PROPELLER.get(), Pyro.FIRE_PIT_ITEM.get())
            .emptyBackground(178, 72)
            .build(id("fan_charring"), info -> new FanPyroCategory<>(info, true)));

        categories.add(new CreateRecipeCategory.Builder<PyroCharring.BulkRoastingRecipe>(PyroCharring.BulkRoastingRecipe.class)
            .addTypedRecipes(PyroCharring.BULK_ROASTING)
            .catalystStack(() -> namedFan("fan_bulk_roasting"))
            .catalyst(() -> Pyro.FIREPLACE_ITEM.get())
            .doubleItemIcon(AllItems.PROPELLER.get(), Pyro.FIREPLACE_ITEM.get())
            .emptyBackground(178, 72)
            .build(id("fan_bulk_roasting"), info -> new FanPyroCategory<>(info, false)));

        categories.add(new CreateRecipeCategory.Builder<MeltingRecipe>(MeltingRecipe.class)
            .addTypedRecipes(BulkRecipeTypes.MELTING)
            .catalystStack(() -> namedFan("fan_melting"))
            .catalyst(AllBlocks.BLAZE_BURNER::get)
            .catalyst(CreateEvenMoreRecipes.EXTREME_BLAZE_BURNER::get)
            .catalyst(com.more_recipes.even_more_recipes.fluids.oxyburner.OxyBurners.OXY_BURNER::get)
            .doubleItemIcon(AllItems.PROPELLER.get(), AllBlocks.BLAZE_BURNER.get())
            .emptyBackground(178, 72)
            .build(id("fan_melting"), info -> new FanBurnerCategory<>(info,
                AllBlocks.BLAZE_BURNER::getDefaultState,
                AllPartialModels.BLAZE_SUPER,
                AllPartialModels.BLAZE_BURNER_SUPER_RODS_2)));

        categories.add(new CreateRecipeCategory.Builder<FluxingRecipe>(FluxingRecipe.class)
            .addTypedRecipes(BulkRecipeTypes.FLUXING)
            .catalystStack(() -> namedFan("fan_fluxing"))
            .catalyst(CreateEvenMoreRecipes.EXTREME_BLAZE_BURNER::get)
            .catalyst(com.more_recipes.even_more_recipes.fluids.oxyburner.OxyBurners.OXY_BURNER::get)
            .doubleItemIcon(AllItems.PROPELLER.get(), CreateEvenMoreRecipes.EXTREME_BLAZE_BURNER.get())
            .emptyBackground(178, 72)
            .build(id("fan_fluxing"), info -> new FanBurnerCategory<>(info,
                () -> CreateEvenMoreRecipes.EXTREME_BLAZE_BURNER.get().defaultBlockState(),
                UltraBurnerPartials.BLAZE,
                UltraBurnerPartials.RODS_LARGE)));

        categories.add(new CreateRecipeCategory.Builder<CentrifugingRecipe>(CentrifugingRecipe.class)
            .addTypedRecipes(BulkRecipeTypes.CENTRIFUGING)
            .catalyst(Centrifuges.CENTRIFUGE::get)
            .catalyst(Centrifuges.COMPRESSED_CENTRIFUGE::get)
            .catalyst(com.more_recipes.even_more_recipes.supercompressed.SupercompressedMachines3.CENTRIFUGE.block()::get)
            .itemIcon(Centrifuges.CENTRIFUGE.get())
            .emptyBackground(178, 72)
            .build(id("centrifuging"), CentrifugingCategory::new));

        categories.add(new CreateRecipeCategory.Builder<FlotationRecipe>(FlotationRecipe.class)
            .addTypedRecipes(BulkRecipeTypes.FLOTATION)
            .catalyst(FlotationCells.FLOTATION_CELL::get)
            .catalyst(FlotationCells.COMPRESSED_FLOTATION_CELL::get)
            .catalyst(com.more_recipes.even_more_recipes.supercompressed.SupercompressedMachines3.FLOTATION_CELL.block()::get)
            .catalyst(AllBlocks.ENCASED_FAN::get)
            .itemIcon(FlotationCells.FLOTATION_CELL.get())
            .emptyBackground(178, 72)
            .build(id("flotation"), FlotationCategory::new));

        categories.add(new CreateRecipeCategory.Builder<AutoclaveRecipe>(AutoclaveRecipe.class)
            .addTypedRecipes(BulkRecipeTypes.AUTOCLAVING)
            .catalyst(Autoclaves.AUTOCLAVE::get)
            .catalyst(Autoclaves.COMPRESSED_AUTOCLAVE::get)
            .catalyst(AllBlocks.BLAZE_BURNER::get)
            .catalyst(CreateEvenMoreRecipes.EXTREME_BLAZE_BURNER::get)
            .catalyst(com.more_recipes.even_more_recipes.fluids.oxyburner.OxyBurners.OXY_BURNER::get)
            .itemIcon(Autoclaves.AUTOCLAVE.get())
            .emptyBackground(178, 103)
            .build(id("autoclaving"), AutoclavingCategory::new));

        // Workshop machines (Seed Oil Press, ...)
        WorkshopJEI.addCategories(categories);
        MachineKitJEI.addCategories(categories);
        ViewCategory.addCategories(categories); // every util/view/RecipeViews view
        FluidIndustryJEI.addCategories(categories);
        NatureJEI.addCategories(categories);
        // Industry: Steel Crucible
        categories.add(CrucibleSmeltingCategory.create());
        // Industry III: expandable framework multiblocks
        categories.add(FrameProcessingCategory.create());
        // Industry stage 3: Cryo Chiller, Bulk Freezing
        ChillerJEI.addCategories(categories);
        // Industry stage 2: Distillation Column
        categories.add(DistillingCategory.create());
        // Industry stage 4: Salvager, Enchantment Extractor
        SalvagerJEI.addCategories(categories);
        ForgeJEI.addCategories(categories);
        // Fabrication: Stamping Press, Extruder, Gear Hobber, Die Caster
        FabricationJEI.addCategories(categories);
        HardwareJEI.addCategories(categories);
        UtilityAlloysJEI.addCategories(categories);
        SteelVariantsJEI.addCategories(categories);
        LubricationJEI.addCategories(categories);
        // Foundry F7: Bessemer Converter
        categories.add(ConvertingCategory.create());
        // F5 Blast Furnace
        categories.add(BlastSmeltingCategory.create());
        // Frontier update
        FrontierJEI.addCategories(categories);
        HomesteadJEI.addCategories(categories);
        RevolutionJEI.addCategories(categories);
        ArmoryJEI.addCategories(categories);
        Industry4JEI.addCategories(categories);
        GrandMultiblockJEI.addCategories(categories);
        categories.add(StabilizingCategory.create());
        categories.add(QuicksilverRefiningCategory.create());
        categories.add(AmalgamatingCategory.create());
        categories.add(RetortingCategory.create());
        // Redstone R4: Charge Infuser
        categories.add(ChargeInfusingCategory.create());
        // Millworks update
        MillworksJEI.addCategories(categories);
        // Culinary update: kitchen stations
        com.more_recipes.even_more_recipes.compat.jei.culinary.CulinaryJEI.addCategories(categories);
        // Quartz update
        QuartzJEI.addCategories(categories);
        GemworksJEI.addCategories(categories);
        // Fluid Expansion
        // Fluid Expansion update
        FluidExpansionJEI.addCategories(categories);
        com.more_recipes.even_more_recipes.compat.jei.ironworks.IronWorksBJEI.addCategories(categories);
        com.more_recipes.even_more_recipes.compat.jei.ironworks.IronWorksCJEI.addCategories(categories);
        com.more_recipes.even_more_recipes.compat.jei.industry2.Industry2AJEI.addCategories(categories);
        com.more_recipes.even_more_recipes.compat.jei.industry2.Industry2BJEI.addCategories(categories);
        com.more_recipes.even_more_recipes.compat.jei.industry2.Industry2CJEI.addCategories(categories);

        registration.addRecipeCategories(categories.toArray(IRecipeCategory[]::new));
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        categories.forEach(c -> c.registerRecipes(registration));
        RefineryInfo.register(registration);
        ThermalInfo.register(registration);
        ExtensionInfo.register(registration);
        PostalInfo.register(registration);
        LogExtInfo.register(registration);
        TaczArsenalInfo.register(registration);
        FrontlineInfo.register(registration);
        SpecialAmmoInfo.register(registration);
        GunsInfo.register(registration);
        NozzleInfo.register(registration);
        IndustryInfo.register(registration);
        FrameInfo.register(registration);
        FluidExpansionJEI.register(registration);
        TitaniumInfo.register(registration);
        FoundryInfo.register(registration);
        SmartPumpInfo.register(registration);
        InfrastructureInfo.register(registration);
        TrapsInfo.register(registration);
        Logistics2Info.register(registration);
        SupplyInfo.register(registration);
        TrolleyInfo.register(registration);
        TravelInfo.register(registration);
        IndLogInfo.register(registration);
        FabricationJEI.registerRecipes(registration);
        HardwareJEI.registerRecipes(registration);
        UtilityAlloysJEI.registerRecipes(registration);
        SteelVariantsJEI.registerRecipes(registration);
        LubricationJEI.registerRecipes(registration);
        MaintenanceJEI.registerRecipes(registration);
        RevolutionJEI.registerRecipes(registration);
        ArmoryJEI.registerRecipes(registration);
        Industry4JEI.registerRecipes(registration);
        GrandMultiblockJEI.registerRecipes(registration);
        FortifiedJEI.registerRecipes(registration);
        CryosteelJEI.registerRecipes(registration);
        DeepFreezeJEI.registerRecipes(registration);
        RocketsJEI.registerRecipes(registration);
        WorkshopJEI.registerRecipes(registration);
        MachineKitJEI.registerRecipes(registration);
        AutoInfoJEI.registerRecipes(registration);
        FluidIndustryJEI.registerRecipes(registration);
        NatureJEI.registerRecipes(registration);
        FrontierJEI.registerRecipes(registration);
        HomesteadJEI.registerRecipes(registration);
        MillworksJEI.registerRecipes(registration);
        TransportJEI.registerRecipes(registration);
        CasingExpansionJEI.registerRecipes(registration);
        com.more_recipes.even_more_recipes.compat.jei.ironworks.IronWorksBJEI.registerRecipes(registration);
        com.more_recipes.even_more_recipes.compat.jei.ironworks.IronWorksCJEI.registerRecipes(registration);
        com.more_recipes.even_more_recipes.compat.jei.industry2.Industry2AJEI.registerRecipes(registration);
        com.more_recipes.even_more_recipes.compat.jei.industry2.Industry2BJEI.registerRecipes(registration);
        com.more_recipes.even_more_recipes.compat.jei.industry2.Industry2CJEI.registerRecipes(registration);
        com.more_recipes.even_more_recipes.compat.jei.steelworks.SteelWorksJEI.registerRecipes(registration);
        QuartzJEI.registerRecipes(registration);
        GemworksJEI.registerRecipes(registration);
        KineticInfo.register(registration);
        MeasuringInfo.register(registration);
        // Steel Drill: how to give it Fortune or Silk Touch (a special crafting recipe JEI can't show)
        registration.addIngredientInfo(new ItemStack(SteelActors.STEEL_DRILL_ITEM.get()), VanillaTypes.ITEM_STACK,
            Component.translatable("info.createevenmorerecipes.steel_drill"));
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        categories.forEach(c -> c.registerCatalysts(registration));
        WorkshopJEI.registerCatalysts(registration);
        NatureJEI.registerCatalysts(registration);
        FrontierJEI.registerCatalysts(registration);
        HomesteadJEI.registerCatalysts(registration);
        MillworksJEI.registerCatalysts(registration);
        NozzleInfo.registerCatalysts(registration);
        FabricationJEI.registerCatalysts(registration);
        HardwareJEI.registerCatalysts(registration);
        UtilityAlloysJEI.registerCatalysts(registration);
        SteelVariantsJEI.registerCatalysts(registration);
        QuartzJEI.registerCatalysts(registration);
        GemworksJEI.registerCatalysts(registration);
        FluidExpansionJEI.registerCatalysts(registration);
        com.more_recipes.even_more_recipes.compat.jei.ironworks.IronWorksBJEI.registerCatalysts(registration);
        com.more_recipes.even_more_recipes.compat.jei.ironworks.IronWorksCJEI.registerCatalysts(registration);
        com.more_recipes.even_more_recipes.compat.jei.industry2.Industry2AJEI.registerCatalysts(registration);
        com.more_recipes.even_more_recipes.compat.jei.industry2.Industry2BJEI.registerCatalysts(registration);
        com.more_recipes.even_more_recipes.compat.jei.industry2.Industry2CJEI.registerCatalysts(registration);
        addCatalyst(registration, "spout_filling", CreateEvenMoreRecipes.COMPRESSED_SPOUT.get());
        addCatalyst(registration, "draining", CreateEvenMoreRecipes.COMPRESSED_ITEM_DRAIN.get());
        addCatalyst(registration, "milling", CreateEvenMoreRecipes.COMPRESSED_MILLSTONE.get());
        addCatalyst(registration, "pressing", CreateEvenMoreRecipes.COMPRESSED_PRESS.get());
        addCatalyst(registration, "packing", CreateEvenMoreRecipes.COMPRESSED_PRESS.get());
        addCatalyst(registration, "automatic_packing", CreateEvenMoreRecipes.COMPRESSED_PRESS.get());
        // Parallel, Routed and Compressed Parallel machines
        for (String page : new String[] {"pressing", "packing", "automatic_packing"}) {
            addCatalyst(registration, page, ParallelMachines.PRESS.get());
            addCatalyst(registration, page, ParallelMachines.ROUTED_PRESS.get());
            addCatalyst(registration, page, ParallelMachines.COMPRESSED_PRESS.get());
        }
        for (String page : new String[] {"mixing", "automatic_shapeless", "automatic_brewing"}) {
            addCatalyst(registration, page, ParallelMachines.MIXER.get());
            addCatalyst(registration, page, ParallelMachines.ROUTED_MIXER.get());
            addCatalyst(registration, page, ParallelMachines.COMPRESSED_MIXER.get());
        }
        addCatalyst(registration, "deploying", ParallelMachines.DEPLOYER.get());
        addCatalyst(registration, "deploying", ParallelMachines.ROUTED_DEPLOYER.get());
        addCatalyst(registration, "deploying", ParallelMachines.COMPRESSED_DEPLOYER.get());
        addCatalyst(registration, "sequenced_assembly", ParallelMachines.ASSEMBLY_STATION.get());
        addCatalyst(registration, "sequenced_assembly", ParallelMachines.ROUTED_ASSEMBLY_STATION.get());
        addCatalyst(registration, "sequenced_assembly", ParallelMachines.COMPRESSED_ASSEMBLY_STATION.get());
        addCatalyst(registration, "mixing", CreateEvenMoreRecipes.COMPRESSED_MIXER.get());
        addCatalyst(registration, "automatic_shapeless", CreateEvenMoreRecipes.COMPRESSED_MIXER.get());
        addCatalyst(registration, "automatic_brewing", CreateEvenMoreRecipes.COMPRESSED_MIXER.get());
        addCatalyst(registration, "deploying", CreateEvenMoreRecipes.COMPRESSED_DEPLOYER.get());
        addCatalyst(registration, "crushing", CreateEvenMoreRecipes.COMPRESSED_CRUSHING_WHEEL.get());
        // Supercompressed tier (upgrades of the Compressed machines above)
        addCatalyst(registration, "spout_filling", Supercompressed.SPOUT.get());
        addCatalyst(registration, "draining", Supercompressed.ITEM_DRAIN.get());
        addCatalyst(registration, "milling", Supercompressed.MILLSTONE.get());
        addCatalyst(registration, "crushing", Supercompressed.CRUSHING_WHEEL.get());
        // Bulk Sanding falls back to Create's sandpaper polishing recipes: a fan behind a dead bush does them.
        addCatalyst(registration, "sandpaper_polishing", AllBlocks.ENCASED_FAN.get());
        addCatalyst(registration, "sandpaper_polishing", Items.DEAD_BUSH);
        addCatalyst(registration, "sawing", SteelActors.STEEL_SAW.get());
        addCatalyst(registration, "block_cutting", SteelActors.STEEL_SAW.get());
        // Create draws a Blaze Burner on heated basin recipes but lists it nowhere as a catalyst. The Friction Heater
        // only makes Heated (never Superheated), so its page says so.
        for (String page : new String[] {"mixing", "packing"})
            addCatalyst(registration, page, KineticHeat.FRICTION_HEATER.get());
        // The Mechanical Gunsmith makes the recipes of every TaCZ Gun Smith Table / workbench. TaCZ creates one
        // JEI type per table (tacz:<table>); its other tacz types are ammo/attachment lookups, not recipes.
        registration.getJeiHelpers().getAllRecipeTypes()
            .filter(type -> type.getUid().getNamespace().equals("tacz")
                && RecipeHolder.class.isAssignableFrom(type.getRecipeClass()))
            .forEach(type -> registration.addRecipeCatalysts(type, CreateEvenMoreRecipes.MECHANICAL_GUNSMITH.get(),
                CreateEvenMoreRecipes.COMPRESSED_MECHANICAL_GUNSMITH.get()));
        RevolutionJEI.registerCatalysts(registration);
    }

    /** Ore refining items and slurries of modded metals that no loaded mod provides. */
    @Override
    public void onRuntimeAvailable(IJeiRuntime runtime) {
        IIngredientManager ingredients = runtime.getIngredientManager();
        var items = OreProcessing.hiddenItems();
        if (!items.isEmpty())
            ingredients.removeIngredientsAtRuntime(VanillaTypes.ITEM_STACK, items);
        var fluids = OreProcessing.hiddenFluids();
        if (!fluids.isEmpty())
            ingredients.removeIngredientsAtRuntime(NeoForgeTypes.FLUID_STACK, fluids);
    }

    /** Create's JEI categories are named create:<name>; skipped if Create ever renames one. */
    private static void addCatalyst(IRecipeCatalystRegistration registration, String createCategory, ItemLike catalyst) {
        registration.getJeiHelpers()
            .getRecipeType(ResourceLocation.fromNamespaceAndPath("create", createCategory))
            .ifPresent(type -> registration.addRecipeCatalysts(type, catalyst));
    }

    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, path);
    }

    /**
     * An Encased Fan renamed to say what goes in front of it (lang key createevenmorerecipes.recipe.<page>.fan),
     * the way Create labels its fan catalysts ("Fan behind Lava").
     */
    private static ItemStack namedFan(String page) {
        ItemStack stack = AllBlocks.ENCASED_FAN.asStack();
        stack.set(DataComponents.CUSTOM_NAME, Component.translatable(CreateEvenMoreRecipes.MODID + ".recipe." + page + ".fan")
            .withStyle(style -> style.withItalic(false)));
        return stack;
    }
}
