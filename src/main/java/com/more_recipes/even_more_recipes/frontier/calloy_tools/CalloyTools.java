package com.more_recipes.even_more_recipes.frontier.calloy_tools;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.frontier.calloy_machines.CalloyToolForgeBlock;

import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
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
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.SimpleTier;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * FR26: Calloy Tools and Armor (durability 190, speed 5.5, attack +2.5, enchantability 14, armor toughness 0.5).
 * Supports the Tool Forge's Self-Mending trait (25% chance to repair 1 durability on block break).
 */
public final class CalloyTools {

    private static final DeferredRegister<ArmorMaterial> ARMOR_MATERIALS =
        DeferredRegister.create(Registries.ARMOR_MATERIAL, CreateEvenMoreRecipes.MODID);

    public static final Tier TIER = new SimpleTier(
        BlockTags.INCORRECT_FOR_IRON_TOOL, 190, 5.5F, 2.5F, 14,
        () -> Ingredient.of(ItemTags.create(ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "gated/ingots/calloy"))));

    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> ARMOR_MATERIAL = ARMOR_MATERIALS.register("calloy",
        () -> new ArmorMaterial(
            Util.make(new EnumMap<>(ArmorItem.Type.class), map -> {
                map.put(ArmorItem.Type.BOOTS, 2);
                map.put(ArmorItem.Type.LEGGINGS, 4);
                map.put(ArmorItem.Type.CHESTPLATE, 5);
                map.put(ArmorItem.Type.HELMET, 2);
                map.put(ArmorItem.Type.BODY, 4);
            }),
            14,
            SoundEvents.ARMOR_EQUIP_IRON,
            () -> Ingredient.of(ItemTags.create(ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "gated/ingots/calloy"))),
            List.of(new ArmorMaterial.Layer(ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "calloy"))),
            0.5F,
            0.0F));

    public static final DeferredItem<SwordItem> SWORD = CreateEvenMoreRecipes.ITEMS.registerItem("calloy_sword",
        p -> new SwordItem(TIER, p.attributes(SwordItem.createAttributes(TIER, 3, -2.4F))), new Item.Properties());
    public static final DeferredItem<PickaxeItem> PICKAXE = CreateEvenMoreRecipes.ITEMS.registerItem("calloy_pickaxe",
        p -> new PickaxeItem(TIER, p.attributes(PickaxeItem.createAttributes(TIER, 1.0F, -2.8F))), new Item.Properties());
    public static final DeferredItem<AxeItem> AXE = CreateEvenMoreRecipes.ITEMS.registerItem("calloy_axe",
        p -> new AxeItem(TIER, p.attributes(AxeItem.createAttributes(TIER, 6.0F, -3.1F))), new Item.Properties());
    public static final DeferredItem<ShovelItem> SHOVEL = CreateEvenMoreRecipes.ITEMS.registerItem("calloy_shovel",
        p -> new ShovelItem(TIER, p.attributes(ShovelItem.createAttributes(TIER, 1.5F, -3.0F))), new Item.Properties());
    public static final DeferredItem<HoeItem> HOE = CreateEvenMoreRecipes.ITEMS.registerItem("calloy_hoe",
        p -> new HoeItem(TIER, p.attributes(HoeItem.createAttributes(TIER, -2.0F, -1.0F))), new Item.Properties());

    public static final DeferredItem<ArmorItem> HELMET = CreateEvenMoreRecipes.ITEMS.registerItem("calloy_helmet",
        p -> new ArmorItem(ARMOR_MATERIAL, ArmorItem.Type.HELMET, p.durability(ArmorItem.Type.HELMET.getDurability(14))), new Item.Properties());
    public static final DeferredItem<ArmorItem> CHESTPLATE = CreateEvenMoreRecipes.ITEMS.registerItem("calloy_chestplate",
        p -> new ArmorItem(ARMOR_MATERIAL, ArmorItem.Type.CHESTPLATE, p.durability(ArmorItem.Type.CHESTPLATE.getDurability(14))), new Item.Properties());
    public static final DeferredItem<ArmorItem> LEGGINGS = CreateEvenMoreRecipes.ITEMS.registerItem("calloy_leggings",
        p -> new ArmorItem(ARMOR_MATERIAL, ArmorItem.Type.LEGGINGS, p.durability(ArmorItem.Type.LEGGINGS.getDurability(14))), new Item.Properties());
    public static final DeferredItem<ArmorItem> BOOTS = CreateEvenMoreRecipes.ITEMS.registerItem("calloy_boots",
        p -> new ArmorItem(ARMOR_MATERIAL, ArmorItem.Type.BOOTS, p.durability(ArmorItem.Type.BOOTS.getDurability(14))), new Item.Properties());

    private CalloyTools() {}

    public static void init() {}

    public static void register(IEventBus modEventBus) {
        ARMOR_MATERIALS.register(modEventBus);
        NeoForge.EVENT_BUS.addListener(CalloyTools::onBlockBreak);
        NeoForge.EVENT_BUS.addListener(CalloyTools::onTooltip);
    }

    private static void onBlockBreak(BlockEvent.BreakEvent event) {
        if (event.getPlayer() == null || event.getLevel().isClientSide())
            return;
        ItemStack held = event.getPlayer().getMainHandItem();
        if (held.isDamaged() && CalloyToolForgeBlock.hasSelfMending(held) && event.getLevel().getRandom().nextInt(4) == 0)
            held.setDamageValue(Math.max(0, held.getDamageValue() - 1));
    }

    private static void onTooltip(ItemTooltipEvent event) {
        if (CalloyToolForgeBlock.hasSelfMending(event.getItemStack()))
            event.getToolTip().add(Component.translatable("createevenmorerecipes.calloy_self_mending.tooltip")
                .withStyle(ChatFormatting.GREEN));
    }

    public static List<ItemStack> tabItems() {
        return List.of(
            SWORD.toStack(), PICKAXE.toStack(), AXE.toStack(), SHOVEL.toStack(), HOE.toStack(),
            HELMET.toStack(), CHESTPLATE.toStack(), LEGGINGS.toStack(), BOOTS.toStack()
        );
    }
}
