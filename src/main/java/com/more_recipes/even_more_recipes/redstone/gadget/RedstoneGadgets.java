package com.more_recipes.even_more_recipes.redstone.gadget;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;

/** Redstone Synthesis R9: the Mercury Tilt Switch, the Capacitor Bank and the Signal Amplifier (see {@code guide/systems/redstone.md}). */
public final class RedstoneGadgets {

    public static final DeferredBlock<MercuryTiltSwitchBlock> TILT_SWITCH = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "mercury_tilt_switch", MercuryTiltSwitchBlock::new,
        BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(0.8f, 3f).sound(SoundType.METAL).noOcclusion());
    public static final DeferredItem<BlockItem> TILT_SWITCH_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(TILT_SWITCH);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<MercuryTiltSwitchBlockEntity>> TILT_SWITCH_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("mercury_tilt_switch", () -> BlockEntityType.Builder.of(
            (pos, state) -> new MercuryTiltSwitchBlockEntity(RedstoneGadgets.TILT_SWITCH_BE.get(), pos, state), TILT_SWITCH.get()).build(null));

    public static final DeferredBlock<CapacitorBankBlock> CAPACITOR_BANK = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "capacitor_bank", CapacitorBankBlock::new,
        BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE).strength(2f, 6f).sound(SoundType.METAL));
    public static final DeferredItem<BlockItem> CAPACITOR_BANK_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(CAPACITOR_BANK);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CapacitorBankBlockEntity>> CAPACITOR_BANK_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("capacitor_bank", () -> BlockEntityType.Builder.of(
            (pos, state) -> new CapacitorBankBlockEntity(RedstoneGadgets.CAPACITOR_BANK_BE.get(), pos, state), CAPACITOR_BANK.get()).build(null));

    public static final DeferredBlock<SignalAmplifierBlock> SIGNAL_AMPLIFIER = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "signal_amplifier", SignalAmplifierBlock::new,
        BlockBehaviour.Properties.of().mapColor(MapColor.STONE).strength(0f).sound(SoundType.STONE).noOcclusion());
    public static final DeferredItem<BlockItem> SIGNAL_AMPLIFIER_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(SIGNAL_AMPLIFIER);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SignalAmplifierBlockEntity>> SIGNAL_AMPLIFIER_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("signal_amplifier", () -> BlockEntityType.Builder.of(
            (pos, state) -> new SignalAmplifierBlockEntity(RedstoneGadgets.SIGNAL_AMPLIFIER_BE.get(), pos, state), SIGNAL_AMPLIFIER.get()).build(null));

    private RedstoneGadgets() {}

    /** From the mod constructor: loading the class registers the blocks, items and block entity types. */
    public static void init() {}

    public static List<ItemStack> tabItems() {
        return List.of(TILT_SWITCH_ITEM.toStack(), CAPACITOR_BANK_ITEM.toStack(), SIGNAL_AMPLIFIER_ITEM.toStack());
    }
}
