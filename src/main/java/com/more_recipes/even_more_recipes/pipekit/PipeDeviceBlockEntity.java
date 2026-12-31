package com.more_recipes.even_more_recipes.pipekit;

import java.util.List;

import com.more_recipes.even_more_recipes.fluidindustry.plumbing.PlumbingText;
import com.more_recipes.even_more_recipes.util.DisplayKit;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.content.processing.basin.BasinBlockEntity;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.CenteredSideValueBoxTransform;
import com.simibubi.create.foundation.blockEntity.behaviour.scrollValue.ScrollValueBehaviour;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidUtil;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import org.jetbrains.annotations.Nullable;

/** An inline pipe device made of a {@link PipeDeviceSpec}. Pipes fill its back; it pushes into a block with a tank, or a pump pulls from its front. */
public class PipeDeviceBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation {

    private static final int WINDOW = 20;

    private final PipeDeviceSpec spec;
    private final int rate;
    private final FluidTank tank;
    private final IFluidHandler inlet = new Inlet();
    private final IFluidHandler outlet = new Outlet();
    private ScrollValueBehaviour dial; // set by addBehaviours, which the super constructor calls: no initial value here
    private int carry;
    private long acceptTick = -1;
    private int accepted;
    private int passed;
    private int flow;
    private int doseLeft;
    private boolean hot;
    private boolean dirty;

