package com.more_recipes.even_more_recipes.quartz.citrine;

import java.util.List;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.utility.CreateLang;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Decides every {@value #CHECK_INTERVAL} ticks ({@code lazyTick}) whether the sun heats this block: it is day, it is
 * not raining at the block, and at least {@value #OPEN_SIDES} of the four blocks beside it have sky light 15. The
 * block state is only written when the answer changes.
 */
public class SolarConcentratorBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation {

    public static final int CHECK_INTERVAL = 40;
    public static final int OPEN_SIDES = 2;

    /** Why the block is (not) heating, for the goggle text. */
    public enum Status { ACTIVE, NIGHT, RAIN, SHADED }

    private Status status = Status.SHADED;

    public SolarConcentratorBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        setLazyTickRate(CHECK_INTERVAL);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {}

    public Status status() {
        return status;
    }

    @Override
    public void lazyTick() {
        super.lazyTick();
        if (level == null || level.isClientSide)
            return;
        Status now = evaluate();
        setLit(now == Status.ACTIVE);
        if (now != status) {
            status = now;
            notifyUpdate();
        }
    }

    private Status evaluate() {
        if (!level.isDay())
            return Status.NIGHT;
        if (level.isRainingAt(worldPosition.above()))
            return Status.RAIN;
        int open = 0;
        for (Direction side : Direction.Plane.HORIZONTAL)
            if (level.getBrightness(LightLayer.SKY, worldPosition.relative(side)) == 15)
                open++;
        return open >= OPEN_SIDES ? Status.ACTIVE : Status.SHADED;
    }

    private void setLit(boolean lit) {
        BlockState state = getBlockState();
        if (!(state.getBlock() instanceof SolarConcentratorBlock) || SolarConcentratorBlock.isLit(state) == lit)
            return;
        level.setBlock(worldPosition, state.setValue(BlazeBurnerBlock.HEAT_LEVEL, lit ? HeatLevel.KINDLED : HeatLevel.NONE), 3);
    }

    @Override
    protected void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(compound, registries, clientPacket);
        if (clientPacket)
            compound.putInt("Status", status.ordinal());
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(compound, registries, clientPacket);
        if (clientPacket)
            status = Status.values()[Math.max(0, Math.min(compound.getInt("Status"), Status.values().length - 1))];
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(Component.translatable("block.createevenmorerecipes.solar_concentrator")));
        ChatFormatting color = status == Status.ACTIVE ? ChatFormatting.GOLD
            : status == Status.SHADED ? ChatFormatting.YELLOW : ChatFormatting.RED;
        CreateLang.builder()
            .add(Component.translatable("createevenmorerecipes.solar_concentrator.status").withStyle(ChatFormatting.GRAY))
            .space()
            .add(Component.translatable("createevenmorerecipes.solar_concentrator.status." + status.name().toLowerCase()).withStyle(color))
            .forGoggles(tooltip, 1);
        return true;
    }
}
