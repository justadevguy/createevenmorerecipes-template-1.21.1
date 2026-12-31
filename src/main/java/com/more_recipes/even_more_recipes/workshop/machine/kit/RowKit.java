package com.more_recipes.even_more_recipes.workshop.machine.kit;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.parallel.ParallelTier;
import com.more_recipes.even_more_recipes.parallel.press.ParallelPressBlock;
import com.more_recipes.even_more_recipes.workshop.Workshop;
import com.more_recipes.even_more_recipes.workshop.machine.MachineLayout;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines.Machine;
import com.simibubi.create.api.behaviour.display.DisplaySource;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;

/**
 * The row versions of a {@link MachineKit} machine: {@code parallel_<id>}, {@code routed_<id>} and
 * {@code compressed_parallel_<id>}. A row is a master block with a lane block on each side; each lane is a full machine with its
 * own inventory, tanks and heat, and the master alone takes the shaft. Routed rows also open packages addressed to a lane.
 * <pre>{@code public static final RowKit.Rows BLOW_MOULDER_ROWS = RowKit.rows(BLOW_MOULDER, MapColor.COLOR_LIGHT_BLUE);}</pre>
 * Stress, capabilities, creative tab, shaft renderer and JEI follow from the hooks of {@link MachineKit}. Written by
 * {@code tools/tables/machines_table.py} ({@code "rows": True}), which also makes the assets, crafting and lang.
 */
public final class RowKit {

    private static final List<Rows> ALL = new ArrayList<>();

    private RowKit() {}

    public record Lane(DeferredBlock<KitLaneBlock> block, DeferredHolder<BlockEntityType<?>, BlockEntityType<KitRowBlockEntity>> type) {}

    public record Row(String id, ParallelTier tier, Machine<KitRowBlock, KitRowBlockEntity> master, Lane lane) {}

    public record Rows(MachineKit.Tiers tiers, List<Row> machines) {}

    public static Rows rows(MachineKit.Tiers tiers, MapColor colour) {
        List<Row> machines = new ArrayList<>();
        for (ParallelTier tier : ParallelTier.values())
            machines.add(row(tiers, tier, tier.pick("parallel_", "routed_", "compressed_parallel_") + tiers.id(), colour));
        Rows rows = new Rows(tiers, List.copyOf(machines));
        ALL.add(rows);
        return rows;
    }

    private static BlockBehaviour.Properties properties(MapColor colour) {
        return WorkshopMachines.properties(colour).strength(4.0f, 8.0f).sound(SoundType.NETHERITE_BLOCK)
            .requiresCorrectToolForDrops().pushReaction(PushReaction.BLOCK);
    }

    private static Row row(MachineKit.Tiers tiers, ParallelTier tier, String id, MapColor colour) {
        boolean compressed = tier.compressed();
        MachineLayout layout = compressed ? tiers.layout().compressed() : tiers.layout();
        boolean heated = layout.heated(), cooled = layout.cooled();

        @SuppressWarnings("unchecked")
        DeferredHolder<BlockEntityType<?>, BlockEntityType<KitRowBlockEntity>>[] laneType = new DeferredHolder[1];
        DeferredBlock<KitLaneBlock> laneBlock = CreateEvenMoreRecipes.BLOCKS.registerBlock(id + "_lane",
            props -> new KitLaneBlock(props, compressed, () -> laneType[0].get(), tiers.recipeType(), heated, cooled),
            properties(colour).noLootTable());
        laneType[0] = CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register(id + "_lane", () -> BlockEntityType.Builder.of(
            (pos, state) -> new KitRowBlockEntity(laneType[0].get(), pos, state, tier, layout), laneBlock.get()).build(null));

        @SuppressWarnings("unchecked")
        Machine<KitRowBlock, KitRowBlockEntity>[] master = new Machine[1];
        master[0] = WorkshopMachines.register(id,
            props -> new KitRowBlock(props, tier, () -> master[0].type().get(), tiers.recipeType(), heated, cooled, laneBlock::get),
            (type, pos, state) -> new KitRowBlockEntity(type, pos, state, tier, layout),
            properties(colour));
        WorkshopMachines.armPoint(id, master[0].block());
        return new Row(id, tier, master[0], new Lane(laneBlock, laneType[0]));
    }

    public static List<Rows> all() {
        return Collections.unmodifiableList(ALL);
    }

    static void commonSetup() {
        for (Rows rows : ALL)
            for (Row row : rows.machines()) {
                WorkshopMachines.stress(row.master().block(),
                    rows.tiers().stress() * ParallelPressBlock.STRESS_MULTIPLIER * row.tier().stressMultiplier, false);
                DisplaySource.BY_BLOCK.add(row.master().block().get(), Workshop.MACHINE_DISPLAY_SOURCE.get());
                DisplaySource.BY_BLOCK.add(row.lane().block().get(), Workshop.MACHINE_DISPLAY_SOURCE.get());
            }
    }

    @SuppressWarnings("unchecked")
    static void registerCapabilities(RegisterCapabilitiesEvent event) {
        for (Rows rows : ALL)
            for (Row row : rows.machines())
                for (Object type : new Object[] {row.master().type().get(), row.lane().type().get()})
                    WorkshopMachineBlockEntity.registerCapabilities(event, (BlockEntityType<WorkshopMachineBlockEntity<?>>) type);
    }

    static List<ItemStack> tabItems() {
        List<ItemStack> items = new ArrayList<>();
        for (Rows rows : ALL)
            rows.machines().forEach(row -> items.add(row.master().stack()));
        return items;
    }
}
