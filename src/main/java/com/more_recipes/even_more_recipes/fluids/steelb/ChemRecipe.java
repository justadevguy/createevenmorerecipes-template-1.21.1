package com.more_recipes.even_more_recipes.fluids.steelb;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.mojang.serialization.MapCodec;
import com.more_recipes.even_more_recipes.gasworks.pressure.PressureLevel;
import com.more_recipes.even_more_recipes.ore_processing.autoclave.AutoclaveHeat;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopRecipeType;
import com.simibubi.create.content.processing.recipe.HeatCondition;
import com.simibubi.create.content.processing.recipe.ProcessingRecipe;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;

/**
 * A recipe of one of the Steel B chemistry machines: fluids in (and no item ingredient), fluids and / or items out,
 * {@code processing_time} in ticks, optional {@code heat_requirement}, {@code ultra} and {@code catalyst}
 * ({@link ChemParams}). The machine matches it by its tanks, never through {@link #matches}. The four types
 * ({@link Kind}) share this class and differ only in what they allow.
 */
public class ChemRecipe extends ProcessingRecipe<SingleRecipeInput, ChemParams> {

    public static final int DEFAULT_TIME = 200;

    /** The recipe types and their limits. */
    public enum Kind {
        /** Hydrotreater: 2 fluids in, up to 2 fluids out, optional catalyst. */
        HYDROTREATING("hydrotreating", 2, 2, 0, true, false, true),
        /** Steam Cracker: up to 2 fluids in, up to 4 fluids and 9 items out, heat or Ultra. */
        STEAM_CRACKING("steam_cracking", 2, 4, 9, true, true, false),
        /** Polymerizer: up to 2 fluids in, items out, optional heat. */
        POLYMERIZING("polymerizing", 2, 0, 9, true, false, false),
        /** Prilling Tower: 2 fluids in, 1 item out. */
        PRILLING("prilling", 2, 0, 1, false, false, false),
        /** Catalytic Reformer: up to 2 fluids in, up to 2 fluids out, heat and optional catalyst. */
        REFORMING("reforming", 2, 2, 0, true, false, true),
        /** Oil Works Fluid Catalytic Cracker: 2 fluids in, up to 4 fluids and 3 items out, heat, optional catalyst. */
        CATALYTIC_CRACKING("catalytic_cracking", 2, 4, 3, true, false, true),
        /** Oil Works Delayed Coker: 2 fluids in, up to 2 fluids and 9 items out, heat or Ultra. */
        DELAYED_COKING("delayed_coking", 2, 2, 9, true, true, false),
        /** Oil Works Desalter: 2 fluids in, 2 fluids out, no heat. */
        DESALTING("desalting", 2, 2, 0, false, false, false),
        /** Oil Works Amine Treater: 2 fluids in, 2 fluids out, heat for regeneration. */
        AMINE_TREATING("amine_treating", 2, 2, 0, true, false, false),
        /** Oil Works Fuel Blending Tank: 2 fluids in, 1 fluid out, no heat. */
        FUEL_BLENDING("fuel_blending", 2, 1, 0, false, false, false),
        /** Gas Expansion Gas Dehydrator: 1 gas in, up to 2 fluids out, heat to regenerate, desiccant catalyst. */
        GAS_DRYING("gas_drying", 2, 2, 0, true, false, true),
        /** Gas Expansion Isomerisation Unit: a gas in, its isomer out, heat and catalyst. */
        ISOMERISING("isomerising", 1, 1, 0, true, false, true),
        /** Gas Expansion Carbon Black Furnace: a gas burnt short of air into soot and hydrogen. */
        GAS_PYROLYSIS("gas_pyrolysis", 1, 1, 1, true, true, false),
        /** Oil Expansion Shale Shaker: spent mud in, drilling mud and cuttings out. */
        SHALE_SHAKING("shale_shaking", 1, 1, 2, false, false, false),
        /** Oil Expansion Three-Phase Separator: live crude in, crude, gas and produced water out. */
        THREE_PHASE_SEPARATING("three_phase_separating", 1, 3, 0, false, false, false),
        /** Oil Expansion Produced Water Treater: produced water in (with wash water or heat). */
        WATER_TREATING("water_treating", 2, 2, 0, true, false, false),
        /** Oil Expansion Hydrocracker: heavy feed and hydrogen in, light fuels and H2S out, heat, pressure, catalyst. */
        HYDROCRACKING("hydrocracking", 2, 3, 0, true, false, true),
        /** Oil Expansion Visbreaker: a heavy residue mildly cracked, heat. */
        VISBREAKING("visbreaking", 2, 3, 0, true, false, false),
        /** Oil Expansion Propane Deasphalter: residue and propane in, deasphalted oil and asphaltene out. */
        DEASPHALTING("deasphalting", 2, 1, 1, false, false, false),
        /** Oil Expansion Bitumen Oxidiser: residue and air in, blown bitumen out, heat. */
        BITUMEN_OXIDISING("bitumen_oxidising", 2, 1, 0, true, false, false),
        /** Oil Expansion Tar Still: tar in; creosote, light oil, naphthalene and pitch out, heat. */
        TAR_STILLING("tar_stilling", 1, 2, 2, true, false, false),
        /** Oil Expansion Dewaxing Unit: lube cut and toluene in, motor oil and slack wax out. */
        DEWAXING("dewaxing", 2, 1, 1, false, false, false);

