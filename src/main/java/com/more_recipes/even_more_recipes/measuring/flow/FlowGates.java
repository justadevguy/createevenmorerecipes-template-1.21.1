package com.more_recipes.even_more_recipes.measuring.flow;

import static com.more_recipes.even_more_recipes.CreateEvenMoreRecipes.BLOCKS;
import static com.more_recipes.even_more_recipes.CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES;
import static com.more_recipes.even_more_recipes.CreateEvenMoreRecipes.ITEMS;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;

/** Registration of the Fluid Totalizer and Batching Valve (Measuring Blocks, chat 3). */
public final class FlowGates {

    /** One flow gate: block, item and block entity type. */
    public record Gate(DeferredBlock<FlowGateBlock> block, DeferredItem<BlockItem> item,
                       DeferredHolder<BlockEntityType<?>, BlockEntityType<? extends FlowGateBlockEntity>> type) {}

    private static final List<Gate> ALL = new ArrayList<>();

    public static final Gate FLUID_TOTALIZER = gate("fluid_totalizer", FluidTotalizerBlockEntity::new);
    public static final Gate BATCHING_VALVE = gate("batching_valve", BatchingValveBlockEntity::new);

    private interface Factory {
        FlowGateBlockEntity create(BlockEntityType<?> type, BlockPos pos, BlockState state);
    }

    private static Gate gate(String name, Factory factory) {
        @SuppressWarnings("unchecked")
        DeferredHolder<BlockEntityType<?>, BlockEntityType<? extends FlowGateBlockEntity>>[] holder = new DeferredHolder[1];
        DeferredBlock<FlowGateBlock> block = BLOCKS.registerBlock(name, p -> new FlowGateBlock(p, () -> holder[0].get()),
            BlockBehaviour.Properties.ofFullCopy(Blocks.ANDESITE).mapColor(MapColor.PODZOL));
        DeferredItem<BlockItem> item = ITEMS.registerSimpleBlockItem(block);
        holder[0] = BLOCK_ENTITY_TYPES.register(name, () -> BlockEntityType.Builder
            .of((pos, state) -> factory.create(holder[0].get(), pos, state), block.get()).build(null));
        Gate gate = new Gate(block, item, holder[0]);
        ALL.add(gate);
        return gate;
    }

    public static List<Gate> all() {
        return ALL;
    }

    private FlowGates() {}

    public static void register(IEventBus modEventBus) {
        modEventBus.addListener(FlowGates::registerCapabilities);
    }

    private static void registerCapabilities(RegisterCapabilitiesEvent event) {
        for (Gate gate : ALL)
            event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, gate.type().get(), (be, side) -> be.handler(side));
    }
}
