package com.more_recipes.even_more_recipes.fluids.drilling;

import java.util.function.Supplier;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.fluids.crude.OilDeposits;

import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.chunk.LevelChunk;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

/**
 * The deep reservoirs and well depths, one chunk attachment each. They have their own roll with their own salt, so the
 * shallow deposits of {@link OilDeposits} stay exactly as before.
 */
public final class DeepReservoirs {

    /** One chunk in this many has deep oil (oil-rich biomes: {@link #RICH_ODDS}). */
    public static final int ODDS = 10;
    public static final int RICH_ODDS = 4;
    public static final int MIN_BUCKETS = 300;
    public static final int MAX_BUCKETS = 1500;
    public static final int MIN_DEPTH = 80;
    public static final int MAX_DEPTH = 220;
    public static final int MIN_SHALLOW_DEPTH = 24;
    public static final int MAX_SHALLOW_DEPTH = 56;

    private static final long SALT = 0x5DEE_90B1_7C3A_41F7L;
    private static final long SHALLOW_SALT = 0x1B87_3593_CC9E_2D51L;
    private static final long MIX = 0x9E3779B97F4A7C15L;

    static final DeferredRegister<AttachmentType<?>> ATTACHMENTS =
        DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, CreateEvenMoreRecipes.MODID);

    public static final Supplier<AttachmentType<DeepReservoir>> RESERVOIR = ATTACHMENTS.register("deep_reservoir",
        () -> AttachmentType.builder(() -> DeepReservoir.NONE).serialize(DeepReservoir.CODEC).build());

    private DeepReservoirs() {}

    public static DeepReservoir roll(long seed, ChunkPos pos, Holder<Biome> centreBiome) {
        RandomSource random = RandomSource.create((seed ^ SALT) ^ (pos.toLong() * MIX));
        if (random.nextInt(centreBiome.is(OilDeposits.OIL_RICH) ? RICH_ODDS : ODDS) != 0)
            return DeepReservoir.NONE;
        int buckets = MIN_BUCKETS + random.nextInt(MAX_BUCKETS - MIN_BUCKETS + 1);
        int depth = MIN_DEPTH + random.nextInt(MAX_DEPTH - MIN_DEPTH + 1);
        int pressure = depth + random.nextInt(61);
        boolean sour = random.nextFloat() < 0.5f;
        float richness = 0.75f + random.nextFloat();
        return new DeepReservoir(buckets, buckets * 1000L, depth, pressure, sour, richness, 0, 0, false, false);
    }

    /** Metres down to the chunk's shallow deposit (from the seed alone). */
    public static int shallowDepth(long seed, ChunkPos pos) {
        RandomSource random = RandomSource.create((seed ^ SHALLOW_SALT) ^ (pos.toLong() * MIX));
        return MIN_SHALLOW_DEPTH + random.nextInt(MAX_SHALLOW_DEPTH - MIN_SHALLOW_DEPTH + 1);
    }

    /** The chunk's reservoir, rolled and stored on first touch. */
    public static DeepReservoir get(ServerLevel level, LevelChunk chunk) {
        if (chunk.hasData(RESERVOIR.get()))
            return chunk.getData(RESERVOIR.get());
        DeepReservoir reservoir = roll(level.getSeed(), chunk.getPos(), OilDeposits.centreBiome(level, chunk.getPos()));
        set(chunk, reservoir);
        return reservoir;
    }

    public static void set(LevelChunk chunk, DeepReservoir reservoir) {
        chunk.setData(RESERVOIR.get(), reservoir);
        chunk.setUnsaved(true);
    }

    /** As {@link OilDeposits#drain}: up to {@code wantMb} out, a trickle once empty. */
    public static double drain(ServerLevel level, LevelChunk chunk, double wantMb) {
        DeepReservoir reservoir = get(level, chunk);
        if (!reservoir.exists() || wantMb <= 0)
            return 0;
        if (reservoir.remainingMb() <= 0)
            return wantMb * OilDeposits.TRICKLE;
        double taken = Math.min(wantMb, (double) reservoir.remainingMb());
        set(chunk, reservoir.withRemaining(Math.max(0, reservoir.remainingMb() - (long) taken)));
        return taken;
    }
}
