package com.more_recipes.even_more_recipes.frontier2.tiers;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

import com.more_recipes.even_more_recipes.compressed_kinetics.CompressionTier;
import com.more_recipes.even_more_recipes.frontier.tanning.TanningVatBlock;
import com.more_recipes.even_more_recipes.frontier.tanning.TanningVatBlockEntity;
import com.more_recipes.even_more_recipes.frontier2.fibre.RettingTankBlock;
import com.more_recipes.even_more_recipes.frontier2.fibre.RettingTankBlockEntity;
import com.more_recipes.even_more_recipes.frontier2.fibre.SpinningWheelBlock;
import com.more_recipes.even_more_recipes.frontier2.fibre.SpinningWheelBlockEntity;
import com.more_recipes.even_more_recipes.frontier2.gear.FletchersBenchBlock;
import com.more_recipes.even_more_recipes.frontier2.gear.FletchersBenchBlockEntity;
import com.more_recipes.even_more_recipes.frontier2.textile.CobblerBenchBlock;
import com.more_recipes.even_more_recipes.frontier2.textile.CobblerBenchBlockEntity;
import com.more_recipes.even_more_recipes.frontier2.textile.RopeWalkBlock;
import com.more_recipes.even_more_recipes.frontier2.textile.RopeWalkBlockEntity;
import com.more_recipes.even_more_recipes.frontier2.wood.ChipperBlock;
import com.more_recipes.even_more_recipes.frontier2.wood.ChipperBlockEntity;
import com.more_recipes.even_more_recipes.frontier2.wood.CoopersBenchBlock;
import com.more_recipes.even_more_recipes.frontier2.wood.CoopersBenchBlockEntity;
import com.more_recipes.even_more_recipes.frontier2.wood.PlanerBlock;
import com.more_recipes.even_more_recipes.frontier2.wood.PlanerBlockEntity;
import com.more_recipes.even_more_recipes.frontier2.wood.StoneDresserBlock;
import com.more_recipes.even_more_recipes.frontier2.wood.StoneDresserBlockEntity;
import com.more_recipes.even_more_recipes.workshop.Workshop;
import com.more_recipes.even_more_recipes.workshop.composter.ComposterDrumBlock;
import com.more_recipes.even_more_recipes.workshop.composter.ComposterDrumBlockEntity;
import com.more_recipes.even_more_recipes.workshop.honey.HoneyExtractorBlock;
import com.more_recipes.even_more_recipes.workshop.honey.HoneyExtractorBlockEntity;
import com.more_recipes.even_more_recipes.workshop.loom.LoomBlock;
import com.more_recipes.even_more_recipes.workshop.loom.LoomBlockEntity;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines.BlockEntityFactory;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines.Machine;
import com.more_recipes.even_more_recipes.workshop.oil_press.OilPressBlock;
import com.more_recipes.even_more_recipes.workshop.oil_press.OilPressBlockEntity;
import com.simibubi.create.api.behaviour.display.DisplaySource;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

/**
 * Frontier + Workshop expansion, chat 6: the tier twins (guide {@code systems/frontier-workshop.md}, "Chat 6 as built").
 * <ul>
 * <li>Calloy twins ({@code calloy_<id>}: 1.5x speed, 2x stress, 1.5x output slots, 2x tanks, 4 runs per cycle) of the Seed Oil
 *     Press, Mechanical Loom, Honey Extractor and Composter Drum;</li>
 * <li>Compressed twins ({@code compressed_<id>}) and Supercompressed twins ({@code supercompressed_<id>}) of the Loom,
 *     Honey Extractor, Tanning Vat and the nine machines of chats 1-4 (Retting Tank, Spinning Wheel, Rope Walk, Cobbler's
 *     Bench, Fletcher's Bench, Wood Chipper, Planer, Cooper's Bench, Stone Dresser).</li>
 * </ul>
 * Every twin is the plain machine's block and block entity class under its own {@code BlockEntityType}: the tier is the
 * block's ({@link WorkshopMachines#registerTwin}), the block entity base grows the layout and speed from it. A twin is one
 * {@link #family} row here, one row in {@code tools/frontier2/gen_f2_tiers.py} and one client partial name.
 */
public final class Tiers {

    /** One twin: its id, the plain machine's id, the tier, the plain machine's stress, the spinning part and the JEI page. */
    public record Twin(String id, String base, CompressionTier tier, double stress, String part, String category,
                       Machine<?, ?> machine) {}

    public static final List<Twin> TWINS = new ArrayList<>();

