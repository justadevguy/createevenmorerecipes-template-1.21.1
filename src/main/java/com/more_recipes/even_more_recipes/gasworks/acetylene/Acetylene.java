package com.more_recipes.even_more_recipes.gasworks.acetylene;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.fluids.ExpansionFluids;
import com.more_recipes.even_more_recipes.gemworks.GemMachineBlock;
import com.more_recipes.even_more_recipes.gemworks.GemRecipe;
import com.more_recipes.even_more_recipes.workshop.Workshop;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines.Machine;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopRecipeType;
import com.simibubi.create.api.behaviour.display.DisplaySource;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * Holder of Gas Expansion's acetylene line (chat 3): Calcium Carbide, the Carbide Furnace, the Acetylene Generator, the
 * two torches, the Carbide Lamp and the helmet lamp. A sub-holder of {@code Gasworks}.
 */
public final class Acetylene {

    public static final WorkshopRecipeType CARBIDE_SMELTING = WorkshopRecipeType.create("carbide_smelting",
        () -> new GemRecipe.Serializer<>(CarbideSmeltingRecipe::new));
    public static final WorkshopRecipeType ACETYLENE_GENERATION = WorkshopRecipeType.create("acetylene_generation",
        () -> new GemRecipe.Serializer<>(AcetyleneRecipe::new));

    public static final DeferredItem<Item> CALCIUM_CARBIDE = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("calcium_carbide");

    public static final Machine<GemMachineBlock<CarbideFurnaceBlockEntity>, CarbideFurnaceBlockEntity> CARBIDE_FURNACE =
        WorkshopMachines.register("carbide_furnace",
            props -> new GemMachineBlock<>(props, CarbideFurnaceBlockEntity.class, () -> Acetylene.CARBIDE_FURNACE.type().get()),
            (type, pos, state) -> new CarbideFurnaceBlockEntity(type, pos, state),
            WorkshopMachines.properties(MapColor.COLOR_BLACK));
    public static final Machine<GemMachineBlock<AcetyleneGeneratorBlockEntity>, AcetyleneGeneratorBlockEntity> GENERATOR =
        WorkshopMachines.register("acetylene_generator",
            props -> new GemMachineBlock<>(props, AcetyleneGeneratorBlockEntity.class, () -> Acetylene.GENERATOR.type().get()),
            (type, pos, state) -> new AcetyleneGeneratorBlockEntity(type, pos, state),
            WorkshopMachines.properties(MapColor.COLOR_YELLOW));

    public static final DeferredItem<CuttingTorchItem> CUTTING_TORCH =
        CreateEvenMoreRecipes.ITEMS.registerItem("cutting_torch", CuttingTorchItem::new);
    public static final DeferredItem<WeldingTorchItem> WELDING_TORCH =
        CreateEvenMoreRecipes.ITEMS.registerItem("welding_torch", WeldingTorchItem::new);
    public static final DeferredItem<HelmetLampItem> HELMET_LAMP =
        CreateEvenMoreRecipes.ITEMS.registerItem("carbide_helmet_lamp", HelmetLampItem::new);

    public static final DeferredBlock<CarbideLampBlock> LAMP = CreateEvenMoreRecipes.BLOCKS.registerBlock("carbide_lamp",
        CarbideLampBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_YELLOW).strength(1.5f, 3f)
            .sound(SoundType.LANTERN).noOcclusion().lightLevel(state -> state.getValue(CarbideLampBlock.FUEL) > 0 ? 14 : 0));
    public static final DeferredItem<BlockItem> CARBIDE_LAMP_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(LAMP);

    static {
        WorkshopMachines.armPoint("carbide_furnace", CARBIDE_FURNACE.block());
        WorkshopMachines.armPoint("acetylene_generator", GENERATOR.block());
    }

    private Acetylene() {}

    public static Fluid gas() {
        return ExpansionFluids.ACETYLENE.source().get();
    }

    /** Mod constructor: loading the class registers everything. */
    public static void init() {}

    public static void commonSetup() {
        WorkshopMachines.stress(CARBIDE_FURNACE.block(), CarbideFurnaceBlockEntity.STRESS_IMPACT, false);
        WorkshopMachines.stress(GENERATOR.block(), AcetyleneGeneratorBlockEntity.STRESS_IMPACT, false);
        DisplaySource.BY_BLOCK.add(CARBIDE_FURNACE.block().get(), Workshop.MACHINE_DISPLAY_SOURCE.get());
        DisplaySource.BY_BLOCK.add(GENERATOR.block().get(), Workshop.MACHINE_DISPLAY_SOURCE.get());
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        WorkshopMachineBlockEntity.registerCapabilities(event, CARBIDE_FURNACE.type().get());
        WorkshopMachineBlockEntity.registerCapabilities(event, GENERATOR.type().get());
        event.registerItem(Capabilities.FluidHandler.ITEM, (stack, ctx) -> new AcetyleneToolItem.Handler(stack),
            CUTTING_TORCH, WELDING_TORCH, HELMET_LAMP);
    }

    public static List<ItemStack> tabItems() {
        return List.of(CALCIUM_CARBIDE.toStack(), CARBIDE_FURNACE.stack(), GENERATOR.stack(), CUTTING_TORCH.toStack(),
            WELDING_TORCH.toStack(), CARBIDE_LAMP_ITEM.toStack(), HELMET_LAMP.toStack());
    }
}
