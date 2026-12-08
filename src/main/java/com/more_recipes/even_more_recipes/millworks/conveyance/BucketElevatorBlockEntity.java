package com.more_recipes.even_more_recipes.millworks.conveyance;

import java.util.ArrayDeque;
import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.simibubi.create.api.connectivity.ConnectivityHandler;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.foundation.blockEntity.IMultiBlockEntityContainer;

import net.createmod.catnip.nbt.NBTHelper;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;

/**
 * One block of a Bucket Elevator (Steel, or the Blazesteel Compressed one): a vertical column of 2 to {@link #MAX_HEIGHT}
 * blocks joined by Create's {@link ConnectivityHandler}. The bottom block is the controller and the only kinetic one (a shaft
 * into its side); items go into its one-stack input buffer, ride up as batches and land in the top block's one-stack output
 * buffer, which empties through the top block's front into an inventory, else onto the ground.
 *
 * Performance: the controller does its work once per {@link #STEP} ticks and only while it holds something; a batch is two
 * numbers (items, odometer reading at loading), so a tick costs O(1) however many items ride. Throughput is
 * {@code |RPM| / 8} items per second (x{@link #COMPRESSED_THROUGHPUT} Compressed); travel time is
 * {@code height / (|RPM| / 32)} seconds.
 */
public class BucketElevatorBlockEntity extends KineticBlockEntity implements IMultiBlockEntityContainer {

    public static final int MIN_HEIGHT = 2;
    public static final int MAX_HEIGHT = 32;
    public static final float ITEMS_PER_SECOND_PER_RPM = 1 / 8f;
    public static final float BLOCKS_PER_SECOND_PER_RPM = 1 / 32f;
    public static final float COMPRESSED_THROUGHPUT = 4f;
    /** Stress per RPM, per block of the column (registered for the block; the controller multiplies by the height). */
    public static final float STRESS_PER_BLOCK = 1f;
    public static final float COMPRESSED_STRESS_PER_BLOCK = 4f;
    /** The controller works every this many ticks. */
    public static final int STEP = 4;
    /** Items allowed in transit per block of height. */
    private static final int IN_FLIGHT_PER_BLOCK = 64;

    /** Items that were loaded together; {@code loadOdo} is the odometer reading at loading. */
    private static final class Batch {
        ItemStack stack;
        double loadOdo;

        Batch(ItemStack stack, double loadOdo) {
            this.stack = stack;
            this.loadOdo = loadOdo;
        }
    }

    private final boolean compressed;

    protected @Nullable BlockPos controller;
    protected BlockPos lastKnownPos;
    protected boolean updateConnectivity;
    protected int height = 1;

    // Controller only.
    private ItemStack bottom = ItemStack.EMPTY;
    private ItemStack top = ItemStack.EMPTY;
    private final ArrayDeque<Batch> queue = new ArrayDeque<>();
    private int inFlight;
    private double odometer;
    private float loadBudget, unloadBudget;
    private final int stepOffset;
    private @Nullable InputHandler inputHandler;

