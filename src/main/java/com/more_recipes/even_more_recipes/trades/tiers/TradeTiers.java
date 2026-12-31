package com.more_recipes.even_more_recipes.trades.tiers;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.compressed_kinetics.CompressionTier;
import com.more_recipes.even_more_recipes.trades.TradeBlock;
import com.more_recipes.even_more_recipes.trades.TradeBlockEntity;
import com.more_recipes.even_more_recipes.trades.clay.Claycraft;
import com.more_recipes.even_more_recipes.trades.crafts.Handicrafts;
import com.more_recipes.even_more_recipes.trades.farm.Farmcraft;
import com.more_recipes.even_more_recipes.trades.fibre.Fibrecraft;
import com.more_recipes.even_more_recipes.trades.forage.Foragecraft;
import com.more_recipes.even_more_recipes.trades.leather.Leathercraft;
import com.more_recipes.even_more_recipes.workshop.Workshop;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines.BlockEntityFactory;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines.Machine;
import com.simibubi.create.api.behaviour.display.DisplaySource;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import com.more_recipes.even_more_recipes.steelvariants.AlloyAnnealerBlockEntity;
import com.more_recipes.even_more_recipes.steelvariants.CipWasherBlockEntity;
import com.more_recipes.even_more_recipes.steelvariants.HygienicMixerBlockEntity;
import com.more_recipes.even_more_recipes.steelvariants.MagneticSeparatorBlockEntity;
import com.more_recipes.even_more_recipes.steelvariants.PasteuriserBlockEntity;
import com.more_recipes.even_more_recipes.steelvariants.PicklingBathBlockEntity;

/**
 * Trades chat 11: Compressed + Supercompressed twins of 20 Andesite benches (6 of them also Calloy). A twin is the plain bench's
 * {@link TradeBlock} and block entity class under its own type ({@link WorkshopMachines#registerTwin}); one {@link #family} row
 * here, one row in {@code tools/trades/gen_trades_tiers.py} ({@code BASES}) and the plain bench's spinning-part name.
 * Guide {@code systems/trades.md} "Chat 11 as built".
 */
public final class TradeTiers {

    /** One twin: its id, the plain bench's id, the tier, the plain bench's stress, the spinning part and the JEI category. */
    public record Twin(String id, String base, CompressionTier tier, double stress, String part, String category,
                       Machine<?, ?> machine) {}

    public static final List<Twin> TWINS = new ArrayList<>();

    static {
        // fibre
        family("wool_carder", 4, "drum", "carding", true, Fibrecraft.CarderBE::new);
        family("fulling_mill", 6, "stocks", "fulling", false, Fibrecraft.FullingBE::new);
        family("knitting_frame", 4, "needles", "knitting", false, Fibrecraft.KnittingBE::new);
        family("net_maker", 4, "shuttle", "net_making", false, Fibrecraft.NetMakingBE::new);
        // leather
        family("hide_scraper", 6, "blade", "fleshing", false, Leathercraft.FleshingBE::new);
        family("wheelwrights_bench", 4, "wheel", "wheelwrighting", false, Leathercraft.WheelwrightingBE::new);
        // clay
        family("potters_wheel", 4, "disc", "potting", true, Claycraft.PottingBE::new);
        family("glaze_mill", 4, "stone", "glaze_milling", false, Claycraft.GlazeMillingBE::new);
        family("brick_press", 6, "ram", "brick_pressing", true, Claycraft.BrickPressingBE::new);
        family("cob_mixer", 4, "paddle", "cob_mixing", false, Claycraft.CobMixingBE::new);
        family("stone_carver", 6, "chisel", "stone_carving", false, Claycraft.StoneCarvingBE::new);
        // farm
        family("bone_mill", 6, "pestle", "bone_milling", false, Farmcraft.BoneMillingBE::new);
        family("thresher", 4, "flail", "threshing", true, Farmcraft.ThreshingBE::new);
        family("chaff_cutter", 4, "blade", "chaff_cutting", false, Farmcraft.ChaffCuttingBE::new);
        family("hay_baler", 6, "plunger", "hay_baling", true, Farmcraft.HayBalingBE::new);
        // forage
        family("cane_crusher", 6, "rollers", "cane_crushing", false, Foragecraft.CaneCrushingBE::new);
        family("flour_bolter", 4, "drum", "bolting", true, Foragecraft.BoltingBE::new);
        family("sap_boiler", 4, "paddle", "sap_boiling", false, Foragecraft.SapBoilingBE::new);
        // crafts
        family("wax_press", 6, "screw", "wax_pressing", false, Handicrafts.WaxPressingBE::new);
        family("candle_dipper", 4, "rack", "candle_dipping", false, Handicrafts.CandleDippingBE::new);
        // Steel Variants chat 9 (their plain benches are registered in steelvariants/SteelVariants)
        family("alloy_annealer", 6, "drum", "annealing", false, AlloyAnnealerBlockEntity::new);
        family("pasteuriser", 6, "drum", "pasteurising", false, PasteuriserBlockEntity::new);
        family("hygienic_mixer", 8, "paddle", "hygienic_mixing", false, HygienicMixerBlockEntity::new);
        family("cip_washer", 6, "rotor", "cip_washing", false, CipWasherBlockEntity::new);
        family("pickling_bath", 4, "rack", "acid_pickling", false, PicklingBathBlockEntity::new);
        family("magnetic_separator", 8, "drum", "magnetic_separating", false, MagneticSeparatorBlockEntity::new);
    }

