package com.more_recipes.even_more_recipes.workshop.honey;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines.Machine;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopRecipeType;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * Registration of the Honey Extractor, the Apiary Frames and the honey extracting recipe type (see
 * {@link HoneyExtractorBlockEntity}, {@link ApiaryFrames} and {@link HiveSweetening}).
 */
public final class HoneyExtractors {

    public static final WorkshopRecipeType HONEY_EXTRACTING =
        WorkshopRecipeType.create("honey_extracting", HoneyExtractingRecipe::new);

    public static final Machine<HoneyExtractorBlock, HoneyExtractorBlockEntity> EXTRACTOR = WorkshopMachines.register(
        "honey_extractor",
        props -> new HoneyExtractorBlock(props),
        (type, pos, state) -> new HoneyExtractorBlockEntity(type, pos, state),
        WorkshopMachines.properties(MapColor.GOLD));

    /** Slots into a beehive; sneak + empty hand takes it back. */
    public static final DeferredItem<ApiaryFrameItem> APIARY_FRAME = CreateEvenMoreRecipes.ITEMS.registerItem(
        "apiary_frame", ApiaryFrameItem::new, new Item.Properties().stacksTo(16));
    /** What a framed hive's frame becomes when the hive is harvested; spun in the Honey Extractor. */
    public static final DeferredItem<Item> FULL_APIARY_FRAME = CreateEvenMoreRecipes.ITEMS.registerItem(
        "full_apiary_frame", Item::new, new Item.Properties().stacksTo(16));

    static {
        WorkshopMachines.armPoint("honey_extractor", EXTRACTOR.block());
        CreateEvenMoreRecipes.LOOT_MODIFIERS.register("apiary_frame", () -> ApiaryFrameLootModifier.CODEC);
    }

    private HoneyExtractors() {}

    /** Called from {@code Workshop.init()}: loading the class registers everything above. */
    public static void init() {}

    /** Called from {@code Workshop.register}: the frame attachment's register. */
    public static void register(IEventBus modEventBus) {
        ApiaryFrames.register(modEventBus);
    }

    /** In {@code commonSetup}'s {@code enqueueWork}: 4 SU per RPM. */
    public static void commonSetup() {
        WorkshopMachines.stress(EXTRACTOR.block(), HoneyExtractorBlockEntity.STRESS_IMPACT, false);
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        WorkshopMachineBlockEntity.registerCapabilities(event, EXTRACTOR.type().get());
    }

    public static List<ItemStack> tabItems() {
        return List.of(EXTRACTOR.stack(), new ItemStack(APIARY_FRAME.get()), new ItemStack(FULL_APIARY_FRAME.get()));
    }
}
