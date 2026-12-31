package com.more_recipes.even_more_recipes.maintenance.cap;

import java.util.List;

import com.more_recipes.even_more_recipes.maintenance.BuffChannel;
import com.more_recipes.even_more_recipes.maintenance.BuffGrade;
import com.more_recipes.even_more_recipes.maintenance.BuffGrades;
import com.more_recipes.even_more_recipes.maintenance.MachineBuffs;
import com.simibubi.create.content.kinetics.KineticNetwork;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Overclock Governor: while turning (and not overstressed), every {@value #PULSE_TICKS} ticks it grants the GOVERNOR
 * channel ({@link BuffGrades#GOVERNOR}: speed cap +1) for {@value #GRANT_TICKS} ticks to every machine of its kinetic
 * network within {@value #RANGE} blocks. The channel lasts at most 400 ticks, so a stopped or broken Governor's lift
 * runs out within 20 seconds. Several Governors on one network refresh the same channel: only one counts (the best
 * grade wins). The Cryo Governor (Booster Fluids) grants {@link BuffGrades#CRYO_GOVERNOR} (cap +1.5) to the whole network
 * with no range limit.
 */
public class OverclockGovernorBlockEntity extends KineticBlockEntity {

    public static final int PULSE_TICKS = 100;
    public static final int GRANT_TICKS = 200;
    public static final int RANGE = 32;

    private int governed;
    // Assigned after super(): Create's constructor runs before this class's fields exist.
    private final boolean cryo;

    public OverclockGovernorBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        this(type, pos, state, false);
    }

    public OverclockGovernorBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, boolean cryo) {
        super(type, pos, state);
        this.cryo = cryo;
    }

    public boolean isCryo() {
        return cryo;
    }

    public int governed() {
        return governed;
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide || Math.floorMod(level.getGameTime() + worldPosition.hashCode(), PULSE_TICKS) != 0)
            return;
        int count = 0;
        if (getSpeed() != 0 && !isOverStressed() && hasNetwork()) {
            KineticNetwork network = getOrCreateNetwork();
            long range = cryo ? Long.MAX_VALUE : (long) RANGE * RANGE;
            BuffGrade grade = cryo ? BuffGrades.CRYO_GOVERNOR : BuffGrades.GOVERNOR;
            for (KineticBlockEntity member : network.members.keySet()) {
                if (member == this || member.isRemoved() || member.getBlockPos().distSqr(worldPosition) > range
                    || !MachineBuffs.accepts(member, BuffChannel.GOVERNOR))
                    continue;
                MachineBuffs.apply(member, grade, GRANT_TICKS);
                count++;
            }
        }
        if (count != governed) {
            governed = count;
            sendData();
        }
    }

    @Override
    protected void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        compound.putInt("Governed", governed);
        super.write(compound, registries, clientPacket);
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        governed = compound.getInt("Governed");
        super.read(compound, registries, clientPacket);
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        tooltip.add(Component.literal("    ").append(Component.translatable(
            cryo ? "createevenmorerecipes.maintenance.governor.governed_network"
                : "createevenmorerecipes.maintenance.governor.governed", governed, RANGE)).withStyle(ChatFormatting.GOLD));
        return true;
    }
}
