package com.more_recipes.even_more_recipes.tiered_fluids;

import java.util.Locale;

import org.jetbrains.annotations.Nullable;

import com.mojang.serialization.Codec;

import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Our versions of Create's fluid blocks (tank, steam engine, pipes, pump, smart pipe, valve). Create's own
 * copper blocks have no tier (null). Each tier is its own pipe network (see TieredFluidBlock), its tanks only
 * merge with each other, and its engines only run on its own tanks.
 *
 * A tier is a material plus whether it is compressed. Every stat is the material's grade (copper/iron 1,
 * PVC 0.5, galvanized 1.5, bronze 2, PTFE 2, cast iron 3, steel 4, titanium 6, carbon steel 7, blazesteel 8, cryosteel 9) times the compressed multiplier when compressed, e.g. a Compressed Steel tank
 * holds 4 x 10 = 40x Create's tank.
 */
public enum FluidTier implements StringRepresentable {
    IRON("iron_", Material.IRON, false),
    COMPRESSED("compressed_", Material.COPPER, true),
    COMPRESSED_IRON("compressed_iron_", Material.IRON, true),
    BRONZE("bronze_", Material.BRONZE, false),
    STEEL("steel_", Material.STEEL, false),
    COMPRESSED_BRONZE("compressed_bronze_", Material.BRONZE, true),
    COMPRESSED_STEEL("compressed_steel_", Material.STEEL, true),
    BLAZESTEEL("blazesteel_", Material.BLAZESTEEL, false),
    COMPRESSED_BLAZESTEEL("compressed_blazesteel_", Material.BLAZESTEEL, true),
    // Foundry update: between Bronze and Steel in grade and in the upgrade chain, appended so ordinals don't move.
    CAST_IRON("cast_iron_", Material.CAST_IRON, false),
    COMPRESSED_CAST_IRON("compressed_cast_iron_", Material.CAST_IRON, true),
    // Frontier update: Galvanized Iron (grade 1.5) between Iron and Bronze, appended so ordinals don't move.
    GALVANIZED("galvanized_", Material.GALVANIZED, false),
    COMPRESSED_GALVANIZED("compressed_galvanized_", Material.GALVANIZED, true),
    // Fluid Expansion F5p: PVC (grade 0.5), the cheap low-pressure plastic tier; no steam engine, no Compressed version.
    PVC("pvc_", Material.PVC, false),
    // Titanium update: Grade 6 between Steel (4) and Blazesteel (8), appended so ordinals don't move.
    TITANIUM("titanium_", Material.TITANIUM, false),
    COMPRESSED_TITANIUM("compressed_titanium_", Material.TITANIUM, true),
    // Fluid Expansion III chat 2: PTFE (grade 2), the only tier that holds superacids (C3); plastic, so no steam engine.
    PTFE("ptfe_", Material.PTFE, false),
    COMPRESSED_PTFE("compressed_ptfe_", Material.PTFE, true),
    // Industry IV chat 8: Carbon Steel (grade 7) between Titanium and Blazesteel, appended so ordinals don't move.
    CARBON_STEEL("carbon_steel_", Material.CARBON_STEEL, false),
    COMPRESSED_CARBON_STEEL("compressed_carbon_steel_", Material.CARBON_STEEL, true),
    // Cryosteel chat 2: Cryosteel (grade 9) above Blazesteel, appended so ordinals don't move.
    CRYOSTEEL("cryosteel_", Material.CRYOSTEEL, false),
    COMPRESSED_CRYOSTEEL("compressed_cryosteel_", Material.CRYOSTEEL, true),
    // Steel Variants chat 2: Stainless Steel, a food-grade side-grade of Steel (grade 4, no steam engine), appended.
    STAINLESS("stainless_steel_", Material.STAINLESS, false),
    // Appended by tools/tables/gen_fluid_sets.py from fluid_sets_table.py: never edit between the marks.
    // <table>
    // </table>
    ;

