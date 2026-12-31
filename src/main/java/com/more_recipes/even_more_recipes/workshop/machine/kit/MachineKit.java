package com.more_recipes.even_more_recipes.workshop.machine.kit;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;

import com.more_recipes.even_more_recipes.compressed_kinetics.CompressionTier;
import com.more_recipes.even_more_recipes.workshop.machine.MachineLayout;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines.BlockEntityFactory;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines.Machine;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopRecipeType;
import com.simibubi.create.content.processing.recipe.StandardProcessingRecipe;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import com.more_recipes.even_more_recipes.workshop.Workshop;
import com.simibubi.create.api.behaviour.display.DisplaySource;

/**
 * A whole plain processing machine (shaft from below, items and fluids in, items and fluids out, own recipe type) and its
 * Compressed and Supercompressed versions from one line:
 * <pre>{@code
 * public static final MachineKit.Tiers BLOW_MOULDER =
 *     MachineKit.machine("blow_moulder", "blow_moulding", MachineLayout.items(3, 9), 8, MapColor.COLOR_LIGHT_BLUE);
 * }</pre>
 * That registers blocks, items, block entity types, the recipe type and Mechanical Arm points. Stress, capabilities, creative
 * tab, the bottom shaft (renderer and visual), JEI category, catalysts and info pages follow from {@link #all()}, which the
 * shared hooks walk: add no line for them. Declare it in a static field of a holder whose {@code init()} runs from the mod
 * constructor. Still yours: assets, loot, tags, crafting, lang of the plain and Compressed machine; the Supercompressed one's
 * come from {@code tools/supercompressed/gen_supercompressed.py} (guide/architecture.md, "Machine kit"). A machine with its own
 * behaviour, heat or renderer uses {@link WorkshopMachines} and its own classes instead.
 */
public final class MachineKit {

    private static final List<Tiers> ALL = new ArrayList<>();

    private MachineKit() {}

    /** One kit machine: its three tiers, the recipe type they all run, and the stress per RPM of the plain one. */
    public record Tiers(String id, String recipeName, WorkshopRecipeType recipeType, MachineLayout layout, double stress,
                        Machine<KitMachineBlock, KitMachineBlockEntity> plain,
                        Machine<KitMachineBlock, KitMachineBlockEntity> compressed,
                        Machine<KitMachineBlock, KitMachineBlockEntity> supercompressed) {

        public List<Machine<KitMachineBlock, KitMachineBlockEntity>> machines() {
            return List.of(plain, compressed, supercompressed);
        }
    }

    /** With the usual properties: metal machine, strength 4 / 8, netherite sound, needs the right tool. */
    public static Tiers machine(String id, String recipeName, MachineLayout layout, double stressPerRpm, MapColor colour) {
        return machine(id, recipeName, layout, stressPerRpm, () -> WorkshopMachines.properties(colour).strength(4.0f, 8.0f)
            .sound(SoundType.NETHERITE_BLOCK).requiresCorrectToolForDrops());
    }

    /**
     * @param id           block id; the others are {@code compressed_<id>} and {@code supercompressed_<id>}
     * @param recipeName   the new recipe type (recipes in {@code recipe/<recipeName>/}, limits: {@link KitRecipe})
     * @param layout       the plain machine's layout, written inline ({@code check_limits.py} reads it); the others are derived
     * @param stressPerRpm stress impact of the plain machine; Compressed takes 8 times that, Supercompressed 32
     * @param properties   called once per tier; keep {@code noOcclusion()} for a model with gaps
     */
    public static Tiers machine(String id, String recipeName, MachineLayout layout, double stressPerRpm,
                                Supplier<BlockBehaviour.Properties> properties) {
        WorkshopRecipeType[] type = new WorkshopRecipeType[1];
        type[0] = WorkshopRecipeType.create(recipeName, () -> KitRecipe.serializer(params -> new KitRecipe(type[0], params, layout)));
        Tiers tiers = new Tiers(id, recipeName, type[0], layout, stressPerRpm,
            register(id, CompressionTier.NONE, type[0], layout, properties.get()),
            register("compressed_" + id, CompressionTier.COMPRESSED, type[0], layout.compressed(), properties.get()),
            register("supercompressed_" + id, CompressionTier.SUPER, type[0], layout.compressed(), properties.get()));
        ALL.add(tiers);
        return tiers;
    }

    /** {@code layout}: the Compressed one for the Supercompressed tier too, the block entity grows it. */
    private static Machine<KitMachineBlock, KitMachineBlockEntity> register(String id, CompressionTier tier, WorkshopRecipeType recipes,
                                                                          MachineLayout layout, BlockBehaviour.Properties properties) {
        @SuppressWarnings("unchecked")
        Machine<KitMachineBlock, KitMachineBlockEntity>[] machine = new Machine[1];
        boolean compressed = tier.isCompressed();
        Function<BlockBehaviour.Properties, KitMachineBlock> block =
            props -> new KitMachineBlock(props, compressed, () -> machine[0].type().get(), recipes, layout.heated(), layout.cooled());
        BlockEntityFactory<KitMachineBlockEntity> blockEntity =
            (type, pos, state) -> new KitMachineBlockEntity(type, pos, state, compressed, layout);
        machine[0] = tier == CompressionTier.SUPER ? WorkshopMachines.registerSuper(id, block, blockEntity, properties)
            : WorkshopMachines.register(id, block, blockEntity, properties);
        WorkshopMachines.armPoint(id, machine[0].block());
        return machine[0];
    }

    /** Every kit machine, in declaration order. */
    public static List<Tiers> all() {
        return Collections.unmodifiableList(ALL);
    }

    /** Inside {@code enqueueWork}: stress of every kit machine. */
    public static void commonSetup() {
        for (Tiers tiers : ALL) {
            WorkshopMachines.stress(tiers.plain().block(), tiers.stress(), false);
            WorkshopMachines.stress(tiers.compressed().block(), tiers.stress(), true);
            WorkshopMachines.stressSuper(tiers.supercompressed().block(), tiers.stress());
            for (var machine : List.of(tiers.plain(), tiers.compressed(), tiers.supercompressed()))
                DisplaySource.BY_BLOCK.add(machine.block().get(), Workshop.MACHINE_DISPLAY_SOURCE.get());
        }
        RowKit.commonSetup();
    }

    @SuppressWarnings("unchecked")
    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        for (Tiers tiers : ALL)
            for (Machine<KitMachineBlock, KitMachineBlockEntity> machine : tiers.machines())
                WorkshopMachineBlockEntity.registerCapabilities(event,
                    (BlockEntityType<WorkshopMachineBlockEntity<?>>) (Object) machine.type().get());
        RowKit.registerCapabilities(event);
    }

    /** Every kit machine is listed here; a holder must not list its own again. */
    public static List<ItemStack> tabItems() {
        List<ItemStack> items = new ArrayList<>();
        for (Tiers tiers : ALL)
            tiers.machines().forEach(machine -> items.add(machine.stack()));
        items.addAll(RowKit.tabItems());
        return items;
    }
}
