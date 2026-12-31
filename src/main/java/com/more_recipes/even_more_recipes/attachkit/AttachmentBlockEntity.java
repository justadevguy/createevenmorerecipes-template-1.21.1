package com.more_recipes.even_more_recipes.attachkit;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.compat.sable.SableCompat;
import com.more_recipes.even_more_recipes.logext.LogExtBlockEntity;
import com.more_recipes.even_more_recipes.logext.LogExtKind;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidUtil;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.neoforge.capabilities.BlockCapabilityCache;

public class AttachmentBlockEntity extends LogExtBlockEntity implements IHaveGoggleInformation {

    private static final int STEP = 8;

    private final List<AttachmentAction> actions;
    private boolean signal;
    private boolean wasPowered;
    private int fill;
    private int wait;
    /** The handlers of the host and of the block behind the plate: the plate never turns, so both positions stay. */
    private BlockCapabilityCache<IItemHandler, Direction> hostItems, backItems;
    private BlockCapabilityCache<IFluidHandler, Direction> hostTanks, backTanks;

    public AttachmentBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, LogExtKind kind,
                                 List<AttachmentAction> actions) {
        super(type, pos, state, kind);
        this.actions = actions;
    }

    @Override
    public void tick() { // perf-ok: acts every STEP ticks only, through cached handlers
        super.tick();
        if (level == null || level.isClientSide || --wait > 0)
            return;
        wait = STEP;
        BlockEntity host = host();
        if (host == null) {
            update(0, false);
            return;
        }
        boolean powered = level.hasNeighborSignal(worldPosition);
        BlockPos at = host.getBlockPos();
        if (hostItems == null)
            cache((ServerLevel) level, at);
        IItemHandler items = hostItems.getCapability();
        IFluidHandler tanks = hostTanks.getCapability();
        int now = items != null && items.getSlots() > 0 ? itemFill(items) : tanks != null ? fluidFill(tanks) : 0;
        boolean on = false;
        for (AttachmentAction action : actions) {
            if (action.kind() == AttachmentAction.Kind.SIGNAL) {
                on = now >= action.amount();
                continue;
            }
            if (action.kind() == AttachmentAction.Kind.LOW) {
                on = now <= action.amount();
                continue;
            }
            if (action.kind() == AttachmentAction.Kind.EJECT) {
                if (powered && !wasPowered && items != null)
                    eject(items);
                continue;
            }
            if (powered)
                continue;
            switch (action.kind()) {
                case COLLECT -> {
                    if (items != null)
                        collect(items, at, action.amount());
                }
                case VOID -> voidOver(items, tanks, action.amount());
                case OVERFLOW -> {
                    if (now > action.amount())
                        move(items, backItems.getCapability(), tanks, backTanks.getCapability(), items != null && items.getSlots() > 0 ? 8 : 500);
                }
                case PULL -> move(backItems.getCapability(), items, backTanks.getCapability(), tanks, action.amount());
                case PUSH -> move(items, backItems.getCapability(), tanks, backTanks.getCapability(), action.amount());
                default -> {}
            }
        }
        wasPowered = powered;
        update(now, on);
    }

    private void cache(ServerLevel server, BlockPos host) {
        BlockPos behind = worldPosition.relative(facing().getOpposite());
        hostItems = BlockCapabilityCache.create(Capabilities.ItemHandler.BLOCK, server, host, facing().getOpposite());
        hostTanks = BlockCapabilityCache.create(Capabilities.FluidHandler.BLOCK, server, host, facing().getOpposite());
        backItems = BlockCapabilityCache.create(Capabilities.ItemHandler.BLOCK, server, behind, facing());
        backTanks = BlockCapabilityCache.create(Capabilities.FluidHandler.BLOCK, server, behind, facing());
    }

    private void update(int now, boolean on) {
        if (now == fill && on == signal)
            return;
        boolean changed = on != signal;
        fill = now;
        signal = on;
        level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
        if (changed)
            level.updateNeighborsAt(worldPosition, getBlockState().getBlock());
        sendData();
    }

    private static int itemFill(IItemHandler items) {
        double sum = 0;
        for (int slot = 0; slot < items.getSlots(); slot++) {
            ItemStack stack = items.getStackInSlot(slot);
            if (!stack.isEmpty())
                sum += (double) stack.getCount() / Math.min(items.getSlotLimit(slot), stack.getMaxStackSize());
        }
        return (int) Math.floor(sum * 100 / items.getSlots());
    }

    private static int fluidFill(IFluidHandler tanks) {
        long amount = 0;
        long capacity = 0;
        for (int tank = 0; tank < tanks.getTanks(); tank++) {
            amount += tanks.getFluidInTank(tank).getAmount();
            capacity += tanks.getTankCapacity(tank);
        }
        return capacity == 0 ? 0 : (int) (amount * 100 / capacity);
    }

    private void collect(IItemHandler items, BlockPos host, int radius) {
        Vec3 centre = SableCompat.toGlobal(level, host, Vec3.atCenterOf(host));
        for (ItemEntity entity : level.getEntitiesOfClass(ItemEntity.class, AABB.ofSize(centre, 1, 1, 1).inflate(radius))) {
            if (!entity.isAlive() || entity.hasPickUpDelay())
                continue;
            ItemStack rest = ItemHandlerHelper.insertItem(items, entity.getItem().copy(), false);
            if (rest.isEmpty())
                entity.discard();
            else
                entity.setItem(rest);
        }
    }

    private void eject(IItemHandler items) {
        for (int slot = 0; slot < items.getSlots(); slot++) {
            ItemStack out = items.extractItem(slot, 64, false);
            if (!out.isEmpty()) {
                Block.popResource(level, worldPosition, out);
                return;
            }
        }
    }

    /** Destroys what is over `percent` of the host's room, at most a stack or a bucket a step. */
    private void voidOver(IItemHandler items, IFluidHandler tanks, int percent) {
        if (items != null && items.getSlots() > 0) {
            for (int slot = items.getSlots() - 1; slot >= 0 && itemFill(items) > percent; slot--)
                if (!items.extractItem(slot, 64, false).isEmpty())
                    return;
        } else if (tanks != null && fluidFill(tanks) > percent) {
            tanks.drain(1000, IFluidHandler.FluidAction.EXECUTE);
        }
    }

    /** Moves up to `amount` items (or mB, for tanks) from one side of the plate to the other. */
    private static void move(IItemHandler source, IItemHandler target, IFluidHandler tank, IFluidHandler into, int amount) {
        if (source != null && target != null) {
            for (int slot = 0; slot < source.getSlots(); slot++) {
                ItemStack offered = source.extractItem(slot, amount, true);
                if (offered.isEmpty())
                    continue;
                int fits = offered.getCount() - ItemHandlerHelper.insertItem(target, offered, true).getCount();
                if (fits <= 0)
                    continue;
                ItemHandlerHelper.insertItem(target, source.extractItem(slot, fits, false), false);
                return;
            }
        } else if (tank != null && into != null) {
            FluidUtil.tryFluidTransfer(into, tank, amount, true);
        }
    }

    @Override
    public int comparatorSignal() {
        return fill <= 0 ? 0 : Math.max(1, Math.min(15, fill * 15 / 100));
    }

    @Override
    public int redstoneSignal() {
        return signal ? 15 : 0;
    }

    @Override
    public List<MutableComponent> readout() {
        List<MutableComponent> lines = new ArrayList<>();
        lines.add(Component.translatable("createevenmorerecipes.attach_kit.fill", fill));
        return lines;
    }

    @Override
    protected void addDetails(List<Component> tooltip) {
        tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.attach_kit.fill", fill))
            .withStyle(ChatFormatting.AQUA));
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putInt("Fill", fill);
        tag.putBoolean("Signal", signal);
        tag.putBoolean("Powered", wasPowered);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        fill = tag.getInt("Fill");
        signal = tag.getBoolean("Signal");
        wasPowered = tag.getBoolean("Powered");
    }
}
