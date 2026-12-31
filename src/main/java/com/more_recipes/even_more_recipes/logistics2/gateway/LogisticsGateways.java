package com.more_recipes.even_more_recipes.logistics2.gateway;

import static com.more_recipes.even_more_recipes.CreateEvenMoreRecipes.BLOCKS;
import static com.more_recipes.even_more_recipes.CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES;
import static com.more_recipes.even_more_recipes.CreateEvenMoreRecipes.ITEMS;

import com.more_recipes.even_more_recipes.logistics2.Logistics2;
import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.content.logistics.packagerLink.LogisticallyLinkedBlockItem;

import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * Logistics II chat 5: the Network Gateway (Network tier), which shares a whitelist of items between two Stock Link
 * networks through stand-in links ({@link GatewayLink}). Notes: {@code guide/systems/logistics2.md}, section "Chat 5".
 */
public final class LogisticsGateways {

    public static final DeferredBlock<NetworkGatewayBlock> GATEWAY = BLOCKS.registerBlock("network_gateway",
        NetworkGatewayBlock::new,
        BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_CYAN).sound(SoundType.NETHERITE_BLOCK).strength(3.0f, 6.0f)
            .requiresCorrectToolForDrops().lightLevel(state -> state.getValue(NetworkGatewayBlock.ACTIVE) ? 7 : 0));

    public static final DeferredItem<LogisticallyLinkedBlockItem> GATEWAY_ITEM = ITEMS.registerItem("network_gateway",
        props -> new LogisticallyLinkedBlockItem(GATEWAY.get(), props));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<NetworkGatewayBlockEntity>> GATEWAY_BE =
        BLOCK_ENTITY_TYPES.register("network_gateway", () -> BlockEntityType.Builder.of(
            (pos, state) -> new NetworkGatewayBlockEntity(LogisticsGateways.GATEWAY_BE.get(), pos, state), GATEWAY.get()).build(null));

    public static final DeferredHolder<DisplaySource, NetworkGatewayDisplaySource> GATEWAY_SOURCE =
        Logistics2.DISPLAY_SOURCES.register("network_gateway", NetworkGatewayDisplaySource::new);

    private LogisticsGateways() {}

    /** Loading the class adds the entries above to our registers. */
    public static void init() {}

    public static void commonSetup() {
        DisplaySource.BY_BLOCK.add(GATEWAY.get(), GATEWAY_SOURCE.get());
    }
}