    static {
        // Workshop machines with Calloy + Compressed + Supercompressed (Seed Oil Press and Composter Drum already have the last two)
        family("seed_oil_press", OilPressBlockEntity.STRESS_IMPACT, "screw", "oil_pressing", true, false,
            p -> new OilPressBlock(p, false), (t, pos, s) -> new OilPressBlockEntity(t, pos, s, false));
        family("composter_drum", ComposterDrumBlockEntity.STRESS_IMPACT, "stirrer", "drum_composting", true, false,
            p -> new ComposterDrumBlock(p, false), (t, pos, s) -> new ComposterDrumBlockEntity(t, pos, s, false));
        family("mechanical_loom", LoomBlockEntity.STRESS_IMPACT, "shuttle", "weaving", true, true,
            LoomBlock::new, (t, pos, s) -> new LoomBlockEntity(t, pos, s));
        family("honey_extractor", HoneyExtractorBlockEntity.STRESS_IMPACT, "drum", "honey_extracting", true, true,
            HoneyExtractorBlock::new, (t, pos, s) -> new HoneyExtractorBlockEntity(t, pos, s));
        // Compressed + Supercompressed only
        family("tanning_vat", TanningVatBlockEntity.STRESS_IMPACT, "paddle", "tanning", false, true,
            TanningVatBlock::new, (t, pos, s) -> new TanningVatBlockEntity(t, pos, s));
        family("retting_tank", RettingTankBlockEntity.STRESS_IMPACT, "agitator", "retting", false, true,
            RettingTankBlock::new, (t, pos, s) -> new RettingTankBlockEntity(t, pos, s));
        family("spinning_wheel", SpinningWheelBlockEntity.STRESS_IMPACT, "wheel", "spinning", false, true,
            SpinningWheelBlock::new, (t, pos, s) -> new SpinningWheelBlockEntity(t, pos, s));
        family("rope_walk", RopeWalkBlockEntity.STRESS_IMPACT, "hook", "rope_walking", false, true,
            RopeWalkBlock::new, (t, pos, s) -> new RopeWalkBlockEntity(t, pos, s));
        family("cobbler_bench", CobblerBenchBlockEntity.STRESS_IMPACT, "stitcher", "cobbling", false, true,
            CobblerBenchBlock::new, (t, pos, s) -> new CobblerBenchBlockEntity(t, pos, s));
        family("fletchers_bench", FletchersBenchBlockEntity.STRESS_IMPACT, "wheel", "fletching", false, true,
            FletchersBenchBlock::new, (t, pos, s) -> new FletchersBenchBlockEntity(t, pos, s));
        family("wood_chipper", ChipperBlockEntity.STRESS_IMPACT, "drum", "chipping", false, true,
            ChipperBlock::new, (t, pos, s) -> new ChipperBlockEntity(t, pos, s));
        family("planer", PlanerBlockEntity.STRESS_IMPACT, "cutter", "planing", false, true,
            PlanerBlock::new, (t, pos, s) -> new PlanerBlockEntity(t, pos, s));
        family("coopers_bench", CoopersBenchBlockEntity.STRESS_IMPACT, "wheel", "coopering", false, true,
            CoopersBenchBlock::new, (t, pos, s) -> new CoopersBenchBlockEntity(t, pos, s));
        family("stone_dresser", StoneDresserBlockEntity.STRESS_IMPACT, "chisel", "dressing", false, true,
            StoneDresserBlock::new, (t, pos, s) -> new StoneDresserBlockEntity(t, pos, s));
    }

    private Tiers() {}

    /** Registers the twins of one plain machine: Calloy, then Compressed and Supercompressed (each when asked for). */
    private static <B extends Block, BE extends BlockEntity> void family(String base, double stress, String part, String category,
            boolean calloy, boolean compressed, Function<BlockBehaviour.Properties, B> block, BlockEntityFactory<BE> blockEntity) {
        if (calloy)
            add(CompressionTier.CALLOY, "calloy_", MapColor.COLOR_GRAY, base, stress, part, category, block, blockEntity);
        if (compressed) {
            add(CompressionTier.COMPRESSED, "compressed_", MapColor.COLOR_BROWN, base, stress, part, category, block, blockEntity);
            add(CompressionTier.SUPER, "supercompressed_", MapColor.COLOR_LIGHT_BLUE, base, stress, part, category, block, blockEntity);
        }
    }

    private static <B extends Block, BE extends BlockEntity> void add(CompressionTier tier, String prefix, MapColor colour,
            String base, double stress, String part, String category, Function<BlockBehaviour.Properties, B> block,
            BlockEntityFactory<BE> blockEntity) {
        String id = prefix + base;
        Machine<B, BE> machine = WorkshopMachines.registerTwin(tier, id, block, blockEntity, WorkshopMachines.properties(colour));
        WorkshopMachines.armPoint(id, machine.block());
        TWINS.add(new Twin(id, base, tier, stress, part, category, machine));
    }

    /** Called from {@code Frontier2.init()}: loading the class registers everything above. */
    public static void init() {}

    /** In {@code commonSetup}'s {@code enqueueWork}: stress (2x, 8x, 32x the plain machine's) and Display Sources. */
    public static void commonSetup() {
        for (Twin twin : TWINS) {
            WorkshopMachines.stressTwin(twin.machine().block(), twin.stress(), twin.tier());
            DisplaySource.BY_BLOCK.add(twin.machine().block().get(), Workshop.MACHINE_DISPLAY_SOURCE.get());
        }
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        for (Twin twin : TWINS)
            WorkshopMachineBlockEntity.registerCapabilities(event, (net.minecraft.world.level.block.entity.BlockEntityType) twin.machine().type().get());
    }

    public static List<ItemStack> tabItems() {
        List<ItemStack> items = new ArrayList<>();
        for (Twin twin : TWINS)
            items.add(twin.machine().stack());
        return items;
    }
}
