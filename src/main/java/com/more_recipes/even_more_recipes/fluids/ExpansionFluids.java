package com.more_recipes.even_more_recipes.fluids;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.fluids.ExpansionFluid.Flag;
import com.more_recipes.even_more_recipes.fluids.ExpansionFluid.Kind;
import com.more_recipes.even_more_recipes.ore_processing.OreProcessing;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.common.SoundActions;
import net.neoforged.neoforge.fluids.BaseFlowingFluid;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * The Fluid Expansion's fluids (see {@code guide/systems/fluid-expansion.md}). Each is defined by one spec string
 * {@code id:KIND:RRGGBB[:flags]} (P placeable, F flammable, C1/C2 corrosive mild/strong, T toxic, H hot, Vn viscosity
 * divisor n, Knnn temperature in kelvin, Ln light level) and registered on OreProcessing's fluid registers. Non-gas fluids get a bucket; placeable ones also get
 * a block and a real bucket, the rest a {@link SealedBucketItem}.
 */
public final class ExpansionFluids {
    private static final Map<String, ExpansionFluid> BY_ID = new LinkedHashMap<>();

    public static final ExpansionFluid CRUDE_OIL = def("crude_oil:OILY:1A1410:P,F,V2");
    public static final ExpansionFluid SOUR_CRUDE = def("sour_crude:OILY:2A2412:F,V2,C1");
    public static final ExpansionFluid SHALE_OIL = def("shale_oil:OILY:3A2A18:F,V2");
    public static final ExpansionFluid BIO_CRUDE = def("bio_crude:OILY:3B3015:F,V2");
    public static final ExpansionFluid BITUMEN = def("bitumen:OILY:0C0A08:P,V8");
    public static final ExpansionFluid MOTOR_OIL = def("motor_oil:OILY:9A6A18");
    public static final ExpansionFluid BUNKER_FUEL = def("bunker_fuel:OILY:241A10:F,V4");
    public static final ExpansionFluid BASE_OIL = def("base_oil:OILY:C8A040");
    public static final ExpansionFluid DIESEL = def("diesel:OILY:D6C25A:F");
    public static final ExpansionFluid GASOLINE = def("gasoline:OILY:F0D878:F");
    public static final ExpansionFluid PETROLEUM_GAS = def("petroleum_gas:GAS:D9D2C0:F");
    public static final ExpansionFluid LPG = def("lpg:OILY:E8E4F0:F");
    public static final ExpansionFluid ISOBUTANE = def("isobutane:GAS:E4DCEC:F");
    public static final ExpansionFluid ETHYLENE = def("ethylene:GAS:E0F0E8:F");
    public static final ExpansionFluid PROPYLENE = def("propylene:GAS:F0E8D8:F");
    public static final ExpansionFluid BENZENE = def("benzene:WATERY:F4F0C8:F,T");
    public static final ExpansionFluid DRILLING_MUD = def("drilling_mud:OILY:6B5038:V2");
    public static final ExpansionFluid SEAWATER = def("seawater:WATERY:2E6FA8");
    public static final ExpansionFluid BRINE = def("brine:WATERY:A8C8D8:P,C1");
    public static final ExpansionFluid PURIFIED_BRINE = def("purified_brine:WATERY:D0E4EE:C1");
    public static final ExpansionFluid CHILLED_BRINE = def("chilled_brine:CRYO:98D8F0:C1");
    public static final ExpansionFluid SPENT_COOLANT = def("spent_coolant:WATERY:3A9AA8");
    public static final ExpansionFluid LYE = def("lye:WATERY:E8E0F0:P,C2");
    public static final ExpansionFluid CHLORINE = def("chlorine:GAS:C8E870:C2,T");
    public static final ExpansionFluid CRUDE_HYDROGEN = def("crude_hydrogen:GAS:D8E0F0:F");
    public static final ExpansionFluid DRY_HYDROGEN = def("dry_hydrogen:GAS:F4F8FF:F");
    public static final ExpansionFluid OXYGEN = def("oxygen:GAS:B8D8FF");
    public static final ExpansionFluid COMPRESSED_AIR = def("compressed_air:GAS:E8F0F8");
    public static final ExpansionFluid LIQUID_AIR = def("liquid_air:CRYO:B0E0F8");
    public static final ExpansionFluid LIQUID_NITROGEN = def("liquid_nitrogen:CRYO:D8F4FF:P");
    public static final ExpansionFluid NITROGEN = def("nitrogen:GAS:E0E8F0");
    public static final ExpansionFluid LIQUID_OXYGEN = def("liquid_oxygen:CRYO:7FB0FF");
    public static final ExpansionFluid ARGON = def("argon:GAS:D0B8F0");
    public static final ExpansionFluid CARBON_DIOXIDE = def("carbon_dioxide:GAS:D8D8D8");
    public static final ExpansionFluid SULFURIC_ACID = def("sulfuric_acid:WATERY:F0E060:P,C2");
    public static final ExpansionFluid NITRIC_ACID = def("nitric_acid:WATERY:F0C878:C2");
    public static final ExpansionFluid HYDROCHLORIC_ACID = def("hydrochloric_acid:WATERY:E8F0C0:C2");
    public static final ExpansionFluid ACETIC_ACID = def("acetic_acid:WATERY:F4ECD8:C1");
    public static final ExpansionFluid AMMONIA = def("ammonia:GAS:E0ECF4:T");
    public static final ExpansionFluid HYDROGEN_SULFIDE = def("hydrogen_sulfide:GAS:D8D088:C2,T");
    public static final ExpansionFluid SULFUR_DIOXIDE = def("sulfur_dioxide:GAS:E8E0B0:C1,T");
    public static final ExpansionFluid METHANOL = def("methanol:WATERY:EEF0F4:F,T");
    public static final ExpansionFluid FORMALDEHYDE = def("formaldehyde:WATERY:F0F4E8:T");
    public static final ExpansionFluid PHENOL = def("phenol:WATERY:F4D8D8:C1");
    public static final ExpansionFluid PYROLIGNEOUS_ACID = def("pyroligneous_acid:WATERY:8A4A22:C1");
    public static final ExpansionFluid WOOD_GAS = def("wood_gas:GAS:A89878:F");
    public static final ExpansionFluid COAL_TAR = def("coal_tar:OILY:1E1A14:V4");
    public static final ExpansionFluid COAL_GAS = def("coal_gas:GAS:B0A898:F");
    public static final ExpansionFluid PINE_RESIN = def("pine_resin:OILY:C88A28:V2");
    public static final ExpansionFluid TURPENTINE = def("turpentine:WATERY:F8F0D0:F");
    public static final ExpansionFluid VARNISH = def("varnish:OILY:B86A20");
    public static final ExpansionFluid LATEX = def("latex:WATERY:F4F2E8:V2");
    public static final ExpansionFluid TREE_SAP = def("tree_sap:WATERY:E8DCA8");
    public static final ExpansionFluid MAPLE_SYRUP = def("maple_syrup:OILY:A0521C:V2");
    public static final ExpansionFluid CIDER = def("cider:WATERY:E0A040");
    public static final ExpansionFluid MEAD = def("mead:WATERY:E8B848");
    public static final ExpansionFluid VINEGAR = def("vinegar:WATERY:E8D8B0");
    public static final ExpansionFluid CREAM = def("cream:WATERY:FFF8E8");
    public static final ExpansionFluid FISH_OIL = def("fish_oil:OILY:C8B048");
    public static final ExpansionFluid MOLTEN_GLASS = def("molten_glass:MOLTEN:F8A860:P,H,V4");
    public static final ExpansionFluid MOLTEN_SALT = def("molten_salt:MOLTEN:FFC890:H");
    public static final ExpansionFluid MOLTEN_SULFUR = def("molten_sulfur:MOLTEN:E89020:H");
    public static final ExpansionFluid MOLTEN_SLAG = def("molten_slag:MOLTEN:8A5030:H,V4");
    public static final ExpansionFluid LIQUID_CONCRETE = def("liquid_concrete:WATERY:9A9A94:P,V2");
    public static final ExpansionFluid TITANIUM_TETRACHLORIDE = def("titanium_tetrachloride:WATERY:E8E4C8:C2,T");
    // Oil Works (guide/systems/oilworks.md)
    public static final ExpansionFluid HEAVY_CRUDE = def("heavy_crude:OILY:15100C:P,F,V4");
    public static final ExpansionFluid DESALTED_CRUDE = def("desalted_crude:OILY:241A12:F,V2");
    public static final ExpansionFluid NATURAL_GAS = def("natural_gas:GAS:E8ECD0:F");
    public static final ExpansionFluid SOUR_GAS = def("sour_gas:GAS:D8D4A0:F,C1,T");
    public static final ExpansionFluid LNG = def("lng:CRYO:C8E0F0:F");
    public static final ExpansionFluid HELIUM = def("helium:GAS:F8E0F0");
    public static final ExpansionFluid REFORMATE = def("reformate:OILY:F4E0A0:F");
    public static final ExpansionFluid TOLUENE = def("toluene:WATERY:F2ECC0:F,T");
    public static final ExpansionFluid ALKYLATE = def("alkylate:OILY:F8F0D0:F");
    public static final ExpansionFluid PREMIUM_GASOLINE = def("premium_gasoline:OILY:FFE488:F");
    public static final ExpansionFluid JET_FUEL = def("jet_fuel:OILY:E8D8A8:F");
    public static final ExpansionFluid BIODIESEL = def("biodiesel:OILY:C8D860:F");
    public static final ExpansionFluid LUBE_CUT = def("lube_cut:OILY:B8902C:V2");
    public static final ExpansionFluid ASPHALT_BINDER = def("asphalt_binder:OILY:14100C:V6");
    public static final ExpansionFluid RICH_AMINE = def("rich_amine:WATERY:7AA8C0:C1");
    public static final ExpansionFluid LEAN_AMINE = def("lean_amine:WATERY:A8D0E0:C1");
    public static final ExpansionFluid FIRE_FOAM = def("fire_foam:WATERY:F4F4F4");
    public static final ExpansionFluid OCTANE_BOOSTER = def("octane_booster:WATERY:D8C8F0:T");
    public static final ExpansionFluid CETANE_IMPROVER = def("cetane_improver:WATERY:E8F0D0");
    public static final ExpansionFluid ROAD_PAINT = def("road_paint:WATERY:F8F8F0");
    public static final ExpansionFluid OIL_SLICK = def("oil_slick:OILY:0C0A08:P,F,V4");

