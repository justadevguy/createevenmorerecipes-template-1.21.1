package com.more_recipes.even_more_recipes.workshop.sifter;

import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.simibubi.create.content.processing.recipe.ProcessingRecipeParams;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.crafting.Ingredient;

/**
 * Create's processing recipe parameters plus the sifting recipe's required {@code "mesh"} ingredient: what the
 * Sifter's mesh slot must hold. It is not one of the {@code ingredients}, because it isn't consumed (it only wears).
 */
public class SiftingParams extends ProcessingRecipeParams {

    public static final MapCodec<SiftingParams> CODEC = Codec.mapPair(
            ProcessingRecipeParams.codec(SiftingParams::new),
            Ingredient.CODEC.fieldOf("mesh"))
        .xmap(pair -> {
            pair.getFirst().mesh = pair.getSecond();
            return pair.getFirst();
        }, params -> Pair.of(params, params.mesh));

    public static final StreamCodec<RegistryFriendlyByteBuf, SiftingParams> STREAM_CODEC =
        ProcessingRecipeParams.streamCodec(SiftingParams::new);

    /** The mesh the recipe needs in the Sifter's mesh slot. */
    public Ingredient mesh = Ingredient.EMPTY;

    @Override
    protected void encode(RegistryFriendlyByteBuf buffer) {
        super.encode(buffer);
        Ingredient.CONTENTS_STREAM_CODEC.encode(buffer, mesh);
    }

    @Override
    protected void decode(RegistryFriendlyByteBuf buffer) {
        super.decode(buffer);
        mesh = Ingredient.CONTENTS_STREAM_CODEC.decode(buffer);
    }
}
