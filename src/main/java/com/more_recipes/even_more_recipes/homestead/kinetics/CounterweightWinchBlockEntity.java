package com.more_recipes.even_more_recipes.homestead.kinetics;

import java.util.List;

import com.simibubi.create.content.kinetics.base.GeneratingKineticBlockEntity;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Stores kinetic energy up to 1600 ticks (80 s) when unpowered and driven;
 * releases 256 SU at 16 RPM when powered by redstone.
 */
public class CounterweightWinchBlockEntity extends GeneratingKineticBlockEntity {

    public static final int MAX_CHARGE = 1600;
    private int storedCharge = 0;

    public CounterweightWinchBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public void onModeChanged() {
        updateGeneratedRotation();
        notifyUpdate();
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide) return;

        boolean powered = getBlockState().getValue(CounterweightWinchBlock.POWERED);
        if (powered) {
            if (storedCharge > 0) {
                storedCharge--;
                if (storedCharge == 0) {
                    updateGeneratedRotation();
                }
                if (storedCharge % 20 == 0) {
                    setChanged();
                    sendData();
                }
            }
        } else {
            float spd = Math.abs(getSpeed());
            if (spd > 0 && storedCharge < MAX_CHARGE && !isOverStressed()) {
                int gain = Math.max(1, Math.round(spd / 16.0f));
                int next = Math.min(MAX_CHARGE, storedCharge + gain);
                if (next != storedCharge) {
                    storedCharge = next;
                    if (storedCharge % 20 == 0 || storedCharge == MAX_CHARGE) {
                        setChanged();
                        sendData();
                    }
                }
            }
        }
    }

    @Override
    public float getGeneratedSpeed() {
        if (!getBlockState().getValue(CounterweightWinchBlock.POWERED) || storedCharge <= 0) {
            return 0;
        }
        return 16.0f;
    }

    @Override
    public float calculateStressApplied() {
        if (getBlockState().getValue(CounterweightWinchBlock.POWERED)) {
            return 0;
        }
        return super.calculateStressApplied();
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putInt("StoredCharge", storedCharge);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        storedCharge = tag.getInt("StoredCharge");
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        boolean superAdded = super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        int pct = Math.round((storedCharge * 100.0f) / MAX_CHARGE);
        boolean powered = getBlockState().getValue(CounterweightWinchBlock.POWERED);
        tooltip.add(Component.literal("    ").append(
            Component.translatable("createevenmorerecipes.homestead.winch.charge", pct,
                powered ? Component.translatable("createevenmorerecipes.homestead.winch.releasing")
                        : Component.translatable("createevenmorerecipes.homestead.winch.winding"))
                .withStyle(ChatFormatting.GOLD)));
        return true || superAdded;
    }
}