    // Gas Expansion (guide/systems/gas-expansion.md)
    public static final ExpansionFluid METHANE = def("methane:GAS:DCEFF2:F");
    public static final ExpansionFluid ETHANE = def("ethane:GAS:E4E0F4:F");
    public static final ExpansionFluid PROPANE = def("propane:GAS:F4DCD0:F");
    public static final ExpansionFluid BUTANE = def("butane:GAS:F0E4B8:F");
    public static final ExpansionFluid DRY_NATURAL_GAS = def("dry_natural_gas:GAS:F2F4E0:F");

    public static final ExpansionFluid ACETYLENE = def("acetylene:GAS:FFF2B0:F");

    private ExpansionFluids() {}

    public static List<ExpansionFluid> all() {
        return Collections.unmodifiableList(new ArrayList<>(BY_ID.values()));
    }

    public static @Nullable ExpansionFluid byId(String id) {
        return BY_ID.get(id);
    }

    /** Loading the class registers the fluids. */
    static void init() {}

    /** Registers one fluid from a spec string; public so {@code fluids2.Fluids2} (generated) can define its own. */
    public static ExpansionFluid def(String spec) {
        String[] p = spec.split(":");
        String id = p[0];
        Kind kind = Kind.valueOf(p[1]);
        int tint = 0xFF000000 | Integer.parseInt(p[2], 16);
        Set<Flag> flags = EnumSet.noneOf(Flag.class);
        int visc = 1;
        int tempOverride = 0;
        int lightOverride = -1;
        if (p.length > 3) {
            for (String f : p[3].split(",")) {
                switch (f) {
                    case "P" -> flags.add(Flag.PLACEABLE);
                    case "F" -> flags.add(Flag.FLAMMABLE);
                    case "C1" -> flags.add(Flag.CORROSIVE_1);
                    case "C2" -> flags.add(Flag.CORROSIVE_2);
                    case "C3" -> flags.add(Flag.CORROSIVE_3); // Fluid Expansion III superacid: only PTFE resists it
                    case "T" -> flags.add(Flag.TOXIC);
                    case "H" -> flags.add(Flag.HOT);
                    default -> {
                        if (f.startsWith("V")) visc = Integer.parseInt(f.substring(1));
                        else if (f.startsWith("K")) tempOverride = Integer.parseInt(f.substring(1));
                        else if (f.startsWith("L")) lightOverride = Integer.parseInt(f.substring(1));
                        else throw new IllegalArgumentException("bad flag " + f + " in " + spec);
                    }
                }
            }
        }
        boolean molten = kind == Kind.MOLTEN;
        int density = switch (kind) {
            case WATERY -> 1000;
            case OILY -> 900;
            case GAS -> -1000;
            case MOLTEN -> 3000;
            case CRYO -> 1100;
        };
        int viscosity = switch (kind) {
            case WATERY -> 1000;
            case OILY -> 4000;
            case GAS -> 200;
            case MOLTEN -> 6000;
            case CRYO -> 800;
        };
        int baseTemperature = switch (kind) {
            case MOLTEN -> 1500;
            case CRYO -> 80;
            default -> 300;
        };
        int temperature = tempOverride > 0 ? tempOverride : baseTemperature;
        int light = lightOverride >= 0 ? lightOverride : molten ? 15 : 0;
        DeferredHolder<FluidType, FluidType> type = OreProcessing.FLUID_TYPES.register(id, () -> new FluidType(
            FluidType.Properties.create()
                .density(density)
                .viscosity(viscosity)
                .temperature(temperature)
                .lightLevel(light)
                .canConvertToSource(false)
                .canDrown(true)
                .canSwim(false)
                .sound(SoundActions.BUCKET_FILL, molten ? SoundEvents.BUCKET_FILL_LAVA : SoundEvents.BUCKET_FILL)
                .sound(SoundActions.BUCKET_EMPTY, molten ? SoundEvents.BUCKET_EMPTY_LAVA : SoundEvents.BUCKET_EMPTY)));
        BaseFlowingFluid.Properties[] props = new BaseFlowingFluid.Properties[1];
        DeferredHolder<Fluid, BaseFlowingFluid.Source> source =
            OreProcessing.FLUIDS.register(id, () -> id.equals("oil_slick")
                ? new com.more_recipes.even_more_recipes.oilworks.offshore.OilSlickFluid.Source(props[0]) : new BaseFlowingFluid.Source(props[0]));
        DeferredHolder<Fluid, BaseFlowingFluid.Flowing> flowing =
            OreProcessing.FLUIDS.register("flowing_" + id, () -> id.equals("oil_slick")
                ? new com.more_recipes.even_more_recipes.oilworks.offshore.OilSlickFluid.Flowing(props[0]) : new BaseFlowingFluid.Flowing(props[0]));
        props[0] = new BaseFlowingFluid.Properties(type, source, flowing);

        boolean placeable = flags.contains(Flag.PLACEABLE);
        DeferredItem<Item> bucket = null;
        if (kind != Kind.GAS) {
            Item.Properties ip = new Item.Properties().stacksTo(1).craftRemainder(Items.BUCKET);
            bucket = placeable
                ? CreateEvenMoreRecipes.ITEMS.register(id + "_bucket", () -> new net.minecraft.world.item.BucketItem(source.get(), ip))
                : CreateEvenMoreRecipes.ITEMS.register(id + "_bucket", () -> new SealedBucketItem(source.get(), ip));
            DeferredItem<Item> b = bucket;
            props[0].bucket(b);
        }
        DeferredBlock<Block> block = null;
        if (placeable) {
            BlockBehaviour.Properties bp = BlockBehaviour.Properties.ofFullCopy(molten ? Blocks.LAVA : Blocks.WATER)
                .noLootTable().replaceable().liquid();
            block = CreateEvenMoreRecipes.BLOCKS.register(id,
                () -> new ExpansionLiquidBlock(source.get(), bp, id));
            DeferredBlock<Block> bl = block;
            props[0].block(() -> (net.minecraft.world.level.block.LiquidBlock) bl.get());
        }
        ExpansionFluid fluid = new ExpansionFluid(id, tint, kind, Set.copyOf(flags), visc, type, source, flowing, bucket, block);
        BY_ID.put(id, fluid);
        return fluid;
    }
}
