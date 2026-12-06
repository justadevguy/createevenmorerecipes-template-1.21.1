package com.more_recipes.even_more_recipes.workshop.sifter;

import java.util.ArrayList;
import java.util.List;

import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.simibubi.create.content.processing.recipe.ProcessingRecipeParams;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.Ingredient;

/**
 * Create's processing recipe parameters plus the sifting recipe's required {@code "mesh"} ingredient (what the
 * Sifter's mesh slot must hold; it is not one of the {@code ingredients}, because it isn't consumed, it only wears)
 * and the optional {@code "tag_results"}: item tags that give one item, picked when the run is rolled (for metals that
 * other mods may or may not add).
 */
public class SiftingParams extends ProcessingRecipeParams {

    /**
     * One tag result: {@code {"tag": "c:nuggets/tin", "count": 1, "chance": 0.04}} ({@code count} and {@code chance}
     * optional, 1 each). The item comes from {@link SiftingRecipe#resolveTag}.
     */
    public record TagResult(TagKey<Item> tag, int count, float chance) {

        public static final Codec<TagResult> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            TagKey.codec(Registries.ITEM).fieldOf("tag").forGetter(TagResult::tag),
            ExtraCodecs.POSITIVE_INT.optionalFieldOf("count", 1).forGetter(TagResult::count),
            Codec.floatRange(0, 1).optionalFieldOf("chance", 1f).forGetter(TagResult::chance)
        ).apply(instance, TagResult::new));

        public static final StreamCodec<RegistryFriendlyByteBuf, TagResult> STREAM_CODEC = StreamCodec.composite(
            ResourceLocation.STREAM_CODEC.map(id -> TagKey.create(Registries.ITEM, id), TagKey::location), TagResult::tag,
            ByteBufCodecs.VAR_INT, TagResult::count,
            ByteBufCodecs.FLOAT, TagResult::chance,
            TagResult::new);
    }

    public static final MapCodec<SiftingParams> CODEC = Codec.mapPair(
            Codec.mapPair(
                ProcessingRecipeParams.codec(SiftingParams::new),
                Ingredient.CODEC.fieldOf("mesh")),
            TagResult.CODEC.listOf().optionalFieldOf("tag_results", List.of()))
        .xmap(pair -> {
            SiftingParams params = pair.getFirst().getFirst();
            params.mesh = pair.getFirst().getSecond();
            params.tagResults = new ArrayList<>(pair.getSecond());
            return params;
        }, params -> Pair.of(Pair.of(params, params.mesh), params.tagResults));

    public static final StreamCodec<RegistryFriendlyByteBuf, SiftingParams> STREAM_CODEC =
        ProcessingRecipeParams.streamCodec(SiftingParams::new);

    /** The mesh the recipe needs in the Sifter's mesh slot. */
    public Ingredient mesh = Ingredient.EMPTY;
    /** Tag results, rolled after the normal results. */
    public List<TagResult> tagResults = new ArrayList<>();

    @Override
    protected void encode(RegistryFriendlyByteBuf buffer) {
        super.encode(buffer);
        Ingredient.CONTENTS_STREAM_CODEC.encode(buffer, mesh);
        TagResult.STREAM_CODEC.apply(ByteBufCodecs.list()).encode(buffer, tagResults);
    }

    @Override
    protected void decode(RegistryFriendlyByteBuf buffer) {
        super.decode(buffer);
        mesh = Ingredient.CONTENTS_STREAM_CODEC.decode(buffer);
        tagResults = new ArrayList<>(TagResult.STREAM_CODEC.apply(ByteBufCodecs.list()).decode(buffer));
    }
}
