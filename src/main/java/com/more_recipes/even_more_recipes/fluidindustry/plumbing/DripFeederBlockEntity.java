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
import net.neoforged.neoforge.fluids.FluidUtil;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

/**
 * Holds a supply of fluid and puts the dialled dose into the machine it is mounted on every {@value #INTERVAL} ticks.
 * While powered it stops, and each new redstone pulse gives exactly one dose.
 */
public class DripFeederBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation {

    public static final int INTERVAL = 20;
    public static final int MIN_DOSE = 10, MAX_DOSE = 1000, DEFAULT_DOSE = 50;
    public static final int CAPACITY = 4000;

    public final FluidTank tank = new FluidTank(CAPACITY) {
        @Override
        protected void onContentsChanged() {
            dirty = true;
            setChanged();
        }
    };

    private ScrollValueBehaviour dose;
    private boolean dirty;

    public DripFeederBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        dose = new ScrollValueBehaviour(Component.translatable(PlumbingText.KEY + "feeder.dose"), this,
            new CenteredSideValueBoxTransform((state, face) ->
                face.getAxis() != state.getValue(DripFeederBlock.FACING).getAxis())) {
            { value = DEFAULT_DOSE; }
        };
        dose.between(MIN_DOSE, MAX_DOSE);
        dose.withFormatter(v -> v + " mB");
        behaviours.add(dose);
    }

    /** Every side but the one on the machine takes fluid. */
    public @Nullable IFluidHandler fluidHandler(@Nullable Direction side) {
        return side == getBlockState().getValue(DripFeederBlock.FACING) ? null : OneTankFluidHandler.fillOnly(tank);
    }

    public void dose() {
        if (level == null || level.isClientSide || tank.isEmpty())
            return;
        Direction facing = getBlockState().getValue(DripFeederBlock.FACING);
        IFluidHandler target = level.getCapability(Capabilities.FluidHandler.BLOCK, worldPosition.relative(facing),
            facing.getOpposite());
        if (target != null)
            FluidUtil.tryFluidTransfer(target, tank, dose.getValue(), true);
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
        if (!getBlockState().getValue(DripFeederBlock.POWERED)
            && level.getGameTime() % INTERVAL == Math.floorMod(worldPosition.hashCode(), INTERVAL))
            dose();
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
        PlumbingText.line(tooltip, getBlockState().getValue(DripFeederBlock.POWERED)
            ? Component.translatable(PlumbingText.KEY + "feeder.pulsed", dose.getValue())
            : Component.translatable(PlumbingText.KEY + "feeder.steady", dose.getValue()), ChatFormatting.GREEN);
        PlumbingText.tank(tooltip, tank);
        return true;
    }
}
