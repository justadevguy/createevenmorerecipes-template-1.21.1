package com.more_recipes.even_more_recipes.fluids3.earth;

import java.util.function.Supplier;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.fluids.crude.OilDeposits;
import com.more_recipes.even_more_recipes.fluids3.earth.EarthDeposit.AquiferType;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.chunk.LevelChunk;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

/**
 * Aquifers and geothermal fields (Fluid Expansion III, Earth Fluids). Like the oil deposits every chunk deterministically
 * has (or has not) each of them, rolled from the world seed and the chunk position with its own mixing constant, so the oil
 * of a seed never changes. The result lives in a chunk attachment that is written when a well first touches the chunk;
 * {@link #peek} and {@link #roll} never load or write.
 * <p>Aquifer: 1 chunk in 4 (1 in 2 in {@link #AQUIFER_RICH} biomes), 100-400 B, richness 0.5-1.5, recharges
 * {@value #RECHARGE_PER_SECOND} mB per second up to its capacity. Geothermal: 1 chunk in 14 (1 in 4 in
 * {@link #GEOTHERMAL_RICH} biomes), never runs dry.
 */
public final class EarthDeposits {

    public static final TagKey<Biome> AQUIFER_RICH = tag("aquifer_rich");
    public static final TagKey<Biome> GEOTHERMAL_RICH = tag("geothermal_rich");

    public static final double RECHARGE_PER_SECOND = 2.0;
    public static final int MIN_BUCKETS = 100;
    public static final int MAX_BUCKETS = 400;

    private static final long MIX = 0xC2B2AE3D27D4EB4FL;

    static final DeferredRegister<AttachmentType<?>> ATTACHMENTS =
        DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, CreateEvenMoreRecipes.MODID);

    public static final Supplier<AttachmentType<EarthDeposit>> DEPOSIT = ATTACHMENTS.register("earth_deposit",
        () -> AttachmentType.builder(() -> EarthDeposit.NONE).serialize(EarthDeposit.CODEC).build());

    private EarthDeposits() {}

    private static TagKey<Biome> tag(String name) {
        return TagKey.create(Registries.BIOME, ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, name));
    }

    /** The deposits a chunk has, from the seed alone. A fresh aquifer starts full (stamp 0 means "full as of now"). */
    public static EarthDeposit roll(long seed, ChunkPos pos, Holder<Biome> centreBiome) {
        RandomSource random = RandomSource.create(seed ^ (pos.toLong() * MIX));
        boolean geoRich = centreBiome.is(GEOTHERMAL_RICH);
        int aquifer = -1;
        long capacity = 0;
        float richness = 1f;
        if (random.nextInt(centreBiome.is(AQUIFER_RICH) ? 2 : 4) == 0) {
            int[] weights = new int[AquiferType.values().length];
            int total = 0;
            for (AquiferType t : AquiferType.values()) {
                int w = t.weight;
                if (t == AquiferType.BRINE && (centreBiome.is(BiomeTags.IS_OCEAN) || centreBiome.is(BiomeTags.IS_BEACH))) w *= 4;
                if ((t == AquiferType.SULFUR || t == AquiferType.WARM) && geoRich) w *= 3;
                if (t == AquiferType.HARD && centreBiome.is(BiomeTags.IS_BADLANDS)) w *= 2;
                weights[t.ordinal()] = w;
                total += w;
            }
            int pick = random.nextInt(total);
            for (int i = 0; i < weights.length; i++) {
                pick -= weights[i];
                if (pick < 0) {
                    aquifer = i;
                    break;
                }
            }
            capacity = (MIN_BUCKETS + random.nextInt(MAX_BUCKETS - MIN_BUCKETS + 1)) * 1000L;
            richness = 0.5f + random.nextFloat();
        }
        int geo = 0;
        float geoRichness = 1f;
        if (random.nextInt(geoRich ? 4 : 14) == 0) {
            float kind = random.nextFloat();
            geo = kind < 0.6f ? 1 : kind < 0.85f ? 2 : 3;
            geoRichness = 0.5f + random.nextFloat();
        }
        return new EarthDeposit(aquifer, capacity, capacity, 0, richness, geo, geoRichness);
    }

    /** The chunk's deposits as they stand now, without loading the chunk or writing anything. */
    public static EarthDeposit peek(ServerLevel level, ChunkPos pos) {
        LevelChunk chunk = level.getChunkSource().getChunkNow(pos.x, pos.z);
        if (chunk != null && chunk.hasData(DEPOSIT.get()))
            return chunk.getData(DEPOSIT.get());
        return roll(level.getSeed(), pos, OilDeposits.centreBiome(level, pos));
    }

    /** The chunk's deposits, rolled and stored on first touch. */
    public static EarthDeposit get(ServerLevel level, LevelChunk chunk) {
        if (chunk.hasData(DEPOSIT.get()))
            return chunk.getData(DEPOSIT.get());
        EarthDeposit deposit = roll(level.getSeed(), chunk.getPos(), OilDeposits.centreBiome(level, chunk.getPos()));
        set(chunk, deposit);
        return deposit;
    }

    public static void set(LevelChunk chunk, EarthDeposit deposit) {
        chunk.setData(DEPOSIT.get(), deposit);
        chunk.setUnsaved(true);
    }

    /** Water in the aquifer now: what was left plus the recharge since the stamp, capped at the capacity. */
    public static long waterNow(EarthDeposit deposit, long gameTime) {
        if (!deposit.hasAquifer())
            return 0;
        if (deposit.stamp() == 0 && deposit.remainingMb() >= deposit.capacityMb())
            return deposit.capacityMb();
        long recharged = (long) ((Math.max(0, gameTime - deposit.stamp()) / 20.0) * RECHARGE_PER_SECOND);
        return Math.min(deposit.capacityMb(), deposit.remainingMb() + recharged);
    }

    /** Takes up to {@code wantMb} out of the aquifer; returns how much came out (whole mB). */
    public static int drain(ServerLevel level, LevelChunk chunk, int wantMb) {
        EarthDeposit deposit = get(level, chunk);
        if (!deposit.hasAquifer() || wantMb <= 0)
            return 0;
        long now = level.getGameTime();
        long water = waterNow(deposit, now);
        int taken = (int) Math.min(wantMb, water);
        set(chunk, deposit.withWater(water - taken, Math.max(1, now)));
        return taken;
    }
}
