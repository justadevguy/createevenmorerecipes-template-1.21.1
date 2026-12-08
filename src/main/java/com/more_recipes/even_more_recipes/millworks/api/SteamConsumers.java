package com.more_recipes.even_more_recipes.millworks.api;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Supplier;

import com.more_recipes.even_more_recipes.mixin.BoilerDataAccessor;
import com.simibubi.create.content.fluids.tank.BoilerData;
import com.simibubi.create.content.fluids.tank.FluidTankBlockEntity;
import com.simibubi.create.content.kinetics.steamEngine.SteamEngineBlock;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.FaceAttachedHorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Millworks steam consumers (Steam Hammer, Steam Turbine and their Compressed tiers): blocks that attach to a Create
 * boiler like a Steam Engine and take a share of it, or to a Millworks steam source (the Vertical Boiler).
 *
 * <p>A consumer block must be a {@link FaceAttachedHorizontalDirectionalBlock} (properties {@code FACE} and
 * {@code FACING}, placed against the tank like Create's Steam Engine): Create's {@code BoilerData.evaluate} finds an
 * engine's tank through {@code SteamEngineBlock.getFacing(state)}, which is
 * {@link FaceAttachedHorizontalDirectionalBlock#getConnectedDirection}. {@code BoilerDataMixin} counts every registered
 * consumer as an attached engine on any boiler, so consumers and Steam Engines split the boiler between them.
 */
public final class SteamConsumers {

    private SteamConsumers() {}

    /** Power a steam source gives one attached consumer, in boiler levels. */
    @FunctionalInterface
    public interface SteamSource {
        float powerFor(Level level, BlockPos sourcePos, BlockPos consumerPos);
    }

    private static final List<Supplier<? extends Block>> CONSUMERS = new CopyOnWriteArrayList<>();
    private static final Map<Supplier<? extends Block>, SteamSource> SOURCES = new ConcurrentHashMap<>();

    /** Call from a sub-holder's {@code commonSetup}. */
    public static void register(Supplier<? extends Block> consumer) {
        CONSUMERS.add(consumer);
    }

    /** A non-Create steam source (the Vertical Boiler). Call from a sub-holder's {@code commonSetup}. */
    public static void registerSource(Supplier<? extends Block> source, SteamSource power) {
        SOURCES.put(source, power);
    }

    public static boolean isConsumer(BlockState state) {
        for (Supplier<? extends Block> consumer : CONSUMERS)
            if (state.is(consumer.get()))
                return true;
        return false;
    }

    /** The position the consumer is attached to (the tank or source block behind it). */
    public static BlockPos sourcePos(BlockPos consumerPos, BlockState consumerState) {
        Direction facing = SteamEngineBlock.getFacing(consumerState);
        return consumerPos.relative(facing.getOpposite());
    }

    /**
     * The power this consumer gets, in boiler levels (0 to 18): for a Create boiler, the boiler's actual level (heat
     * limited by size and water, as Create's engines see it) shared equally by everything attached to it (Create
     * engines and consumers); 0 if the boiler is not active. For a registered source, whatever it gives.
     */
    public static float boilerPower(Level level, BlockPos consumerPos, BlockState consumerState) {
        if (level == null || !consumerState.hasProperty(FaceAttachedHorizontalDirectionalBlock.FACE))
            return 0;
        BlockPos source = sourcePos(consumerPos, consumerState);
        BlockState sourceState = level.getBlockState(source);
        for (Map.Entry<Supplier<? extends Block>, SteamSource> entry : SOURCES.entrySet())
            if (sourceState.is(entry.getKey().get()))
                return Math.max(0, entry.getValue().powerFor(level, source, consumerPos));

        BlockEntity be = level.getBlockEntity(source);
        if (!(be instanceof FluidTankBlockEntity tank))
            return 0;
        FluidTankBlockEntity controller = tank.getControllerBE();
        if (controller == null)
            return 0;
        BoilerData boiler = controller.boiler;
        if (boiler == null || !boiler.isActive() || boiler.attachedEngines <= 0)
            return 0;
        int actual = ((BoilerDataAccessor) boiler).createevenmorerecipes$getActualHeat(controller.getTotalTankSize());
        return Math.max(0, actual) / (float) boiler.attachedEngines;
    }
}
