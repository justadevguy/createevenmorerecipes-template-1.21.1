package com.more_recipes.even_more_recipes.travel.walk;

import java.util.List;

import com.simibubi.create.content.kinetics.base.KineticBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** Remembers the destination picked by sneak-clicking, and sends riders off. */
public class TubeStationBlockEntity extends KineticBlockEntity {

    private BlockPos choice;

    public TubeStationBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    /** The chosen destination's place in {@code paths}, or the nearest (0). */
    private int chosen(List<List<BlockPos>> paths) {
        for (int i = 0; i < paths.size(); i++)
            if (paths.get(i).getLast().equals(choice))
                return i;
        return 0;
    }

    private void announce(ServerPlayer player, List<List<BlockPos>> paths, int index) {
        BlockPos to = paths.get(index).getLast();
        BlockPos diff = to.subtract(worldPosition);
        Direction heading = Direction.getNearest(diff.getX(), 0, diff.getZ());
        say(player, "destination", index + 1, paths.size(), paths.get(index).size() - 1,
            Component.translatable(Walks.TEXT + "heading." + heading.getName()), to.getY());
    }

    private static void say(ServerPlayer player, String key, Object... args) {
        player.displayClientMessage(Component.translatable(Walks.TEXT + key, args), true);
    }

    public void cycle(ServerPlayer player) {
        List<List<BlockPos>> paths = TubeRoutes.from(level, worldPosition);
        if (paths.isEmpty()) {
            say(player, "no_station");
            return;
        }
        int next = (chosen(paths) + 1) % paths.size();
        choice = paths.get(next).getLast();
        setChanged();
        announce(player, paths, next);
    }

    public void depart(ServerPlayer player) {
        if (player.isPassenger())
            return;
        if (getSpeed() == 0 || isOverStressed()) {
            say(player, "no_power");
            return;
        }
        List<List<BlockPos>> paths = TubeRoutes.from(level, worldPosition);
        if (paths.isEmpty()) {
            say(player, "no_station");
            return;
        }
        int index = chosen(paths);
        announce(player, paths, index);
        TubeRideEntity.spawn(level, paths.get(index), Math.clamp(Math.abs(getSpeed()) / 128f, 0.2f, 1.5f), player);
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        if (choice != null)
            tag.putLong("Choice", choice.asLong());
        super.write(tag, registries, clientPacket);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        choice = tag.contains("Choice") ? BlockPos.of(tag.getLong("Choice")) : null;
        super.read(tag, registries, clientPacket);
    }
}
