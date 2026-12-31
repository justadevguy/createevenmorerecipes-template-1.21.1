package com.more_recipes.even_more_recipes.fluids.steelb;

import java.util.Optional;

import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.more_recipes.even_more_recipes.gasworks.pressure.PressureLevel;
import com.simibubi.create.content.processing.recipe.ProcessingRecipeParams;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.crafting.Ingredient;

/**
 * Create's processing parameters plus the two optional extras of the Steel B chemistry machines: {@code "ultra"} (the
 * recipe needs an Ultra-heated burner, Steam Cracker only) and {@code "catalyst"} (an item ingredient that sits in the
 * machine's catalyst slot and is worn, not consumed: Hydrotreater).
 */
public class ChemParams extends ProcessingRecipeParams {

    private record Extras(boolean ultra, Optional<Ingredient> catalyst, PressureLevel pressure) {

        static final MapCodec<Extras> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            Codec.BOOL.optionalFieldOf("ultra", false).forGetter(Extras::ultra),
            Ingredient.CODEC.optionalFieldOf("catalyst").forGetter(Extras::catalyst),
            PressureLevel.CODEC.optionalFieldOf("pressure", PressureLevel.NONE).forGetter(Extras::pressure)
        ).apply(i, Extras::new));
    }

    public static final MapCodec<ChemParams> CODEC = Codec.mapPair(
            ProcessingRecipeParams.codec(ChemParams::new), Extras.CODEC)
        .xmap(pair -> {
            ChemParams params = pair.getFirst();
            params.ultra = pair.getSecond().ultra();
            params.catalyst = pair.getSecond().catalyst().orElse(null);
            params.pressure = pair.getSecond().pressure();
            return params;
        }, params -> Pair.of(params, new Extras(params.ultra, Optional.ofNullable(params.catalyst), params.pressure)));

    public static final StreamCodec<RegistryFriendlyByteBuf, ChemParams> STREAM_CODEC =
        ProcessingRecipeParams.streamCodec(ChemParams::new);

    /** True if the recipe needs an Ultra-heated Extreme Blaze Burner. */
    public boolean ultra;
    /** The catalyst the recipe needs in the catalyst slot, or null. */
    public Ingredient catalyst;

    /** The pressure the recipe needs from a booster beside the machine (default none). */
    public PressureLevel pressure = PressureLevel.NONE;

    @Override
    protected void encode(RegistryFriendlyByteBuf buffer) {
        super.encode(buffer);
        buffer.writeBoolean(ultra);
        buffer.writeBoolean(catalyst != null);
        if (catalyst != null)
            Ingredient.CONTENTS_STREAM_CODEC.encode(buffer, catalyst);
        buffer.writeVarInt(pressure.ordinal());
    }

    @Override
    protected void decode(RegistryFriendlyByteBuf buffer) {
        super.decode(buffer);
        ultra = buffer.readBoolean();
        catalyst = buffer.readBoolean() ? Ingredient.CONTENTS_STREAM_CODEC.decode(buffer) : null;
        pressure = PressureLevel.byOrdinal(buffer.readVarInt());
    }
}
