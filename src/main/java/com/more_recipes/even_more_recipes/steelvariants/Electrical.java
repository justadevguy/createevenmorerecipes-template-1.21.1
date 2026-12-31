package com.more_recipes.even_more_recipes.steelvariants;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import java.util.List;
import java.util.function.Function;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;

/** The Electrical Steel blocks that are not Workshop benches: Belt Puller, Crane, Billet Heater, transformer and pylons. */
public final class Electrical {

    public static final DeferredBlock<BeltPullerBlock> BELT_PULLER = block("magnetic_belt_puller", BeltPullerBlock::new);
    public static final DeferredBlock<ElectromagnetCraneBlock> CRANE = block("electromagnet_crane", ElectromagnetCraneBlock::new);
    public static final DeferredBlock<BilletHeaterBlock> BILLET_HEATER = block("induction_billet_heater", BilletHeaterBlock::new);

    public static final DeferredBlock<ElectricalDecorBlock> TRANSFORMER = decor("transformer",
        axis -> Block.box(1, 0, 1, 15, 16, 15));
    public static final DeferredBlock<ElectricalDecorBlock> PYLON = decor("pylon_mast",
        axis -> Block.box(3, 0, 3, 13, 16, 13));
    public static final DeferredBlock<ElectricalDecorBlock> CROSSARM = decor("pylon_crossarm", axis -> axis == Direction.Axis.X
        ? Block.box(0, 5, 5, 16, 11, 11) : axis == Direction.Axis.Z ? Block.box(5, 5, 0, 11, 11, 16) : Block.box(5, 0, 5, 11, 16, 11));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<BeltPullerBlockEntity>> BELT_PULLER_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("magnetic_belt_puller", () -> BlockEntityType.Builder.of(
            (pos, state) -> new BeltPullerBlockEntity(Electrical.BELT_PULLER_BE.get(), pos, state), BELT_PULLER.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ElectromagnetCraneBlockEntity>> CRANE_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("electromagnet_crane", () -> BlockEntityType.Builder.of(
            (pos, state) -> new ElectromagnetCraneBlockEntity(Electrical.CRANE_BE.get(), pos, state), CRANE.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<BilletHeaterBlockEntity>> BILLET_HEATER_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("induction_billet_heater", () -> BlockEntityType.Builder.of(
            (pos, state) -> new BilletHeaterBlockEntity(Electrical.BILLET_HEATER_BE.get(), pos, state), BILLET_HEATER.get()).build(null));

    private static final List<DeferredBlock<? extends Block>> BLOCKS =
        List.of(BELT_PULLER, CRANE, BILLET_HEATER, TRANSFORMER, PYLON, CROSSARM);

    static {
        BLOCKS.forEach(CreateEvenMoreRecipes.ITEMS::registerSimpleBlockItem);
    }

    private Electrical() {}

    private static BlockBehaviour.Properties metal() {
        return BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).mapColor(MapColor.COLOR_LIGHT_BLUE).strength(4.0f, 6.0f)
            .noOcclusion();
    }

    private static <B extends Block> DeferredBlock<B> block(String id, Function<BlockBehaviour.Properties, B> factory) {
        return CreateEvenMoreRecipes.BLOCKS.registerBlock(id, factory, metal());
    }

    private static DeferredBlock<ElectricalDecorBlock> decor(String id, Function<Direction.Axis, VoxelShape> shape) {
        return block(id, p -> new ElectricalDecorBlock(p, shape));
    }

    /** Loading the class registers everything above. */
    public static void init() {}

    public static void commonSetup() {
        WorkshopMachines.stress(CRANE, ElectromagnetCraneBlockEntity.STRESS, false);
        WorkshopMachines.stress(BILLET_HEATER, BilletHeaterBlockEntity.STRESS, false);
    }

    public static List<ItemStack> tabItems() {
        return BLOCKS.stream().map(b -> new ItemStack(b.get())).toList();
    }
}
