package com.more_recipes.even_more_recipes.fluids.reactor;

import java.util.Optional;

import org.jetbrains.annotations.Nullable;

import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.simibubi.create.content.processing.recipe.ProcessingRecipeParams;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.crafting.Ingredient;

/**
 * Create's processing recipe parameters plus the Chemical Reactor's extra optional fields (same pattern as
 * {@code DistillingParams}):
 * <ul>
 * <li>{@code "ultra"}: the recipe needs an Ultra-heated burner (shown as superheated).</li>
 * <li>{@code "catalyst"}: an item ingredient that must sit in the catalyst slot. It is NOT consumed; it wears by 1
 * damage per run if it is damageable.</li>
 * <li>{@code "titanium"}: only the Titanium Chemical Reactor (Fluid Expansion III) runs the recipe (superacids, fluorine).</li>
 * </ul>
 */
public class ReactingParams extends ProcessingRecipeParams {

    private record Extras(boolean ultra, Optional<Ingredient> catalyst, boolean titanium) {

        static final MapCodec<Extras> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            Codec.BOOL.optionalFieldOf("ultra", false).forGetter(Extras::ultra),
            Ingredient.CODEC.optionalFieldOf("catalyst").forGetter(Extras::catalyst),
            Codec.BOOL.optionalFieldOf("titanium", false).forGetter(Extras::titanium)
        ).apply(i, Extras::new));
    }

    /** Create's fields (read by its own codec, which ignores keys it doesn't know) and the optional extras. */
    public static final MapCodec<ReactingParams> CODEC = Codec.mapPair(
            ProcessingRecipeParams.codec(ReactingParams::new), Extras.CODEC)
        .xmap(pair -> {
            ReactingParams params = pair.getFirst();
            params.ultra = pair.getSecond().ultra();
            params.catalyst = pair.getSecond().catalyst().orElse(null);
            params.titanium = pair.getSecond().titanium();
            return params;
        }, params -> Pair.of(params, new Extras(params.ultra, Optional.ofNullable(params.catalyst), params.titanium)));

    public static final StreamCodec<RegistryFriendlyByteBuf, ReactingParams> STREAM_CODEC =
        ProcessingRecipeParams.streamCodec(ReactingParams::new);

    /** True if the recipe needs an Ultra-heated burner. */
    public boolean ultra;
    /** The catalyst the recipe needs in the catalyst slot, or null. */
    public @Nullable Ingredient catalyst;
    /** True if only the Titanium Chemical Reactor runs the recipe. */
    public boolean titanium;

    @Override
    protected void encode(RegistryFriendlyByteBuf buffer) {
        super.encode(buffer);
        buffer.writeBoolean(ultra);
        buffer.writeBoolean(catalyst != null);
        if (catalyst != null)
            Ingredient.CONTENTS_STREAM_CODEC.encode(buffer, catalyst);
        buffer.writeBoolean(titanium);
    }

    @Override
    protected void decode(RegistryFriendlyByteBuf buffer) {
        super.decode(buffer);
        ultra = buffer.readBoolean();
        catalyst = buffer.readBoolean() ? Ingredient.CONTENTS_STREAM_CODEC.decode(buffer) : null;
        titanium = buffer.readBoolean();
    }
}
