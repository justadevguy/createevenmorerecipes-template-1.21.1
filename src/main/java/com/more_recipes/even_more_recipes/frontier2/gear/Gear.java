package com.more_recipes.even_more_recipes.frontier2.gear;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.function.Supplier;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.canister.Canisters;
import com.more_recipes.even_more_recipes.workshop.Workshop;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines.Machine;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopRecipeType;
import com.simibubi.create.api.behaviour.display.DisplaySource;

import net.minecraft.Util;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.HoeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.item.ShovelItem;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.SimpleTier;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Chat 3 of the Frontier + Workshop expansion: gear. The Waterskin, Satchel and Quiver, the Fletcher's Bench and three metal
 * arrows (Copper, Galvanized, Calloy), and the Galvanized Iron and Brass tool and armor sets. The numbers are constants of
 * {@code tools/frontier2/gen_f2_gear.py} (lang, JEI and the guide quote them): change both. See
 * {@code guide/systems/frontier-workshop.md}.
 */
public final class Gear {

    public static final WorkshopRecipeType FLETCHING = WorkshopRecipeType.create("fletching", FletchingRecipe::new);

    public static final Machine<FletchersBenchBlock, FletchersBenchBlockEntity> FLETCHERS_BENCH = WorkshopMachines.register("fletchers_bench",
        FletchersBenchBlock::new,
        (type, pos, state) -> new FletchersBenchBlockEntity(type, pos, state),
        WorkshopMachines.properties(MapColor.WOOD));

    // ---- Waterskin, Satchel, Quiver --------------------------------------------------------------------------------------
    public static final DeferredItem<WaterskinItem> WATERSKIN = CreateEvenMoreRecipes.ITEMS.registerItem("waterskin",
        WaterskinItem::new, new Item.Properties().stacksTo(1));
    public static final DeferredItem<PouchItem> SATCHEL = CreateEvenMoreRecipes.ITEMS.registerItem("satchel",
        p -> new PouchItem(p, 2, false), new Item.Properties().stacksTo(1));
    public static final DeferredItem<PouchItem> QUIVER = CreateEvenMoreRecipes.ITEMS.registerItem("quiver",
        p -> new PouchItem(p, 1, true), new Item.Properties().stacksTo(1));

    // ---- Arrows (base damage; vanilla arrows 2.0) ------------------------------------------------------------------------
    public static final double COPPER_ARROW_DAMAGE = 2.5;
    public static final double GALVANIZED_ARROW_DAMAGE = 3.0;
    public static final double CALLOY_ARROW_DAMAGE = 3.5;
    public static final DeferredItem<MetalArrowItem> COPPER_ARROW = arrow("copper_arrow", COPPER_ARROW_DAMAGE);
    public static final DeferredItem<MetalArrowItem> GALVANIZED_ARROW = arrow("galvanized_arrow", GALVANIZED_ARROW_DAMAGE);
    public static final DeferredItem<MetalArrowItem> CALLOY_ARROW = arrow("calloy_arrow", CALLOY_ARROW_DAMAGE);

    // ---- Tools and armor -------------------------------------------------------------------------------------------------
    private static final DeferredRegister<ArmorMaterial> ARMOR_MATERIALS =
        DeferredRegister.create(Registries.ARMOR_MATERIAL, CreateEvenMoreRecipes.MODID);

    /** One metal set: tools (durability, speed, damage bonus, enchantability) and armor (points, durability factor, toughness). */
    public static final class Set {
        public final String id;
        public final Tier tier;
        public final int armorFactor;
        public final DeferredHolder<ArmorMaterial, ArmorMaterial> material;
        public final DeferredItem<SwordItem> sword;
        public final DeferredItem<PickaxeItem> pickaxe;
        public final DeferredItem<AxeItem> axe;
        public final DeferredItem<ShovelItem> shovel;
        public final DeferredItem<HoeItem> hoe;
        public final EnumMap<ArmorItem.Type, DeferredItem<ArmorItem>> armor = new EnumMap<>(ArmorItem.Type.class);

        Set(String id, TagKey<net.minecraft.world.level.block.Block> incorrect, int uses, float speed, float damage, int enchantment,
            TagKey<Item> repair, int armorFactor, int boots, int leggings, int chestplate, int helmet, int body, int armorEnchantment,
            Holder<SoundEvent> sound, float toughness) {
            this.id = id;
            this.armorFactor = armorFactor;
            Tier t = new SimpleTier(incorrect, uses, speed, damage, enchantment, () -> Ingredient.of(repair));
            this.tier = t;
            this.material = ARMOR_MATERIALS.register(id, () -> new ArmorMaterial(
                Util.make(new EnumMap<>(ArmorItem.Type.class), map -> {
                    map.put(ArmorItem.Type.BOOTS, boots);
                    map.put(ArmorItem.Type.LEGGINGS, leggings);
                    map.put(ArmorItem.Type.CHESTPLATE, chestplate);
                    map.put(ArmorItem.Type.HELMET, helmet);
                    map.put(ArmorItem.Type.BODY, body);
                }),
                armorEnchantment, sound, () -> Ingredient.of(repair),
                List.of(new ArmorMaterial.Layer(ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, id))),
                toughness, 0.0F));
            this.sword = CreateEvenMoreRecipes.ITEMS.registerItem(id + "_sword",
                p -> new SwordItem(t, p.attributes(SwordItem.createAttributes(t, 3, -2.4F))), new Item.Properties());
            this.pickaxe = CreateEvenMoreRecipes.ITEMS.registerItem(id + "_pickaxe",
                p -> new PickaxeItem(t, p.attributes(PickaxeItem.createAttributes(t, 1.0F, -2.8F))), new Item.Properties());
            this.axe = CreateEvenMoreRecipes.ITEMS.registerItem(id + "_axe",
                p -> new AxeItem(t, p.attributes(AxeItem.createAttributes(t, 6.0F, -3.1F))), new Item.Properties());
            this.shovel = CreateEvenMoreRecipes.ITEMS.registerItem(id + "_shovel",
                p -> new ShovelItem(t, p.attributes(ShovelItem.createAttributes(t, 1.5F, -3.0F))), new Item.Properties());
            this.hoe = CreateEvenMoreRecipes.ITEMS.registerItem(id + "_hoe",
                p -> new HoeItem(t, p.attributes(HoeItem.createAttributes(t, -2.0F, -1.0F))), new Item.Properties());
            armor.put(ArmorItem.Type.HELMET, armorPiece("helmet", ArmorItem.Type.HELMET));
            armor.put(ArmorItem.Type.CHESTPLATE, armorPiece("chestplate", ArmorItem.Type.CHESTPLATE));
            armor.put(ArmorItem.Type.LEGGINGS, armorPiece("leggings", ArmorItem.Type.LEGGINGS));
            armor.put(ArmorItem.Type.BOOTS, armorPiece("boots", ArmorItem.Type.BOOTS));
        }

