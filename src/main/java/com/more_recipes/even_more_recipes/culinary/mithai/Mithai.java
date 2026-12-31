package com.more_recipes.even_more_recipes.culinary.mithai;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.culinary.kitchen.HeatedStationBlockEntity;
import com.more_recipes.even_more_recipes.culinary.kitchen.Station;
import com.more_recipes.even_more_recipes.fluids.ExpansionFluid;
import com.more_recipes.even_more_recipes.fluids.ExpansionFluids;
import com.more_recipes.even_more_recipes.millworks.kitchen.KitchenMachineBlock;
import com.more_recipes.even_more_recipes.workshop.Workshop;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines.Machine;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopRecipeType;
import com.simibubi.create.api.behaviour.display.DisplaySource;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * Gulab jamun: the Syrup Vat (a {@link Station}, heated, {@code syrup_soaking} recipes), the Gulab Syrup fluid, the foods
 * ({@link MithaiFoods}) and the refillable serving bowl ({@link JamunBowlBlock}). The Cardamom Bush is in
 * {@code culinary/crops/Perennials}. Mirrored by {@code tools/culinary/culinary_mithai_table.py}. Hooked from {@code Culinary}.
 */
public final class Mithai {

    public static final WorkshopRecipeType SYRUP_SOAKING = WorkshopRecipeType.create("syrup_soaking", SyrupSoakingRecipe::new);

    public static final ExpansionFluid GULAB_SYRUP = ExpansionFluids.def("gulab_syrup:OILY:E8924A:V3");

    /** What the serving bowl holds. */
    public static final TagKey<Item> JAMUNS = TagKey.create(Registries.ITEM,
        ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "gulab_jamuns"));

    public static final Machine<KitchenMachineBlock<HeatedStationBlockEntity>, HeatedStationBlockEntity> SYRUP_VAT = vat();

    public static final DeferredBlock<JamunBowlBlock> BOWL = CreateEvenMoreRecipes.BLOCKS.registerBlock("gulab_jamun_bowl",
        JamunBowlBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_ORANGE).strength(0.8f)
            .sound(SoundType.DECORATED_POT).noOcclusion());
    public static final DeferredItem<BlockItem> BOWL_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(BOWL);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<JamunBowlBlockEntity>> BOWL_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("gulab_jamun_bowl",
            () -> BlockEntityType.Builder.of(JamunBowlBlockEntity::new, BOWL.get()).build(null));

    private Mithai() {}

    @SuppressWarnings("unchecked")
    private static Machine<KitchenMachineBlock<HeatedStationBlockEntity>, HeatedStationBlockEntity> vat() {
        Station station = Station.SYRUP_VAT;
        Machine<KitchenMachineBlock<HeatedStationBlockEntity>, HeatedStationBlockEntity>[] self = new Machine[1];
        self[0] = WorkshopMachines.register(station.id,
            props -> new KitchenMachineBlock<>(props, HeatedStationBlockEntity.class, () -> self[0].type().get()),
            (type, pos, state) -> new HeatedStationBlockEntity(type, pos, state, station),
            WorkshopMachines.properties(station.colour));
        WorkshopMachines.armPoint(station.id, self[0].block());
        return self[0];
    }

    /** Loading the class registers everything above and the foods. */
    public static void init() {
        MithaiFoods.init();
    }

    public static void commonSetup() {
        WorkshopMachines.stress(SYRUP_VAT.block(), Station.SYRUP_VAT.stress, false);
        DisplaySource.BY_BLOCK.add(SYRUP_VAT.block().get(), Workshop.MACHINE_DISPLAY_SOURCE.get());
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        WorkshopMachineBlockEntity.registerCapabilities(event, SYRUP_VAT.type().get());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, BOWL_BE.get(), (be, side) -> be.handler());
    }

    public static List<ItemStack> tabItems() {
        List<ItemStack> items = new ArrayList<>();
        items.add(SYRUP_VAT.stack());
        items.add(BOWL_ITEM.toStack());
        items.addAll(MithaiFoods.tabItems());
        return items;
    }
}
