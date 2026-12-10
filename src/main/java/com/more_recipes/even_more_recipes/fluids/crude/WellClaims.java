package com.more_recipes.even_more_recipes.fluids.crude;

import java.util.HashMap;
import java.util.Map;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;

/**
 * One active Wellhead per chunk. A Wellhead claims its chunk while it pumps; the claim lapses when it has not pumped for
 * {@value #LAPSE} ticks, when the block entity is gone or when its chunk is not loaded, so nothing needs releasing on
 * removal or unload. Server side only.
 */
public final class WellClaims {

    public static final int LAPSE = 200;

    private record Key(ResourceKey<Level> dimension, long chunk) {}

    private record Claim(BlockPos pos, long lastActive) {}

    private static final Map<Key, Claim> CLAIMS = new HashMap<>();

    private WellClaims() {}

    /** True if {@code pos} holds (or now takes) the claim on its chunk. */
    public static boolean claim(ServerLevel level, BlockPos pos) {
        return claim(level, pos, new ChunkPos(pos));
    }

    /** As {@link #claim(ServerLevel, BlockPos)} for a well that drains another chunk than its own (the Offshore Wellhead). */
    public static boolean claim(ServerLevel level, BlockPos pos, ChunkPos chunkPos) {
        Key key = new Key(level.dimension(), chunkPos.toLong());
        long now = level.getGameTime();
        Claim current = CLAIMS.get(key);
        if (current != null && !current.pos().equals(pos) && stillValid(level, current, now))
            return false;
        CLAIMS.put(key, new Claim(pos.immutable(), now));
        return true;
    }

    /** Who holds the claim on the chunk right now, or null. */
    public static BlockPos holder(ServerLevel level, ChunkPos chunk) {
        Claim current = CLAIMS.get(new Key(level.dimension(), chunk.toLong()));
        return current != null && stillValid(level, current, level.getGameTime()) ? current.pos() : null;
    }

    private static boolean stillValid(ServerLevel level, Claim claim, long now) {
        if (now - claim.lastActive() > LAPSE || now < claim.lastActive())
            return false;
        LevelChunk chunk = level.getChunkSource().getChunkNow(claim.pos().getX() >> 4, claim.pos().getZ() >> 4);
        return chunk != null && chunk.getBlockEntity(claim.pos()) instanceof WellheadBlockEntity be && !be.isRemoved();
    }
}
