package com.more_recipes.even_more_recipes.fabrication.stamping;

import java.util.ArrayList;
import java.util.List;

import javax.annotation.Nullable;

import com.more_recipes.even_more_recipes.parallel.ParallelRow;
import com.more_recipes.even_more_recipes.parallel.ParallelTier;
import com.more_recipes.even_more_recipes.parallel.routing.LaneRoute;
import com.more_recipes.even_more_recipes.parallel.routing.LaneRoutes;
import com.more_recipes.even_more_recipes.parallel.routing.PackageProcessing;
import com.more_recipes.even_more_recipes.parallel.routing.RoutedMachine;
import com.simibubi.create.content.kinetics.belt.behaviour.TransportedItemStackHandlerBehaviour;
import com.simibubi.create.content.logistics.box.PackageItem;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

/**
 * The Parallel and Routed Stamping Presses: one Stamping Press working three lanes (the belts or Depots two blocks
 * under the master and under each side part). The stroke is shared: it starts when any lane has work and strikes every
 * lane whose item is waiting at mid-stroke; each lane has its own work target and strike count. Die, supply slot and
 * filter are shared, and the die wears 1 per lane run.
 * <p>
 * <b>Routed tier</b> ({@link ParallelTier#routed()}): each lane has a {@link LaneRoute}. A package on a lane's belt
 * that the route accepts is held and worked through {@link PackageProcessing}: once the strikes its next stack needs
 * have landed, that stack's whole job is done (every run the stack, the die and the supply allow), and the results go
 * back into the package, which is repacked to the route's address when done. Lanes without a route treat packages as
 * plain items.
 */
public class ParallelStampingPressBlockEntity extends StampingPressBlockEntity implements RoutedMachine {

    private final ParallelTier tier;
    private LaneRoutes routes;

    public ParallelStampingPressBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, ParallelTier tier) {
        super(type, pos, state);
        this.tier = tier;
    }

    public ParallelTier tier() {
        return tier;
    }

    // ---- Lanes ----------------------------------------------------------------------------------------------------

    @Override
    public int laneCount() {
        return ParallelRow.LANES.length;
    }

    @Override
    public BlockPos laneOffset(int lane) {
        Direction.Axis axis = ParallelRow.axisOf(getBlockState());
        return axis == null ? BlockPos.ZERO : BlockPos.ZERO.relative(axis, ParallelRow.LANES[lane]);
    }

    @Override
    protected int laneOf(TransportedItemStackHandlerBehaviour handler) {
        return ParallelRow.laneIndexBelow(getBlockState(), worldPosition, handler.getPos());
    }

    @Override
    protected AABB createRenderBoundingBox() {
        return super.createRenderBoundingBox().inflate(1, 0, 1);
    }

    // ---- Packages (Routed) ----------------------------------------------------------------------------------------

    @Override
    protected @Nullable StampingWork findWork(int lane, ItemStack onBelt) {
        if (tier.routed() && PackageItem.isPackage(onBelt)) {
            StampingWork work = packageWork(lane, onBelt);
            if (work != null)
                return work;
        }
        return super.findWork(lane, onBelt);
    }

    /** The work on a package lane {@code lane}'s route opens, or null if it doesn't. */
    private @Nullable StampingWork packageWork(int lane, ItemStack box) {
        LaneRoute route = route(lane);
        PackageProcessing.Processor processor = processor();
        if (!PackageProcessing.accepts(box, route, worldPosition, processor))
            return null;
        // Strikes: those of the first stack the die works.
        int strikes = 1;
        for (ItemStack stack : PackageProcessing.contents(box)) {
            if (PackageItem.isPackage(stack))
                continue;
            RecipeHolder<StampingRecipe> recipe = findRecipe(stack);
            if (recipe != null) {
                strikes = Math.max(1, recipe.value().strikes());
                break;
            }
        }
        return new PackageWork(route, processor, strikes);
    }

    /** A package on a lane: one completed work is one {@link PackageProcessing#stroke}. */
    private final class PackageWork implements StampingWork {
        private final LaneRoute route;
        private final PackageProcessing.Processor processor;
        private final int strikes;

        PackageWork(LaneRoute route, PackageProcessing.Processor processor, int strikes) {
            this.route = route;
            this.processor = processor;
            this.strikes = strikes;
        }

        @Override
        public int strikes() {
            return strikes;
        }

        @Override
        public int inputCount() {
            return 1;
        }

        @Override
        public List<ItemStack> apply(ItemStack taken) {
            return PackageProcessing.stroke(taken, route, worldPosition, processor, false);
        }
    }

    /** The press's work on one stack out of a package: every run the stack, the die and the supply allow. */
    private PackageProcessing.Processor processor() {
        return new PackageProcessing.Processor() {
            @Override
            public boolean canProcess(ItemStack stack) {
                return findRecipe(stack) != null;
            }

            @Override
            public PackageProcessing.Processed process(ItemStack stack) {
                ItemStack rest = stack.copy();
                List<ItemStack> results = new ArrayList<>();
                while (!rest.isEmpty()) {
                    RecipeHolder<StampingRecipe> holder = findRecipe(rest);
                    if (holder == null)
                        break;
                    StampingRecipe recipe = holder.value();
                    if (recipe.supply() != null && takeSupply(recipe.supplyCount()).getCount() < recipe.supplyCount())
                        break;
                    results.addAll(stamp(recipe));
                    wearDie(1); // a die that breaks here makes findRecipe say no
                    rest.shrink(Math.min(rest.getCount(), recipe.inputCount()));
                }
                return new PackageProcessing.Processed(results, rest);
            }
        };
    }

    // ---- Routes ---------------------------------------------------------------------------------------------------

    /** Created lazily: Create calls into this before subclass fields are initialised. */
    public LaneRoutes routes() {
        if (routes == null)
            routes = new LaneRoutes(ParallelRow.LANES.length);
        return routes;
    }

    @Override
    public boolean isRouted() {
        return tier.routed();
    }

    @Override
    public int routeCount() {
        return ParallelRow.LANES.length;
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
    public void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(compound, registries, clientPacket);
        routes().write(compound);
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(compound, registries, clientPacket);
        routes().read(compound);
    }
}
