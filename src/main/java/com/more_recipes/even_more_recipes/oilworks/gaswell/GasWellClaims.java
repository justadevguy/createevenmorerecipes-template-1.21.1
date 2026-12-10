package com.more_recipes.even_more_recipes.oilworks.gaswell;

import java.util.HashMap;
import java.util.Map;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;

/**
 * One active Gas Wellhead per chunk (a separate map from the oil wells' {@code WellClaims}, so a Gas Wellhead and a Pumpjack
 * Wellhead can share a chunk). A claim lapses after {@value #LAPSE} ticks without pumping, or when the block entity is gone.
 */
public final class GasWellClaims {

    public static final int LAPSE = 200;

    private record Key(ResourceKey<Level> dimension, long chunk) {}

    private record Claim(BlockPos pos, long lastActive) {}

    private static final Map<Key, Claim> CLAIMS = new HashMap<>();

    private GasWellClaims() {}

    /** True if {@code pos} holds (or now takes) the claim on its chunk. */
    public static boolean claim(ServerLevel level, BlockPos pos) {
        Key key = new Key(level.dimension(), ChunkPos.asLong(pos));
        long now = level.getGameTime();
        Claim current = CLAIMS.get(key);
        if (current != null && !current.pos().equals(pos) && stillValid(level, current, now))
            return false;
        CLAIMS.put(key, new Claim(pos.immutable(), now));
        return true;
    }

    private static boolean stillValid(ServerLevel level, Claim claim, long now) {
        if (now - claim.lastActive() > LAPSE || now < claim.lastActive())
            return false;
        LevelChunk chunk = level.getChunkSource().getChunkNow(claim.pos().getX() >> 4, claim.pos().getZ() >> 4);
        return chunk != null && chunk.getBlockEntity(claim.pos()) instanceof GasWellheadBlockEntity be && !be.isRemoved();
    }
}
