package com.more_recipes.even_more_recipes.tiered_fluids;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

import com.simibubi.create.AllBlocks;
import com.simibubi.create.AllDisplaySources;
import com.simibubi.create.AllMountedStorageTypes;
import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.api.behaviour.movement.MovementBehaviour;
import com.simibubi.create.api.contraption.storage.fluid.MountedFluidStorageType;
import com.simibubi.create.api.stress.BlockStressValues;
import com.simibubi.create.content.decoration.encasing.EncasingRegistry;
import com.simibubi.create.content.fluids.pipes.FluidPipeBlockEntity;
import com.simibubi.create.content.fluids.pipes.SmartFluidPipeBlockEntity;
import com.simibubi.create.content.fluids.pipes.StraightPipeBlockEntity;
import com.simibubi.create.content.fluids.pipes.valve.FluidValveBlockEntity;
import com.simibubi.create.content.fluids.pump.PumpBlockEntity;
import com.simibubi.create.content.fluids.tank.FluidTankItem;
import com.simibubi.create.content.fluids.tank.FluidTankMovementBehavior;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * All the blocks, items and block entity types of one FluidTier: tank, steam engine, pipe (plus its encased and
 * glass forms, which have no items), pump, smart pipe and valve. Ids are the tier's prefix plus Create's name,
 * e.g. iron_fluid_tank, compressed_mechanical_pump.
 */
public final class FluidSet {

    private static final Map<FluidTier, FluidSet> BY_TIER = new EnumMap<>(FluidTier.class);

    public final FluidTier tier;

    public final DeferredBlock<TieredFluidTankBlock> tank;
    public final DeferredItem<FluidTankItem> tankItem;
    public final DeferredHolder<BlockEntityType<?>, BlockEntityType<TieredFluidTankBlockEntity>> tankBe;

    // Null for tiers without a steam engine (PVC, see FluidTier.hasSteamEngine()).
    public final DeferredBlock<TieredSteamEngineBlock> engine;
    public final DeferredItem<BlockItem> engineItem;
    public final DeferredHolder<BlockEntityType<?>, BlockEntityType<TieredSteamEngineBlockEntity>> engineBe;

    public final DeferredBlock<TieredFluidPipeBlock> pipe;
    public final DeferredItem<BlockItem> pipeItem;
    public final DeferredHolder<BlockEntityType<?>, BlockEntityType<FluidPipeBlockEntity>> pipeBe;

    // Made in-world from the pipe (copper casing / wrench), so no items; they drop the pipe.
    public final DeferredBlock<TieredEncasedPipeBlock> encasedPipe;
    public final DeferredHolder<BlockEntityType<?>, BlockEntityType<FluidPipeBlockEntity>> encasedPipeBe;
    public final DeferredBlock<TieredGlassFluidPipeBlock> glassPipe;
    public final DeferredHolder<BlockEntityType<?>, BlockEntityType<StraightPipeBlockEntity>> glassPipeBe;

    public final DeferredBlock<TieredPumpBlock> pump;
    public final DeferredItem<BlockItem> pumpItem;
    public final DeferredHolder<BlockEntityType<?>, BlockEntityType<PumpBlockEntity>> pumpBe;

    public final DeferredBlock<TieredSmartFluidPipeBlock> smartPipe;
    public final DeferredItem<BlockItem> smartPipeItem;
    public final DeferredHolder<BlockEntityType<?>, BlockEntityType<SmartFluidPipeBlockEntity>> smartPipeBe;

    public final DeferredBlock<TieredFluidValveBlock> valve;
    public final DeferredItem<BlockItem> valveItem;
    public final DeferredHolder<BlockEntityType<?>, BlockEntityType<FluidValveBlockEntity>> valveBe;

    public FluidSet(FluidTier tier, DeferredRegister.Blocks blocks, DeferredRegister.Items items,
                    DeferredRegister<BlockEntityType<?>> blockEntities) {
        this.tier = tier;
        if (BY_TIER.put(tier, this) != null)
            throw new IllegalStateException("Fluid set registered twice: " + tier);
        // Create's own properties for these blocks, in the tier's material (bronze copies copper, steel iron).
        Supplier<BlockBehaviour.Properties> base = tier::baseProperties;

        tank = blocks.registerBlock(tier.id("fluid_tank"), p -> new TieredFluidTankBlock(p, tier),
            base.get().noOcclusion().isRedstoneConductor((state, level, pos) -> true));
        // FluidTankItem places a whole layer at once when you stack onto a wide tank.
        tankItem = items.registerItem(tier.id("fluid_tank"), p -> new FluidTankItem(tank.get(), p));
        tankBe = blockEntity(blockEntities, tier.id("fluid_tank"), TieredFluidTankBlockEntity::new, tank);

        if (tier.hasSteamEngine()) {
            engine = blocks.registerBlock(tier.id("steam_engine"), p -> new TieredSteamEngineBlock(p, tier), base.get());
            engineItem = items.registerSimpleBlockItem(engine);
            engineBe = blockEntity(blockEntities, tier.id("steam_engine"), TieredSteamEngineBlockEntity::new, engine);
        } else {
            engine = null;
            engineItem = null;
            engineBe = null;
        }

        // Pipes reuse Create's block entity classes; their own types keep them apart from Create's blocks.
        pipe = blocks.registerBlock(tier.id("fluid_pipe"), p -> new TieredFluidPipeBlock(p, tier), base.get().forceSolidOff());
        pipeItem = items.registerSimpleBlockItem(pipe);
        pipeBe = blockEntity(blockEntities, tier.id("fluid_pipe"), FluidPipeBlockEntity::new, pipe);

        encasedPipe = blocks.registerBlock(tier.id("encased_fluid_pipe"), p -> new TieredEncasedPipeBlock(p, tier),
            base.get().noOcclusion().mapColor(MapColor.TERRACOTTA_LIGHT_GRAY));
        encasedPipeBe = blockEntity(blockEntities, tier.id("encased_fluid_pipe"), FluidPipeBlockEntity::new, encasedPipe);

        glassPipe = blocks.registerBlock(tier.id("glass_fluid_pipe"), p -> new TieredGlassFluidPipeBlock(p, tier),
            base.get().noOcclusion());
        glassPipeBe = blockEntity(blockEntities, tier.id("glass_fluid_pipe"), StraightPipeBlockEntity::new, glassPipe);

        pump = blocks.registerBlock(tier.id("mechanical_pump"), p -> new TieredPumpBlock(p, tier),
            base.get().mapColor(MapColor.STONE));
        pumpItem = items.registerSimpleBlockItem(pump);
        pumpBe = blockEntity(blockEntities, tier.id("mechanical_pump"), PumpBlockEntity::new, pump);

        smartPipe = blocks.registerBlock(tier.id("smart_fluid_pipe"), p -> new TieredSmartFluidPipeBlock(p, tier),
            base.get().mapColor(MapColor.TERRACOTTA_YELLOW));
        smartPipeItem = items.registerSimpleBlockItem(smartPipe);
        smartPipeBe = blockEntity(blockEntities, tier.id("smart_fluid_pipe"), SmartFluidPipeBlockEntity::new, smartPipe);

        valve = blocks.registerBlock(tier.id("fluid_valve"), p -> new TieredFluidValveBlock(p, tier), base.get());
        valveItem = items.registerSimpleBlockItem(valve);
        valveBe = blockEntity(blockEntities, tier.id("fluid_valve"), FluidValveBlockEntity::new, valve);
    }

