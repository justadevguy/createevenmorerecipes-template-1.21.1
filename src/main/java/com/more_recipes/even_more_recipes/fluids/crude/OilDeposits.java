package com.more_recipes.even_more_recipes.fluids.crude;

import java.util.function.Supplier;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;

import net.minecraft.core.Holder;
import net.minecraft.core.QuartPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.chunk.LevelChunk;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

/**
 * Oil deposits (Fluid Expansion F2). Every chunk deterministically has (or has not) a deposit, rolled from the world seed
 * and the chunk position: 1 in 6, or 1 in 3 when the biome at the chunk's centre is in {@link #OIL_RICH}. The deposit
 * lives in a chunk attachment that is only written once a well touches the chunk, so {@link #has}, {@link #roll} and
 * {@link #peek} work without loading anything and never write.
 */
public final class OilDeposits {

    public static final TagKey<Biome> OIL_RICH =
        TagKey.create(Registries.BIOME, ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "oil_rich"));

    /** Share of the normal rate a drained deposit still gives, forever. */
    public static final double TRICKLE = 0.1;
    public static final int MIN_BUCKETS = 50;
    public static final int MAX_BUCKETS = 500;
    public static final float SOUR_CHANCE = 0.35f;
    /** Y of the biome sample at the chunk centre. */
    public static final int BIOME_Y = 63;

    private static final long MIX = 0x9E3779B97F4A7C15L;

    static final DeferredRegister<AttachmentType<?>> ATTACHMENTS =
        DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, CreateEvenMoreRecipes.MODID);

    public static final Supplier<AttachmentType<OilDeposit>> DEPOSIT = ATTACHMENTS.register("oil_deposit",
        () -> AttachmentType.builder(() -> OilDeposit.NONE).serialize(OilDeposit.CODEC).build());

    private OilDeposits() {}

    /** The deposit a chunk has, rolled from the seed alone (no chunk, no write). */
    public static OilDeposit roll(long seed, ChunkPos pos, Holder<Biome> centreBiome) {
        RandomSource random = RandomSource.create(seed ^ (pos.toLong() * MIX));
        int odds = centreBiome.is(OIL_RICH) ? 3 : 6;
        if (random.nextInt(odds) != 0)
            return OilDeposit.NONE;
        int buckets = MIN_BUCKETS + random.nextInt(MAX_BUCKETS - MIN_BUCKETS + 1);
        float richness = 0.5f + random.nextFloat();
        boolean sour = random.nextFloat() < SOUR_CHANCE;
        return new OilDeposit(buckets, buckets * 1000L, sour, richness);
    }

    /** True if the chunk has a deposit: for world gen, where the chunk is not loaded as a level chunk. */
    public static boolean has(long seed, ChunkPos pos, Holder<Biome> centreBiome) {
        return roll(seed, pos, centreBiome).exists();
    }

    /** The biome at the chunk's centre from the biome source, which needs no chunk. */
    public static Holder<Biome> centreBiome(ServerLevel level, ChunkPos pos) {
        var chunkSource = level.getChunkSource();
        return chunkSource.getGenerator().getBiomeSource().getNoiseBiome(QuartPos.fromBlock(pos.getMiddleBlockX()),
            QuartPos.fromBlock(BIOME_Y), QuartPos.fromBlock(pos.getMiddleBlockZ()), chunkSource.randomState().sampler());
    }

    /** The chunk's deposit as it stands now, without loading the chunk or writing anything. */
    public static OilDeposit peek(ServerLevel level, ChunkPos pos) {
        LevelChunk chunk = level.getChunkSource().getChunkNow(pos.x, pos.z);
        if (chunk != null && chunk.hasData(DEPOSIT.get()))
            return chunk.getData(DEPOSIT.get());
        return roll(level.getSeed(), pos, centreBiome(level, pos));
    }

    /** The chunk's deposit, generated and stored on first touch. Loads the chunk. */
    public static OilDeposit get(ServerLevel level, ChunkPos pos) {
        return get(level, level.getChunk(pos.x, pos.z));
    }

    public static OilDeposit get(ServerLevel level, LevelChunk chunk) {
        if (chunk.hasData(DEPOSIT.get()))
            return chunk.getData(DEPOSIT.get());
        OilDeposit deposit = roll(level.getSeed(), chunk.getPos(), centreBiome(level, chunk.getPos()));
        chunk.setData(DEPOSIT.get(), deposit);
        chunk.setUnsaved(true);
        return deposit;
    }

    /** Stores a deposit (tests, commands). */
    public static void set(ServerLevel level, LevelChunk chunk, OilDeposit deposit) {
        chunk.setData(DEPOSIT.get(), deposit);
        chunk.setUnsaved(true);
    }

    /**
     * Takes up to {@code wantMb} out of the chunk's deposit and returns how much came out. A non-empty deposit gives the
     * full amount until it runs dry; an empty one gives {@link #TRICKLE} of it and stays empty (see {@link #factor}). Pass whole
     * mB: the deposit loses {@code (long) taken}.
     */
    public static double drain(ServerLevel level, LevelChunk chunk, double wantMb) {
        OilDeposit deposit = get(level, chunk);
        if (!deposit.exists() || wantMb <= 0)
            return 0;
        if (deposit.remainingMb() <= 0)
            return wantMb * TRICKLE;
        double taken = Math.min(wantMb, (double) deposit.remainingMb());
        long left = Math.max(0, deposit.remainingMb() - (long) taken);
        set(level, chunk, new OilDeposit(deposit.capacityBuckets(), left, deposit.sour(), deposit.richness()));
        return taken;
    }

    /** Rate factor of a deposit: 1 while it has oil, {@link #TRICKLE} once drained. */
    public static double factor(OilDeposit deposit) {
        return deposit.remainingMb() > 0 ? 1.0 : TRICKLE;
    }
}
