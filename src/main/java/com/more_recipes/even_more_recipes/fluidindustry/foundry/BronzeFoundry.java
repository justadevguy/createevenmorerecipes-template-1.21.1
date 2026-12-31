package com.more_recipes.even_more_recipes.fluidindustry.foundry;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines.Machine;
import com.simibubi.create.api.stress.BlockStressValues;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * Fluid and Industry chat 2, Bronze foundry and water: the Tide Mill, Bucket Dredge (and Compressed), Tuned Alarm Bell
 * and the foundry parts. The Lost-Wax Bench, Bell Casting Pit and Centrifugal Caster are {@code Industry4Kind}s; the
 * Fountain Works is a Grand Multiblock. See {@code guide/systems/fluid-industry.md}.
 */
public final class BronzeFoundry {

    public static final DeferredItem<Item> WAX_MOULD = part("wax_mould");
    public static final DeferredItem<Item> CAST_BRONZE_FITTING = part("cast_bronze_fitting");
    public static final DeferredItem<Item> BRONZE_RING = part("bronze_ring");
    public static final DeferredItem<Item> BRONZE_SLEEVE = part("bronze_sleeve");

    public static final Machine<TideMillBlock, TideMillBlockEntity> TIDE_MILL = WorkshopMachines.register(
        "tide_mill", TideMillBlock::new, TideMillBlockEntity::new, WorkshopMachines.properties(MapColor.COLOR_ORANGE));

    public static final Machine<DredgeBlock, DredgeBlockEntity> BUCKET_DREDGE = dredge("bucket_dredge", false);
    public static final Machine<DredgeBlock, DredgeBlockEntity> COMPRESSED_BUCKET_DREDGE =
        dredge("compressed_bucket_dredge", true);

    public static final DeferredBlock<AlarmBellBlock> TUNED_ALARM_BELL = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "tuned_alarm_bell", AlarmBellBlock::new, WorkshopMachines.properties(MapColor.COLOR_ORANGE));
    public static final DeferredItem<BlockItem> TUNED_ALARM_BELL_ITEM =
        CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(TUNED_ALARM_BELL);

    private BronzeFoundry() {}

    private static DeferredItem<Item> part(String id) {
        return CreateEvenMoreRecipes.ITEMS.registerSimpleItem(id);
    }

    private static Machine<DredgeBlock, DredgeBlockEntity> dredge(String id, boolean compressed) {
        return WorkshopMachines.register(id, p -> new DredgeBlock(p, compressed),
            (type, pos, state) -> new DredgeBlockEntity(type, pos, state, compressed),
            WorkshopMachines.properties(compressed ? MapColor.METAL : MapColor.COLOR_ORANGE));
    }

    /** Loading the class adds everything to our registers. */
    public static void init() {}

    /** Common setup, inside {@code enqueueWork}. */
    public static void commonSetup() {
        WorkshopMachines.stress(BUCKET_DREDGE.block(), DredgeBlockEntity.STRESS_IMPACT, false);
        WorkshopMachines.stress(COMPRESSED_BUCKET_DREDGE.block(), DredgeBlockEntity.STRESS_IMPACT, true);
        BlockStressValues.CAPACITIES.register(TIDE_MILL.block().get(), () -> TideMillBlockEntity.NEAP_CAPACITY);
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        for (var dredge : List.of(BUCKET_DREDGE, COMPRESSED_BUCKET_DREDGE))
            event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, dredge.type().get(), (be, side) -> be.itemHandler());
    }

    public static List<ItemStack> tabItems() {
        return List.of(WAX_MOULD.toStack(), CAST_BRONZE_FITTING.toStack(), BRONZE_RING.toStack(), BRONZE_SLEEVE.toStack(),
            TIDE_MILL.stack(), BUCKET_DREDGE.stack(), COMPRESSED_BUCKET_DREDGE.stack(),
            new ItemStack(TUNED_ALARM_BELL_ITEM.get()));
    }
}
