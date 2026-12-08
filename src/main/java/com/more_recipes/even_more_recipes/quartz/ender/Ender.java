package com.more_recipes.even_more_recipes.quartz.ender;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines.Machine;

import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Quartz Q9, Ender: the Ender Lens (Item Vacuum, +2 range), the Ender Amplifier (Kinetic Receiver, 1024 blocks), the
 * Ender Receptacle (output-only inventory that an Ender Tuning Crystal binds to) and the Ender Relay (item and fluid
 * link across any distance). Guide: {@code guide/systems/quartz.md}. Loading the class (from {@link #init()}) registers
 * the blocks and items; {@link #register} registers the data component.
 */
public final class Ender {

    private static final DeferredRegister.DataComponents COMPONENTS =
        DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, CreateEvenMoreRecipes.MODID);

    /** On an Ender Tuning Crystal stack: the receptacle it sends its machine's outputs to. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<EnderBinding>> BINDING =
        COMPONENTS.registerComponentType("ender_binding", b -> b
            .persistent(EnderBinding.CODEC)
            .networkSynchronized(EnderBinding.STREAM_CODEC));

    /** Fitted to an Item Vacuum by right-click. */
    public static final DeferredItem<Item> ENDER_LENS = CreateEvenMoreRecipes.ITEMS.registerSimpleItem(
        "ender_lens", new Item.Properties().stacksTo(16));
    /** Fitted to a Kinetic Receiver by right-click. */
    public static final DeferredItem<Item> ENDER_AMPLIFIER = CreateEvenMoreRecipes.ITEMS.registerSimpleItem(
        "ender_amplifier", new Item.Properties().stacksTo(16));

    public static final Machine<EnderReceptacleBlock, EnderReceptacleBlockEntity> RECEPTACLE =
        WorkshopMachines.register("ender_receptacle", EnderReceptacleBlock::new, EnderReceptacleBlockEntity::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_CYAN).strength(3.5f, 6f).sound(SoundType.METAL));

    public static final Machine<EnderRelayBlock, EnderRelayBlockEntity> RELAY =
        WorkshopMachines.register("ender_relay", EnderRelayBlock::new, EnderRelayBlockEntity::new,
            WorkshopMachines.properties(MapColor.COLOR_CYAN));

    private Ender() {}

    public static void init() {}

    public static void register(IEventBus modEventBus) {
        COMPONENTS.register(modEventBus);
    }

    /** In {@code commonSetup}'s {@code enqueueWork}: the Relay's 16 SU per RPM. */
    public static void commonSetup() {
        WorkshopMachines.stress(RELAY.block(), EnderRelayBlockEntity.STRESS_IMPACT, false);
    }

    /** The Receptacle's extract-only item handler, on every side. */
    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, RECEPTACLE.type().get(), (be, side) -> be.outputHandler());
    }

    /** Creative tab entries, hooked right after {@code Quartz.tabItems()}. */
    public static List<ItemStack> tabItems() {
        return List.of(ENDER_LENS.toStack(), ENDER_AMPLIFIER.toStack(), RECEPTACLE.stack(), RELAY.stack());
    }
}
