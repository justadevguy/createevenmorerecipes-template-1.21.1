package com.more_recipes.even_more_recipes.fluids2.charge;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;

/** Stage X5, Line 12 (Mining) of Fluid Expansion II: the Charge Loader ({@link ChargeLoading}), the Blasting Charge and the config. */
public final class Charges {

    public static final DeferredBlock<BlastingChargeBlock> BLASTING_CHARGE = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "blasting_charge", BlastingChargeBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_RED)
            .strength(0.5f).sound(SoundType.GRASS).noOcclusion().noCollission());
    public static final DeferredItem<BlockItem> BLASTING_CHARGE_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(BLASTING_CHARGE);

    private Charges() {}

    public static void init() {
        ChargeLoading.init();
    }

    public static void register(IEventBus modEventBus) {
        ChargeConfig.register();
    }

    public static void commonSetup() {
        ChargeLoading.commonSetup();
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        ChargeLoading.registerCapabilities(event);
    }

    public static List<ItemStack> tabItems() {
        List<ItemStack> items = new ArrayList<>(ChargeLoading.tabItems());
        items.add(BLASTING_CHARGE_ITEM.toStack());
        return items;
    }
}
