package com.more_recipes.even_more_recipes.pyro.safety;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.compat.sable.SableCompat;
import com.more_recipes.even_more_recipes.infrastructure.signals.WarningBeaconBlock;
import com.more_recipes.even_more_recipes.pyro.PyroGoggles;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The Fire Control Panel: up to {@link #MAX_LINKS} linked blocks within {@link #RANGE} blocks. Every {@link #INTERVAL} ticks it reads
 * its inputs (any redstone source: Smoke, Heat and Gas Detectors, levers, ...; loaded chunks only): one giving a signal on any side
 * puts the panel in alarm. In alarm it emits redstone 15, drives every linked output for {@link #DRIVE_TICKS} ticks (refreshed each
 * check; {@link FireControl}): Factory Sirens sound, Sprinklers spray whatever their mode, Warning Beacons light. When the alarm ends
 * (or the panel is removed) the outputs go back to their own redstone input.
 */
public class FireControlPanelBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation {

    public static final int MAX_LINKS = 16;
    public static final int RANGE = 32;
    public static final int INTERVAL = 20;
    public static final int DRIVE_TICKS = 60;

    private final List<BlockPos> links = new ArrayList<>();
    private int tripped, inputs, outputs;

    public FireControlPanelBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {}

    public int tripped() {
        return tripped;
    }

    private boolean alarm() {
        return getBlockState().getValue(FireControlPanelBlock.ALARM);
    }

    /** Adds the links of a panel item (duplicates, the panel itself and links out of range are skipped; tells the player). */
    public void addLinks(List<BlockPos> add, Player player) {
        int added = 0, skipped = 0;
        for (BlockPos p : add) {
            if (links.contains(p) || p.equals(worldPosition))
                continue;
            if (links.size() >= MAX_LINKS || SableCompat.distanceSqr(level, p, worldPosition) > (double) RANGE * RANGE) {
                skipped++;
                continue;
            }
            links.add(p.immutable());
            added++;
        }
        if (player != null && (added > 0 || skipped > 0))
            player.displayClientMessage(Component.translatable("createevenmorerecipes.pyro.panel_linked", added, links.size(), MAX_LINKS, skipped), true);
        notifyUpdate();
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide || level.getGameTime() % INTERVAL != 0)
            return;
        int t = 0, in = 0, out = 0;
        List<BlockPos> outs = new ArrayList<>();
        for (BlockPos p : links) {
            if (!level.isLoaded(p))
                continue;
            BlockState s = level.getBlockState(p);
            switch (FireControl.roleOf(s)) {
                case INPUT -> {
                    in++;
                    if (signal(s, p) > 0)
                        t++;
                }
                case OUTPUT -> {
                    out++;
                    outs.add(p);
                }
                default -> {}
            }
        }
        boolean wasAlarm = alarm(), now = t > 0;
        if (now != wasAlarm) {
            level.setBlock(worldPosition, getBlockState().setValue(FireControlPanelBlock.ALARM, now), Block.UPDATE_ALL);
            if (now)
                level.playSound(null, worldPosition, SoundEvents.BELL_BLOCK, SoundSource.BLOCKS, 1f, 1.4f);
            else
                releaseAll();
        }
        if (now) {
            long until = level.getGameTime() + DRIVE_TICKS;
            for (BlockPos p : outs) {
                FireControl.drive(level, p, until);
                BlockState s = level.getBlockState(p);
                if (s.getBlock() instanceof WarningBeaconBlock && !s.getValue(WarningBeaconBlock.LIT))
                    level.setBlock(p, s.setValue(WarningBeaconBlock.LIT, true), Block.UPDATE_ALL);
            }
        }
        if (t != tripped || in != inputs || out != outputs) {
            boolean comparator = t != tripped;
            tripped = t;
            inputs = in;
            outputs = out;
            if (comparator)
                level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
            notifyUpdate();
        }
    }

    private int signal(BlockState s, BlockPos p) {
        int best = 0;
        for (Direction d : Direction.values())
            best = Math.max(best, s.getSignal(level, p, d));
        return best;
    }

    /** Lets every output go: sirens and sprinklers on their next check, Warning Beacons back to their own redstone input now. */
    public void releaseAll() {
        if (level == null || level.isClientSide)
            return;
        for (BlockPos p : links) {
            FireControl.release(level, p);
            if (!level.isLoaded(p))
                continue;
            BlockState s = level.getBlockState(p);
            if (s.getBlock() instanceof WarningBeaconBlock && s.getValue(WarningBeaconBlock.LIT) && !level.hasNeighborSignal(p))
                level.setBlock(p, s.setValue(WarningBeaconBlock.LIT, false), Block.UPDATE_ALL);
        }
    }

    public void report(Player player) {
        player.displayClientMessage(Component.translatable(alarm() ? "createevenmorerecipes.pyro.panel_alarm" : "createevenmorerecipes.pyro.panel_clear",
            inputs, outputs, tripped), true);
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putLongArray("Links", links.stream().mapToLong(BlockPos::asLong).toArray());
        tag.putInt("Tripped", tripped);
        tag.putInt("Inputs", inputs);
        tag.putInt("Outputs", outputs);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        links.clear();
        for (long l : tag.getLongArray("Links"))
            links.add(BlockPos.of(l));
        tripped = tag.getInt("Tripped");
        inputs = tag.getInt("Inputs");
        outputs = tag.getInt("Outputs");
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        PyroGoggles.title(tooltip, "fire_control");
        PyroGoggles.value(tooltip, alarm() ? "panel_state_alarm" : "panel_state_clear", "", alarm() ? ChatFormatting.RED : ChatFormatting.GREEN);
        PyroGoggles.value(tooltip, "panel_links", links.size() + " / " + MAX_LINKS, ChatFormatting.AQUA);
        PyroGoggles.value(tooltip, "panel_inputs", inputs + " (" + tripped + ")", ChatFormatting.GOLD);
        PyroGoggles.value(tooltip, "panel_outputs", outputs, ChatFormatting.GOLD);
        return true;
    }
}
