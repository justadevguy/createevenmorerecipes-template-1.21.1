package com.more_recipes.even_more_recipes.ore_processing;

import java.util.ArrayList;
import java.util.Collection;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.fluids.BaseFlowingFluid;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

/**
 * Ore refining line: per-metal Ore Dust and Crystal items, Dirty and Clean Slurry fluids, Slag and Crushed Ancient
 * Debris. Every processing step is a data-pack recipe on Create's machines (milling, mixing, compacting) or on our
 * Bulk Melting / Bulk Fluxing fans; see {@code recipe/<type>/ore/}.
 * <p>
 * The slurries have no block or bucket: they live in tanks, pipes, basins, spouts and Fluid Canisters.
 */
public final class OreProcessing {
    public static final DeferredRegister<FluidType> FLUID_TYPES =
        DeferredRegister.create(NeoForgeRegistries.Keys.FLUID_TYPES, CreateEvenMoreRecipes.MODID);
    public static final DeferredRegister<Fluid> FLUIDS =
        DeferredRegister.create(Registries.FLUID, CreateEvenMoreRecipes.MODID);

    /** One registered fluid: its type, still (source) fluid and flowing fluid, and its render tint. */
    public record Slurry(DeferredHolder<FluidType, FluidType> type,
                         DeferredHolder<Fluid, BaseFlowingFluid.Source> source,
                         DeferredHolder<Fluid, BaseFlowingFluid.Flowing> flowing,
                         int tint) {}

    /** Molten metals made by {@link #molten(String, int)}; the client renders these with the molten textures. */
    private static final List<Slurry> MOLTEN_FLUIDS = new ArrayList<>();
    private static final Map<OreMetal, Slurry> MOLTEN = new EnumMap<>(OreMetal.class);
    private static final Map<OreMetal, DeferredItem<Item>> DUSTS = new EnumMap<>(OreMetal.class);
    private static final Map<OreMetal, DeferredItem<Item>> CONCENTRATES = new EnumMap<>(OreMetal.class);
    private static final Map<OreMetal, DeferredItem<Item>> CRYSTALS = new EnumMap<>(OreMetal.class);
    private static final Map<OreMetal, Slurry> DIRTY = new EnumMap<>(OreMetal.class);
    private static final Map<OreMetal, Slurry> CLEAN = new EnumMap<>(OreMetal.class);
    private static final Map<OreMetal, DeferredItem<Item>> PURE_CRYSTALS = new EnumMap<>(OreMetal.class);
    private static final Map<OreMetal, DeferredItem<Item>> FLAWLESS_CRYSTALS = new EnumMap<>(OreMetal.class);
    private static final Map<OreMetal, Slurry> PURE = new EnumMap<>(OreMetal.class);

    public static final DeferredItem<Item> CRUSHED_ANCIENT_DEBRIS =
        CreateEvenMoreRecipes.ITEMS.registerSimpleItem("crushed_ancient_debris", new Item.Properties().fireResistant());
    public static final DeferredItem<Item> SLAG = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("slag");

    static {
        for (OreMetal m : OreMetal.values()) {
            Item.Properties props = m.hot() ? new Item.Properties().fireResistant() : new Item.Properties();
            DUSTS.put(m, CreateEvenMoreRecipes.ITEMS.registerSimpleItem(m.id + "_ore_dust", props));
            CONCENTRATES.put(m, CreateEvenMoreRecipes.ITEMS.registerSimpleItem(m.id + "_concentrate", props));
            CRYSTALS.put(m, CreateEvenMoreRecipes.ITEMS.registerSimpleItem(m.id + "_crystal", props));
            DIRTY.put(m, slurry("dirty_" + m.id + "_slurry", m.dirtyColor, m.hot()));
            CLEAN.put(m, slurry(m.id + "_slurry", m.cleanColor, m.hot()));
            PURE_CRYSTALS.put(m, CreateEvenMoreRecipes.ITEMS.registerSimpleItem("pure_" + m.id + "_crystal", props));
            FLAWLESS_CRYSTALS.put(m,
                CreateEvenMoreRecipes.ITEMS.registerSimpleItem("flawless_" + m.id + "_crystal", props));
            PURE.put(m, slurry("pure_" + m.id + "_slurry", m.pureColor, m.hot()));
            MOLTEN.put(m, molten("molten_" + m.id, m.moltenColor));
        }
    }

    private OreProcessing() {}

    /**
     * Registers a bucketless, blockless fluid on our fluid registers. Also used for Blazesteel's Molten Blaze;
     * its tint (ARGB) is applied to the shared slurry textures (see OreProcessingClient#registerTinted).
     */
    public static Slurry slurry(String id, int tint, boolean hot) {
        return register(id, tint, 1800, 3000, hot ? 1300 : 300, hot ? 10 : 0);
    }

