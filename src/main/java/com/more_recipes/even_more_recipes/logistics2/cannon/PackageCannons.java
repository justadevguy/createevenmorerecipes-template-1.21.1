package com.more_recipes.even_more_recipes.logistics2.cannon;

import static com.more_recipes.even_more_recipes.CreateEvenMoreRecipes.BLOCKS;
import static com.more_recipes.even_more_recipes.CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES;
import static com.more_recipes.even_more_recipes.CreateEvenMoreRecipes.ITEMS;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import com.more_recipes.even_more_recipes.logistics2.Logistics2;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines.Machine;
import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.api.stress.BlockStressValues;

import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * Logistics II chat 5: the Package Cannon, the Heavy Package Cannon (Network tier, fires Cargo Crates) and the Landing
 * Net. Notes: {@code guide/systems/logistics2.md}, section "Chat 5".
 */
public final class PackageCannons {

    public static final Map<CannonTier, Machine<PackageCannonBlock, PackageCannonBlockEntity>> CANNONS = new EnumMap<>(CannonTier.class);

    static {
        for (CannonTier tier : CannonTier.values())
            CANNONS.put(tier, WorkshopMachines.register(tier.id, props -> new PackageCannonBlock(props, tier),
                (type, pos, state) -> new PackageCannonBlockEntity(type, pos, state, tier),
                WorkshopMachines.properties(tier == CannonTier.HEAVY ? MapColor.COLOR_CYAN : MapColor.GOLD).requiresCorrectToolForDrops()));
    }

    public static final DeferredBlock<LandingNetBlock> NET = BLOCKS.registerBlock("landing_net", LandingNetBlock::new,
        BlockBehaviour.Properties.of().mapColor(MapColor.WOOL).sound(SoundType.WOOL).strength(1.5f, 3.0f).noOcclusion());
    public static final DeferredItem<BlockItem> NET_ITEM = ITEMS.registerSimpleBlockItem(NET);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<LandingNetBlockEntity>> NET_BE =
        BLOCK_ENTITY_TYPES.register("landing_net", () -> BlockEntityType.Builder.of(
            (pos, state) -> new LandingNetBlockEntity(PackageCannons.NET_BE.get(), pos, state), NET.get()).build(null));

    public static final DeferredHolder<DisplaySource, CannonDisplaySources.Fired> CANNON_SOURCE =
        Logistics2.DISPLAY_SOURCES.register("package_cannon", CannonDisplaySources.Fired::new);
    public static final DeferredHolder<DisplaySource, CannonDisplaySources.Caught> NET_SOURCE =
        Logistics2.DISPLAY_SOURCES.register("landing_net", CannonDisplaySources.Caught::new);

    private PackageCannons() {}

    /** Called from {@code Logistics2.register}: loads the class (registers the entries above) and the packet. */
    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(CannonPackets::register);
    }

    /** Inside commonSetup's enqueueWork: stress and Display Sources. */
    public static void commonSetup() {
        for (CannonTier tier : CannonTier.values()) {
            BlockStressValues.IMPACTS.register(CANNONS.get(tier).block().get(), () -> tier.stress);
            DisplaySource.BY_BLOCK.add(CANNONS.get(tier).block().get(), CANNON_SOURCE.get());
        }
        DisplaySource.BY_BLOCK.add(NET.get(), NET_SOURCE.get());
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        for (CannonTier tier : CannonTier.values())
            event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, CANNONS.get(tier).type().get(),
                (be, side) -> side == Direction.DOWN ? null : be.loader());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, NET_BE.get(), (be, side) -> be.handler());
    }

    public static List<DeferredItem<? extends Item>> tabItems() {
        List<DeferredItem<? extends Item>> items = new ArrayList<>();
        for (CannonTier tier : CannonTier.values())
            items.add(CANNONS.get(tier).item());
        items.add(NET_ITEM);
        return items;
    }

    /** An address for a tooltip: the text, or "(no address)" for a blank one. */
    static MutableComponent shown(String address) {
        return address.isBlank() ? Component.translatable("createevenmorerecipes.logistics2.tube.no_address")
            : Component.literal(address);
    }
}
