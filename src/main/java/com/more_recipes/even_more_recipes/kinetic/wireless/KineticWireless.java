package com.more_recipes.even_more_recipes.kinetic.wireless;

import static com.more_recipes.even_more_recipes.CreateEvenMoreRecipes.BLOCKS;
import static com.more_recipes.even_more_recipes.CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES;
import static com.more_recipes.even_more_recipes.CreateEvenMoreRecipes.ITEMS;

import java.util.List;

import com.simibubi.create.api.stress.BlockStressValues;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * Kinetic tier, wireless rotation: the Kinetic Transmitter and Kinetic Receiver. A receiver on the same frequency (two
 * ghost items, like a Redstone Link) within {@value WirelessNetwork#RANGE} blocks turns at the transmitter's speed and
 * offers the transmitter network's spare capacity; whatever the far side uses shows up as load on the transmitter.
 * Loading this class adds both blocks to the shared registers.
 */
public final class KineticWireless {

    private static BlockBehaviour.Properties casing() {
        return BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).mapColor(MapColor.COLOR_GRAY).noOcclusion()
            .lightLevel(state -> state.getValue(KineticWirelessBlock.LINKED) ? 4 : 0);
    }

    public static final DeferredBlock<KineticWirelessBlock.Transmitter> TRANSMITTER = BLOCKS.registerBlock(
        "kinetic_transmitter", KineticWirelessBlock.Transmitter::new, casing());
    public static final DeferredItem<BlockItem> TRANSMITTER_ITEM = ITEMS.registerSimpleBlockItem(TRANSMITTER);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<KineticTransmitterBlockEntity>> TRANSMITTER_BE =
        BLOCK_ENTITY_TYPES.register("kinetic_transmitter",
            () -> BlockEntityType.Builder.of(
                (pos, state) -> new KineticTransmitterBlockEntity(KineticWireless.TRANSMITTER_BE.get(), pos, state),
                TRANSMITTER.get()).build(null));

    public static final DeferredBlock<KineticWirelessBlock.Receiver> RECEIVER = BLOCKS.registerBlock(
        "kinetic_receiver", KineticWirelessBlock.Receiver::new, casing());
    public static final DeferredItem<BlockItem> RECEIVER_ITEM = ITEMS.registerSimpleBlockItem(RECEIVER);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<KineticReceiverBlockEntity>> RECEIVER_BE =
        BLOCK_ENTITY_TYPES.register("kinetic_receiver",
            () -> BlockEntityType.Builder.of(
                (pos, state) -> new KineticReceiverBlockEntity(KineticWireless.RECEIVER_BE.get(), pos, state),
                RECEIVER.get()).build(null));

    private KineticWireless() {}

    /** Called from KineticTier.register: loading the class adds the entries to our registers. */
    public static void register() {}

    /** Called inside commonSetup's enqueueWork. Both values are dynamic (see the block entities); these are 0. */
    public static void commonSetup() {
        BlockStressValues.IMPACTS.register(TRANSMITTER.get(), () -> 0);
        BlockStressValues.IMPACTS.register(RECEIVER.get(), () -> 0);
    }

    public static List<DeferredItem<? extends Item>> tabItems() {
        return List.of(TRANSMITTER_ITEM, RECEIVER_ITEM);
    }
}
