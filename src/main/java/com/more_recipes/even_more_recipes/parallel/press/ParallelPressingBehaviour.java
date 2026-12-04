package com.more_recipes.even_more_recipes.parallel.press;

import static com.simibubi.create.content.kinetics.belt.behaviour.BeltProcessingBehaviour.ProcessingResult.HOLD;
import static com.simibubi.create.content.kinetics.belt.behaviour.BeltProcessingBehaviour.ProcessingResult.PASS;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.parallel.ParallelRow;
import com.simibubi.create.Create;
import com.simibubi.create.content.kinetics.belt.BeltHelper;
import com.simibubi.create.content.kinetics.belt.behaviour.TransportedItemStackHandlerBehaviour;
import com.simibubi.create.content.kinetics.belt.behaviour.TransportedItemStackHandlerBehaviour.TransportedResult;
import com.simibubi.create.content.kinetics.belt.transport.TransportedItemStack;
import com.simibubi.create.content.kinetics.press.PressingBehaviour;
import com.simibubi.create.content.processing.basin.BasinBlock;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

/**
 * Create's {@link PressingBehaviour} over three lanes.
 * <ul>
 * <li>Belts and depots: the side parts hand them this behaviour. Its belt callbacks are Create's
 * ({@code BeltPressingCallbacks}, package-private) except that an item held while the press is idle starts a new
 * stroke instead of passing: side-lane items often arrive after a stroke has begun.</li>
 * <li>Ground items: the idle scan and the press itself cover the space under every lane, not just the middle.</li>
 * <li>Packages (Routed and Compressed Parallel tiers): a package on a belt or depot whose lane route accepts it is held
 * and pressed a stack per stroke ({@code PackageProcessing}), then sent on repacked.</li>
 * </ul>
 */
public class ParallelPressingBehaviour extends PressingBehaviour {

    private int laneScanCooldown = ENTITY_SCAN;

    public <T extends SmartBlockEntity & PressingBehaviourSpecifics> ParallelPressingBehaviour(T be) {
        super(be);
        whenItemEnters(this::onItemReceived);
        whileItemHeld(this::whenItemHeld);
    }

    private List<BlockPos> lanes() {
        BlockPos pos = getPos();
        Direction.Axis axis = ParallelRow.axisOf(blockEntity.getBlockState());
        List<BlockPos> lanes = new ArrayList<>(3);
        for (int lane : ParallelRow.LANES)
            lanes.add(axis == null ? pos : ParallelRow.lane(pos, axis, lane));
        return lanes;
    }

    private ProcessingResult onItemReceived(TransportedItemStack transported, TransportedItemStackHandlerBehaviour handler) {
        if (specifics.getKineticSpeed() == 0)
            return PASS;
        if (running)
            return HOLD;
        if (!specifics.tryProcessOnBelt(transported, null, true) && !routedPackage(transported, handler))
            return PASS;
        start(Mode.BELT);
        return HOLD;
    }

    /** Whether this is a package the lane's route has the press open (Routed and Compressed Parallel tiers). */
    private boolean routedPackage(TransportedItemStack transported, TransportedItemStackHandlerBehaviour handler) {
        return blockEntity instanceof ParallelPressBlockEntity press && press.acceptsPackage(transported.stack, handler.getPos());
    }

    private ProcessingResult whenItemHeld(TransportedItemStack transported, TransportedItemStackHandlerBehaviour handler) {
        if (specifics.getKineticSpeed() == 0)
            return PASS;
        if (!running)
            return onItemReceived(transported, handler);
        if (runningTicks != CYCLE / 2)
            return HOLD;

        particleItems.clear();
        ArrayList<ItemStack> results = new ArrayList<>();
        boolean bulk;
        if (routedPackage(transported, handler)) {
            // The package is replaced by itself with one more stack pressed, or by its repacked results.
            results.addAll(((ParallelPressBlockEntity) blockEntity).pressPackage(transported.stack, handler.getPos()));
            bulk = true;
        } else {
            if (!specifics.tryProcessOnBelt(transported, results, false))
                return PASS;
            bulk = specifics.canProcessInBulk() || transported.stack.getCount() == 1;
        }
        transported.clearFanProcessingData();
        List<TransportedItemStack> converted = results.stream().map(stack -> {
            TransportedItemStack copy = transported.copy();
            copy.stack = stack;
            copy.locked = true;
            copy.angle = BeltHelper.isItemUpright(stack) ? 180 : Create.RANDOM.nextInt(360);
            return copy;
        }).toList();

        if (bulk) {
            handler.handleProcessingOnItem(transported,
                converted.isEmpty() ? TransportedResult.removeItem() : TransportedResult.convertTo(converted));
        } else {
            TransportedItemStack left = transported.copy();
            left.stack.shrink(1);
            handler.handleProcessingOnItem(transported, converted.isEmpty()
                ? TransportedResult.convertTo(left)
                : TransportedResult.convertToAndLeaveHeld(converted, left));
        }
        blockEntity.sendData();
        return HOLD;
    }

    @Override
    public void tick() {
        Level level = getWorld();
        if (!running && level != null && !level.isClientSide && specifics.getKineticSpeed() != 0 && --laneScanCooldown <= 0) {
            laneScanCooldown = ENTITY_SCAN;
            for (BlockPos lane : lanes()) {
                if (BlockEntityBehaviour.get(level, lane.below(2), TransportedItemStackHandlerBehaviour.TYPE) != null
                    || BasinBlock.isBasin(level, lane.below(2)))
                    continue;
                if (groundItems(level, lane).stream().anyMatch(e -> specifics.tryProcessInWorld(e, true))) {
                    start(Mode.WORLD);
                    break;
                }
            }
        }
        super.tick();
    }

    private static List<ItemEntity> groundItems(Level level, BlockPos lane) {
        return level.getEntitiesOfClass(ItemEntity.class, new AABB(lane.below()).deflate(.125f),
            e -> e.isAlive() && e.onGround());
    }

    @Override
    protected void applyInWorld() {
        Level level = getWorld();
        particleItems.clear();
        if (level.isClientSide)
            return;
        boolean bulk = specifics.canProcessInBulk();
        for (BlockPos lane : lanes())
            for (ItemEntity item : level.getEntitiesOfClass(ItemEntity.class, new AABB(lane.below()),
                e -> e.isAlive() && e.onGround())) {
                if (specifics.tryProcessInWorld(item, false))
                    blockEntity.sendData();
                if (!bulk)
                    break;
            }
    }
}