        public final String id;
        public final int maxFluidIn;
        public final int maxFluidOut;
        public final int maxItemOut;
        public final boolean heat;
        public final boolean ultra;
        public final boolean catalyst;
        public final WorkshopRecipeType type;

        Kind(String id, int maxFluidIn, int maxFluidOut, int maxItemOut, boolean heat, boolean ultra, boolean catalyst) {
            this.id = id;
            this.maxFluidIn = maxFluidIn;
            this.maxFluidOut = maxFluidOut;
            this.maxItemOut = maxItemOut;
            this.heat = heat;
            this.ultra = ultra;
            this.catalyst = catalyst;
            this.type = WorkshopRecipeType.create(id, () -> new Serializer(this));
        }
    }

    private final Kind kind;

    public ChemRecipe(Kind kind, ChemParams params) {
        super(kind.type, params);
        this.kind = kind;
    }

    public Kind kind() {
        return kind;
    }

    public int time() {
        return processingDuration > 0 ? processingDuration : DEFAULT_TIME;
    }

    public boolean ultra() {
        return params.ultra;
    }

    /** The catalyst ingredient, or null. */
    public @Nullable Ingredient catalyst() {
        return params.catalyst;
    }

    /** The pressure the recipe needs, or NONE. */
    public PressureLevel pressure() {
        return params.pressure;
    }

    /** The heat condition to test and show: Ultra implies superheated. */
    public HeatCondition heat() {
        return ultra() ? HeatCondition.SUPERHEATED : requiredHeat;
    }

    /** True if the heat under the machine is enough. */
    public boolean heatSatisfied(AutoclaveHeat heat) {
        return ultra() ? heat.ultra() : heat.satisfies(requiredHeat);
    }

    @Override
    public boolean matches(SingleRecipeInput input, Level level) {
        return false;
    }

    @Override
    public List<String> validate() {
        List<String> errors = super.validate();
        if (!ingredients.isEmpty())
            errors.add(kind.id + " takes no item ingredient (a catalyst goes in \"catalyst\").");
        if (fluidIngredients.isEmpty())
            errors.add(kind.id + " needs at least one fluid ingredient.");
        if (fluidResults.isEmpty() && results.isEmpty())
            errors.add(kind.id + " needs a result.");
        if (params.ultra && !kind.ultra)
            errors.add(kind.id + " has no ultra heat.");
        if (params.catalyst != null && !kind.catalyst)
            errors.add(kind.id + " takes no catalyst.");
        if (kind == Kind.PRILLING && (fluidIngredients.size() != 2 || results.size() != 1))
            errors.add("prilling needs exactly 2 fluids in and 1 item out.");
        return errors;
    }

    @Override
    protected int getMaxInputCount() {
        return 0;
    }

    @Override
    protected int getMaxOutputCount() {
        return kind.maxItemOut;
    }

    @Override
    protected int getMaxFluidInputCount() {
        return kind.maxFluidIn;
    }

    @Override
    protected int getMaxFluidOutputCount() {
        return kind.maxFluidOut;
    }

    @Override
    protected boolean canSpecifyDuration() {
        return true;
    }

    @Override
    protected boolean canRequireHeat() {
        return kind.heat;
    }

    public static class Serializer implements RecipeSerializer<ChemRecipe> {

        private final MapCodec<ChemRecipe> codec;
        private final StreamCodec<RegistryFriendlyByteBuf, ChemRecipe> streamCodec;

        public Serializer(Kind kind) {
            ProcessingRecipe.Factory<ChemParams, ChemRecipe> factory = params -> new ChemRecipe(kind, params);
            codec = ProcessingRecipe.codec(factory, ChemParams.CODEC);
            streamCodec = ProcessingRecipe.streamCodec(factory, ChemParams.STREAM_CODEC);
        }

        @Override
        public MapCodec<ChemRecipe> codec() {
            return codec;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, ChemRecipe> streamCodec() {
            return streamCodec;
        }
    }
}
