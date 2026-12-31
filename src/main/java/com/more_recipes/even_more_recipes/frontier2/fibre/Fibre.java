package com.more_recipes.even_more_recipes.frontier2.fibre;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.frontier2.Frontier2Fluids;
import com.more_recipes.even_more_recipes.workshop.BurnerFluidFuel;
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
 * Chat 1 of the Frontier + Workshop expansion: the fibre line. Flax and Hemp ({@link FibreCrops}), the Retting Tank (stalks
 * and Water into retted fibre and Retting Liquor), the Spinning Wheel (retted fibre and wool into Linen Thread, Hemp Twine
 * and Wool Yarn) and the liquid fuels of the early fluids ({@link Frontier2Fluids}). See {@code guide/systems/frontier-workshop.md}.
 */
public final class Fibre {

    public static final WorkshopRecipeType RETTING = WorkshopRecipeType.create("retting", RettingRecipe::new);
    public static final WorkshopRecipeType SPINNING = WorkshopRecipeType.create("spinning", SpinningRecipe::new);

    public static final Machine<RettingTankBlock, RettingTankBlockEntity> RETTING_TANK = WorkshopMachines.register("retting_tank",
        RettingTankBlock::new,
        (type, pos, state) -> new RettingTankBlockEntity(type, pos, state),
        WorkshopMachines.properties(MapColor.COLOR_GREEN));
    public static final Machine<SpinningWheelBlock, SpinningWheelBlockEntity> SPINNING_WHEEL = WorkshopMachines.register("spinning_wheel",
        SpinningWheelBlock::new,
        (type, pos, state) -> new SpinningWheelBlockEntity(type, pos, state),
        WorkshopMachines.properties(MapColor.WOOD));

    public static final DeferredItem<Item> RETTED_FLAX = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("retted_flax");
    public static final DeferredItem<Item> RETTED_HEMP = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("retted_hemp");
    public static final DeferredItem<Item> LINEN_THREAD = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("linen_thread");
    public static final DeferredItem<Item> HEMP_TWINE = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("hemp_twine");
    public static final DeferredItem<Item> WOOL_YARN = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("wool_yarn");

    /** Burner fuels: mB per refuel, and how long that keeps a Blaze Burner Kindled. */
    public static final int LAMP_OIL_BURNER_TICKS = 600;
    public static final int PINE_PITCH_BURNER_TICKS = 1200;
    public static final int BURNER_FUEL_AMOUNT = 100;

    static {
        WorkshopMachines.armPoint("retting_tank", RETTING_TANK.block());
        WorkshopMachines.armPoint("spinning_wheel", SPINNING_WHEEL.block());
    }

    private Fibre() {}

    /** Called from {@code Frontier2.init()}: loading the class registers everything above. */
    public static void init() {
        FibreCrops.init();
    }

    /** In {@code commonSetup}'s {@code enqueueWork}: stress, Display Sources, liquid fuels. */
    public static void commonSetup() {
        WorkshopMachines.stress(RETTING_TANK.block(), RettingTankBlockEntity.STRESS_IMPACT, false);
        WorkshopMachines.stress(SPINNING_WHEEL.block(), SpinningWheelBlockEntity.STRESS_IMPACT, false);
        DisplaySource.BY_BLOCK.add(RETTING_TANK.block().get(), Workshop.MACHINE_DISPLAY_SOURCE.get());
        DisplaySource.BY_BLOCK.add(SPINNING_WHEEL.block().get(), Workshop.MACHINE_DISPLAY_SOURCE.get());
        BurnerFluidFuel.register(Frontier2Fluids.LAMP_OIL.source(), BURNER_FUEL_AMOUNT, LAMP_OIL_BURNER_TICKS);
        BurnerFluidFuel.register(Frontier2Fluids.PINE_PITCH.source(), BURNER_FUEL_AMOUNT, PINE_PITCH_BURNER_TICKS);
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        WorkshopMachineBlockEntity.registerCapabilities(event, RETTING_TANK.type().get());
        WorkshopMachineBlockEntity.registerCapabilities(event, SPINNING_WHEEL.type().get());
    }

    public static List<ItemStack> tabItems() {
        List<ItemStack> items = new ArrayList<>(FibreCrops.tabItems());
        items.add(RETTED_FLAX.toStack());
        items.add(RETTED_HEMP.toStack());
        items.add(LINEN_THREAD.toStack());
        items.add(HEMP_TWINE.toStack());
        items.add(WOOL_YARN.toStack());
        items.add(RETTING_TANK.stack());
        items.add(SPINNING_WHEEL.stack());
        return items;
    }
}
