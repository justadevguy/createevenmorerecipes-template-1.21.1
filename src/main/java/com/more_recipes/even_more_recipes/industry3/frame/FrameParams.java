package com.more_recipes.even_more_recipes.industry3.frame;

import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.simibubi.create.content.processing.recipe.ProcessingRecipeParams;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;

/**
 * Create's processing recipe parameters plus the framework's fields: {@code "machine"} (the id of the multiblock that
 * runs the recipe), {@code "min_weight"} (the throughput weight the structure needs) and {@code "special"} (how many
 * SPECIAL segments it needs).
 */
public class FrameParams extends ProcessingRecipeParams {

    private record Extras(String machine, int minWeight, int special) {

        static final MapCodec<Extras> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            Codec.STRING.fieldOf("machine").forGetter(Extras::machine),
            Codec.INT.optionalFieldOf("min_weight", 1).forGetter(Extras::minWeight),
            Codec.INT.optionalFieldOf("special", 0).forGetter(Extras::special)
        ).apply(i, Extras::new));
    }

    public static final MapCodec<FrameParams> CODEC = Codec.mapPair(
            ProcessingRecipeParams.codec(FrameParams::new), Extras.CODEC)
        .xmap(pair -> {
            FrameParams params = pair.getFirst();
            params.machine = pair.getSecond().machine();
            params.minWeight = pair.getSecond().minWeight();
            params.special = pair.getSecond().special();
            return params;
        }, params -> Pair.of(params, new Extras(params.machine, params.minWeight, params.special)));

    public static final StreamCodec<RegistryFriendlyByteBuf, FrameParams> STREAM_CODEC =
        ProcessingRecipeParams.streamCodec(FrameParams::new);

    public String machine = "";
    public int minWeight = 1;
    public int special;

    @Override
    protected void encode(RegistryFriendlyByteBuf buffer) {
        super.encode(buffer);
        buffer.writeUtf(machine);
        buffer.writeVarInt(minWeight);
        buffer.writeVarInt(special);
    }

    @Override
    protected void decode(RegistryFriendlyByteBuf buffer) {
        super.decode(buffer);
        machine = buffer.readUtf();
        minWeight = buffer.readVarInt();
        special = buffer.readVarInt();
    }
}
