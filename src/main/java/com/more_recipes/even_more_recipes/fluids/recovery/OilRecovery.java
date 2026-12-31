package com.more_recipes.even_more_recipes.fluids.recovery;

import java.util.function.Supplier;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;

import net.minecraft.world.level.chunk.LevelChunk;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

/**
 * What the Injection Well has done to one chunk: the mB of oil it has put back into the shallow deposit and into the deep
 * reservoir (each capped at {@link #SHARE} of the capacity, once), and until when steam is heating the chunk.
 */
public record OilRecovery(long shallowRestored, long deepRestored, long steamUntil) {

    /** The share of a deposit's capacity that injection can bring back. */
    public static final double SHARE = 0.3;
    /** Ticks one injection of steam keeps a heavy deposit warm. */
    public static final int STEAM_TICKS = 40;

    public static final OilRecovery NONE = new OilRecovery(0, 0, 0);

    public static final Codec<OilRecovery> CODEC = RecordCodecBuilder.create(i -> i.group(
        Codec.LONG.optionalFieldOf("shallow", 0L).forGetter(OilRecovery::shallowRestored),
        Codec.LONG.optionalFieldOf("deep", 0L).forGetter(OilRecovery::deepRestored),
        Codec.LONG.optionalFieldOf("steam_until", 0L).forGetter(OilRecovery::steamUntil)).apply(i, OilRecovery::new));

    static final DeferredRegister<AttachmentType<?>> ATTACHMENTS =
        DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, CreateEvenMoreRecipes.MODID);

    public static final Supplier<AttachmentType<OilRecovery>> TYPE = ATTACHMENTS.register("oil_recovery",
        () -> AttachmentType.builder(() -> NONE).serialize(CODEC).build());

    public static OilRecovery get(LevelChunk chunk) {
        return chunk.hasData(TYPE.get()) ? chunk.getData(TYPE.get()) : NONE;
    }

    public static void set(LevelChunk chunk, OilRecovery value) {
        chunk.setData(TYPE.get(), value);
        chunk.setUnsaved(true);
    }

    /** The oil in mB that can ever be put back into a deposit of this size. */
    public static long budget(int capacityBuckets) {
        return (long) (capacityBuckets * 1000L * SHARE);
    }

    public boolean steamed(long now) {
        return steamUntil > now;
    }
}
