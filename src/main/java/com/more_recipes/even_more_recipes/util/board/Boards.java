package com.more_recipes.even_more_recipes.util.board;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.supply.control.ControlCentre;
import com.more_recipes.even_more_recipes.supply.control.RulesBlockEntity;
import com.more_recipes.even_more_recipes.util.screen.ScreenPackets;
import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.content.logistics.packagerLink.LogisticallyLinkedBlockItem;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Registers the boards of {@code GeneratedBoards}: block, stock-linked item and block entity type each. */
public final class Boards {

    private static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(CreateEvenMoreRecipes.MODID);
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(CreateEvenMoreRecipes.MODID);
    private static final DeferredRegister<BlockEntityType<?>> TYPES =
        DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, CreateEvenMoreRecipes.MODID);
    private static final List<DeferredBlock<BoardBlock>> ALL = new ArrayList<>();
    private static final List<DeferredItem<? extends Item>> TAB = new ArrayList<>();

    private Boards() {}

    public static void add(BoardSpec spec, MapColor colour) {
        AtomicReference<DeferredHolder<BlockEntityType<?>, BlockEntityType<RulesBlockEntity>>> type = new AtomicReference<>();
        DeferredBlock<BoardBlock> block = BLOCKS.registerBlock(spec.id(), p -> new BoardBlock(p, spec, () -> type.get().get()),
            BlockBehaviour.Properties.of().mapColor(colour).strength(2.0F, 6.0F).sound(SoundType.METAL).noOcclusion());
        TAB.add(ITEMS.registerItem(spec.id(), p -> new LogisticallyLinkedBlockItem(block.get(), p)));
        type.set(TYPES.register(spec.id(), () -> BlockEntityType.Builder.<RulesBlockEntity>of(
            (pos, state) -> spec.orders() ? new OrderBoardBlockEntity(type.get().get(), pos, state)
                : new AlarmBoardBlockEntity(type.get().get(), pos, state), block.get()).build(null)));
        ALL.add(block);
    }

    public static void register(IEventBus modEventBus) {
        GeneratedBoards.init();
        BLOCKS.register(modEventBus);
        ITEMS.register(modEventBus);
        TYPES.register(modEventBus);
        modEventBus.addListener(ScreenPackets::register);
    }

    public static void commonSetup() {
        for (DeferredBlock<BoardBlock> block : ALL)
            DisplaySource.BY_BLOCK.add(block.get(), block.get().spec.orders() ? ControlCentre.ORDER_SCHEDULER_SOURCE.get()
                : ControlCentre.STOCK_ALARM_SOURCE.get());
    }

    public static List<DeferredItem<? extends Item>> tabItems() {
        return TAB;
    }
}
