package com.more_recipes.even_more_recipes.fabrication.hobber;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines.Machine;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopRecipeType;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * Registration of the Gear Hobber (the Steel tier of the Fabrication update), its recipe type {@code hobbing} and the
 * four Hobs (Iron, Bronze, Steel, Blazesteel: durability is the number of runs they last). See
 * {@link GearHobberBlockEntity} and {@code guide/systems/fabrication.md}.
 */
public final class GearHobbers {

    public static final WorkshopRecipeType HOBBING = WorkshopRecipeType.create("hobbing", HobbingRecipe::new);

    public static final Machine<GearHobberBlock, GearHobberBlockEntity> HOBBER = WorkshopMachines.register("gear_hobber",
        GearHobberBlock::new,
        (type, pos, state) -> new GearHobberBlockEntity(type, pos, state),
        WorkshopMachines.properties(MapColor.METAL));

    /** Uses of each Hob: one per run. Any Hob works every recipe, the tier is only how long it lasts. */
    public static final int IRON_USES = 256, BRONZE_USES = 768, CAST_IRON_USES = 1280, STEEL_USES = 2048,
        BLAZESTEEL_USES = 6144;

    public static final DeferredItem<Item> IRON_HOB = hob("iron_hob", IRON_USES, false);
    public static final DeferredItem<Item> BRONZE_HOB = hob("bronze_hob", BRONZE_USES, false);
    public static final DeferredItem<Item> CAST_IRON_HOB = hob("cast_iron_hob", CAST_IRON_USES, false);
    public static final DeferredItem<Item> STEEL_HOB = hob("steel_hob", STEEL_USES, false);
    public static final DeferredItem<Item> BLAZESTEEL_HOB = hob("blazesteel_hob", BLAZESTEEL_USES, true);

    /** Every Hob (also for other mods' Hobs: add them here). Also enchantable with Unbreaking and Mending. */
    public static final TagKey<Item> HOBS = TagKey.create(Registries.ITEM,
        ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "hobs"));

    static {
        WorkshopMachines.armPoint("gear_hobber", HOBBER.block());
    }

    private GearHobbers() {}

    private static DeferredItem<Item> hob(String id, int uses, boolean fireResistant) {
        Item.Properties properties = new Item.Properties().durability(uses);
        return CreateEvenMoreRecipes.ITEMS.registerItem(id, HobItem::new, fireResistant ? properties.fireResistant() : properties);
    }

    /** Called from {@code Fabrication.init()}: loading the class registers everything above. */
    public static void init() {}

    /** In {@code commonSetup}'s {@code enqueueWork}: 8 SU per RPM. */
    public static void commonSetup() {
        WorkshopMachines.stress(HOBBER.block(), GearHobberBlockEntity.STRESS_IMPACT, false);
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        WorkshopMachineBlockEntity.registerCapabilities(event, HOBBER.type().get());
    }

    /** The Gear Hobber, then the Hobs in tier order. */
    public static List<ItemStack> tabItems() {
        List<ItemStack> items = new ArrayList<>();
        items.add(HOBBER.stack());
        items.add(IRON_HOB.toStack());
        items.add(BRONZE_HOB.toStack());
        items.add(CAST_IRON_HOB.toStack());
        items.add(STEEL_HOB.toStack());
        items.add(BLAZESTEEL_HOB.toStack());
        return items;
    }
}
