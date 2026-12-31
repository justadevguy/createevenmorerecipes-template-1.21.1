package com.more_recipes.even_more_recipes.measuring.flow;

import java.util.ArrayList;
import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.measuring.InstrumentBlockEntity.Reading;
import com.more_recipes.even_more_recipes.measuring.InstrumentSource;
import com.more_recipes.even_more_recipes.util.OneTankFluidHandler;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.DirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

/**
 * A small buffer in a fluid line that counts exactly what goes in: the back (and the null side) only fills it, the front
 * only drains it, and every {@value #PUSH_INTERVAL} ticks it pushes into a handler in front (a pump may pull instead).
 * What it lets in and what it shows are the subclass's job.
 */
public abstract class FlowGateBlockEntity extends SmartBlockEntity implements InstrumentSource, IHaveGoggleInformation {

    public static final int CAPACITY = 1000;
    public static final int PUSH_INTERVAL = 5;
    public static final int PUBLISH_INTERVAL = 10;
    protected static final String KEY = "createevenmorerecipes.flow_gate.";

    private final FluidTank tank = new FluidTank(CAPACITY) {
        @Override
        protected void onContentsChanged() {
            setChanged();
        }
    };
    private final IFluidHandler input = new IFluidHandler() {
        @Override
        public int getTanks() {
            return 1;
        }

        @Override
        public FluidStack getFluidInTank(int index) {
            return tank.getFluid();
        }

        @Override
        public int getTankCapacity(int index) {
            return CAPACITY;
        }

        @Override
        public boolean isFluidValid(int index, FluidStack stack) {
            return true;
        }

        @Override
        public int fill(FluidStack resource, FluidAction action) {
            int allowed = Math.min(resource.getAmount(), allowance());
            if (allowed <= 0)
                return 0;
            int filled = tank.fill(resource.copyWithAmount(allowed), action);
            if (action.execute() && filled > 0)
                passed(filled);
            return filled;
        }

        @Override
        public FluidStack drain(FluidStack resource, FluidAction action) {
            return FluidStack.EMPTY;
        }

        @Override
        public FluidStack drain(int maxDrain, FluidAction action) {
            return FluidStack.EMPTY;
        }
    };
    private final IFluidHandler output = OneTankFluidHandler.drainOnly(tank, CAPACITY);
    private Reading reading = Reading.EMPTY;
    private boolean powered;

    protected FlowGateBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    /** How much more may be let in now, in mB. */
    protected abstract int allowance();

    /** {@code amount} mB were let in. */
    protected abstract void passed(int amount);

    protected abstract Reading measure();

    public boolean onEmptyHandUse(Player player) {
        return false;
    }

    /** A rising redstone edge. */
    protected void onPulse() {}

    public void onRedstone(boolean now) {
        if (now && !powered)
            onPulse();
        if (now != powered) {
            powered = now;
            setChanged();
        }
    }

    public IFluidHandler handler(@Nullable Direction side) {
        Direction facing = getBlockState().getValue(DirectionalBlock.FACING);
        if (side == null || side == facing.getOpposite())
            return input;
        return side == facing ? output : null;
    }

    @Override
    public Reading reading() {
        return reading;
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {}

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide)
            return;
        long time = level.getGameTime() + worldPosition.hashCode();
        if (Math.floorMod(time, PUSH_INTERVAL) == 0)
            push();
        if (Math.floorMod(time, PUBLISH_INTERVAL) == 0)
            refresh();
    }

    private void push() {
        if (tank.isEmpty())
            return;
        Direction front = getBlockState().getValue(DirectionalBlock.FACING);
        IFluidHandler target =
            level.getCapability(Capabilities.FluidHandler.BLOCK, worldPosition.relative(front), front.getOpposite());
        if (target == null)
            return;
        int accepted = target.fill(tank.getFluid().copy(), IFluidHandler.FluidAction.EXECUTE);
        if (accepted > 0)
            tank.drain(accepted, IFluidHandler.FluidAction.EXECUTE);
    }

    protected void refresh() {
        if (level == null || level.isClientSide)
            return;
        Reading next = measure();
        Reading old = reading;
        if (next.equals(old))
            return;
        reading = next;
        setChanged();
        sendData();
        if (next.comparator() != old.comparator())
            level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
    }

    protected static Component line(String key, Object... args) {
        return Component.translatable(KEY + key, args);
    }

    @Override
    protected void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        compound.put("Tank", tank.writeToNBT(registries, new CompoundTag()));
        compound.putBoolean("Powered", powered);
        compound.putString("Readout", reading.readout());
        compound.putInt("Comparator", reading.comparator());
        compound.putBoolean("Lamp", reading.lamp());
        ListTag lines = new ListTag();
        for (Component line : reading.lines())
            lines.add(StringTag.valueOf(Component.Serializer.toJson(line, registries)));
        compound.put("Lines", lines);
        super.write(compound, registries, clientPacket);
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        tank.readFromNBT(registries, compound.getCompound("Tank"));
        powered = compound.getBoolean("Powered");
        List<Component> lines = new ArrayList<>();
        for (Tag tag : compound.getList("Lines", Tag.TAG_STRING)) {
            MutableComponent line = Component.Serializer.fromJson(tag.getAsString(), registries);
            if (line != null)
                lines.add(line);
        }
        reading = new Reading(Float.NaN, compound.getString("Readout"), compound.getInt("Comparator"),
            compound.getBoolean("Lamp"), false, lines);
        super.read(compound, registries, clientPacket);
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(getBlockState().getBlock().getName()));
        for (Component line : reading.lines())
            tooltip.add(Component.literal("    ").append(line).withStyle(ChatFormatting.GRAY));
        return true;
    }
}
