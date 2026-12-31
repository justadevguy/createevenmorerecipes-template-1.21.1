package com.more_recipes.even_more_recipes.frontier.kiln;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.frontier.FrontierTier;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines.Machine;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopRecipeType;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * Frontier FR4: the Pottery Kiln (Andesite tier) and the Compressed Pottery Kiln (Bronze), the {@code kiln_firing}
 * recipe type, and the 16 glazes. See {@code guide/systems/frontier.md}.
 */
public final class PotteryKilns {

    public static final WorkshopRecipeType KILN_FIRING = WorkshopRecipeType.create("kiln_firing", KilnFiringRecipe::new);

    public static final Machine<PotteryKilnBlock, PotteryKilnBlockEntity> KILN = WorkshopMachines.register("pottery_kiln",
        props -> new PotteryKilnBlock(props, FrontierTier.BASE),
        (type, pos, state) -> new PotteryKilnBlockEntity(type, pos, state, FrontierTier.BASE),
        WorkshopMachines.properties(MapColor.COLOR_RED).sound(SoundType.STONE)
            .lightLevel(state -> state.getValue(PotteryKilnBlock.LIT) ? 13 : 0));
    public static final Machine<PotteryKilnBlock, PotteryKilnBlockEntity> CALLOY_KILN = WorkshopMachines.register(
        "calloy_pottery_kiln",
        props -> new PotteryKilnBlock(props, FrontierTier.CALLOY),
        (type, pos, state) -> new PotteryKilnBlockEntity(type, pos, state, FrontierTier.CALLOY),
        WorkshopMachines.properties(MapColor.COLOR_GRAY).sound(SoundType.STONE)
            .lightLevel(state -> state.getValue(PotteryKilnBlock.LIT) ? 13 : 0));
    public static final Machine<PotteryKilnBlock, PotteryKilnBlockEntity> COMPRESSED_KILN = WorkshopMachines.register(
        "compressed_pottery_kiln",
        props -> new PotteryKilnBlock(props, FrontierTier.COMPRESSED),
        (type, pos, state) -> new PotteryKilnBlockEntity(type, pos, state, FrontierTier.COMPRESSED),
        WorkshopMachines.properties(MapColor.COLOR_BROWN).sound(SoundType.STONE)
            .lightLevel(state -> state.getValue(PotteryKilnBlock.LIT) ? 13 : 0));

    /** The 16 dye colours, in the order of {@code DyeColor}; the glaze of a colour is {@code glaze_<colour>}. */
    public static final List<String> COLOURS = List.of("white", "orange", "magenta", "light_blue", "yellow", "lime", "pink",
        "gray", "light_gray", "cyan", "purple", "blue", "brown", "green", "red", "black");
    public static final Map<String, DeferredItem<Item>> GLAZES = new LinkedHashMap<>();

    static {
        WorkshopMachines.armPoint("pottery_kiln", KILN.block());
        WorkshopMachines.armPoint("calloy_pottery_kiln", CALLOY_KILN.block());
        WorkshopMachines.armPoint("compressed_pottery_kiln", COMPRESSED_KILN.block());
        for (String colour : COLOURS)
            GLAZES.put(colour, CreateEvenMoreRecipes.ITEMS.registerSimpleItem("glaze_" + colour));
    }

    private PotteryKilns() {}

    /** Called from {@code Frontier.init()}: loading the class registers everything above. */
    public static void init() {}

    /** Called from {@code Frontier.register}: nothing of our own (the recipe type is bound by the Workshop's registers). */
    public static void register(IEventBus modEventBus) {}

    /** In {@code commonSetup}'s {@code enqueueWork}: nothing (the kilns are not kinetic and need no stress value). */
    public static void commonSetup() {}

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        PotteryKilnBlockEntity.registerCapabilities(event, KILN.type().get());
        PotteryKilnBlockEntity.registerCapabilities(event, CALLOY_KILN.type().get());
        PotteryKilnBlockEntity.registerCapabilities(event, COMPRESSED_KILN.type().get());
    }

    public static List<ItemStack> tabItems() {
        List<ItemStack> items = new ArrayList<>();
        items.add(KILN.stack());
        items.add(CALLOY_KILN.stack());
        items.add(COMPRESSED_KILN.stack());
        for (DeferredItem<Item> glaze : GLAZES.values())
            items.add(glaze.toStack());
        return items;
    }
}
