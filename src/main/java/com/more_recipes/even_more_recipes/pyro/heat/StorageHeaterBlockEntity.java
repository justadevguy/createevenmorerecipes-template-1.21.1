package com.more_recipes.even_more_recipes.pyro.heat;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.industry.exchanger.HeatDemander;
import com.more_recipes.even_more_recipes.pyro.PyroGoggles;
import com.more_recipes.even_more_recipes.pyro.heat.HeatWork.Need;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.content.processing.basin.BasinBlockEntity;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;
import com.simibubi.create.content.processing.recipe.HeatCondition;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The Storage Heater's charge, counted in Kindled ticks (cap {@value #CAPACITY}, 40 minutes). Charging: a Kindled heater below adds 1
 * per tick, a Seething one {@value #SEETHING_CHARGE}; smouldering heat adds nothing. It asks the heater below for Heated heat while
 * not full ({@link HeatDemander}), so a Coke Firebox, Lava Heater or Pyro burner under it really burns for every tick it stores.
 * Discharging: the block is KINDLED while it holds charge, and 1 charge is spent per tick only while the work on top wants it
 * ({@link HeatWork#find}). It never gives Seething heat and never more heat than it took in. A redstone signal holds the charge
 * (no heat on top, still charging).
 */
public class StorageHeaterBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation, HeatDemander, HeatReadout {

    public static final int CAPACITY = 48000;
    public static final int SEETHING_CHARGE = 2;
    public static final int CHECK_INTERVAL = 10;
    private static final int SYNC_INTERVAL = 20;

    private int charge;
    private boolean powered;
    private Need need = Need.IDLE;
    private int chargeRate;
    private int checkCooldown;
    private int syncCooldown;

    public StorageHeaterBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public int charge() {
        return charge;
    }

    public int analog() {
        return charge <= 0 ? 0 : Math.max(1, (int) ((long) charge * 15 / CAPACITY));
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {}

    @Override
    public HeatCondition heatDemand() {
        return charge < CAPACITY ? HeatCondition.HEATED : HeatCondition.NONE;
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide)
            return;

        boolean nowPowered = level.hasNeighborSignal(worldPosition);
        boolean changed = nowPowered != powered;
        powered = nowPowered;

        // The heat below is read every tick (one block state), so charging stops the tick the heater goes out.
        HeatLevel below = BasinBlockEntity.getHeatLevelOf(level.getBlockState(worldPosition.below()));
        int rate = below == HeatLevel.SEETHING ? SEETHING_CHARGE : below == HeatLevel.KINDLED ? 1 : 0;
        if (rate != chargeRate) {
            chargeRate = rate;
            changed = true;
        }
        if (checkCooldown-- <= 0) {
            checkCooldown = CHECK_INTERVAL - 1;
            Need found = charge > 0 && !powered ? HeatWork.find(level, worldPosition) : Need.IDLE;
            if (found != need)
                changed = true;
            need = found;
        }

        int before = charge;
        int signal = analog();
        if (charge < CAPACITY && chargeRate > 0)
            charge = Math.min(CAPACITY, charge + chargeRate);
        boolean out = !powered && charge > 0;
        if (out && (need == Need.HEATED || need == Need.BOILER))
            charge--;
        setHeat(!powered && charge > 0 ? HeatLevel.KINDLED : HeatLevel.NONE);

        if (charge != before) {
            if (analog() != signal)
                setChanged();
            else
                level.blockEntityChanged(worldPosition); // save only, no comparator update every tick
            if (syncCooldown-- <= 0) {
                syncCooldown = SYNC_INTERVAL - 1;
                changed = true;
            }
        }
        if (changed)
            sendData();
    }

    private void setHeat(HeatLevel heat) {
        BlockState state = getBlockState();
        if (!(state.getBlock() instanceof StorageHeaterBlock) || state.getValue(BlazeBurnerBlock.HEAT_LEVEL) == heat)
            return;
        level.setBlock(worldPosition, state.setValue(BlazeBurnerBlock.HEAT_LEVEL, heat), Block.UPDATE_ALL);
    }

    @Override
    protected void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(compound, registries, clientPacket);
        compound.putInt("Charge", charge);
        compound.putBoolean("Powered", powered);
        compound.putInt("ChargeRate", chargeRate);
        compound.putInt("Need", need.ordinal());
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(compound, registries, clientPacket);
        charge = Math.min(CAPACITY, Math.max(0, compound.getInt("Charge")));
        powered = compound.getBoolean("Powered");
        chargeRate = compound.getInt("ChargeRate");
        need = Need.values()[Math.min(compound.getInt("Need"), Need.values().length - 1)];
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        PyroGoggles.title(tooltip, "storage_heater");
        HeatLevel heat = getBlockState().getValue(BlazeBurnerBlock.HEAT_LEVEL);
        PyroGoggles.value(tooltip, "heat", Component.translatable("createevenmorerecipes.pyro.heat." + HeatWork.key(heat)),
            heat == HeatLevel.KINDLED ? ChatFormatting.GOLD : ChatFormatting.RED);
        for (MutableComponent line : heatReadout())
            tooltip.add(Component.literal("     ").append(line).withStyle(ChatFormatting.GRAY));
        if (powered)
            PyroGoggles.value(tooltip, "work.held", "", ChatFormatting.YELLOW);
        else if (need == Need.SUPERHEATED)
            PyroGoggles.value(tooltip, "work.needs_oil", "", ChatFormatting.YELLOW);
        else if (need == Need.BLOCKED)
            PyroGoggles.value(tooltip, "work.blocked", "", ChatFormatting.YELLOW);
        if (chargeRate > 0 && charge < CAPACITY)
            PyroGoggles.value(tooltip, "charging", chargeRate, ChatFormatting.GREEN);
        return true;
    }

    @Override
    public List<MutableComponent> heatReadout() {
        List<MutableComponent> lines = new ArrayList<>();
        lines.add(Component.translatable("createevenmorerecipes.goggles.pyro.charge", PyroGoggles.seconds(charge), (int) ((long) charge * 100 / CAPACITY)));
        return lines;
    }
}
