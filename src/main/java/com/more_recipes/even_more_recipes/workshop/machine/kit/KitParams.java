package com.more_recipes.even_more_recipes.workshop.machine.kit;

import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.more_recipes.even_more_recipes.fluids.cold.ColdLevel;
import com.simibubi.create.content.processing.recipe.ProcessingRecipeParams;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;

/** Create's processing recipe parameters plus the optional {@code "ultra": true} and {@code "cold": "frozen"} of MachineKit recipes. */
public class KitParams extends ProcessingRecipeParams {

    private record Extras(boolean ultra, ColdLevel cold) {
        static final MapCodec<Extras> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Codec.BOOL.optionalFieldOf("ultra", false).forGetter(Extras::ultra),
            ColdLevel.CODEC.optionalFieldOf("cold", ColdLevel.NONE).forGetter(Extras::cold)).apply(instance, Extras::new));
    }

    public static final MapCodec<KitParams> CODEC = Codec.mapPair(ProcessingRecipeParams.codec(KitParams::new), Extras.CODEC)
        .xmap(pair -> {
            pair.getFirst().ultra = pair.getSecond().ultra();
            pair.getFirst().cold = pair.getSecond().cold();
            return pair.getFirst();
        }, params -> Pair.of(params, new Extras(params.ultra, params.cold)));
    public static final StreamCodec<RegistryFriendlyByteBuf, KitParams> STREAM_CODEC =
        ProcessingRecipeParams.streamCodec(KitParams::new);

    boolean ultra;
    ColdLevel cold = ColdLevel.NONE;

    @Override
    protected void encode(RegistryFriendlyByteBuf buffer) {
        super.encode(buffer);
        buffer.writeBoolean(ultra);
        buffer.writeVarInt(cold.ordinal());
    }

    @Override
    protected void decode(RegistryFriendlyByteBuf buffer) {
        super.decode(buffer);
        ultra = buffer.readBoolean();
        cold = ColdLevel.byOrdinal(buffer.readVarInt());
    }
}