    public static FluidSet of(FluidTier tier) {
        return BY_TIER.get(tier);
    }

    public static Iterable<FluidSet> all() {
        return BY_TIER.values();
    }

    /** The tier whose tank has this block entity type. */
    public static FluidTier tierOfTank(BlockEntityType<?> type) {
        for (FluidSet set : BY_TIER.values())
            if (set.tankBe.get() == type)
                return set.tier;
        throw new IllegalArgumentException("Not a tiered fluid tank: " + type);
    }

    /** Items in creative-tab order. */
    public List<DeferredItem<?>> items() {
        return engineItem == null ? List.of(tankItem, pipeItem, pumpItem, smartPipeItem, valveItem)
            : List.of(tankItem, engineItem, pipeItem, pumpItem, smartPipeItem, valveItem);
    }

    /** This tier's steam engine block, or Create's own for a tier without one (PVC). */
    public Block engineBlock() {
        return engine != null ? engine.get() : AllBlocks.STEAM_ENGINE.get();
    }

    /**
     * Hooks the set into the Create systems its own blocks join through Registrate (which we don't use).
     * Runs in common setup's enqueueWork.
     */
    public void commonSetup() {
        // Keeps the fluid when the tank is moved on a contraption.
        MountedFluidStorageType.REGISTRY.register(tank.get(), AllMountedStorageTypes.FLUID_TANK.get());
        // Animates the fluid level on moving contraptions.
        MovementBehaviour.REGISTRY.register(tank.get(), new FluidTankMovementBehavior());
        // Display Links can show boiler status.
        DisplaySource.BY_BLOCK.add(tank.get(), AllDisplaySources.BOILER.get());

        // Engine output: the powered shaft multiplies this by the boiler's efficiency. Follows Create's steam
        // engine stress config times the tier's multiplier. Tooltip info: like Create's engine, up to 64 RPM.
        if (engine != null) {
            BlockStressValues.CAPACITIES.register(engine.get(),
                () -> BlockStressValues.getCapacity(AllBlocks.STEAM_ENGINE.get()) * tier.engineCapacityMultiplier());
            BlockStressValues.RPM.register(engine.get(), new BlockStressValues.GeneratedRpm(64, true));
        }

        // Copper casing on the pipe makes the encased version.
        EncasingRegistry.addVariant(pipe.get(), encasedPipe.get());

        // Pump stress follows Create's times the tier's multiplier; the valve's is the same as Create's.
        BlockStressValues.IMPACTS.register(pump.get(),
            () -> BlockStressValues.getImpact(AllBlocks.MECHANICAL_PUMP.get()) * tier.pumpStressMultiplier());
        BlockStressValues.IMPACTS.register(valve.get(),
            () -> BlockStressValues.getImpact(AllBlocks.FLUID_VALVE.get()));
    }

    public void registerCapabilities(RegisterCapabilitiesEvent event) {
        TieredFluidTankBlockEntity.registerCapabilities(event, tankBe.get());
    }

    @FunctionalInterface
    private interface BlockEntityFactory<T extends BlockEntity> {
        T create(BlockEntityType<?> type, BlockPos pos, BlockState state);
    }

    @SuppressWarnings("unchecked")
    private static <T extends BlockEntity> DeferredHolder<BlockEntityType<?>, BlockEntityType<T>> blockEntity(
            DeferredRegister<BlockEntityType<?>> register, String id, BlockEntityFactory<T> factory,
            Supplier<? extends Block> block) {
        return register.register(id, () -> {
            BlockEntityType<T>[] type = new BlockEntityType[1];
            type[0] = BlockEntityType.Builder.of((pos, state) -> factory.create(type[0], pos, state), block.get()).build(null);
            return type[0];
        });
    }
}
