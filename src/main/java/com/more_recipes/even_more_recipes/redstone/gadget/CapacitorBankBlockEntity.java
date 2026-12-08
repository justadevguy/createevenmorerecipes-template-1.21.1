package com.more_recipes.even_more_recipes.redstone.gadget;

import java.util.List;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Each rising edge at the back stores one charge (up to {@value #MAX_CHARGE}). A signal on a side starts a discharge: one
 * {@value #PULSE_TICKS}-tick pulse out of the front every {@value #PULSE_PERIOD} ticks per stored charge, until empty (charges that
 * arrive meanwhile are paid out too). The discharge keeps going if the side signal drops. Comparator = stored x 15 / 64, rounded down.
 */
public class CapacitorBankBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation {

    public static final int MAX_CHARGE = 64;
    public static final int PULSE_TICKS = 2;
    public static final int PULSE_PERIOD = 4;

    private int stored;
    private boolean discharging;
    /** Ticks until the next pulse starts while discharging. */
    private int cooldown;
    /** Ticks of the current pulse left. */
    private int pulse;

    private boolean backPowered;
    private boolean sidePowered;
    private boolean inputsKnown;

    public CapacitorBankBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {}

    public int stored() {
        return stored;
    }

    public boolean pulsing() {
        return pulse > 0;
    }

    public int comparator() {
        return stored * 15 / MAX_CHARGE;
    }

    /** From the block's neighbour change: reads the back and the sides, counts a rising edge at the back. */
    public void refreshInputs() {
        if (level == null || level.isClientSide)
            return;
        Direction back = getBlockState().getValue(CapacitorBankBlock.FACING);
        boolean nowBack = level.getSignal(worldPosition.relative(back), back) > 0;
        Direction left = back.getClockWise(), right = back.getCounterClockWise();
        boolean nowSide = level.getSignal(worldPosition.relative(left), left) > 0
            || level.getSignal(worldPosition.relative(right), right) > 0;
        boolean known = inputsKnown;
        inputsKnown = true;
        boolean rising = known && nowBack && !backPowered;
        boolean sideRising = nowSide && !sidePowered;
        backPowered = nowBack;
        sidePowered = nowSide;
        if (rising && stored < MAX_CHARGE) {
            stored++;
            stateChanged();
        }
        if ((sideRising || known) && nowSide && stored > 0 && !discharging)
            startDischarge();
    }

    private void startDischarge() {
        discharging = true;
        cooldown = 0;
        setChanged();
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide)
            return;
        if (!inputsKnown)
            refreshInputs();
        if (pulse > 0 && --pulse == 0)
            frontChanged();
        if (!discharging) {
            if (sidePowered && stored > 0)
                startDischarge();
            return;
        }
        if (cooldown > 0) {
            cooldown--;
        } else if (stored > 0) {
            stored--;
            pulse = PULSE_TICKS;
            cooldown = PULSE_PERIOD - 1;
            stateChanged();
            frontChanged();
        } else if (pulse == 0) {
            discharging = false;
            setChanged();
        }
    }

    /** Updates the fill-level blockstate and the comparators when the stored count changed. */
    private void stateChanged() {
        setChanged();
        BlockState state = getBlockState();
        int charge = (stored + 15) / 16;
        if (state.getValue(CapacitorBankBlock.CHARGE) != charge)
            level.setBlock(worldPosition, state.setValue(CapacitorBankBlock.CHARGE, charge), Block.UPDATE_CLIENTS);
        level.updateNeighbourForOutputSignal(worldPosition, state.getBlock());
    }

    /** Like a diode: tell the block in front, and what is around it. */
    private void frontChanged() {
        BlockState state = getBlockState();
        Direction back = state.getValue(CapacitorBankBlock.FACING);
        BlockPos front = worldPosition.relative(back.getOpposite());
        level.neighborChanged(front, state.getBlock(), worldPosition);
        level.updateNeighborsAtExceptFromFacing(front, state.getBlock(), back);
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putInt("Stored", stored);
        tag.putBoolean("Discharging", discharging);
        tag.putInt("Cooldown", cooldown);
        tag.putInt("Pulse", pulse);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        stored = Math.max(0, Math.min(MAX_CHARGE, tag.getInt("Stored")));
        discharging = tag.getBoolean("Discharging");
        cooldown = tag.getInt("Cooldown");
        pulse = tag.getInt("Pulse");
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(Component.translatable("block.createevenmorerecipes.capacitor_bank")));
        tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.capacitor_bank.goggles.stored",
            Component.literal(stored + " / " + MAX_CHARGE).withStyle(ChatFormatting.GOLD)).withStyle(ChatFormatting.GRAY)));
        if (discharging)
            tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.capacitor_bank.goggles.discharging")
                .withStyle(ChatFormatting.YELLOW)));
        return true;
    }
}
