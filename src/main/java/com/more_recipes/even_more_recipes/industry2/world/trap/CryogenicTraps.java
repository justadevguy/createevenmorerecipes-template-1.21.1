package com.more_recipes.even_more_recipes.industry2.world.trap;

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

/** Registration of the Cryogenic Trap (see {@link CryogenicTrapBlockEntity}). */
public final class CryogenicTraps {

    public static final DeferredBlock<CryogenicTrapBlock> CRYOGENIC_TRAP = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "cryogenic_trap", CryogenicTrapBlock::new,
        BlockBehaviour.Properties.of().mapColor(MapColor.ICE).strength(4f, 8f).sound(SoundType.NETHERITE_BLOCK)
            .requiresCorrectToolForDrops());
    public static final DeferredItem<BlockItem> CRYOGENIC_TRAP_ITEM =
        CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(CRYOGENIC_TRAP);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CryogenicTrapBlockEntity>> CRYOGENIC_TRAP_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("cryogenic_trap", () -> BlockEntityType.Builder.of(
            (pos, state) -> new CryogenicTrapBlockEntity(CryogenicTraps.CRYOGENIC_TRAP_BE.get(), pos, state),
            CRYOGENIC_TRAP.get()).build(null));

    private CryogenicTraps() {}

    public static void init() {}

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, CRYOGENIC_TRAP_BE.get(), (be, side) -> be.fluidHandler());
    }

    public static List<ItemStack> tabItems() {
        return List.of(CRYOGENIC_TRAP_ITEM.toStack());
    }
}