    public PipeDeviceBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        PipeDeviceBlock block = (PipeDeviceBlock) state.getBlock();
        spec = block.spec();
        rate = spec.rate * block.factor();
        tank = new FluidTank(Math.max(1000, rate * 10)) {
            @Override
            protected void onContentsChanged() {
                dirty = true;
                setChanged();
            }
        };
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        PipeDeviceBlock block = (PipeDeviceBlock) getBlockState().getBlock();
        PipeDeviceSpec made = block.spec();
        if (made.dial == PipeDeviceSpec.Dial.NONE)
            return;
        boolean doses = made.dial == PipeDeviceSpec.Dial.DOSE;
        int max = doses ? made.maxDose * block.factor() / 10 : made.rate * block.factor();
        dial = new ScrollValueBehaviour(Component.translatable(PipeDeviceKit.KEY + (doses ? "dose" : "flow_dial")), this,
            new CenteredSideValueBoxTransform((state, face) -> face.getAxis() != state.getValue(PipeDeviceBlock.FACING).getAxis()));
        dial.value = doses ? Math.min(max, 25) : max;
        dial.between(1, max);
        dial.withFormatter(v -> doses ? v * 10 + " mB" : v + " mB/t");
        behaviours.add(dial);
    }

    public @Nullable IFluidHandler fluidHandler(@Nullable Direction side) {
        Direction front = getBlockState().getValue(PipeDeviceBlock.FACING);
        return side == front ? outlet : side == front.getOpposite() || side == null ? inlet : null;
    }

    private int limit() {
        return spec.dial == PipeDeviceSpec.Dial.FLOW ? Math.min(rate, dial.getValue()) : rate;
    }

    /** Whether fluid may go through now (a dosing device takes fluid in while it waits). */
    public boolean open() {
        boolean powered = getBlockState().getValue(PipeDeviceBlock.POWERED);
        return (!spec.heat || hot) && switch (spec.redstone) {
            case STOPS -> !powered;
            case OPENS -> powered;
            case NOTHING, DOSE -> true;
        };
    }

    /** The average flow of the last second, in mB a tick. */
    public int flow() {
        return flow;
    }

    /** 0 without flow, 15 at full rate. */
    public int signal() {
        return flow <= 0 ? 0 : Math.clamp(flow * 15L / rate, 1, 15);
    }

    /** A new redstone signal. */
    void pulse() {
        if (spec.redstone == PipeDeviceSpec.Redstone.DOSE) {
            doseLeft = dial.getValue() * 10;
            setChanged();
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide)
            return;
        long time = level.getGameTime();
        if (time % WINDOW == 0) {
            if (spec.heat) {
                boolean now = BasinBlockEntity.getHeatLevelOf(level.getBlockState(worldPosition.below())).isAtLeast(HeatLevel.FADING);
                dirty |= now != hot;
                hot = now;
            }
            int before = signal();
            int average = (passed + WINDOW - 1) / WINDOW;
            passed = 0;
            dirty |= average != flow;
            flow = average;
            if (signal() != before)
                level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
        }
        if (!tank.isEmpty()) {
            Direction front = getBlockState().getValue(PipeDeviceBlock.FACING);
            IFluidHandler target = level.getCapability(Capabilities.FluidHandler.BLOCK, worldPosition.relative(front), front.getOpposite());
            if (target != null)
                FluidUtil.tryFluidTransfer(target, outlet, limit(), true);
        }
        if (dirty && time % 10 == 0) {
            dirty = false;
            sendData();
        }
    }

    @Override
    public void invalidate() {
        super.invalidate();
        invalidateCapabilities();
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.put("Tank", tank.writeToNBT(registries, new CompoundTag()));
        tag.putInt("Carry", carry);
        tag.putInt("DoseLeft", doseLeft);
        tag.putInt("Flow", flow);
        tag.putBoolean("Hot", hot);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        tank.readFromNBT(registries, tag.getCompound("Tank"));
        carry = tag.getInt("Carry");
        doseLeft = tag.getInt("DoseLeft");
        flow = tag.getInt("Flow");
        hot = tag.getBoolean("Hot");
    }

    List<MutableComponent> flowLines() {
        return List.of(Component.translatable(PipeDeviceKit.KEY + "flow", flow));
    }

    List<MutableComponent> tankLines() {
        return List.of(DisplayKit.tank(tank));
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        PlumbingText.line(tooltip, getBlockState().getBlock().getName(), ChatFormatting.WHITE);
        if (spec.heat && !hot)
            PlumbingText.line(tooltip, Component.translatable("createevenmorerecipes.generator_kit.no_heat"), ChatFormatting.GOLD);
        else if (!open())
            PlumbingText.line(tooltip, Component.translatable(PipeDeviceKit.KEY + "closed"), ChatFormatting.GOLD);
        else
            PlumbingText.line(tooltip, Component.translatable(PipeDeviceKit.KEY + "flow", flow), ChatFormatting.GREEN);
        PlumbingText.tank(tooltip, tank);
        return true;
    }

    private abstract class Side implements IFluidHandler {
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
            return tank.getCapacity();
        }

        @Override
        public boolean isFluidValid(int index, FluidStack stack) {
            return spec.accepts(stack);
        }
    }

    private final class Inlet extends Side {
        @Override
        public int fill(FluidStack resource, FluidAction action) {
            if (level == null || !open() || !spec.accepts(resource))
                return 0;
            long now = level.getGameTime();
            int left = limit() - (now == acceptTick ? accepted : 0);
            if (left <= 0 || !tank.isEmpty() && !FluidStack.isSameFluidSameComponents(tank.getFluid(), spec.result(resource, 1)))
                return 0;
            int taken = Math.min(left, resource.getAmount());
            int most = (int) Math.min(Integer.MAX_VALUE, ((tank.getSpace() + 1L) * spec.in - 1 - carry) / spec.out);
            taken = Math.min(taken, most);
            if (taken <= 0)
                return 0;
            if (action.execute()) {
                int units = carry + taken * spec.out;
                carry = units % spec.in;
                if (units >= spec.in)
                    tank.fill(spec.result(resource, units / spec.in), FluidAction.EXECUTE);
                accepted = now == acceptTick ? accepted + taken : taken;
                acceptTick = now;
                setChanged();
            }
            return taken;
        }

        @Override
        public FluidStack drain(FluidStack resource, FluidAction action) {
            return FluidStack.EMPTY;
        }

        @Override
        public FluidStack drain(int maxDrain, FluidAction action) {
            return FluidStack.EMPTY;
        }
    }

    private final class Outlet extends Side {
        @Override
        public int fill(FluidStack resource, FluidAction action) {
            return 0;
        }

        @Override
        public FluidStack drain(FluidStack resource, FluidAction action) {
            return FluidStack.isSameFluidSameComponents(resource, tank.getFluid()) ? drain(resource.getAmount(), action) : FluidStack.EMPTY;
        }

        @Override
        public FluidStack drain(int maxDrain, FluidAction action) {
            boolean doses = spec.redstone == PipeDeviceSpec.Redstone.DOSE;
            if (!open())
                return FluidStack.EMPTY;
            FluidStack drained = tank.drain(doses ? Math.min(maxDrain, doseLeft) : maxDrain, action);
            if (action.execute()) {
                passed += drained.getAmount();
                if (doses)
                    doseLeft -= drained.getAmount();
            }
            return drained;
        }
    }
}
