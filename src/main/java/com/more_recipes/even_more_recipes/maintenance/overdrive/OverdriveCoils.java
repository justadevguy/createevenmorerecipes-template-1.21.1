package com.more_recipes.even_more_recipes.maintenance.overdrive;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;

import net.minecraft.world.item.BlockItem;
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

/** Maintenance B5: the Overdrive Coil. Hooked into {@code Maintenance} with one line per method. */
public final class OverdriveCoils {

    public static final DeferredBlock<OverdriveCoilBlock> OVERDRIVE_COIL = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "overdrive_coil", OverdriveCoilBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_YELLOW)
            .sound(SoundType.COPPER).strength(3.0f, 6.0f).lightLevel(state -> state.getValue(OverdriveCoilBlock.POWERED) ? 7 : 0));
    public static final DeferredItem<BlockItem> OVERDRIVE_COIL_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(OVERDRIVE_COIL);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<OverdriveCoilBlockEntity>> BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("overdrive_coil", () -> BlockEntityType.Builder.of(
            (pos, state) -> new OverdriveCoilBlockEntity(OverdriveCoils.BE.get(), pos, state), OVERDRIVE_COIL.get()).build(null));

    private OverdriveCoils() {}

    public static void init() {}

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, BE.get(), (be, side) -> be.inventory());
    }

    public static List<ItemStack> tabItems() {
        return List.of(OVERDRIVE_COIL_ITEM.toStack());
    }
}
