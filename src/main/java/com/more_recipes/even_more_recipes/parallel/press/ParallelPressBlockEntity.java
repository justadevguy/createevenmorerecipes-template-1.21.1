package com.more_recipes.even_more_recipes.parallel.press;

import java.util.List;
import java.util.Optional;

import com.more_recipes.even_more_recipes.compressed_kinetics.BasinBatches;
import com.more_recipes.even_more_recipes.compressed_kinetics.CompressedMachine;
import com.more_recipes.even_more_recipes.compressed_kinetics.press.CompressedPressBlockEntity;
import com.more_recipes.even_more_recipes.parallel.LaneBasins;
import com.more_recipes.even_more_recipes.parallel.ParallelRow;
import com.more_recipes.even_more_recipes.parallel.ParallelTier;
import com.more_recipes.even_more_recipes.parallel.routing.BasinPacking;
import com.more_recipes.even_more_recipes.parallel.routing.LaneRoute;
import com.more_recipes.even_more_recipes.parallel.routing.LaneRoutes;
import com.more_recipes.even_more_recipes.parallel.routing.PackageProcessing;
import com.more_recipes.even_more_recipes.parallel.routing.RoutedMachine;
import com.simibubi.create.content.kinetics.press.MechanicalPressBlockEntity;
import com.simibubi.create.content.processing.basin.BasinBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.recipe.RecipeApplier;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

/**
 * Create's press acting on three lanes per stroke: belts and depots under the side lanes reach it through the side
 * parts, items on the ground under any lane are pressed by {@link ParallelPressingBehaviour}, and three basins each
 * compact their own recipe ({@link LaneBasins}).
 * <p>
 * The Compressed Parallel Press is this class under its own type: it runs at the Compressed Press's speed, presses
 * whole stacks on every lane, and compacts up to {@value BasinBatches#BATCHES} batches per basin per stroke.
 */
public class ParallelPressBlockEntity extends MechanicalPressBlockEntity implements CompressedMachine, RoutedMachine {

    private LaneBasins lanes;
    private final ParallelTier tier;
    private LaneRoutes routes;
    private BasinPacking packing;

    public ParallelPressBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, ParallelTier tier) {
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

    /** PressingBehaviour turns this into the head's speed (it also sets the sound pitch). */
    @Override
    public float getKineticSpeed() {
        return tier.compressed() ? super.getKineticSpeed() * CompressedPressBlockEntity.SPEED_MULTIPLIER : super.getKineticSpeed();
    }

    @Override
    public boolean canProcessInBulk() {
        return tier.compressed() || super.canProcessInBulk();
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
    public void tick() {
        super.tick();
        // A lane packs its compacting results once it has nothing left to press.
        if (level != null && !level.isClientSide)
            packing().tick(lanes(), lane -> !pressingBehaviour.running || lanes().recipe(lane) == null);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        super.addBehaviours(behaviours);
        behaviours.remove(pressingBehaviour);
        pressingBehaviour = new ParallelPressingBehaviour(this);
        behaviours.add(pressingBehaviour);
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
        currentRecipe = lanes().representative();
        startProcessingBasin();
        sendData();
        return true;
    }

    @Override
    protected void applyBasinRecipe() {
        lanes().applyAll(tier.compressed() ? BasinBatches.BATCHES : 1);
    }

    @Override
    public void onPressingCompleted() {
        if (pressingBehaviour.onBasin() && lanes().refresh(this::getMatchingRecipes)) {
            currentRecipe = lanes().representative();
            startProcessingBasin();
        } else
            basinChecker.scheduleUpdate();
    }

    // Routing (Routed and Compressed Parallel tiers): one route per lane, in LaneBasins order.

    /** Pressing one stack out of a package (the whole stack, like a bulk press). */
    public PackageProcessing.Processor packageProcessor() {
        return new PackageProcessing.Processor() {
            @Override
            public boolean canProcess(ItemStack stack) {
                return getRecipe(stack).isPresent();
            }

            @Override
            public PackageProcessing.Processed process(ItemStack stack) {
                return getRecipe(stack)
                    .map(recipe -> PackageProcessing.Processed.all(RecipeApplier.applyRecipeOn(level, stack, recipe.value(), true)))
                    .orElseGet(() -> new PackageProcessing.Processed(List.of(), stack));
            }
        };
    }

    /** Whether the lane over {@code below} (a belt segment or depot) opens and presses this package. */
    public boolean acceptsPackage(ItemStack stack, BlockPos below) {
        if (!isRouted())
            return false;
        int lane = ParallelRow.laneIndexBelow(getBlockState(), worldPosition, below);
        return lane >= 0 && PackageProcessing.accepts(stack, route(lane), worldPosition, packageProcessor());
    }

    /** One stroke on an accepted package on the lane over {@code below}; returns what replaces it. */
    public List<ItemStack> pressPackage(ItemStack stack, BlockPos below) {
        int lane = ParallelRow.laneIndexBelow(getBlockState(), worldPosition, below);
        return PackageProcessing.stroke(stack, route(lane), worldPosition, packageProcessor(), tier.compressed());
    }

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

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(compound, registries, clientPacket);
        routes().read(compound);
        if (!clientPacket)
            packing().read(compound, registries);
    }
}
