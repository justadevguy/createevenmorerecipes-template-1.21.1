package com.more_recipes.even_more_recipes.parallel.arm;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.annotation.Nullable;

import com.more_recipes.even_more_recipes.compressed_kinetics.CompressedMachine;
import com.more_recipes.even_more_recipes.logistics_node.AddressFilter;
import com.more_recipes.even_more_recipes.mixin.ArmAngleTargetAccessor;
import com.more_recipes.even_more_recipes.mixin.ArmBlockEntityAccessor;
import com.more_recipes.even_more_recipes.parallel.ParallelTier;
import com.more_recipes.even_more_recipes.parallel.routing.LaneRoute;
import com.more_recipes.even_more_recipes.parallel.routing.RoutedMachine;
import com.simibubi.create.content.contraptions.StructureTransform;
import com.simibubi.create.content.kinetics.mechanicalArm.ArmAngleTarget;
import com.simibubi.create.content.kinetics.mechanicalArm.ArmBlockEntity;
import com.simibubi.create.content.kinetics.mechanicalArm.ArmInteractionPoint;
import com.simibubi.create.content.logistics.box.PackageItem;

import net.createmod.catnip.animation.LerpedFloat;
import net.createmod.catnip.math.AngleHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Create's Mechanical Arm with a second hand. Hand A is Create's own arm logic, untouched. {@link Hand} B is a copy of
 * its search / collect / deposit cycle over the same interaction points, working at the same time and steering clear
 * of whichever point hand A is heading for. Both hands share the arm's pivot, so B uses the same points (and their
 * cached angles).
 * <p>
 * The Compressed Dual Mechanical Arm is this class under its own type: both hands move
 * {@value CompressedMachine#SPEED_MULTIPLIER}x as fast (hand A through {@code ArmBlockEntityMixin}).
 * <p>
 * The Routed and Compressed versions sort packages: each output point can have an address filter (its route, edited
 * with a wrench). A filtered output only takes packages whose address it allows; an unfiltered one takes whatever no
 * filtered output wants. Hand A follows this through {@code ArmBlockEntityMixin}, which asks {@link #allowsOutput}.
 */
public class DualArmBlockEntity extends ArmBlockEntity implements CompressedMachine, RoutedMachine {

    /** Created lazily: Create calls into this before subclass fields are initialised. */
    private Hand handB;
    private final ParallelTier tier;
    /** Output filters by point position relative to the arm. Created lazily, like {@link #handB}. */
    private Map<BlockPos, AddressFilter> sorting;

    public DualArmBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, ParallelTier tier) {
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

    /** Movement speed of both hands compared to Create's arm at the same RPM. */
    public float speedMultiplier() {
        return tier.compressed() ? SPEED_MULTIPLIER : 1;
    }

    public Hand handB() {
        if (handB == null)
            handB = new Hand();
        return handB;
    }

    private ArmBlockEntityAccessor arm() {
        return (ArmBlockEntityAccessor) this;
    }

    @Override
    public void tick() {
        super.tick();
        handB().tick();
    }

    @Override
    public void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(compound, registries, clientPacket);
        compound.put("HandB", handB().write(registries));
        writeSorting(compound);
    }

    @Override
    public void writeSafe(CompoundTag tag, HolderLookup.Provider registries) {
        super.writeSafe(tag, registries);
        writeSorting(tag);
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(compound, registries, clientPacket);
        handB().read(compound.getCompound("HandB"), registries, clientPacket);
        sorting().clear();
        ListTag list = compound.getList("Sorting", Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            CompoundTag entry = list.getCompound(i);
            AddressFilter filter = AddressFilter.CODEC.parse(NbtOps.INSTANCE, entry.get("Filter")).result().orElse(AddressFilter.EMPTY);
            NbtUtils.readBlockPos(entry, "Pos").filter(p -> !filter.isEmpty()).ifPresent(p -> sorting().put(p, filter));
        }
    }

    private void writeSorting(CompoundTag compound) {
        if (sorting().isEmpty())
            return;
        ListTag list = new ListTag();
        sorting().forEach((pos, filter) -> AddressFilter.CODEC.encodeStart(NbtOps.INSTANCE, filter).result().ifPresent(tag -> {
            CompoundTag entry = new CompoundTag();
            entry.put("Pos", NbtUtils.writeBlockPos(pos));
            entry.put("Filter", tag);
            list.add(entry);
        }));
        compound.put("Sorting", list);
    }

    /** Moved or rotated by a contraption: the filters follow their points, as Create's point positions do. */
    @Override
    public void transform(BlockEntity be, StructureTransform transform) {
        if (!sorting().isEmpty()) {
            Map<BlockPos, AddressFilter> moved = new HashMap<>();
            sorting().forEach((pos, filter) -> moved.put(transform.applyWithoutOffset(pos), filter));
            sorting().clear();
            sorting().putAll(moved);
        }
        super.transform(be, transform);
    }

    // Sorting (Routed and Compressed tiers): one route per output point.

    private Map<BlockPos, AddressFilter> sorting() {
        if (sorting == null)
            sorting = new HashMap<>();
        return sorting;
    }

    private List<ArmInteractionPoint> outputs() {
        return arm().createevenmorerecipes$outputs();
    }

    @Nullable
    private AddressFilter filterFor(ArmInteractionPoint point) {
        return sorting().get(point.getPos().subtract(worldPosition));
    }

    /**
     * Whether either hand may put {@code stack} into output {@code point}: a filtered output takes the packages its
     * filter allows, an unfiltered one only what no valid filtered output would take.
     */
    public boolean allowsOutput(ArmInteractionPoint point, ItemStack stack) {
        if (!tier.routed() || sorting().isEmpty())
            return true;
        boolean isPackage = PackageItem.isPackage(stack);
        String address = isPackage ? PackageItem.getAddress(stack) : "";
        AddressFilter filter = filterFor(point);
        if (filter != null)
            return isPackage && filter.allows(address);
        if (!isPackage)
            return true;
        for (ArmInteractionPoint other : outputs()) {
            AddressFilter f = filterFor(other);
            if (f != null && other.isValid() && f.allows(address))
                return false;
        }
        return true;
    }

    @Override
    public boolean isRouted() {
        return tier.routed();
    }

    @Override
    public int routeCount() {
        return outputs().size();
    }

    @Override
    public LaneRoute route(int index) {
        if (index < 0 || index >= outputs().size())
            return LaneRoute.EMPTY;
        AddressFilter filter = filterFor(outputs().get(index));
        return filter == null ? LaneRoute.EMPTY : LaneRoute.of(filter, "");
    }

    @Override
    public void setRoute(int index, LaneRoute route) {
        if (index < 0 || index >= outputs().size())
            return;
        // Forget the filters of points that were removed.
        sorting().keySet().removeIf(pos -> outputs().stream().noneMatch(p -> p.getPos().subtract(worldPosition).equals(pos)));
        BlockPos key = outputs().get(index).getPos().subtract(worldPosition);
        if (route.filter().isEmpty())
            sorting().remove(key);
        else
            sorting().put(key, route.filter());
        notifyUpdate();
    }

    @Override
    public Component routeName(int index) {
        Component block = index < outputs().size()
            ? level.getBlockState(outputs().get(index).getPos()).getBlock().getName() : Component.empty();
        return Component.translatable("gui.createevenmorerecipes.routed.arm_output", index + 1, routeCount(), block);
    }

    @Override
    public boolean routesOutput() {
        return false;
    }

    @Override
    public void destroy() {
        super.destroy();
        if (!handB().held.isEmpty())
            Block.popResource(level, worldPosition, handB().held);
    }

    @Override
    public void clearContent() {
        super.clearContent();
        handB().held = ItemStack.EMPTY;
    }

    /** The second hand. Server: what it holds and where it goes. Client: its joint angles. */
    public class Hand {
        public Phase phase = Phase.SEARCH_INPUTS;
        public ItemStack held = ItemStack.EMPTY;
        private int index = -1;
        private float progress;
        private int lastInput = -1, lastOutput = -1;
        private int searchCooldown;

        // Client
        private ArmAngleTarget previousTarget = ArmAngleTargetAccessor.createevenmorerecipes$noTarget();
        private float previousBase;
        public final LerpedFloat base = LerpedFloat.angular(), lower = LerpedFloat.angular(),
            upper = LerpedFloat.angular(), head = LerpedFloat.angular();

        Hand() {
            ArmAngleTargetAccessor rest = (ArmAngleTargetAccessor) previousTarget;
            // Start turned away from hand A, so the two don't overlap at rest.
            previousBase = rest.createevenmorerecipes$base() + 180;
            base.startWithValue(previousBase);
            lower.startWithValue(rest.createevenmorerecipes$lower());
            upper.startWithValue(rest.createevenmorerecipes$upper());
            head.startWithValue(rest.createevenmorerecipes$head());
        }

        private List<ArmInteractionPoint> points(Phase phase) {
            return phase == Phase.MOVE_TO_INPUT ? arm().createevenmorerecipes$inputs() : arm().createevenmorerecipes$outputs();
        }

        @Nullable
        private ArmInteractionPoint target() {
            if (index < 0 || (phase != Phase.MOVE_TO_INPUT && phase != Phase.MOVE_TO_OUTPUT))
                return null;
            List<ArmInteractionPoint> points = points(phase);
            return index < points.size() ? points.get(index) : null;
        }

        /** The point hand A is heading for in this phase, or -1. */
        private int handATarget(Phase movePhase) {
            return arm().createevenmorerecipes$phase() == movePhase ? arm().createevenmorerecipes$chasedPointIndex() : -1;
        }

        void tick() {
            progress = Math.min(1, progress + Math.min(256, Math.abs(getSpeed())) * speedMultiplier() / 1024f);
            if (level.isClientSide)
                animate();
            if (progress < 1) {
                ArmInteractionPoint target = target();
                if (phase == Phase.MOVE_TO_INPUT && target != null)
                    target.keepAlive();
                return;
            }
            if (level.isClientSide)
                return;
            switch (phase) {
                case MOVE_TO_INPUT -> collect();
                case MOVE_TO_OUTPUT -> deposit();
                case SEARCH_INPUTS, DANCING -> {
                    if (!redstoneLocked)
                        searchInputs();
                }
                case SEARCH_OUTPUTS -> {
                    if (--searchCooldown <= 0) {
                        searchCooldown = 10;
                        searchOutputs();
                    }
                }
            }
        }

        private void searchInputs() {
            List<ArmInteractionPoint> inputs = arm().createevenmorerecipes$inputs();
            int n = inputs.size(), avoid = handATarget(Phase.MOVE_TO_INPUT);
            for (int k = 0; k < n; k++) {
                int i = (lastInput + 1 + k) % n;
                if (i == avoid && n > 1)
                    continue;
                ArmInteractionPoint point = inputs.get(i);
                if (!point.isValid())
                    continue;
                for (int slot = 0; slot < point.getSlotCount(DualArmBlockEntity.this); slot++)
                    if (getDistributableAmount(point, slot) > 0) {
                        select(Phase.MOVE_TO_INPUT, i);
                        return;
                    }
            }
        }

        private void searchOutputs() {
            List<ArmInteractionPoint> outputs = arm().createevenmorerecipes$outputs();
            int n = outputs.size(), avoid = handATarget(Phase.MOVE_TO_OUTPUT);
            for (int k = 0; k < n; k++) {
                int i = (lastOutput + 1 + k) % n;
                if (i == avoid && n > 1)
                    continue;
                ArmInteractionPoint point = outputs.get(i);
                if (!point.isValid() || !allowsOutput(point, held))
                    continue;
                if (ItemStack.matches(point.insert(DualArmBlockEntity.this, held.copy(), true), held))
                    continue;
                select(Phase.MOVE_TO_OUTPUT, i);
                return;
            }
        }

        private void select(Phase move, int i) {
            phase = move;
            index = i;
            progress = 0;
            if (move == Phase.MOVE_TO_INPUT)
                lastInput = i;
            else
                lastOutput = i;
            sync();
        }

        private void collect() {
            ArmInteractionPoint point = target();
            if (point != null && point.isValid())
                for (int slot = 0; slot < point.getSlotCount(DualArmBlockEntity.this); slot++) {
                    int amount = getDistributableAmount(point, slot);
                    if (amount == 0)
                        continue;
                    held = point.extract(DualArmBlockEntity.this, slot, amount, false);
                    level.playSound(null, worldPosition, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, .125f,
                        .5f + level.random.nextFloat() * .25f);
                    reset(Phase.SEARCH_OUTPUTS);
                    return;
                }
            reset(Phase.SEARCH_INPUTS);
        }

        private void deposit() {
            ArmInteractionPoint point = target();
            if (point != null && point.isValid() && allowsOutput(point, held))
                held = point.insert(DualArmBlockEntity.this, held.copy(), false);
            reset(held.isEmpty() ? Phase.SEARCH_INPUTS : Phase.SEARCH_OUTPUTS);
        }

        private void reset(Phase next) {
            phase = next;
            index = -1;
            progress = 0;
            searchCooldown = 0;
            sync();
        }

        private void sync() {
            sendData();
            setChanged();
        }

        /** Create's client half of {@code tickMovementProgress}, on this hand's angles. */
        private void animate() {
            ArmAngleTarget rest = ArmAngleTargetAccessor.createevenmorerecipes$noTarget();
            ArmInteractionPoint point = target();
            ArmAngleTarget target = point == null ? rest : point.getTargetAngles(worldPosition, isOnCeiling());
            ArmAngleTargetAccessor to = (ArmAngleTargetAccessor) target;
            base.setValue(AngleHelper.angleLerp(progress, previousBase, target == rest ? previousBase : to.createevenmorerecipes$base()));

            ArmAngleTarget from = previousTarget;
            if (progress < .5f)
                to = (ArmAngleTargetAccessor) rest;
            else
                from = rest;
            ArmAngleTargetAccessor f = (ArmAngleTargetAccessor) from;
            float p = progress == 1 ? 1 : (progress % .5f) * 2;
            lower.setValue(Mth.lerp(p, f.createevenmorerecipes$lower(), to.createevenmorerecipes$lower()));
            upper.setValue(Mth.lerp(p, f.createevenmorerecipes$upper(), to.createevenmorerecipes$upper()));
            head.setValue(AngleHelper.angleLerp(p, f.createevenmorerecipes$head() % 360, to.createevenmorerecipes$head() % 360));
        }

        CompoundTag write(HolderLookup.Provider registries) {
            CompoundTag tag = new CompoundTag();
            tag.putString("Phase", phase.name());
            tag.put("HeldItem", held.saveOptional(registries));
            tag.putInt("TargetPointIndex", index);
            tag.putFloat("MovementProgress", progress);
            return tag;
        }

        void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
            int previousIndex = index;
            Phase previousPhase = phase;
            held = ItemStack.parseOptional(registries, tag.getCompound("HeldItem"));
            phase = tag.contains("Phase") ? Phase.valueOf(tag.getString("Phase")) : Phase.SEARCH_INPUTS;
            index = tag.getInt("TargetPointIndex");
            progress = tag.getFloat("MovementProgress");
            if (!clientPacket || (previousIndex == index && previousPhase == phase))
                return;
            // Where the hand was heading becomes where the next movement starts from.
            ArmInteractionPoint previousPoint = null;
            if (previousIndex >= 0 && (previousPhase == Phase.MOVE_TO_INPUT || previousPhase == Phase.MOVE_TO_OUTPUT)) {
                List<ArmInteractionPoint> points = points(previousPhase);
                if (previousIndex < points.size())
                    previousPoint = points.get(previousIndex);
            }
            previousTarget = previousPoint == null ? ArmAngleTargetAccessor.createevenmorerecipes$noTarget()
                : previousPoint.getTargetAngles(worldPosition, isOnCeiling());
            if (previousPoint != null)
                previousBase = ((ArmAngleTargetAccessor) previousTarget).createevenmorerecipes$base();
            ArmInteractionPoint targeted = target();
            if (targeted != null)
                targeted.updateCachedState();
        }
    }
}