    public static final Codec<FluidTier> CODEC = StringRepresentable.fromEnum(FluidTier::values);

    /** Tank storage per block, compared to Create's tank. */
    public static final int COMPRESSED_TANK_CAPACITY = 10;
    /** Water a compressed boiler needs per level, compared to Create's boiler (10 mB/t becomes 100 mB/t). */
    public static final int COMPRESSED_BOILER_WATER = 10;
    /** Steam engine stress capacity, compared to Create's engine. */
    public static final double COMPRESSED_ENGINE_CAPACITY = 5;
    /** Pump pressure (and so flow rate), compared to Create's pump: 1280 mB/t at 256 RPM. */
    public static final float COMPRESSED_PUMP_PRESSURE = 10;
    /** Pump stress per RPM, compared to Create's pump. */
    public static final double COMPRESSED_PUMP_STRESS = 8;

    /**
     * What a tier is made of: its grade multiplies every stat, its base block gives the block properties. Boilers
     * of an ultraHeat material (like every compressed tier's) only take heat from Ultra-heated Extreme Blaze Burners.
     */
    public enum Material {
        COPPER(1, Blocks.COPPER_BLOCK, false, 0),
        IRON(1, Blocks.IRON_BLOCK, false, 0),
        GALVANIZED(1.5, Blocks.IRON_BLOCK, false, 2),
        BRONZE(2, Blocks.COPPER_BLOCK, false, 0),
        CAST_IRON(3, Blocks.IRON_BLOCK, false, 2),
        STEEL(4, Blocks.IRON_BLOCK, false, 2),
        TITANIUM(6, Blocks.IRON_BLOCK, false, 2),
        CARBON_STEEL(7, Blocks.IRON_BLOCK, false, 2),
        BLAZESTEEL(8, Blocks.IRON_BLOCK, true, 2),
        // Cryosteel: the cold metal above Blazesteel, grade 9; like Blazesteel its boilers only take Ultra heat.
        CRYOSTEEL(9, Blocks.IRON_BLOCK, true, 2),
        // Stainless: Steel's numbers, food-grade (see FluidViscosity), no steam engine.
        STAINLESS(4, Blocks.IRON_BLOCK, false, 2),
        // Plastic: corrosion resistant, but melts in any fluid at 400 K or hotter (lava 1300, molten metals 1500).
        PVC(0.5, Blocks.WHITE_CONCRETE, false, 2, 400),
        // Fluid Expansion III: fluoropolymer, resists every corrosion level incl. superacids (C3); melts above 590 K.
        PTFE(2, Blocks.WHITE_CONCRETE, false, 3, 590),
        // <table>
        // </table>
        ;

        /** Multiplies every stat; fractional (Galvanized 1.5), so int stats are rounded at their call sites. */
        public final double grade;
        public final Block baseBlock;
        public final boolean ultraHeat;
        /** Fluid Expansion corrosion: mild and strong corrosive fluids (C1, C2) don't rust this material's pipes and tanks. */
        public final boolean corrosionResistant;
        /**
         * The highest corrosion level (see {@code FluidHazards.corrosionLevel}) this material shrugs off: 0 none (copper,
         * iron, bronze), 2 mild and strong acids (galvanized, cast iron, steel, titanium, carbon steel, blazesteel, cryosteel, PVC), 3 superacids too (PTFE).
         */
        public final int corrosionResistance;
        /** Fluid Expansion: the hottest fluid (FluidType temperature, K) this material carries before it melts. */
        public final int maxFluidTemperature;

        Material(double grade, Block baseBlock, boolean ultraHeat, int corrosionResistance) {
            this(grade, baseBlock, ultraHeat, corrosionResistance, Integer.MAX_VALUE);
        }

        Material(double grade, Block baseBlock, boolean ultraHeat, int corrosionResistance, int maxFluidTemperature) {
            this.grade = grade;
            this.baseBlock = baseBlock;
            this.ultraHeat = ultraHeat;
            this.corrosionResistance = corrosionResistance;
            this.corrosionResistant = corrosionResistance >= 2;
            this.maxFluidTemperature = maxFluidTemperature;
        }

