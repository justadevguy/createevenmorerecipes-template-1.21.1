package com.more_recipes.even_more_recipes.fluidindustry.plumbing;

import java.util.List;

import javax.annotation.Nullable;

import com.more_recipes.even_more_recipes.util.OneTankFluidHandler;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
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
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidUtil;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

/**
 * Lets at most the dialled number of mB per tick in through any side but the outlet, and passes it on to the handler at
 * the outlet (pipes can also pull it from there). Nothing moves while powered. It never draws fluid by itself.
 */
public class FlowRegulatorBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation {

    public static final int MIN_RATE = 1, MAX_RATE = 200, DEFAULT_RATE = 20;
    public static final int CAPACITY = 1000;

    public final FluidTank tank = new FluidTank(CAPACITY) {
        @Override
        protected void onContentsChanged() {
            dirty = true;
            setChanged();
        }
    };

    private ScrollValueBehaviour rate;
    private long acceptTick = Long.MIN_VALUE;
    private int accepted;
    private boolean dirty;

    public FlowRegulatorBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        rate = new ScrollValueBehaviour(Component.translatable(PlumbingText.KEY + "regulator.rate"), this,
            new CenteredSideValueBoxTransform((state, face) ->
                face.getAxis() != state.getValue(FlowRegulatorBlock.FACING).getAxis())) {
            { value = DEFAULT_RATE; }
        };
        rate.between(MIN_RATE, MAX_RATE);
        rate.withFormatter(v -> v + " mB/t");
        behaviours.add(rate);
    }

    private boolean shut() {
        return getBlockState().getValue(FlowRegulatorBlock.POWERED);
    }

    /** The outlet only drains; every other side only fills, within this tick's allowance. */
    public IFluidHandler fluidHandler(@Nullable Direction side) {
        if (side == getBlockState().getValue(FlowRegulatorBlock.FACING))
            return OneTankFluidHandler.drainOnly(tank);
        return new IFluidHandler() {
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
                return true;
            }

            @Override
            public int fill(FluidStack resource, FluidAction action) {
                if (shut() || level == null || resource.isEmpty())
                    return 0;
                long now = level.getGameTime();
                int left = rate.getValue() - (now == acceptTick ? accepted : 0);
                if (left <= 0)
                    return 0;
                int filled = tank.fill(resource.copyWithAmount(Math.min(left, resource.getAmount())), action);
                if (action.execute() && filled > 0) {
                    if (now != acceptTick) {
                        acceptTick = now;
                        accepted = 0;
                    }
                    accepted += filled;
                }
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
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide)
            return;
        if (dirty && level.getGameTime() % 10 == 0) {
            dirty = false;
            sendData();
        }
        if (shut() || tank.isEmpty())
            return;
        Direction outlet = getBlockState().getValue(FlowRegulatorBlock.FACING);
        IFluidHandler target = level.getCapability(Capabilities.FluidHandler.BLOCK, worldPosition.relative(outlet),
            outlet.getOpposite());
        if (target != null)
            FluidUtil.tryFluidTransfer(target, tank, rate.getValue(), true);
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
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        tank.readFromNBT(registries, tag.getCompound("Tank"));
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        PlumbingText.line(tooltip, getBlockState().getBlock().getName(), ChatFormatting.WHITE);
        PlumbingText.line(tooltip, shut()
            ? Component.translatable(PlumbingText.KEY + "regulator.shut")
            : Component.translatable(PlumbingText.KEY + "regulator.open", rate.getValue()),
            shut() ? ChatFormatting.GOLD : ChatFormatting.GREEN);
        PlumbingText.tank(tooltip, tank);
        return true;
    }
}
