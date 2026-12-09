package com.more_recipes.even_more_recipes.fluids.oxyburner;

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

/** F7: the Oxy-Hydrogen Burner (see {@link OxyBurnerBlockEntity}). No BoilerHeater entry: boilers get no heat from it. */
public final class OxyBurners {

    public static final DeferredBlock<OxyBurnerBlock> OXY_BURNER = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "oxy_hydrogen_burner", OxyBurnerBlock::new,
        BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_LIGHT_BLUE).strength(5f, 9f).sound(SoundType.NETHERITE_BLOCK)
            .requiresCorrectToolForDrops()
            .lightLevel(state -> OxyBurnerBlock.isLit(state) ? 13 : 0));
    public static final DeferredItem<BlockItem> OXY_BURNER_ITEM =
        CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(OXY_BURNER);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<OxyBurnerBlockEntity>> OXY_BURNER_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("oxy_hydrogen_burner", () -> BlockEntityType.Builder.of(
            (pos, state) -> new OxyBurnerBlockEntity(OxyBurners.OXY_BURNER_BE.get(), pos, state),
            OXY_BURNER.get()).build(null));

    private OxyBurners() {}

    public static void init() {}

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, OXY_BURNER_BE.get(), (be, side) -> be.fluidHandler());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, OXY_BURNER_BE.get(), (be, side) -> be.itemHandler());
    }

    public static List<ItemStack> tabItems() {
        return List.of(OXY_BURNER_ITEM.toStack());
    }
}
