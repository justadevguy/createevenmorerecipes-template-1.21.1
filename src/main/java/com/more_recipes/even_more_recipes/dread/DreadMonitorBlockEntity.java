package com.more_recipes.even_more_recipes.dread;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.compat.sable.SableCompat;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.Vec3;

public class DreadMonitorBlockEntity extends SmartBlockEntity {
    private static final int RANGE = 16;

    public DreadMonitorBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
    }

    /** Looked up only when somebody asks: no ticking. */
    private DreadGauntletBlockEntity gauntlet(ServerLevel server) {
        ChunkPos centre = new ChunkPos(worldPosition);
        DreadGauntletBlockEntity best = null;
        double nearest = RANGE * RANGE;
        for (int x = -1; x <= 1; x++)
            for (int z = -1; z <= 1; z++) {
                LevelChunk chunk = server.getChunkSource().getChunkNow(centre.x + x, centre.z + z);
                if (chunk == null)
                    continue;
                for (BlockEntity be : chunk.getBlockEntities().values())
                    if (be instanceof DreadGauntletBlockEntity gauntlet && be.getBlockPos().distSqr(worldPosition) <= nearest) {
                        nearest = be.getBlockPos().distSqr(worldPosition);
                        best = gauntlet;
                    }
            }
        return best;
    }

    public List<MutableComponent> lines() {
        List<MutableComponent> lines = new ArrayList<>();
        if (!(level instanceof ServerLevel server))
            return lines;
        DreadGauntletBlockEntity gauntlet = gauntlet(server);
        if (gauntlet == null)
            lines.add(Component.translatable("createevenmorerecipes.dread.monitor.none"));
        else if (gauntlet.round() > 0)
            lines.add(Component.translatable("createevenmorerecipes.dread.monitor.round", gauntlet.round(), gauntlet.alive().size()));
        else
            lines.add(Component.translatable("createevenmorerecipes.dread.monitor.resting", gauntlet.lastScore()));
        Vec3 at = SableCompat.toGlobal(server, worldPosition, Vec3.atCenterOf(worldPosition));
        ServerPlayer closest = null;
        double nearest = RANGE * RANGE;
        for (ServerPlayer player : server.players()) {
            double distance = SableCompat.distanceSqr(server, player.position(), at);
            if (!player.isSpectator() && distance <= nearest) {
                nearest = distance;
                closest = player;
            }
        }
        if (closest != null) {
            lines.add(Component.translatable("createevenmorerecipes.dread.monitor.best", closest.getDisplayName(),
                closest.getData(DreadSpire.RECORD).getInt("best")));
            lines.add(DreadPacts.describe(closest).copy());
        }
        return lines;
    }
}
