package com.more_recipes.even_more_recipes.steelvariants;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;

import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.WeatheringCopper.WeatherState;
import net.minecraft.world.level.block.WeatheringCopperFullBlock;
import net.minecraft.world.level.block.WeatheringCopperSlabBlock;
import net.minecraft.world.level.block.WeatheringCopperStairBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.items.wrapper.InvWrapper;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;

/**
 * Weathering Steel (chat 5): patina sheeting that ages like copper (stages, waxing and scraping come from NeoForge's
 * {@code oxidizables} / {@code waxables} data maps), bridge girders and trusses, a belt canopy, the Rail Freight Buffer and
 * garden pieces. Assets and data come from {@code tools/steelvariants/gen_weathering.py}.
 */
public final class WeatheringSteel {

    /** Id prefixes of the patina stages, in the order of {@link WeatherState}. */
    private static final String[] STAGES = {"", "exposed_", "weathered_", "oxidized_"};

    private static final List<DeferredBlock<? extends Block>> BLOCKS = new ArrayList<>();

    static {
        for (boolean waxed : new boolean[] {false, true}) {
            for (WeatherState stage : WeatherState.values()) {
                String id = (waxed ? "waxed_" : "") + STAGES[stage.ordinal()] + "weathering_steel_sheeting";
                if (waxed) {
                    DeferredBlock<Block> full = block(id, Block::new);
                    block(id + "_slab", SlabBlock::new);
                    block(id + "_stairs", p -> new StairBlock(full.get().defaultBlockState(), p));
                } else {
                    DeferredBlock<WeatheringCopperFullBlock> full = block(id, p -> new WeatheringCopperFullBlock(stage, p));
                    block(id + "_slab", p -> new WeatheringCopperSlabBlock(stage, p));
                    block(id + "_stairs", p -> new WeatheringCopperStairBlock(stage, full.get().defaultBlockState(), p));
                }
            }
        }
        block("weathering_steel_girder", p -> new ElectricalDecorBlock(p.noOcclusion(), axis -> switch (axis) {
            case X -> Block.box(0, 2, 4, 16, 14, 12);
            case Z -> Block.box(4, 2, 0, 12, 14, 16);
            default -> Block.box(4, 0, 2, 12, 16, 14);
        }));
        block("weathering_steel_truss", p -> new Block(p.noOcclusion()));
        block("weathering_belt_canopy", p -> new KitchenBlock(p.noOcclusion(), KitchenBlock.Kind.COVER));
        sculpture("weathering_steel_monolith", Block.box(3, 0, 3, 13, 16, 13));
        sculpture("weathering_steel_ring", Block.box(1, 0, 5, 15, 16, 11));
        block("weathering_steel_planter", p -> new PlanterBlock(p.noOcclusion(), Block.box(2, 0, 2, 14, 16, 14)));
        block("weathering_steel_trough_planter", p -> new PlanterBlock(p.noOcclusion(), Shapes.block()));
    }

    public static final DeferredBlock<FreightBufferBlock> FREIGHT_BUFFER = block("rail_freight_buffer",
        p -> new FreightBufferBlock(p.noOcclusion()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FreightBufferBlockEntity>> FREIGHT_BUFFER_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("rail_freight_buffer",
            () -> BlockEntityType.Builder.of(FreightBufferBlockEntity::new, FREIGHT_BUFFER.get()).build(null));

    private WeatheringSteel() {}

    private static <B extends Block> DeferredBlock<B> block(String id, Function<BlockBehaviour.Properties, B> factory) {
        DeferredBlock<B> block = CreateEvenMoreRecipes.BLOCKS.registerBlock(id, factory,
            BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).mapColor(MapColor.TERRACOTTA_ORANGE).strength(4.0f, 8.0f));
        CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(block);
        BLOCKS.add(block);
        return block;
    }

    /** A sculpture: {@code shape} is its outline facing north / south; along the x axis it is turned a quarter. */
    private static void sculpture(String id, VoxelShape shape) {
        var box = shape.bounds();
        VoxelShape turned = Shapes.box(box.minZ, box.minY, box.minX, box.maxZ, box.maxY, box.maxX);
        block(id, p -> new ElectricalDecorBlock(p.noOcclusion(), (Direction.Axis axis) -> axis == Direction.Axis.X ? turned : shape));
    }

    /** Loading the class registers everything above. */
    public static void init() {}

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, FREIGHT_BUFFER_BE.get(), (be, side) -> new InvWrapper(be));
    }

    public static List<ItemStack> tabItems() {
        return BLOCKS.stream().map(b -> new ItemStack(b.get())).toList();
    }
}