        private DeferredItem<ArmorItem> armorPiece(String name, ArmorItem.Type type) {
            return CreateEvenMoreRecipes.ITEMS.registerItem(id + "_" + name,
                p -> new ArmorItem(material, type, p.durability(type.getDurability(armorFactor))), new Item.Properties());
        }

        public List<Supplier<? extends Item>> all() {
            List<Supplier<? extends Item>> list = new ArrayList<>(List.of(sword, pickaxe, axe, shovel, hoe));
            list.add(armor.get(ArmorItem.Type.HELMET));
            list.add(armor.get(ArmorItem.Type.CHESTPLATE));
            list.add(armor.get(ArmorItem.Type.LEGGINGS));
            list.add(armor.get(ArmorItem.Type.BOOTS));
            return list;
        }
    }

    private static TagKey<Item> itemTag(String namespace, String path) {
        return ItemTags.create(ResourceLocation.fromNamespaceAndPath(namespace, path));
    }

    /**
     * Galvanized Iron (rustproof iron, made from Galvanized Iron Sheets): tools 300 uses, speed 6.0, +2.0, enchantability 10, iron
     * mining level; armor 2 / 6 / 5 / 2 (body 5), durability factor 17 (iron 15), enchantability 9.
     */
    public static final Set GALVANIZED_SET = new Set("galvanized_iron", BlockTags.INCORRECT_FOR_IRON_TOOL, 300, 6.0F, 2.0F, 10,
        itemTag(CreateEvenMoreRecipes.MODID, "gated/plates/galvanized_iron"), 17, 2, 5, 6, 2, 5, 9, SoundEvents.ARMOR_EQUIP_IRON, 0.0F);
    /**
     * Brass (soft, fast and easy to enchant): tools 160 uses, speed 8.0, +1.5, enchantability 20, stone mining level; armor boots 1,
     * leggings 3, chestplate 4, helmet 2 (body 4), durability factor 12 (gold 7), enchantability 20.
     */
    public static final Set BRASS_SET = new Set("brass", BlockTags.INCORRECT_FOR_STONE_TOOL, 160, 8.0F, 1.5F, 20,
        itemTag("c", "ingots/brass"), 12, 1, 3, 4, 2, 4, 20, SoundEvents.ARMOR_EQUIP_GOLD, 0.0F);

    private Gear() {}

    private static DeferredItem<MetalArrowItem> arrow(String id, double damage) {
        return CreateEvenMoreRecipes.ITEMS.registerItem(id, p -> new MetalArrowItem(p, damage), new Item.Properties());
    }

    /** Called from {@code Frontier2.init()}: loading the class registers everything above. */
    public static void init() {}

    /** From {@code Frontier2.register}, on the mod bus: the armor materials and the Quiver listeners. */
    public static void register(IEventBus modEventBus) {
        ARMOR_MATERIALS.register(modEventBus);
        NeoForge.EVENT_BUS.register(GearEvents.class);
    }

    /** In {@code commonSetup}'s {@code enqueueWork}: stress and Display Sources. */
    public static void commonSetup() {
        WorkshopMachines.stress(FLETCHERS_BENCH.block(), FletchersBenchBlockEntity.STRESS_IMPACT, false);
        DisplaySource.BY_BLOCK.add(FLETCHERS_BENCH.block().get(), Workshop.MACHINE_DISPLAY_SOURCE.get());
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        WorkshopMachineBlockEntity.registerCapabilities(event, FLETCHERS_BENCH.type().get());
        event.registerItem(Capabilities.FluidHandler.ITEM, (stack, ctx) -> new WaterskinItem.SkinHandler(stack), WATERSKIN);
    }

    public static List<ItemStack> tabItems() {
        List<ItemStack> items = new ArrayList<>();
        items.add(FLETCHERS_BENCH.stack());
        items.add(WATERSKIN.toStack());
        items.add(SATCHEL.toStack());
        items.add(QUIVER.toStack());
        items.add(COPPER_ARROW.toStack());
        items.add(GALVANIZED_ARROW.toStack());
        items.add(CALLOY_ARROW.toStack());
        for (Set set : List.of(GALVANIZED_SET, BRASS_SET))
            for (Supplier<? extends Item> item : set.all())
                items.add(item.get().getDefaultInstance());
        return items;
    }
}
