package com.more_recipes.even_more_recipes.lubrication;

import java.util.List;
import java.util.function.Supplier;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.kinetic.KineticTier;
import com.more_recipes.even_more_recipes.workshop.WorkshopFluids;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.FluidStack;

/**
 * One lubricant grade: a fluid (fed by Drip Oilers, Oil Cans, the Central Lubricator and the Trip Hammer / Extruder
 * tanks) or a grease item (applied by hand or by a Deployer). {@code speed} multiplies a lubricated machine's working
 * speed; {@code hammerSpeed} is the Trip Hammer's own, larger bonus. A fluid lasts {@code ticksPerMb} ticks per mB, a
 * grease {@code greaseTicks} per item. The numbers are copied by hand into the lang, the JEI pages and
 * {@code guide/systems/lubrication.md}.
 */
public record Lubricant(String id, int index, float speed, float hammerSpeed,
                        @Nullable Supplier<? extends Fluid> fluid, int ticksPerMb,
                        @Nullable Supplier<? extends Item> item, int greaseTicks) {

    public static final Lubricant PLANT_OIL = new Lubricant("plant_oil", 0, 1.25f, 1.5f,
        () -> WorkshopFluids.PLANT_OIL.source().get(), 20, null, 0);
    public static final Lubricant GEAR_OIL = new Lubricant("gear_oil", 1, 1.5f, 2.0f,
        () -> KineticTier.GEAR_OIL.source().get(), 40, null, 0);
    public static final Lubricant SYNTHETIC_LUBRICANT = new Lubricant("synthetic_lubricant", 2, 2.0f, 2.5f,
        () -> LubricationFluids.SYNTHETIC_LUBRICANT.source().get(), 60, null, 0);

    /** Booster Fluids: the top lubricant (Reactor, titanium: Synthetic Lubricant + Tetrafluoroethylene), x2.5, Trip Hammer x3.25. */
    public static final Lubricant PERFLUORO_OIL = new Lubricant("perfluoro_oil", 7, 2.5f, 3.25f,
        () -> com.more_recipes.even_more_recipes.booster.BoosterFluids.PERFLUORO_OIL.source().get(), 90, null, 0);

    /** Oil Expansion: dewaxed Lube Cut. */
    public static final Lubricant MOTOR_OIL = new Lubricant("motor_oil", 8, 1.75f, 2.25f,
        () -> com.more_recipes.even_more_recipes.fluids.ExpansionFluids.MOTOR_OIL.source().get(), 50, null, 0);

    public static final Lubricant GREASE = new Lubricant("grease", 3, 1.15f, 1.3f,
        null, 0, Lubrication.GREASE, 12000);
    public static final Lubricant GEAR_GREASE = new Lubricant("gear_grease", 4, 1.35f, 1.7f,
        null, 0, Lubrication.GEAR_GREASE, 18000);
    public static final Lubricant SYNTHETIC_GREASE = new Lubricant("synthetic_grease", 5, 1.75f, 2.25f,
        null, 0, Lubrication.SYNTHETIC_GREASE, 24000);
    public static final Lubricant BLAZING_GREASE = new Lubricant("blazing_grease", 6, 2.0f, 2.5f,
        null, 0, Lubrication.BLAZING_GREASE, 48000);

    /** Every grade, indexed by {@link #index()}. */
    public static final List<Lubricant> ALL = List.of(PLANT_OIL, GEAR_OIL, SYNTHETIC_LUBRICANT,
        GREASE, GEAR_GREASE, SYNTHETIC_GREASE, BLAZING_GREASE, PERFLUORO_OIL, MOTOR_OIL);
    /** The fluid grades, weakest first. */
    public static final List<Lubricant> FLUIDS = List.of(PLANT_OIL, GEAR_OIL, MOTOR_OIL,
        SYNTHETIC_LUBRICANT, PERFLUORO_OIL);
    /** The grease grades, weakest first. */
    public static final List<Lubricant> GREASES = List.of(GREASE, GEAR_GREASE, SYNTHETIC_GREASE, BLAZING_GREASE);

    public boolean isFluid() {
        return fluid != null;
    }

    /** Lang {@code createevenmorerecipes.lubricant.<id>}. */
    public Component displayName() {
        return Component.translatable("createevenmorerecipes.lubricant." + id);
    }

    public static @Nullable Lubricant byId(String id) {
        for (Lubricant lubricant : ALL)
            if (lubricant.id.equals(id))
                return lubricant;
        return null;
    }

    public static @Nullable Lubricant forFluid(Fluid fluid) {
        for (Lubricant lubricant : FLUIDS)
            if (fluid.isSame(lubricant.fluid.get()))
                return lubricant;
        return null;
    }

    public static @Nullable Lubricant forFluid(FluidStack stack) {
        return stack.isEmpty() ? null : forFluid(stack.getFluid());
    }

    public static boolean isLubricant(FluidStack stack) {
        return forFluid(stack) != null;
    }

    public static @Nullable Lubricant forItem(Item item) {
        for (Lubricant lubricant : GREASES)
            if (lubricant.item.get() == item)
                return lubricant;
        return null;
    }
}
