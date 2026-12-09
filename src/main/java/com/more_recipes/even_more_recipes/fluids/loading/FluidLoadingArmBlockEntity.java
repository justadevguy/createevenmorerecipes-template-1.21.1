package com.more_recipes.even_more_recipes.fluids.loading;

import java.util.List;

import com.more_recipes.even_more_recipes.millworks.railway.RailUtil;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.content.trains.entity.CarriageContraptionEntity;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;

import net.createmod.catnip.animation.LerpedFloat;
import net.createmod.catnip.animation.LerpedFloat.Chaser;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

/**
 * An 8000 mB tank (any fluid) fed from pipes. Every {@link #INTERVAL} ticks it moves up to {@link #PER_PULSE} mB between the
 * tank and the mounted fluid storage of one stopped carriage within {@link #REACH} blocks along FACING: LOAD fills the
 * carriage from the tank, UNLOAD fills the tank from the carriage.
 */
public class FluidLoadingArmBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation {

    public static final int CAPACITY = 8000;
    public static final int PER_PULSE = 1000;
    public static final int INTERVAL = 10;
    public static final int REACH = 3;

    public final FluidTank tank = new FluidTank(CAPACITY) {
        @Override
        protected void onContentsChanged() {
            onFluidChanged();
        }
    };

    private boolean working;
    private int lastMoved;
    private int lastSignal;
    private boolean syncDirty;
    /** Client only: 0 = arm folded up, 1 = arm lowered over the carriage. */
    public final LerpedFloat swing = LerpedFloat.linear().startWithValue(0);

    public FluidLoadingArmBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {}

    public boolean isWorking() {
        return working;
    }

    public int lastMoved() {
        return lastMoved;
    }

    public FluidLoadingArmBlock.Mode mode() {
        return getBlockState().getValue(FluidLoadingArmBlock.MODE);
    }

    /** Comparator output: tank fill, 0 to 15. */
    public int signal() {
        return tank.isEmpty() ? 0 : Mth.clamp(Mth.lerpDiscrete(tank.getFluidAmount() / (float) CAPACITY, 0, 15), 1, 15);
    }

    private void onFluidChanged() {
        setChanged();
        if (level == null || level.isClientSide)
            return;
        syncDirty = true;
        int signal = signal();
        if (signal != lastSignal) {
            lastSignal = signal;
            level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
            level.updateNeighbourForOutputSignal(worldPosition.above(), getBlockState().getBlock());
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null)
            return;
        if (level.isClientSide) {
            swing.chase(working ? 1 : 0, 0.12, Chaser.EXP);
            swing.tickChaser();
            return;
        }
        if (level.getGameTime() % INTERVAL == 0) {
            boolean nowWorking = pulse();
            if (nowWorking != working) {
                working = nowWorking;
                syncDirty = true;
            }
        }
        if (syncDirty && level.getGameTime() % 5 == 0) {
            syncDirty = false;
            sendData();
        }
    }

    /** Looks for a stopped carriage in reach and moves fluid with it; true if any fluid moved. */
    private boolean pulse() {
        Direction facing = getBlockState().getValue(HorizontalDirectionalBlock.FACING);
        BlockPos top = worldPosition.above();
        AABB box = AABB.encapsulatingFullBlocks(top.relative(facing, 1).below(3), top.relative(facing, REACH).above(1));
        box = facing.getAxis() == Direction.Axis.X ? box.inflate(0, 0, 1) : box.inflate(1, 0, 0);
        for (CarriageContraptionEntity carriage : RailUtil.carriages(level, box)) {
            if (!RailUtil.isStopped(RailUtil.train(carriage)))
                continue;
            IFluidHandler cargo;
            try {
                cargo = carriage.getContraption().getStorage().getFluids();
            } catch (IllegalStateException e) {
                continue; // storage not set up yet
            }
            if (transferWith(cargo) > 0) {
                level.playSound(null, top, SoundEvents.BUCKET_EMPTY, SoundSource.BLOCKS, 0.4f, 0.8f);
                return true;
            }
        }
        return false;
    }

    /**
     * One pulse against one fluid handler (a carriage's mounted storage in play): LOAD pushes up to PER_PULSE mB from the tank
     * into {@code cargo}, UNLOAD pulls up to PER_PULSE mB (of the tank's fluid if it has one) from {@code cargo} into the tank.
     * Simulates first and executes exactly what fits. Returns the mB moved.
     */
    public int transferWith(IFluidHandler cargo) {
        int moved;
        if (mode() == FluidLoadingArmBlock.Mode.LOAD) {
            FluidStack offer = tank.drain(PER_PULSE, IFluidHandler.FluidAction.SIMULATE);
            int accepted = offer.isEmpty() ? 0 : cargo.fill(offer, IFluidHandler.FluidAction.SIMULATE);
            if (accepted <= 0)
                return 0;
            FluidStack taken = tank.drain(accepted, IFluidHandler.FluidAction.EXECUTE);
            cargo.fill(taken, IFluidHandler.FluidAction.EXECUTE);
            moved = taken.getAmount();
        } else {
            int room = Math.min(PER_PULSE, tank.getSpace());
            if (room <= 0)
                return 0;
            FluidStack offer = tank.isEmpty() ? cargo.drain(room, IFluidHandler.FluidAction.SIMULATE)
                : cargo.drain(tank.getFluid().copyWithAmount(room), IFluidHandler.FluidAction.SIMULATE);
            int accepted = offer.isEmpty() ? 0 : tank.fill(offer, IFluidHandler.FluidAction.SIMULATE);
            if (accepted <= 0)
                return 0;
            FluidStack taken = cargo.drain(offer.copyWithAmount(accepted), IFluidHandler.FluidAction.EXECUTE);
            tank.fill(taken, IFluidHandler.FluidAction.EXECUTE);
            moved = taken.getAmount();
        }
        if (moved > 0) {
            lastMoved = moved;
            syncDirty = true;
            setChanged();
        }
        return moved;
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(Component.translatable("block.createevenmorerecipes.fluid_loading_arm")));
        tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.goggles.fluid_loading_arm.mode",
            Component.translatable("createevenmorerecipes.goggles.fluid_loading_arm.mode." + mode().getSerializedName()))
            .withStyle(ChatFormatting.GRAY)));
        containedFluidTooltip(tooltip, isPlayerSneaking, tank);
        tooltip.add(Component.literal("    ").append(Component.translatable(
            "createevenmorerecipes.goggles.fluid_loading_arm.last", String.format("%,d", lastMoved))
            .withStyle(ChatFormatting.GRAY)));
        return true;
    }

    @Override
    protected void write(net.minecraft.nbt.CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.put("Tank", tank.writeToNBT(registries, new CompoundTag()));
        tag.putBoolean("Working", working);
        tag.putInt("LastMoved", lastMoved);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        tank.readFromNBT(registries, tag.getCompound("Tank"));
        working = tag.getBoolean("Working");
        lastMoved = tag.getInt("LastMoved");
        lastSignal = signal();
    }
}
