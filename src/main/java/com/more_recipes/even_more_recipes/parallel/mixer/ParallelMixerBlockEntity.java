package com.more_recipes.even_more_recipes.parallel.mixer;

import java.util.Optional;

import com.more_recipes.even_more_recipes.compressed_kinetics.BasinBatches;
import com.more_recipes.even_more_recipes.compressed_kinetics.CompressedMachine;
import com.more_recipes.even_more_recipes.compressed_kinetics.mixer.CompressedMixerBlockEntity;
import com.more_recipes.even_more_recipes.parallel.LaneBasins;
import com.more_recipes.even_more_recipes.parallel.ParallelTier;
import com.more_recipes.even_more_recipes.parallel.routing.BasinPacking;
import com.more_recipes.even_more_recipes.parallel.routing.LaneRoute;
import com.more_recipes.even_more_recipes.parallel.routing.LaneRoutes;
import com.more_recipes.even_more_recipes.parallel.routing.RoutedMachine;
import com.simibubi.create.content.kinetics.mixer.MechanicalMixerBlockEntity;
import com.simibubi.create.content.processing.basin.BasinBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

/**
 * Create's mixer over three basins ({@link LaneBasins}): each basin runs its own recipe with its own heat, and all
 * three mix in one shared stroke. The stroke lasts as long as the slowest lane's recipe; the whisks stay down while
 * any lane still has something to mix.
 * <p>
 * The Compressed Parallel Mixer is this class under its own type: it mixes at the Compressed Mixer's speed and applies
 * up to {@value BasinBatches#BATCHES} batches per basin per mix.
 */
public class ParallelMixerBlockEntity extends MechanicalMixerBlockEntity implements CompressedMachine, RoutedMachine {

    private LaneBasins lanes;
    /** Lane whose basin {@link #spillParticle} is drawing over (-1, 0 or +1 along the row). */
    private int particleLane;
    private final ParallelTier tier;
    private LaneRoutes routes;
    private BasinPacking packing;

    public ParallelMixerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, ParallelTier tier) {
        super(type, pos, state);
        this.tier = tier;
    }

    @Override
    public boolean isCompressed() {
        return tier.compressed();
    }

    public ParallelTier tier() {
        return tier;
    }

    @Override
    public void tick() {
        super.tick();
        // As in CompressedMixerBlockEntity: count processingTicks down faster while the whisks are down, leaving at
        // least 1 so Create's own tick still does the mixing.
        if (tier.compressed() && running && runningTicks == 20 && processingTicks > 1)
            processingTicks = Math.max(1, processingTicks - (CompressedMixerBlockEntity.SPEED_MULTIPLIER - 1));
        // A lane packs its results once it has nothing left to mix.
        if (level != null && !level.isClientSide)
            packing().tick(lanes(), lane -> !running || lanes().recipe(lane) == null);
    }

    /** Created lazily: Create calls into this before subclass fields are initialised. */
    private LaneBasins lanes() {
        if (lanes == null)
            lanes = new LaneBasins(this, packing());
        return lanes;
    }

    /** Created lazily, like {@link #lanes()}. */
    private BasinPacking packing() {
        if (packing == null)
            packing = new BasinPacking(this);
        return packing;
    }

    @Override
    protected AABB createRenderBoundingBox() {
        return super.createRenderBoundingBox().inflate(1, 0, 1);
    }

    @Override
    protected Optional<BasinBlockEntity> getBasin() {
        return lanes().activeBasin();
    }

    @Override
    protected boolean updateBasin() {
        if (!isSpeedRequirementFulfilled() || getSpeed() == 0 || isRunning() || level == null || level.isClientSide)
            return true;
        if (!lanes().refresh(this::getMatchingRecipes))
            return true;
        currentRecipe = lanes().slowest();
        startProcessingBasin();
        sendData();
        return true;
    }

    @Override
    protected void applyBasinRecipe() {
        lanes().applyAll(tier.compressed() ? BasinBatches.BATCHES : 1);
        if (lanes().refresh(this::getMatchingRecipes)) {
            currentRecipe = lanes().slowest();
            continueWithPreviousRecipe();
            sendData();
        }
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(compound, registries, clientPacket);
        routes().read(compound);
        if (!clientPacket)
            packing().read(compound, registries);
        if (clientPacket && hasLevel())
            for (int lane = 0; lane < LaneBasins.LANES; lane++)
                lanes().basin(lane).ifPresent(basin -> basin.setAreFluidsMoving(running && runningTicks <= 20));
    }

    @Override
    public void renderParticles() {
        for (int lane = 0; lane < LaneBasins.LANES; lane++) {
            lanes().active = lane;
            particleLane = lane - LaneBasins.MIDDLE;
            super.renderParticles();
        }
        lanes().active = LaneBasins.MIDDLE;
        particleLane = 0;
    }

    @Override
    protected void spillParticle(ParticleOptions data) {
        if (particleLane == 0 || level == null) {
            super.spillParticle(data);
            return;
        }
        // Create spills around worldPosition; shift the particle over to the lane's basin.
        BlockPos lanePos = lanes().basin(particleLane + LaneBasins.MIDDLE).map(b -> b.getBlockPos().above(2)).orElse(worldPosition);
        double dx = lanePos.getX() - worldPosition.getX(), dz = lanePos.getZ() - worldPosition.getZ();
        float angle = level.random.nextFloat() * 360;
        double r = .25, a = Math.toRadians(angle);
        level.addParticle(data, worldPosition.getX() + .5 + dx + Math.sin(a) * r, worldPosition.getY() + .5 - 1.75,
            worldPosition.getZ() + .5 + dz + Math.cos(a) * r, 0, .25, 0);
    }

    // Routing (Routed and Compressed Parallel tiers): one route per lane, in LaneBasins order.

    /** Created lazily: Create calls into this before subclass fields are initialised. */
    public LaneRoutes routes() {
        if (routes == null)
            routes = new LaneRoutes(LaneBasins.LANES);
        return routes;
    }

    @Override
    public boolean isRouted() {
        return tier.routed();
    }

    @Override
    public int routeCount() {
        return LaneBasins.LANES;
    }

    @Override
    public LaneRoute route(int index) {
        return routes().get(index);
    }

    @Override
    public void setRoute(int index, LaneRoute route) {
        routes().set(index, route);
        notifyUpdate();
    }

    @Override
    protected void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(compound, registries, clientPacket);
        routes().write(compound);
        if (!clientPacket)
            packing().write(compound, registries);
    }
}
