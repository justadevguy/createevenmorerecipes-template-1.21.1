package com.more_recipes.even_more_recipes.fabrication.stamping;

import java.util.Optional;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.simibubi.create.content.processing.recipe.ProcessingRecipeParams;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;

/**
 * Create's processing recipe parameters plus the stamping keys: {@code "die"} (item id, required), {@code "supply"}
 * (an item or tag ingredient taken from the press's supply slot, optional) and {@code "supply_count"} (items of the
 * supply per run, 1 to 64, default 1). Create's own codec ignores keys it does not know, so the extras ride along.
 */
public class StampingParams extends ProcessingRecipeParams {

    /** The extra keys, as one record codec. */
    private record Extra(Item die, Optional<Ingredient> supply, int supplyCount) {
        static final MapCodec<Extra> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            BuiltInRegistries.ITEM.byNameCodec().fieldOf("die").forGetter(Extra::die),
            Ingredient.CODEC_NONEMPTY.optionalFieldOf("supply").forGetter(Extra::supply),
            Codec.intRange(1, 64).optionalFieldOf("supply_count", 1).forGetter(Extra::supplyCount)
        ).apply(instance, Extra::new));
    }

    public static final MapCodec<StampingParams> CODEC = Codec.mapPair(
            ProcessingRecipeParams.codec(StampingParams::new), Extra.CODEC)
        .xmap(pair -> {
            StampingParams params = pair.getFirst();
            params.die = pair.getSecond().die();
            params.supply = pair.getSecond().supply();
            params.supplyCount = pair.getSecond().supplyCount();
            return params;
        }, params -> com.mojang.datafixers.util.Pair.of(params, new Extra(params.die, params.supply, params.supplyCount)));

    private static final StreamCodec<RegistryFriendlyByteBuf, Item> ITEM_CODEC = ByteBufCodecs.registry(Registries.ITEM);

    public static final StreamCodec<RegistryFriendlyByteBuf, StampingParams> STREAM_CODEC =
        ProcessingRecipeParams.streamCodec(StampingParams::new);

    /** The die the recipe needs fitted (never consumed, only worn). */
    public Item die = Items.AIR;
    /** What the recipe takes from the supply slot, if anything. */
    public Optional<Ingredient> supply = Optional.empty();
    public int supplyCount = 1;

    @Override
    protected void encode(RegistryFriendlyByteBuf buffer) {
        super.encode(buffer);
        ITEM_CODEC.encode(buffer, die);
        buffer.writeBoolean(supply.isPresent());
        supply.ifPresent(ingredient -> Ingredient.CONTENTS_STREAM_CODEC.encode(buffer, ingredient));
        buffer.writeVarInt(supplyCount);
    }

    @Override
    protected void decode(RegistryFriendlyByteBuf buffer) {
        super.decode(buffer);
        die = ITEM_CODEC.decode(buffer);
        supply = buffer.readBoolean() ? Optional.of(Ingredient.CONTENTS_STREAM_CODEC.decode(buffer)) : Optional.empty();
        supplyCount = buffer.readVarInt();
    }
}
