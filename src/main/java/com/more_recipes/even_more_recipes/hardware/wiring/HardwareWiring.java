package com.more_recipes.even_more_recipes.hardware.wiring;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;

import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Wiring, signal, and spring-bumper blocks: Wire Posts, Spring-Return Switch, Ratchet Dial,
 * Spring Bumper, and Titanium Spring Launch Pad.
 */
public final class HardwareWiring {

    public static final DeferredRegister.DataComponents COMPONENTS =
        DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, CreateEvenMoreRecipes.MODID);

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<BlockPos>> WIRE_LINK_POS =
        COMPONENTS.registerComponentType("wire_link_pos", b -> b
            .persistent(BlockPos.CODEC)
            .networkSynchronized(BlockPos.STREAM_CODEC));

    private static final List<DeferredBlock<? extends Block>> BLOCKS = new ArrayList<>();

    public static final DeferredBlock<WirePostBlock> WIRE_POST = reg("wire_post", WirePostBlock::new, metal(3.5f));
    public static final DeferredBlock<WirePostBlock> RED_ALLOY_WIRE_POST =
        reg("red_alloy_wire_post", WirePostBlock::new, metal(4.0f));

    public static final DeferredBlock<SpringReturnSwitchBlock> SPRING_RETURN_SWITCH =
        reg("spring_return_switch", SpringReturnSwitchBlock::new, metal(3.0f));
    public static final DeferredBlock<RatchetDialBlock> RATCHET_DIAL =
        reg("ratchet_dial", RatchetDialBlock::new, metal(3.0f));

    public static final DeferredBlock<SpringBumperBlock> SPRING_BUMPER =
        reg("spring_bumper", p -> new SpringBumperBlock(p, 0.0), metal(4.0f));
    public static final DeferredBlock<SpringBumperBlock> SPRING_LAUNCH_PAD =
        reg("spring_launch_pad", p -> new SpringBumperBlock(p, 1.15), metal(5.5f));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<WirePostBlockEntity>> WIRE_POST_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("wire_post", () ->
            BlockEntityType.Builder.of(WirePostBlockEntity::new, WIRE_POST.get(), RED_ALLOY_WIRE_POST.get()).build(null));

    private HardwareWiring() {}

    private static BlockBehaviour.Properties metal(float strength) {
        return BlockBehaviour.Properties.of()
            .mapColor(MapColor.METAL)
            .strength(strength, strength + 2.0f)
            .sound(SoundType.METAL)
            .noOcclusion()
            .requiresCorrectToolForDrops();
    }

    private static <T extends Block> DeferredBlock<T> reg(String id,
            java.util.function.Function<BlockBehaviour.Properties, T> factory, BlockBehaviour.Properties props) {
        DeferredBlock<T> block = CreateEvenMoreRecipes.BLOCKS.registerBlock(id, factory, props);
        CreateEvenMoreRecipes.ITEMS.registerItem(id, p -> new BlockItem(block.get(), p));
        BLOCKS.add(block);
        return block;
    }

    public static void init() {}

    public static void register(IEventBus modEventBus) {
        COMPONENTS.register(modEventBus);
    }

    public static void commonSetup() {}

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {}

    public static List<ItemStack> tabItems() {
        List<ItemStack> list = new ArrayList<>(BLOCKS.size());
        for (DeferredBlock<? extends Block> b : BLOCKS) {
            list.add(new ItemStack(b.get()));
        }
        return list;
    }
}
