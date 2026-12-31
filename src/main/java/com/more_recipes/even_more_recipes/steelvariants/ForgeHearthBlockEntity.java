package com.more_recipes.even_more_recipes.steelvariants;

import java.util.List;

import com.more_recipes.even_more_recipes.industry.exchanger.HeatDemander;
import com.more_recipes.even_more_recipes.thermal.HeatDemand;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.content.fluids.tank.FluidTankBlockEntity;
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
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Stored heat, in ticks, in two buckets (heated and superheated). It charges while the block below is hot and passes
 * that heat straight up. Without a source it gives stored heat only while a machine, Basin or boiler above asks for
 * it, so nothing leaks while it waits. A Hearth below never counts as a source (it would charge without spending).
 */
public class ForgeHearthBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation {

    public static final int HEAT_CAPACITY = 2400;
    public static final int SUPER_CAPACITY = 1200;
    /** Capacity and charge rate of the Compressed Hearth. */
    public static final int COMPRESSED_FACTOR = 8;

    private final int factor;
    private int heat;
    private int superHeat;
    private HeatCondition demand = HeatCondition.NONE;
    private int checkCooldown;
    private int syncCooldown;

    public ForgeHearthBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, int factor) {
        super(type, pos, state);
        this.factor = factor;
    }

    /** Stored ticks of heat. */
    public int heat() {
        return heat;
    }

    /** Stored ticks of superheat. */
    public int superHeat() {
        return superHeat;
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {}

    /** Adds the heat of a brick; false, and nothing added, when it does not fit. */
    public boolean addHeat(boolean superheated, int ticks) {
        int room = superheated ? SUPER_CAPACITY * factor - superHeat : HEAT_CAPACITY * factor - heat;
        if (room < ticks)
            return false;
        if (superheated)
            superHeat += ticks;
        else
            heat += ticks;
        setChanged();
        sendData();
        return true;
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide)
            return;
        BlockState below = level.getBlockState(worldPosition.below());
        HeatLevel source = below.getBlock() instanceof ForgeHearthBlock ? HeatLevel.NONE
            : BasinBlockEntity.getHeatLevelOf(below);
        HeatLevel out = HeatLevel.NONE;
        boolean changed = false;
        if (HeatCondition.HEATED.testBlazeBurner(source)) {
            out = source == HeatLevel.SEETHING ? HeatLevel.SEETHING : HeatLevel.KINDLED;
            changed = charge(source == HeatLevel.SEETHING);
        } else if (heat > 0 || superHeat > 0) {
            if (checkCooldown-- <= 0) {
                checkCooldown = 9;
                demand = findDemand();
            }
            if (demand == HeatCondition.SUPERHEATED && superHeat > 0) {
                out = HeatLevel.SEETHING;
                superHeat--;
                changed = true;
            } else if (demand == HeatCondition.HEATED) {
                out = HeatLevel.KINDLED;
                if (heat > 0)
                    heat--;
                else
                    superHeat--;
                changed = true;
            }
        }
        BlockState state = getBlockState();
        if (state.getValue(BlazeBurnerBlock.HEAT_LEVEL) != out)
            level.setBlock(worldPosition, state.setValue(BlazeBurnerBlock.HEAT_LEVEL, out), 3);
        if (changed) {
            setChanged();
            if (syncCooldown-- <= 0) {
                syncCooldown = 19;
                sendData();
            }
        }
    }

    private boolean charge(boolean superheated) {
        if (superheated && superHeat < SUPER_CAPACITY * factor) {
            superHeat = Math.min(SUPER_CAPACITY * factor, superHeat + factor);
            return true;
        }
        if (heat >= HEAT_CAPACITY * factor)
            return false;
        heat = Math.min(HEAT_CAPACITY * factor, heat + factor);
        return true;
    }

    private HeatCondition findDemand() {
        if (level.getBlockEntity(worldPosition.above()) instanceof FluidTankBlockEntity tank) {
            FluidTankBlockEntity controller = tank.getControllerBE();
            return controller != null && controller.boiler != null && controller.boiler.attachedEngines > 0
                ? HeatCondition.HEATED : HeatCondition.NONE;
        }
        return level.getBlockEntity(worldPosition.above()) instanceof HeatDemander machine
            ? machine.heatDemand() : HeatDemand.required(level, worldPosition);
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putInt("Heat", heat);
        tag.putInt("SuperHeat", superHeat);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        heat = tag.getInt("Heat");
        superHeat = tag.getInt("SuperHeat");
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.translatable("createevenmorerecipes.forge_hearth.heat", heat / 20,
            HEAT_CAPACITY * factor / 20).withStyle(ChatFormatting.GOLD));
        tooltip.add(Component.translatable("createevenmorerecipes.forge_hearth.superheat", superHeat / 20,
            SUPER_CAPACITY * factor / 20).withStyle(ChatFormatting.AQUA));
        return true;
    }
}
