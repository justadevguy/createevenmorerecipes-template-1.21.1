package com.more_recipes.even_more_recipes.multiblocks;

import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.simibubi.create.content.processing.recipe.ProcessingRecipeParams;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;

/**
 * Create processing recipe params plus {@code "machine"} (the {@link MultiblockDef#id}).
 */
public class GrandMultiblockParams extends ProcessingRecipeParams {

    private record Extras(String machine, int minHatchTier) {
        static final MapCodec<Extras> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            Codec.STRING.fieldOf("machine").forGetter(Extras::machine),
            Codec.INT.optionalFieldOf("min_hatch_tier", 1).forGetter(Extras::minHatchTier)
        ).apply(i, Extras::new));
    }

    public static final MapCodec<GrandMultiblockParams> CODEC = Codec.mapPair(
            ProcessingRecipeParams.codec(GrandMultiblockParams::new), Extras.CODEC)
        .xmap(pair -> {
            GrandMultiblockParams params = pair.getFirst();
            params.machine = pair.getSecond().machine();
            params.minHatchTier = pair.getSecond().minHatchTier();
            return params;
        }, params -> Pair.of(params, new Extras(params.machine, params.minHatchTier)));

    public static final StreamCodec<RegistryFriendlyByteBuf, GrandMultiblockParams> STREAM_CODEC =
        ProcessingRecipeParams.streamCodec(GrandMultiblockParams::new);

    public String machine = "";
    public int minHatchTier = 1;

    @Override
    protected void encode(RegistryFriendlyByteBuf buffer) {
        super.encode(buffer);
        buffer.writeUtf(machine);
        buffer.writeVarInt(minHatchTier);
    }

    @Override
    protected void decode(RegistryFriendlyByteBuf buffer) {
        super.decode(buffer);
        machine = buffer.readUtf();
        minHatchTier = buffer.readVarInt();
    }
}
