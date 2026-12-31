package com.more_recipes.even_more_recipes.gemworks;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

import com.more_recipes.even_more_recipes.compressed_kinetics.CompressionTier;
import com.more_recipes.even_more_recipes.gemworks.cvd.CvdReactorBlockEntity;
import com.more_recipes.even_more_recipes.gemworks.hpht.HphtPressBlockEntity;
import com.more_recipes.even_more_recipes.gemworks.lapidary.LapidaryBenchBlockEntity;
import com.more_recipes.even_more_recipes.gemworks.verneuil.VerneuilFurnaceBlockEntity;
import com.more_recipes.even_more_recipes.workshop.Workshop;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines.BlockEntityFactory;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines.Machine;
import com.simibubi.create.api.behaviour.display.DisplaySource;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

/**
 * Gemworks chat 4: the Compressed ({@code compressed_<id>}) and Supercompressed ({@code supercompressed_<id>}) twins of the four
 * lab machines. Each twin is the plain machine's block and block entity class under its own {@link BlockEntityType}
 * ({@link WorkshopMachines#registerTwin}); the heater below, the recipes and the filters are the plain machine's, only the speed,
 * the batch size, the slots and the stress grow. Guide {@code systems/gemworks.md}, "Chat 4". Assets: {@code gen_gemworks_twins.py}
 * (Compressed) and {@code gen_supercompressed.py} (Supercompressed, AUTO rows).
 */
public final class GemTiers {

    /** One twin: id, plain machine id, tier, the plain machine's stress, the spinning part name. */
    public record Twin(String id, String base, CompressionTier tier, double stress, Machine<?, ?> machine) {}

    public static final List<Twin> TWINS = new ArrayList<>();

    static {
        family("hpht_press", HphtPressBlockEntity.STRESS_IMPACT,
            p -> new GemMachineBlock<>(p, HphtPressBlockEntity.class, () -> Gemworks.HPHT_PRESS.type().get()),
            (t, pos, s) -> new HphtPressBlockEntity(t, pos, s));
        family("cvd_reactor", CvdReactorBlockEntity.STRESS_IMPACT,
            p -> new GemMachineBlock<>(p, CvdReactorBlockEntity.class, () -> Gemworks.CVD_REACTOR.type().get()),
            (t, pos, s) -> new CvdReactorBlockEntity(t, pos, s));
        family("verneuil_furnace", VerneuilFurnaceBlockEntity.STRESS_IMPACT,
            p -> new GemMachineBlock<>(p, VerneuilFurnaceBlockEntity.class, () -> Gemworks.VERNEUIL_FURNACE.type().get()),
            (t, pos, s) -> new VerneuilFurnaceBlockEntity(t, pos, s));
        family("lapidary_bench", LapidaryBenchBlockEntity.STRESS_IMPACT,
            p -> new GemMachineBlock<>(p, LapidaryBenchBlockEntity.class, () -> Gemworks.LAPIDARY_BENCH.type().get()),
            (t, pos, s) -> new LapidaryBenchBlockEntity(t, pos, s));
    }

    private GemTiers() {}

    private static <B extends Block, BE extends BlockEntity> void family(String base, double stress,
            Function<BlockBehaviour.Properties, B> block, BlockEntityFactory<BE> blockEntity) {
        add(CompressionTier.COMPRESSED, "compressed_", MapColor.COLOR_BROWN, base, stress, block, blockEntity);
        add(CompressionTier.SUPER, "supercompressed_", MapColor.COLOR_LIGHT_BLUE, base, stress, block, blockEntity);
    }

    private static <B extends Block, BE extends BlockEntity> void add(CompressionTier tier, String prefix, MapColor colour,
            String base, double stress, Function<BlockBehaviour.Properties, B> block, BlockEntityFactory<BE> blockEntity) {
        String id = prefix + base;
        Machine<B, BE> machine = WorkshopMachines.registerTwin(tier, id, block, blockEntity, WorkshopMachines.properties(colour));
        WorkshopMachines.armPoint(id, machine.block());
        TWINS.add(new Twin(id, base, tier, stress, machine));
    }

    /** Called from {@code Gemworks.init()}: loading the class registers everything above. */
    public static void init() {}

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
