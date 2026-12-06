package com.more_recipes.even_more_recipes.frontier.bench;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.simibubi.create.api.stress.BlockStressValues;

import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * FR13 Brass Crafting Bench: registration of the block, its item, block entity and menu (see
 * {@link BrassCraftingBenchBlockEntity}). Hooked into {@code Frontier} with one line per method.
 */
public final class CraftingBenches {

    public static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, CreateEvenMoreRecipes.MODID);

    public static final DeferredBlock<BrassCraftingBenchBlock> BENCH = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "brass_crafting_bench", BrassCraftingBenchBlock::new,
        // noOcclusion: the shaft stub leaves a 2 px gap under the body.
        BlockBehaviour.Properties.of().mapColor(MapColor.GOLD).strength(3.5f, 6f).sound(SoundType.METAL).noOcclusion());
    public static final DeferredItem<BlockItem> BENCH_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(BENCH);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<BrassCraftingBenchBlockEntity>> BENCH_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("brass_crafting_bench", () -> BlockEntityType.Builder.of(
            (pos, state) -> new BrassCraftingBenchBlockEntity(CraftingBenches.BENCH_BE.get(), pos, state), BENCH.get()).build(null));

    public static final DeferredHolder<MenuType<?>, MenuType<BrassCraftingBenchMenu>> MENU =
        MENUS.register("brass_crafting_bench", () -> IMenuTypeExtension.create(BrassCraftingBenchMenu::fromNetwork));

    private CraftingBenches() {}

    /** Called from {@code Frontier.init()}: loading the class adds the block, item, block entity and menu. */
    public static void init() {}

    /** Called from {@code Frontier.register}: the menu register. */
    public static void register(IEventBus modEventBus) {
        MENUS.register(modEventBus);
    }

    /** In {@code commonSetup}'s {@code enqueueWork}: 4 SU per RPM. */
    public static void commonSetup() {
        BlockStressValues.IMPACTS.register(BENCH.get(), () -> BrassCraftingBenchBlockEntity.STRESS_IMPACT);
    }

    /** Items: insert into the grid by the smart rule, take from the output buffer; nothing through the shaft side. */
    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, BENCH_BE.get(),
            (be, side) -> side == Direction.DOWN ? null : be.handler());
    }

    public static List<ItemStack> tabItems() {
        return List.of(BENCH_ITEM.toStack());
    }
}