    /**
     * Registers a molten metal: a bucketless, blockless hot fluid that glows. Used for every {@link OreMetal} and
     * for other metals (Bronze, Steel) by id; the client draws these with the molten textures.
     */
    public static Slurry molten(String id, int tint) {
        Slurry fluid = register(id, tint, 3000, 6000, 1500, 15);
        MOLTEN_FLUIDS.add(fluid);
        return fluid;
    }

    private static Slurry register(String id, int tint, int density, int viscosity, int temperature, int light) {
        DeferredHolder<FluidType, FluidType> type = FLUID_TYPES.register(id, () -> new FluidType(
            FluidType.Properties.create()
                .density(density)
                .viscosity(viscosity)
                .temperature(temperature)
                .lightLevel(light)
                .canConvertToSource(false)
                .canDrown(true)
                .canSwim(false)));
        // Source and flowing fluids refer to each other through the shared properties.
        BaseFlowingFluid.Properties[] props = new BaseFlowingFluid.Properties[1];
        DeferredHolder<Fluid, BaseFlowingFluid.Source> source =
            FLUIDS.register(id, () -> new BaseFlowingFluid.Source(props[0]));
        DeferredHolder<Fluid, BaseFlowingFluid.Flowing> flowing =
            FLUIDS.register("flowing_" + id, () -> new BaseFlowingFluid.Flowing(props[0]));
        props[0] = new BaseFlowingFluid.Properties(type, source, flowing);
        return new Slurry(type, source, flowing, tint);
    }

    public static DeferredItem<Item> dust(OreMetal m) {
        return DUSTS.get(m);
    }

    public static DeferredItem<Item> concentrate(OreMetal m) {
        return CONCENTRATES.get(m);
    }

    public static DeferredItem<Item> crystal(OreMetal m) {
        return CRYSTALS.get(m);
    }

    public static Slurry dirtySlurry(OreMetal m) {
        return DIRTY.get(m);
    }

    public static Slurry cleanSlurry(OreMetal m) {
        return CLEAN.get(m);
    }

    public static DeferredItem<Item> pureCrystal(OreMetal m) {
        return PURE_CRYSTALS.get(m);
    }

    public static DeferredItem<Item> flawlessCrystal(OreMetal m) {
        return FLAWLESS_CRYSTALS.get(m);
    }

    public static Slurry pureSlurry(OreMetal m) {
        return PURE.get(m);
    }

    /** The molten fluid of an ore line metal (id {@code molten_<id>}). */
    public static Slurry molten(OreMetal m) {
        return MOLTEN.get(m);
    }

    /** Every molten metal registered through {@link #molten(String, int)}. */
    public static List<Slurry> allMolten() {
        return MOLTEN_FLUIDS;
    }

    public static List<Slurry> allSlurries() {
        List<Slurry> all = new ArrayList<>(DIRTY.values());
        all.addAll(CLEAN.values());
        all.addAll(PURE.values());
        return all;
    }

    /** Called from the mod constructor; also loads this class so the items are added to ITEMS in time. */
    public static void register(IEventBus modEventBus) {
        FLUID_TYPES.register(modEventBus);
        FLUIDS.register(modEventBus);
    }

    /** Creative tab contents, skipping modded metals that no loaded mod provides. */
    public static List<ItemStack> tabItems() {
        List<ItemStack> items = new ArrayList<>();
        items.add(CRUSHED_ANCIENT_DEBRIS.toStack());
        for (OreMetal m : OreMetal.values())
            if (!m.hidden()) {
                items.add(dust(m).toStack());
                items.add(concentrate(m).toStack());
                items.add(crystal(m).toStack());
                items.add(pureCrystal(m).toStack());
                items.add(flawlessCrystal(m).toStack());
            }
        items.add(SLAG.toStack());
        return items;
    }

    /** Items of hidden metals, for JEI to remove. */
    public static Collection<ItemStack> hiddenItems() {
        List<ItemStack> items = new ArrayList<>();
        for (OreMetal m : OreMetal.values())
            if (m.hidden()) {
                items.add(dust(m).toStack());
                items.add(concentrate(m).toStack());
                items.add(crystal(m).toStack());
                items.add(pureCrystal(m).toStack());
                items.add(flawlessCrystal(m).toStack());
            }
        items.addAll(Alloys.hiddenItems());
        return items;
    }

    /** Fluids of hidden metals, for JEI to remove. */
    public static Collection<FluidStack> hiddenFluids() {
        List<FluidStack> fluids = new ArrayList<>();
        for (OreMetal m : OreMetal.values())
            if (m.hidden())
                for (Slurry s : List.of(dirtySlurry(m), cleanSlurry(m), pureSlurry(m), molten(m))) {
                    fluids.add(new FluidStack(s.source().get(), FluidType.BUCKET_VOLUME));
                    fluids.add(new FluidStack(s.flowing().get(), FluidType.BUCKET_VOLUME));
                }
        fluids.addAll(Alloys.hiddenFluids());
        return fluids;
    }
}
