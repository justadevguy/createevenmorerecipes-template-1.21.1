package com.more_recipes.even_more_recipes.frontier.tanning;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.workshop.Workshop;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines.Machine;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopRecipeType;
import com.simibubi.create.api.behaviour.display.DisplaySource;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * The Frontier update's FR3 stage: the Debarker (logs into stripped logs and Bark), Bark, Bark Mulch (a Bulk Growing
 * catalyst) and the Tanning Vat (Tannin, hides and Rotten Flesh into leather). See {@code guide/systems/frontier.md}.
 */
public final class Tanning {

    public static final WorkshopRecipeType DEBARKING = WorkshopRecipeType.create("debarking", DebarkingRecipe::new);
    public static final WorkshopRecipeType TANNING = WorkshopRecipeType.create("tanning", TanningRecipe::new);

    public static final Machine<DebarkerBlock, DebarkerBlockEntity> DEBARKER = WorkshopMachines.register("debarker",
        DebarkerBlock::new,
        (type, pos, state) -> new DebarkerBlockEntity(type, pos, state),
        WorkshopMachines.properties(MapColor.WOOD));
    public static final Machine<TanningVatBlock, TanningVatBlockEntity> TANNING_VAT = WorkshopMachines.register("tanning_vat",
        TanningVatBlock::new,
        (type, pos, state) -> new TanningVatBlockEntity(type, pos, state),
        WorkshopMachines.properties(MapColor.COLOR_BROWN));

    public static final DeferredItem<BarkItem> BARK = CreateEvenMoreRecipes.ITEMS.registerItem("bark", BarkItem::new,
        new Item.Properties());
    /** Like coarse dirt: a shovel block. A full cube, so fans blow through it (see the fan_transparent tag). */
    public static final DeferredBlock<Block> BARK_MULCH = CreateEvenMoreRecipes.BLOCKS.registerSimpleBlock("bark_mulch",
        BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BROWN).strength(0.5f).sound(SoundType.GRAVEL));
    public static final DeferredItem<BlockItem> BARK_MULCH_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(BARK_MULCH);

    static {
        WorkshopMachines.armPoint("debarker", DEBARKER.block());
        WorkshopMachines.armPoint("tanning_vat", TANNING_VAT.block());
    }

    private Tanning() {}

    /** Called from {@code Frontier.init()}: loading the class registers everything above. */
    public static void init() {}

    /** In {@code commonSetup}'s {@code enqueueWork}: stress, Display Sources. */
    public static void commonSetup() {
        WorkshopMachines.stress(DEBARKER.block(), DebarkerBlockEntity.STRESS_IMPACT, false);
        WorkshopMachines.stress(TANNING_VAT.block(), TanningVatBlockEntity.STRESS_IMPACT, false);
        DisplaySource.BY_BLOCK.add(DEBARKER.block().get(), Workshop.MACHINE_DISPLAY_SOURCE.get());
        DisplaySource.BY_BLOCK.add(TANNING_VAT.block().get(), Workshop.MACHINE_DISPLAY_SOURCE.get());
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        WorkshopMachineBlockEntity.registerCapabilities(event, DEBARKER.type().get());
        WorkshopMachineBlockEntity.registerCapabilities(event, TANNING_VAT.type().get());
    }

    public static List<ItemStack> tabItems() {
        return List.of(DEBARKER.stack(), TANNING_VAT.stack(), BARK.toStack(), BARK_MULCH_ITEM.toStack());
    }
}
