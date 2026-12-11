package com.more_recipes.even_more_recipes.fluids2.cask;

import java.util.ArrayList;
import java.util.List;

import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.simibubi.create.content.processing.recipe.ProcessingRecipeParams;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;

/**
 * Create's processing recipe parameters plus the aging recipe's optional {@code "woods"} list (the casks that may run it:
 * {@code oak}, {@code spruce}, {@code dark_oak}, {@code cherry}, {@code acacia}; empty = any cask).
 */
public class AgingParams extends ProcessingRecipeParams {

    public static final MapCodec<AgingParams> CODEC = Codec.mapPair(
            ProcessingRecipeParams.codec(AgingParams::new),
            Codec.STRING.listOf().optionalFieldOf("woods", List.of()))
        .xmap(pair -> {
            pair.getFirst().woods = List.copyOf(pair.getSecond());
            return pair.getFirst();
        }, params -> Pair.of(params, params.woods));

    public static final StreamCodec<RegistryFriendlyByteBuf, AgingParams> STREAM_CODEC =
        ProcessingRecipeParams.streamCodec(AgingParams::new);

    /** The woods whose casks may run the recipe; empty means any. */
    public List<String> woods = List.of();

    @Override
    protected void encode(RegistryFriendlyByteBuf buffer) {
        super.encode(buffer);
        buffer.writeVarInt(woods.size());
        for (String wood : woods)
            buffer.writeUtf(wood);
    }

    @Override
    protected void decode(RegistryFriendlyByteBuf buffer) {
        super.decode(buffer);
        int count = buffer.readVarInt();
        List<String> read = new ArrayList<>(count);
        for (int i = 0; i < count; i++)
            read.add(buffer.readUtf());
        woods = List.copyOf(read);
    }
}
