package com.more_recipes.even_more_recipes.fluids.oxygen_injector;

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

/** Holder of the Oxygen Injector (Cast Iron/Steel attachment for Blast Furnace, Bessemer, Crucible, Hot Blast Stove). */
public final class OxygenInjectors {

    public static final DeferredBlock<OxygenInjectorBlock> OXYGEN_INJECTOR =
        CreateEvenMoreRecipes.BLOCKS.registerBlock("oxygen_injector", OxygenInjectorBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).strength(3.5f, 7f)
                .sound(SoundType.NETHERITE_BLOCK).noOcclusion());
    public static final DeferredItem<BlockItem> ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(OXYGEN_INJECTOR);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<OxygenInjectorBlockEntity>> BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("oxygen_injector", () -> BlockEntityType.Builder.of(
            (pos, state) -> new OxygenInjectorBlockEntity(OxygenInjectors.BE.get(), pos, state), OXYGEN_INJECTOR.get()).build(null));

    private OxygenInjectors() {}

    public static void init() {}

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, BE.get(), OxygenInjectorBlockEntity::fluidHandler);
    }

    public static List<ItemStack> tabItems() {
        return List.of(ITEM.toStack());
    }
}