    public BucketElevatorBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, boolean compressed) {
        super(type, pos, state);
        this.compressed = compressed;
        stepOffset = Math.floorMod(pos.hashCode(), STEP);
    }

    public boolean isCompressed() {
        return compressed;
    }

    public float throughputPerRpm() {
        return ITEMS_PER_SECOND_PER_RPM * (compressed ? COMPRESSED_THROUGHPUT : 1f);
    }

    // ---- capability ----------------------------------------------------------------------------------------------

    /** The item handler of the bottom block (items go into the input buffer); null on the other blocks. */
    @Nullable
    public IItemHandler inputHandler() {
        if (!isController())
            return null;
        if (inputHandler == null)
            inputHandler = new InputHandler();
        return inputHandler;
    }

    private final class InputHandler implements IItemHandler {
        @Override
        public int getSlots() {
            return 1;
        }

        @Override
        public ItemStack getStackInSlot(int slot) {
            return bottom;
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            if (stack.isEmpty() || height < MIN_HEIGHT)
                return stack;
            int limit = Math.min(stack.getMaxStackSize(), getSlotLimit(0));
            if (!bottom.isEmpty() && !ItemStack.isSameItemSameComponents(bottom, stack))
                return stack;
            int space = limit - bottom.getCount();
            if (space <= 0)
                return stack;
            int moved = Math.min(space, stack.getCount());
            if (!simulate) {
                if (bottom.isEmpty())
                    bottom = stack.copyWithCount(moved);
                else
                    bottom.grow(moved);
                setChanged();
            }
            return moved >= stack.getCount() ? ItemStack.EMPTY : stack.copyWithCount(stack.getCount() - moved);
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            return ItemStack.EMPTY;
        }

        @Override
        public int getSlotLimit(int slot) {
            return 64;
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return true;
        }
    }

    // ---- ticking -------------------------------------------------------------------------------------------------

    @Override
    public void tick() {
        super.tick();
        if (level == null)
            return;
        if (lastKnownPos == null)
            lastKnownPos = getBlockPos();
        else if (!lastKnownPos.equals(worldPosition) && worldPosition != null) {
            removeController(true);
            lastKnownPos = worldPosition;
            return;
        }
        if (updateConnectivity)
            updateConnectivity();
        if (level.isClientSide || !isController() || height < MIN_HEIGHT)
            return;
        if (bottom.isEmpty() && top.isEmpty() && queue.isEmpty())
            return;
        if ((level.getGameTime() + stepOffset) % STEP != 0)
            return;
        step();
    }

    private void step() {
        float rpm = Math.abs(getSpeed());
        if (rpm == 0)
            return;
        boolean changed = false;
        odometer += rpm * BLOCKS_PER_SECOND_PER_RPM * STEP / 20.0;
        float itemsThisStep = rpm * throughputPerRpm() * STEP / 20f;

        // 1. the top buffer empties through the front of the top block
        if (!top.isEmpty()) {
            unloadBudget = Math.min(unloadBudget + itemsThisStep, 64 + itemsThisStep);
            int wanted = Math.min(top.getCount(), (int) unloadBudget);
            if (wanted > 0) {
                int moved = output(wanted);
                if (moved > 0) {
                    top.shrink(moved);
                    unloadBudget -= moved;
                    changed = true;
                }
            }
        } else {
            unloadBudget = 0;
        }

        // 2. batches that reached the top land in the top buffer
        while (!queue.isEmpty() && odometer - queue.peekFirst().loadOdo >= height) {
            Batch head = queue.peekFirst();
            int space = top.isEmpty() ? head.stack.getMaxStackSize() : ItemStack.isSameItemSameComponents(top, head.stack)
                ? top.getMaxStackSize() - top.getCount() : 0;
            int moved = Math.min(space, head.stack.getCount());
            if (moved <= 0)
                break;
            if (top.isEmpty())
                top = head.stack.copyWithCount(moved);
            else
                top.grow(moved);
            head.stack.shrink(moved);
            inFlight -= moved;
            changed = true;
            if (head.stack.isEmpty())
                queue.pollFirst();
        }

        // 3. the input buffer loads buckets
        if (!bottom.isEmpty()) {
            loadBudget = Math.min(loadBudget + itemsThisStep, 64 + itemsThisStep);
            int room = height * IN_FLIGHT_PER_BLOCK - inFlight;
            int n = Math.min(Math.min(bottom.getCount(), (int) loadBudget), room);
            if (n > 0) {
                Batch tail = queue.peekLast();
                if (tail != null && tail.loadOdo == odometer && ItemStack.isSameItemSameComponents(tail.stack, bottom)
                    && tail.stack.getCount() + n <= tail.stack.getMaxStackSize())
                    tail.stack.grow(n);
                else
                    queue.addLast(new Batch(bottom.copyWithCount(n), odometer));
                bottom.shrink(n);
                inFlight += n;
                loadBudget -= n;
                changed = true;
            }
        } else {
            loadBudget = 0;
        }
        if (changed)
            setChanged();
    }

    /** Tries to move up to {@code wanted} items out of the top buffer; returns how many left. */
    private int output(int wanted) {
        BlockPos topPos = worldPosition.above(height - 1);
        BlockState topState = level.getBlockState(topPos);
        if (!(topState.getBlock() instanceof BucketElevatorBlock))
            return 0;
        Direction facing = topState.getValue(BucketElevatorBlock.FACING);
        BlockPos target = topPos.relative(facing);
        ItemStack offer = top.copyWithCount(wanted);
        IItemHandler inv = level.getCapability(Capabilities.ItemHandler.BLOCK, target, facing.getOpposite());
        if (inv != null)
            return wanted - ItemHandlerHelper.insertItemStacked(inv, offer, false).getCount();
        BlockState targetState = level.getBlockState(target);
        if (!targetState.getCollisionShape(level, target).isEmpty())
            return 0;
        Vec3 at = Vec3.atCenterOf(topPos).add(facing.getStepX() * 0.7, -0.2, facing.getStepZ() * 0.7);
        ItemEntity drop = new ItemEntity(level, at.x, at.y, at.z, offer);
        drop.setDefaultPickUpDelay();
        drop.setDeltaMovement(facing.getStepX() * 0.15, 0.05, facing.getStepZ() * 0.15);
        level.addFreshEntity(drop);
        return wanted;
    }

    /** Drops what the column holds (the controller only). */
    public void dropContents() {
        if (level == null || !isController())
            return;
        Containers.dropItemStack(level, worldPosition.getX(), worldPosition.getY(), worldPosition.getZ(), bottom);
        Containers.dropItemStack(level, worldPosition.getX(), worldPosition.getY(), worldPosition.getZ(), top);
        for (Batch batch : queue)
            Containers.dropItemStack(level, worldPosition.getX(), worldPosition.getY(), worldPosition.getZ(), batch.stack);
        bottom = ItemStack.EMPTY;
        top = ItemStack.EMPTY;
        queue.clear();
        inFlight = 0;
    }

    // ---- stress --------------------------------------------------------------------------------------------------

    @Override
    public float calculateStressApplied() {
        float impact = super.calculateStressApplied() * (isController() ? Math.max(1, height) : 0);
        lastStressApplied = impact;
        return impact;
    }

    // ---- multiblock ----------------------------------------------------------------------------------------------

    public void updateConnectivity() {
        updateConnectivity = false;
        if (level == null || level.isClientSide() || !isController())
            return;
        ConnectivityHandler.formMulti(this);
    }

    @Override
    public BlockPos getLastKnownPos() {
        return lastKnownPos;
    }

    @Override
    public boolean isController() {
        return controller == null || worldPosition.equals(controller);
    }

    @SuppressWarnings("unchecked")
    @Override
    public BucketElevatorBlockEntity getControllerBE() {
        if (isController())
            return this;
        if (level == null)
            return null;
        BlockEntity be = level.getBlockEntity(controller);
        return be instanceof BucketElevatorBlockEntity elevator ? elevator : null;
    }

    @Override
    public void removeController(boolean keepContents) {
        if (level == null || level.isClientSide())
            return;
        updateConnectivity = true;
        controller = null;
        height = 1;
        BlockState state = getBlockState();
        if (state.getBlock() instanceof BucketElevatorBlock && state.getValue(BucketElevatorBlock.PART) != BucketElevatorBlock.Part.SINGLE)
            level.setBlock(worldPosition, state.setValue(BucketElevatorBlock.PART, BucketElevatorBlock.Part.SINGLE),
                Block.UPDATE_CLIENTS | Block.UPDATE_INVISIBLE | Block.UPDATE_KNOWN_SHAPE);
        updateStressNow();
        setChanged();
        sendData();
    }

    @Override
    public void setController(BlockPos controller) {
        if (level != null && level.isClientSide && !isVirtual())
            return;
        if (controller.equals(this.controller))
            return;
        this.controller = controller;
        setChanged();
        sendData();
    }

    @Override
    public BlockPos getController() {
        return isController() ? worldPosition : controller;
    }

    @Override
    public void preventConnectivityUpdate() {
        updateConnectivity = false;
    }

    @Override
    public void notifyMultiUpdated() {
        BlockState state = getBlockState();
        if (level != null && state.getBlock() instanceof BucketElevatorBlock) {
            int baseY = (controller == null ? worldPosition : controller).getY();
            boolean bottomBlock = worldPosition.getY() == baseY;
            boolean topBlock = worldPosition.getY() == baseY + height - 1;
            BucketElevatorBlock.Part part = bottomBlock && topBlock ? BucketElevatorBlock.Part.SINGLE
                : bottomBlock ? BucketElevatorBlock.Part.BOTTOM : topBlock ? BucketElevatorBlock.Part.TOP
                : BucketElevatorBlock.Part.MIDDLE;
            if (state.getValue(BucketElevatorBlock.PART) != part)
                level.setBlock(worldPosition, state.setValue(BucketElevatorBlock.PART, part),
                    Block.UPDATE_CLIENTS | Block.UPDATE_INVISIBLE);
        }
        updateStressNow();
        setChanged();
    }

    private void updateStressNow() {
        if (level != null && !level.isClientSide && hasNetwork())
            getOrCreateNetwork().updateStressFor(this, calculateStressApplied());
    }

    @Override
    public Direction.Axis getMainConnectionAxis() {
        return Direction.Axis.Y;
    }

    @Override
    public int getMaxLength(Direction.Axis longAxis, int width) {
        return MAX_HEIGHT;
    }

    @Override
    public int getMaxWidth() {
        return 1;
    }

    @Override
    public int getHeight() {
        return height;
    }

    @Override
    public void setHeight(int height) {
        this.height = height;
    }

    @Override
    public int getWidth() {
        return 1;
    }

    @Override
    public void setWidth(int width) {}

    @Override
    protected AABB createRenderBoundingBox() {
        return new AABB(worldPosition).expandTowards(0, Math.max(0, height - 1), 0).inflate(0.5);
    }

    // ---- persistence ---------------------------------------------------------------------------------------------

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(compound, registries, clientPacket);
        BlockPos controllerBefore = controller;
        int prevHeight = height;

        updateConnectivity = compound.contains("Uninitialized");
        lastKnownPos = compound.contains("LastKnownPos") ? NBTHelper.readBlockPos(compound, "LastKnownPos") : null;
        controller = compound.contains("Controller") ? NBTHelper.readBlockPos(compound, "Controller") : null;
        if (isController())
            height = Math.max(1, compound.getInt("Length"));

        if (isController()) {
            bottom = ItemStack.parseOptional(registries, compound.getCompound("Bottom"));
            top = ItemStack.parseOptional(registries, compound.getCompound("Top"));
            if (!clientPacket) {
                queue.clear();
                inFlight = 0;
                odometer = 0;
                for (Tag tag : compound.getList("Queue", Tag.TAG_COMPOUND)) {
                    CompoundTag entry = (CompoundTag) tag;
                    ItemStack stack = ItemStack.parseOptional(registries, entry.getCompound("Stack"));
                    if (stack.isEmpty())
                        continue;
                    queue.addLast(new Batch(stack, -entry.getDouble("Travelled")));
                    inFlight += stack.getCount();
                }
            }
        }
        boolean changeOfController = controllerBefore == null ? controller != null : !controllerBefore.equals(controller);
        if (hasLevel() && (changeOfController || prevHeight != height))
            level.setBlocksDirty(getBlockPos(), Blocks.AIR.defaultBlockState(), getBlockState());
    }

    @Override
    protected void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        if (updateConnectivity)
            compound.putBoolean("Uninitialized", true);
        if (lastKnownPos != null)
            compound.put("LastKnownPos", NbtUtils.writeBlockPos(lastKnownPos));
        if (!isController() && controller != null)
            compound.put("Controller", NbtUtils.writeBlockPos(controller));
        if (isController()) {
            compound.putInt("Length", height);
            compound.put("Bottom", bottom.saveOptional(registries));
            compound.put("Top", top.saveOptional(registries));
            if (!clientPacket) {
                ListTag list = new ListTag();
                for (Batch batch : queue) {
                    CompoundTag entry = new CompoundTag();
                    entry.put("Stack", batch.stack.saveOptional(registries));
                    entry.putDouble("Travelled", odometer - batch.loadOdo);
                    list.add(entry);
                }
                compound.put("Queue", list);
            }
        }
        super.write(compound, registries, clientPacket);
    }

    // ---- goggles -------------------------------------------------------------------------------------------------

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        BucketElevatorBlockEntity ctrl = getControllerBE();
        boolean stress = super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        if (ctrl == null)
            return stress;
        String key = "createevenmorerecipes.millworks.bucket_elevator.";
        float rpm = Math.abs(ctrl.getSpeed());
        tooltip.add(Component.literal("    ").append(Component.translatable("block.createevenmorerecipes."
            + (compressed ? "compressed_bucket_elevator" : "bucket_elevator"))));
        tooltip.add(Component.literal("    ").append(Component.translatable(key + "height", ctrl.height)
            .withStyle(ChatFormatting.GRAY)));
        if (ctrl.height < MIN_HEIGHT) {
            tooltip.add(Component.literal("    ").append(Component.translatable(key + "too_short", MIN_HEIGHT)
                .withStyle(ChatFormatting.RED)));
            return true;
        }
        tooltip.add(Component.literal("    ").append(Component.translatable(key + "throughput",
            String.format("%.1f", rpm * ctrl.throughputPerRpm())).withStyle(ChatFormatting.GOLD)));
        float travel = rpm == 0 ? 0 : ctrl.height / (rpm * BLOCKS_PER_SECOND_PER_RPM);
        tooltip.add(Component.literal("    ").append(Component.translatable(key + "travel",
            String.format("%.1f", travel)).withStyle(ChatFormatting.GRAY)));
        return true;
    }

    /** Client: height and controller flag for the renderer. */
    public int renderHeight() {
        return height;
    }
}