    private TradeTiers() {}

    /** Registers the twins of one bench: Calloy (when asked for), then Compressed and Supercompressed. */
    private static <BE extends TradeBlockEntity> void family(String base, double stress, String part, String category,
            boolean calloy, BlockEntityFactory<BE> blockEntity) {
        if (calloy)
            add(CompressionTier.CALLOY, "calloy_", MapColor.COLOR_GRAY, base, stress, part, category, blockEntity);
        add(CompressionTier.COMPRESSED, "compressed_", MapColor.COLOR_BROWN, base, stress, part, category, blockEntity);
        add(CompressionTier.SUPER, "supercompressed_", MapColor.COLOR_LIGHT_BLUE, base, stress, part, category, blockEntity);
    }

    private static <BE extends TradeBlockEntity> void add(CompressionTier tier, String prefix, MapColor colour, String base,
            double stress, String part, String category, BlockEntityFactory<BE> blockEntity) {
        String id = prefix + base;
        // the plain TradeBlock's type() lambda is answered by typeOf: the twin's own type (registerTwin)
        Machine<TradeBlock, BE> machine = WorkshopMachines.registerTwin(tier, id,
            p -> new TradeBlock(p, () -> twinType(id)), blockEntity, WorkshopMachines.properties(colour));
        WorkshopMachines.armPoint(id, machine.block());
        TWINS.add(new Twin(id, base, tier, stress, part, category, machine));
    }

    @SuppressWarnings("unchecked")
    private static BlockEntityType<? extends TradeBlockEntity> twinType(String id) {
        for (Twin twin : TWINS)
            if (twin.id().equals(id))
                return (BlockEntityType<? extends TradeBlockEntity>) twin.machine().type().get();
        throw new IllegalStateException("unregistered trade twin " + id);
    }

    /** Called from {@code Trades.init()}: loading the class registers everything above. */
    public static void init() {}

    /** In {@code commonSetup}'s {@code enqueueWork}: stress (2x, 8x, 32x the plain bench's) and Display Sources. */
    public static void commonSetup() {
        for (Twin twin : TWINS) {
            WorkshopMachines.stressTwin(twin.machine().block(), twin.stress(), twin.tier());
            DisplaySource.BY_BLOCK.add(twin.machine().block().get(), Workshop.MACHINE_DISPLAY_SOURCE.get());
        }
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        for (Twin twin : TWINS)
            WorkshopMachineBlockEntity.registerCapabilities(event, (BlockEntityType) twin.machine().type().get());
    }

    public static List<ItemStack> tabItems() {
        List<ItemStack> items = new ArrayList<>();
        for (Twin twin : TWINS)
            items.add(twin.machine().stack());
        return items;
    }
}