        /** PVC and PTFE: soft blocks with no steam engine. */
        public boolean plastic() {
            return this == PVC || this == PTFE;
        }
    }

    /** Prefix of every registry id and asset folder of this tier, e.g. "compressed_" in compressed_fluid_tank. */
    public final String prefix;
    public final Material material;
    public final boolean compressed;
    private final boolean engine;

    FluidTier(String prefix, Material material, boolean compressed) {
        this(prefix, material, compressed, true);
    }

    FluidTier(String prefix, Material material, boolean compressed, boolean engine) {
        this.engine = engine;
        this.prefix = prefix;
        this.material = material;
        this.compressed = compressed;
    }

    /** Registry id of this tier's version of a block, e.g. id("fluid_tank") = "iron_fluid_tank". */
    public String id(String base) {
        return prefix + base;
    }

    /** Whether this tier's boilers only take heat from Ultra-heated Extreme Blaze Burners (see BoilerDataMixin). */
    public boolean needsUltraHeat() {
        return compressed || material.ultraHeat;
    }

    /** Fluid Expansion: corrosive fluids don't rust this tier's blocks (Galvanized, Cast Iron, Steel, Titanium, Blazesteel, PVC, PTFE). */
    public boolean corrosionResistant() {
        return material.corrosionResistant;
    }

    /** Fluid Expansion III: the highest corrosion level this tier resists (0, 2, or 3 for PTFE, the only superacid-proof tier). */
    public int corrosionResistance() {
        return material.corrosionResistance;
    }

    /** Fluid Expansion: tanks of this tier hold gases without leaking (grade 2 and up, and every Compressed tier). */
    public boolean gasRated() {
        return compressed || material.grade >= 2;
    }

    /** Fluid Expansion: the plastics (PVC, PTFE) and Stainless have no steam engine (so no boiler); every other tier does. */
    public boolean hasSteamEngine() {
        return engine && !material.plastic() && material != Material.STAINLESS;
    }

    /** Block properties of this tier's blocks: the material's base block, PVC softened to strength 1, PTFE to 1.5. */
    public BlockBehaviour.Properties baseProperties() {
        BlockBehaviour.Properties properties = BlockBehaviour.Properties.ofFullCopy(material.baseBlock);
        if (material == Material.PVC)
            return properties.strength(1.0f);
        return material == Material.PTFE ? properties.strength(1.5f, 6.0f) : properties;
    }

    public double tankCapacityMultiplier() {
        return material.grade * (compressed ? COMPRESSED_TANK_CAPACITY : 1);
    }

    public double boilerWaterMultiplier() {
        return material.grade * (compressed ? COMPRESSED_BOILER_WATER : 1);
    }

    public double engineCapacityMultiplier() {
        return material.grade * (compressed ? COMPRESSED_ENGINE_CAPACITY : 1);
    }

    public float pumpPressureMultiplier() {
        return (float) material.grade * (compressed ? COMPRESSED_PUMP_PRESSURE : 1);
    }

    public double pumpStressMultiplier() {
        return material.grade * (compressed ? COMPRESSED_PUMP_STRESS : 1);
    }

    /** Tank capacity per block for this tier, from Create's configured capacity (8 buckets by default). */
    public int scaleTankCapacity(int createCapacity) {
        return (int) Math.min(Math.round(createCapacity * tankCapacityMultiplier()), Integer.MAX_VALUE);
    }

    /** The tier of one of our fluid blocks, or null for anything else (including Create's own blocks). */
    public static @Nullable FluidTier of(BlockState state) {
        return state.getBlock() instanceof TieredFluidBlock block ? block.tier() : null;
    }

    @Override
    public String getSerializedName() {
        return name().toLowerCase(Locale.ROOT);
    }
}
