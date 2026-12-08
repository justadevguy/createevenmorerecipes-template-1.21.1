package com.more_recipes.even_more_recipes.quartz.citrine.tower;

import java.util.List;
import java.util.Objects;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.utility.CreateLang;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * A Heliostat. Every {@link #INTERVAL} ticks, if the sky is open above it, it keeps its Solar Receiver (the cached
 * position; a new one is only searched for when the cached one is gone) and reports to it. The renderer reads the
 * synced receiver position to aim the mirror, and only while the heliostat is working.
 */
public class HeliostatBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation {

    public static final int INTERVAL = 40;

    /** The receiver this heliostat is linked to (kept even while the sky is blocked), or null. */
    private BlockPos receiver;
    /** True while the heliostat has open sky and a receiver (synced: the mirror turns only then). */
    private boolean working;

    public HeliostatBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        setLazyTickRate(INTERVAL);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {}

    /** Where the mirror points, or null when it is idle (no receiver, or no open sky). Client side. */
    public BlockPos target() {
        return working ? receiver : null;
    }

    @Override
    public void lazyTick() {
        super.lazyTick();
        if (level == null || level.isClientSide)
            return;
        boolean sky = level.canSeeSky(worldPosition.above());
        SolarReceiverBlockEntity found = null;
        if (receiver != null)
            found = SolarReceiverBlockEntity.at(level, receiver);
        // Only a vanished receiver is replaced (a cheap registry lookup, no block scan).
        if (found == null && sky)
            found = SolarReceiverBlockEntity.find(level, worldPosition);
        BlockPos newReceiver = found != null ? found.getBlockPos() : null;
        boolean newWorking = sky && found != null;
        if (newWorking)
            found.report(worldPosition, level.getGameTime());
        if (!Objects.equals(newReceiver, receiver) || newWorking != working) {
            receiver = newReceiver;
            working = newWorking;
            notifyUpdate();
        }
    }

    @Override
    protected void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(compound, registries, clientPacket);
        if (receiver != null)
            compound.putLong("Receiver", receiver.asLong());
        compound.putBoolean("Working", working);
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(compound, registries, clientPacket);
        receiver = compound.contains("Receiver") ? BlockPos.of(compound.getLong("Receiver")) : null;
        working = compound.getBoolean("Working");
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(Component.translatable("block.createevenmorerecipes.heliostat")));
        String key = working ? "working" : receiver == null ? "no_receiver" : "no_sky";
        CreateLang.builder()
            .add(Component.translatable("createevenmorerecipes.heliostat.status").withStyle(ChatFormatting.GRAY))
            .space()
            .add(Component.translatable("createevenmorerecipes.heliostat.status." + key)
                .withStyle(working ? ChatFormatting.GOLD : ChatFormatting.RED))
            .forGoggles(tooltip, 1);
        return true;
    }
}
