package com.more_recipes.even_more_recipes.hardware.kinetic;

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
 * Torsion Spring Accumulator BE: winds up from an external shaft when unpowered, and outputs a
 * Redstone-triggered kinetic burst when powered.
 */
public class TorsionSpringBlockEntity extends GeneratingKineticBlockEntity {

    private int storedTicks;
    private boolean discharging;

    public TorsionSpringBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    private TorsionSpringBlock.Tier tier() {
        return getBlockState().getBlock() instanceof TorsionSpringBlock b ? b.tier() : TorsionSpringBlock.Tier.IRON;
    }

    public void onRedstoneChanged() {
        boolean powered = getBlockState().getValue(TorsionSpringBlock.POWERED);
        boolean shouldDischarge = powered && storedTicks > 0;
        if (shouldDischarge != discharging) {
            discharging = shouldDischarge;
            updateGeneratedRotation();
        }
    }

    @Override
    public float getGeneratedSpeed() {
        if (!discharging || storedTicks <= 0) {
            return 0;
        }
        return tier().outputSpeed;
    }

    @Override
    public float calculateAddedStressCapacity() {
        if (!discharging || storedTicks <= 0) {
            return 0;
        }
        return tier().outputCapacity;
    }

    @Override
    public float calculateStressApplied() {
        if (discharging || storedTicks >= tier().maxTicks) {
            return 0;
        }
        return tier().chargeImpact;
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide) {
            return;
        }
        TorsionSpringBlock.Tier t = tier();
        boolean powered = getBlockState().getValue(TorsionSpringBlock.POWERED);

        if (powered) {
            if (storedTicks > 0) {
                if (!discharging) {
                    discharging = true;
                    updateGeneratedRotation();
                }
                storedTicks--;
                if (storedTicks == 0) {
                    discharging = false;
                    updateGeneratedRotation();
                }
                if (storedTicks % 20 == 0) {
                    notifyUpdate();
                }
            }
        } else {
            if (discharging) {
                discharging = false;
                updateGeneratedRotation();
            }
            if (!isOverStressed() && Math.abs(getSpeed()) >= 1 && storedTicks < t.maxTicks) {
                int gain = Math.max(1, (int) (Math.abs(getSpeed()) / 32f));
                int prev = storedTicks;
                storedTicks = Math.min(t.maxTicks, storedTicks + gain);
                if (storedTicks == t.maxTicks && prev < t.maxTicks) {
                    getOrCreateNetwork().updateStressFor(this, calculateStressApplied());
                    notifyUpdate();
                } else if (storedTicks % 20 == 0) {
                    notifyUpdate();
                }
            }
        }
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        boolean added = super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        int pct = Math.round(100f * storedTicks / tier().maxTicks);
        tooltip.add(Component.literal("    ")
            .append(Component.translatable("createevenmorerecipes.hardware.torsion_charge", pct)
                .withStyle(ChatFormatting.GOLD)));
        return true;
    }

    @Override
    protected void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(compound, registries, clientPacket);
        compound.putInt("StoredTicks", storedTicks);
        compound.putBoolean("Discharging", discharging);
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(compound, registries, clientPacket);
        storedTicks = compound.getInt("StoredTicks");
        discharging = compound.getBoolean("Discharging");
    }
}
