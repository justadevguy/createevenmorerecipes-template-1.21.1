package com.more_recipes.even_more_recipes.pyro.demolition;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.trades.TradeBlock;
import com.more_recipes.even_more_recipes.trades.TradeBlockEntity;
import com.more_recipes.even_more_recipes.trades.TradeRecipe;
import com.more_recipes.even_more_recipes.workshop.Workshop;
import com.more_recipes.even_more_recipes.workshop.machine.MachineLayout;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines.Machine;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopRecipeType;
import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.content.processing.recipe.ProcessingRecipeParams;
import com.simibubi.create.foundation.recipe.IRecipeTypeInfo;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * Pyro chat 4, Demolition (guide {@code guide/systems/pyro.md}): the Plunger Detonator, the Remote Detonator, the Trench and Terrace
 * Charges, the Blast Blanket and the Dynamite Roller with its Dynamite Sticks. Hooked from {@code Pyro} with one line per method.
 * Numbers live in {@link Blasting}, {@link TrenchChargeBlock}, {@link TerraceChargeBlock}, {@link DynamiteBlock},
 * {@link RemoteDetonatorItem}, {@link PlungerDetonatorBlock} and {@code tools/pyro/gen_pyro_chat4.py}: change them together.
 */
public final class PyroDemolition {

    private static BlockBehaviour.Properties powder(MapColor colour) {
        return BlockBehaviour.Properties.of().mapColor(colour).strength(1.0f).sound(SoundType.WOOD);
    }

    // ---- Detonators -------------------------------------------------------------------------------------------------------
    public static final DeferredBlock<PlungerDetonatorBlock> PLUNGER_DETONATOR = CreateEvenMoreRecipes.BLOCKS.registerBlock("plunger_detonator",
        PlungerDetonatorBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_RED).strength(1.5f).sound(SoundType.METAL).noOcclusion());
    public static final DeferredItem<BlockItem> PLUNGER_DETONATOR_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(PLUNGER_DETONATOR);
    public static final DeferredItem<RemoteDetonatorItem> REMOTE_DETONATOR = CreateEvenMoreRecipes.ITEMS.registerItem("remote_detonator",
        RemoteDetonatorItem::new);

    // ---- Charges and the Blanket -------------------------------------------------------------------------------------------
    public static final DeferredBlock<TrenchChargeBlock> TRENCH_CHARGE = CreateEvenMoreRecipes.BLOCKS.registerBlock("trench_charge",
        TrenchChargeBlock::new, powder(MapColor.COLOR_ORANGE));
    public static final DeferredItem<BlockItem> TRENCH_CHARGE_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(TRENCH_CHARGE);
    public static final DeferredBlock<TerraceChargeBlock> TERRACE_CHARGE = CreateEvenMoreRecipes.BLOCKS.registerBlock("terrace_charge",
        TerraceChargeBlock::new, powder(MapColor.COLOR_YELLOW));
    public static final DeferredItem<BlockItem> TERRACE_CHARGE_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(TERRACE_CHARGE);
    public static final DeferredBlock<BlastBlanketBlock> BLAST_BLANKET = CreateEvenMoreRecipes.BLOCKS.registerBlock("blast_blanket",
        BlastBlanketBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).strength(1.0f, 1200f).sound(SoundType.WOOL).noOcclusion());
    public static final DeferredItem<BlockItem> BLAST_BLANKET_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(BLAST_BLANKET);

    // ---- Dynamite ---------------------------------------------------------------------------------------------------------
    public static final DeferredBlock<DynamiteBlock> DYNAMITE_STICK = CreateEvenMoreRecipes.BLOCKS.registerBlock("dynamite_stick",
        DynamiteBlock::new, powder(MapColor.COLOR_RED).noOcclusion());
    public static final DeferredItem<BlockItem> DYNAMITE_STICK_ITEM = CreateEvenMoreRecipes.ITEMS.registerItem("dynamite_stick",
        p -> new BlockItem(DYNAMITE_STICK.get(), p.stacksTo(16)));

    /** The Dynamite Roller: Paper + Sawdust + Nitroglycerin; a Workshop machine like the Fuel Briquette Press (Fire Mechanism gate). */
    public static final WorkshopRecipeType DYNAMITE_ROLLING = WorkshopRecipeType.create("dynamite_rolling", DynamiteRolling::new);

    public static final class DynamiteRolling extends TradeRecipe {
        public DynamiteRolling(ProcessingRecipeParams params) { super(DYNAMITE_ROLLING, params, 4, 1); }
    }

    public static final double ROLLER_STRESS = 4;
    public static final MachineLayout ROLLER_LAYOUT = MachineLayout.items(3, 2).withInputTank(1000);

    public static final class RollerBE extends TradeBlockEntity {
        public RollerBE(BlockEntityType<?> type, BlockPos pos, BlockState state) { super(type, pos, state, ROLLER_LAYOUT); }
        @Override protected IRecipeTypeInfo recipeTypeInfo() { return DYNAMITE_ROLLING; }
    }

    public static final Machine<TradeBlock, RollerBE> DYNAMITE_ROLLER = WorkshopMachines.register("dynamite_roller",
        p -> new TradeBlock(p, () -> PyroDemolition.DYNAMITE_ROLLER.type().get()), RollerBE::new, WorkshopMachines.properties(MapColor.COLOR_RED));

    static {
        WorkshopMachines.armPoint("dynamite_roller", DYNAMITE_ROLLER.block());
    }

    private PyroDemolition() {}

    /** Called from {@code Pyro.init()}: loading the class registers everything above. */
    public static void init() {}

    /** In {@code commonSetup}'s {@code enqueueWork}: stress and Display Sources. */
    public static void commonSetup() {
        WorkshopMachines.stress(DYNAMITE_ROLLER.block(), ROLLER_STRESS, false);
        DisplaySource.BY_BLOCK.add(DYNAMITE_ROLLER.block().get(), Workshop.MACHINE_DISPLAY_SOURCE.get());
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        WorkshopMachineBlockEntity.registerCapabilities(event, DYNAMITE_ROLLER.type().get());
    }

    public static List<ItemStack> tabItems() {
        List<ItemStack> items = new ArrayList<>();
        items.add(DYNAMITE_ROLLER.stack());
        for (DeferredItem<? extends Item> item : List.of(DYNAMITE_STICK_ITEM, TRENCH_CHARGE_ITEM, TERRACE_CHARGE_ITEM, BLAST_BLANKET_ITEM,
            PLUNGER_DETONATOR_ITEM, REMOTE_DETONATOR))
            items.add(item.toStack());
        return items;
    }
}
