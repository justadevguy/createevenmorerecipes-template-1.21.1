package com.more_recipes.even_more_recipes.workshop.trip_hammer;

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
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

/**
 * The Parallel, Routed and Compressed Parallel Trip Hammers: one Trip Hammer working three lanes (the anvils two
 * blocks under the master and under each side part). The stroke is shared: it starts when any lane has work and
 * strikes every lane whose item is waiting at mid-stroke; each lane has its own work target and strike count. Supply
 * slot, oil tank and head are shared, so a Grinding Wheel grinds on every lane (Books: each lane's anvil, then the
 * supply). The Compressed Parallel tier is {@link TripHammerBlockEntity#isCompressed() compressed}: whole stacks per
 * strike on every lane, 2x speed.
 * <p>
 * <b>Routed tiers</b> ({@link ParallelTier#routed()}): each lane has a {@link LaneRoute}. A package on a lane's anvil
 * that the route accepts is held and worked through {@link PackageProcessing}: once the strikes its next stack needs
 * have landed, that stack's whole job is done (a batchable forge on the whole stack, else repeated on the item until
 * the head has nothing left to do: every enchantment ground off, repaired while material lasts); Compressed Parallel
 * does every stack at once. Results go back into the package, which is repacked to the route's address when done.
 */
public class ParallelTripHammerBlockEntity extends TripHammerBlockEntity implements RoutedMachine {

    /** How many times one item's job is repeated inside a package before it is left as it is. */
    private static final int MAX_JOB_REPEATS = 16;

    private final ParallelTier tier;
    private LaneRoutes routes;

    public ParallelTripHammerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, ParallelTier tier) {
        super(type, pos, state, tier.compressed());
        this.tier = tier;
    }

    public ParallelTier tier() {
        return tier;
    }

    // ---- Lanes --------------------------------------------------------------------------------------------------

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

    // ---- Packages (Routed and Compressed Parallel) ----------------------------------------------------------------

    @Override
    protected @Nullable AnvilWork findWork(int lane, ItemStack onAnvil) {
        if (tier.routed() && PackageItem.isPackage(onAnvil)) {
            AnvilWork work = packageWork(lane, onAnvil);
            if (work != null)
                return work;
        }
        return super.findWork(lane, onAnvil);
    }

    /** The work on a package lane {@code lane}'s route opens, or null if it doesn't. */
    private @Nullable AnvilWork packageWork(int lane, ItemStack box) {
        LaneRoute route = route(lane);
        PackageProcessing.Processor processor = processor(lane);
        if (!PackageProcessing.accepts(box, route, worldPosition, processor))
            return null;
        // Strikes: the first stack's work (Compressed Parallel works every stack at once: the slowest one's).
        AnvilWork.Kind kind = null;
        int strikes = 1;
        for (ItemStack stack : PackageProcessing.contents(box)) {
            if (PackageItem.isPackage(stack))
                continue;
            AnvilWork work = findHeadWork(lane, stack);
            if (work == null)
                continue;
            if (kind == null) {
                kind = work.kind();
                strikes = Math.max(1, work.strikes());
                if (!tier.compressed())
                    break;
            } else
                strikes = Math.max(strikes, work.strikes());
        }
        return new PackageWork(lane, route, processor, kind == null ? AnvilWork.Kind.FORGE : kind, strikes);
    }

    /** A package on a lane: one completed work is one {@link PackageProcessing#stroke}. */
    private final class PackageWork implements AnvilWork {
        private final int lane;
        private final LaneRoute route;
        private final PackageProcessing.Processor processor;
        private final Kind kind;
        private final int strikes;

        PackageWork(int lane, LaneRoute route, PackageProcessing.Processor processor, Kind kind, int strikes) {
            this.lane = lane;
            this.route = route;
            this.processor = processor;
            this.kind = kind;
            this.strikes = strikes;
        }

        @Override
        public Kind kind() {
            return kind;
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
        public List<ItemStack> apply(TripHammerBlockEntity hammer, ItemStack taken, int runs) {
            return PackageProcessing.stroke(taken, route, worldPosition, processor, tier.compressed());
        }
    }

    /** The hammer's work on one stack out of a package on lane {@code lane}. */
    private PackageProcessing.Processor processor(int lane) {
        return new PackageProcessing.Processor() {
            @Override
            public boolean canProcess(ItemStack stack) {
                return findHeadWork(lane, stack) != null;
            }

            @Override
            public PackageProcessing.Processed process(ItemStack stack) {
                AnvilWork work = findHeadWork(lane, stack);
                if (work == null)
                    return new PackageProcessing.Processed(List.of(), stack);
                int per = Math.max(1, work.inputCount());
                if (work.batchable()) {
                    int runs = stack.getCount() / per;
                    if (runs <= 0)
                        return new PackageProcessing.Processed(List.of(), stack);
                    int take = runs * per;
                    List<ItemStack> results = applyWork(lane, work, stack.copyWithCount(take), runs);
                    return new PackageProcessing.Processed(results, stack.copyWithCount(stack.getCount() - take));
                }
                // One item's whole job: repeat while the head still has work for it.
                ItemStack item = stack.copyWithCount(per);
                ItemStack rest = stack.copyWithCount(Math.max(0, stack.getCount() - per));
                List<ItemStack> extra = new ArrayList<>();
                for (int i = 0; i < MAX_JOB_REPEATS && work != null && !item.isEmpty(); i++) {
                    List<ItemStack> out = applyWork(lane, work, item, 1);
                    item = out.isEmpty() ? ItemStack.EMPTY : out.get(0);
                    if (out.size() > 1)
                        extra.addAll(out.subList(1, out.size()));
                    work = item.isEmpty() ? null : findHeadWork(lane, item);
                }
                List<ItemStack> results = new ArrayList<>();
                if (!item.isEmpty())
                    results.add(item);
                results.addAll(extra);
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
