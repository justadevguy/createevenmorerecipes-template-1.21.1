package com.more_recipes.even_more_recipes.workshop.machine;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import java.util.function.Supplier;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.compressed_kinetics.CompressedMachine;
import com.more_recipes.even_more_recipes.compressed_kinetics.CompressionTier;
import com.simibubi.create.api.registry.CreateRegistries;
import com.simibubi.create.api.stress.BlockStressValues;
import com.simibubi.create.content.kinetics.mechanicalArm.AllArmInteractionPointTypes;
import com.simibubi.create.content.kinetics.mechanicalArm.ArmInteractionPointType;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Registration helpers shared by the Workshop machines: one call registers a block, its item and its block entity
 * type ({@link #register}), one call gives it a stress impact ({@link #stress}), one call makes it a Mechanical Arm
 * point ({@link #armPoint}). Everything lands on the mod's shared registers (and our own arm point register, bound in
 * {@code Workshop.register}), so call these from static fields of a sub-holder that {@code Workshop.init()} loads.
 */
public final class WorkshopMachines {

    private static final DeferredRegister<ArmInteractionPointType> ARM_POINTS =
        DeferredRegister.create(CreateRegistries.ARM_INTERACTION_POINT_TYPE, CreateEvenMoreRecipes.MODID);

    private WorkshopMachines() {}

    /** A registered machine: block, block item and block entity type, all under one id. */
    public record Machine<B extends Block, BE extends BlockEntity>(DeferredBlock<B> block, DeferredItem<BlockItem> item,
                                                                    DeferredHolder<BlockEntityType<?>, BlockEntityType<BE>> type) {
        public ItemStack stack() {
            return item.toStack();
        }
    }

    /** Builds a block entity of a given type (the type is passed in so one class serves both tiers). */
    @FunctionalInterface
    public interface BlockEntityFactory<BE extends BlockEntity> {
        BE create(BlockEntityType<BE> type, BlockPos pos, BlockState state);
    }

    /**
     * Registers a block, its item and its block entity type, all named {@code id}. Example:
     * <pre>{@code
     * public static final Machine<OilPressBlock, OilPressBlockEntity> PRESS = WorkshopMachines.register("seed_oil_press",
     *     props -> new OilPressBlock(props, false), (type, pos, state) -> new OilPressBlockEntity(type, pos, state, false),
     *     WorkshopMachines.properties(MapColor.COLOR_ORANGE));
     * }</pre>
     */
    public static <B extends Block, BE extends BlockEntity> Machine<B, BE> register(String id,
            Function<BlockBehaviour.Properties, B> block, BlockEntityFactory<BE> blockEntity, BlockBehaviour.Properties properties) {
        DeferredBlock<B> blockHolder = CreateEvenMoreRecipes.BLOCKS.registerBlock(id, block, properties);
        DeferredItem<BlockItem> item = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(blockHolder);
        @SuppressWarnings("unchecked")
        DeferredHolder<BlockEntityType<?>, BlockEntityType<BE>>[] type = new DeferredHolder[1];
        type[0] = CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register(id, () -> BlockEntityType.Builder.of(
            (pos, state) -> blockEntity.create(type[0].get(), pos, state), blockHolder.get()).build(null));
        return new Machine<>(blockHolder, item, type[0]);
    }

    // Supercompressed blocks (registered by registerSuper): the marker the block entity reads for its tier, and the block
    // entity type the block's getBlockEntityType() must answer (its Compressed class would answer the Compressed type).
    private static final Map<Block, Supplier<BlockEntityType<?>>> SUPER = new ConcurrentHashMap<>();

    /**
     * Like {@link #register}, for a Supercompressed machine: pass the same block and block entity lambdas as the
     * Compressed machine (they build the Compressed class with its {@code compressed} flag or tier). The block entity
     * reads {@link #isSuper} and becomes Supercompressed, and the block's {@link #typeOf} answers this machine's type.
     */
    public static <B extends Block, BE extends BlockEntity> Machine<B, BE> registerSuper(String id,
            Function<BlockBehaviour.Properties, B> block, BlockEntityFactory<BE> blockEntity, BlockBehaviour.Properties properties) {
        @SuppressWarnings("unchecked")
        Machine<B, BE>[] machine = new Machine[1];
        machine[0] = register(id, props -> {
            B created = block.apply(props);
            SUPER.put(created, () -> machine[0].type().get());
            return created;
        }, blockEntity, properties);
        return machine[0];
    }

    // Tier twins (registerTwin): the tier of each block, and its own block entity type. A twin is built from the PLAIN
    // machine's block and block entity lambdas; the block entity base reads the tier from the block and grows its layout.
    private static final Map<Block, CompressionTier> TWIN_TIER = new ConcurrentHashMap<>();
    private static final Map<Block, Supplier<BlockEntityType<?>>> TWIN_TYPE = new ConcurrentHashMap<>();

    /**
     * Registers {@code id} as the Calloy, Compressed or Supercompressed twin of a plain machine (frontier2/tiers). Pass the
     * plain machine's own block and block entity lambdas (with its {@code compressed} flag false): the block entity reads
     * {@link #twinTier} and becomes the twin ({@link MachineLayout#calloy()}, {@link MachineLayout#compressed()} or both
     * Compressed steps, and {@link CompressionTier#speedFactor()}), and the block's {@link #typeOf} answers this
     * machine's type. The plain block class must use {@code typeOf} in {@code getBlockEntityType()}.
     */
    public static <B extends Block, BE extends BlockEntity> Machine<B, BE> registerTwin(CompressionTier tier, String id,
            Function<BlockBehaviour.Properties, B> block, BlockEntityFactory<BE> blockEntity, BlockBehaviour.Properties properties) {
        @SuppressWarnings("unchecked")
        Machine<B, BE>[] machine = new Machine[1];
        machine[0] = register(id, props -> {
            B created = block.apply(props);
            TWIN_TIER.put(created, tier);
            TWIN_TYPE.put(created, () -> machine[0].type().get());
            return created;
        }, blockEntity, properties);
        return machine[0];
    }

    /** The tier a block was registered with by {@link #registerTwin} (NONE for any other block). */
    public static CompressionTier twinTier(Block block) {
        return TWIN_TIER.getOrDefault(block, CompressionTier.NONE);
    }

    /** The tier of a machine block entity built with the given Compressed flag at {@code state}'s block. */
    public static CompressionTier tierOf(boolean compressed, net.minecraft.world.level.block.state.BlockState state) {
        return !compressed ? twinTier(state.getBlock()) : isSuper(state.getBlock()) ? CompressionTier.SUPER : CompressionTier.COMPRESSED;
    }

    /** True for a block registered by {@link #registerSuper} (or as a Supercompressed twin). */
    public static boolean isSuper(Block block) {
        return SUPER.containsKey(block) || TWIN_TIER.get(block) == CompressionTier.SUPER;
    }

    /**
     * For a machine block's {@code getBlockEntityType()}: the type of a Supercompressed block, else {@code own} (what the
     * block would answer anyway).
     */
    @SuppressWarnings("unchecked")
    public static <T extends BlockEntityType<?>> T typeOf(Block block, T own) {
        Supplier<BlockEntityType<?>> type = SUPER.get(block);
        if (type == null)
            type = TWIN_TYPE.get(block);
        return type == null ? own : (T) type.get();
    }

    /** Usual machine block properties: metal, Centrifuge-like strength, {@code noOcclusion} (models with gaps). */
    public static BlockBehaviour.Properties properties(MapColor colour) {
        return BlockBehaviour.Properties.of().mapColor(colour).strength(3.5f, 6f).sound(SoundType.METAL).noOcclusion();
    }

    /** Supercompressed machine: the stress impact per RPM of the base machine times {@link CompressionTier#stressFactor()} (32). */
    public static void stressSuper(Supplier<? extends Block> block, double impactPerRpm) {
        double impact = impactPerRpm * CompressionTier.SUPER.stressFactor();
        BlockStressValues.IMPACTS.register(block.get(), () -> impact);
    }

    /** Stress of a twin registered by {@link #registerTwin}: the plain machine's impact per RPM times the tier's factor (2, 8, 32). */
    public static void stressTwin(Supplier<? extends Block> block, double impactPerRpm, CompressionTier tier) {
        double impact = impactPerRpm * tier.stressFactor();
        BlockStressValues.IMPACTS.register(block.get(), () -> impact);
    }

    /**
     * In {@code commonSetup}'s {@code enqueueWork}: the machine's stress impact per RPM, times
     * {@link CompressedMachine#STRESS_MULTIPLIER} (8) when {@code compressed}.
     */
    public static void stress(Supplier<? extends Block> block, double impactPerRpm, boolean compressed) {
        double impact = compressed ? impactPerRpm * CompressedMachine.STRESS_MULTIPLIER : impactPerRpm;
        BlockStressValues.IMPACTS.register(block.get(), () -> impact);
    }

    /**
     * Makes a block a Mechanical Arm point that works like Create's Millstone point: the arm inserts through the
     * block's item handler and takes from it. Create's own types match its blocks by name, hence a copy per block.
     * Call from a static initialiser (before registration); {@code id} must be unique (use the block id).
     */
    public static void armPoint(String id, Supplier<? extends Block> block) {
        ARM_POINTS.register(id, () -> new AllArmInteractionPointTypes.MillstoneType() {
            @Override
            public boolean canCreatePoint(Level level, BlockPos pos, BlockState state) {
                return state.is(block.get());
            }
        });
    }

    /** Called once from {@code Workshop.register}. */
    public static void register(IEventBus modEventBus) {
        ARM_POINTS.register(modEventBus);
    }
}
