package com.more_recipes.even_more_recipes.industry.distillation;

import java.util.ArrayList;
import java.util.List;

import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.more_recipes.even_more_recipes.fluids.cold.ColdLevel;
import com.more_recipes.even_more_recipes.gasworks.pressure.PressureLevel;
import com.simibubi.create.content.processing.recipe.ProcessingRecipeParams;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;

/**
 * Create's processing recipe parameters plus the Distillation Column's extra optional fields (same pattern as
 * {@code AutoclaveParams}):
 * <ul>
 * <li>{@code "levels"}: one tower level (1 to {@value DistillingRecipe#MAX_LEVELS}) per FLUID result, in order and
 * strictly increasing. Absent: result i condenses at level i + 1.</li>
 * <li>{@code "item_levels"}: one value per ITEM result: 0 (always produced) or the number of levels the tower needs
 * before that item is produced. Absent: all 0.</li>
 * <li>{@code "ultra"}: the recipe needs an Ultra-heated Extreme Blaze Burner (shown as superheated).</li>
 * <li>{@code "cold"}: {@code chilled}, {@code frozen} or {@code cryogenic}: the recipe needs a Cold Plate of that
 * level beside the column (default none). A recipe needs heat or cold, never both.</li>
 * <li>{@code "vacuum"}: the recipe only runs while the tower contains an active Vacuum Segment (Oil Works; default
 * false). It combines with heat.</li>
 * <li>{@code "pressure"}: {@code pressurised}, {@code high} or {@code extreme}: the recipe needs a Pressure Booster of
 * that level beside the column (default none). It combines with heat or cold.</li>
 * </ul>
 */
public class DistillingParams extends ProcessingRecipeParams {

    /** The three extra fields as one map codec, so they pair up with Create's own. */
    private record Extras(List<Integer> levels, List<Integer> itemLevels, boolean ultra, ColdLevel cold, boolean vacuum,
                          PressureLevel pressure) {

        static final MapCodec<Extras> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            Codec.INT.listOf().optionalFieldOf("levels", List.of()).forGetter(Extras::levels),
            Codec.INT.listOf().optionalFieldOf("item_levels", List.of()).forGetter(Extras::itemLevels),
            Codec.BOOL.optionalFieldOf("ultra", false).forGetter(Extras::ultra),
            ColdLevel.CODEC.optionalFieldOf("cold", ColdLevel.NONE).forGetter(Extras::cold),
            Codec.BOOL.optionalFieldOf("vacuum", false).forGetter(Extras::vacuum),
            PressureLevel.CODEC.optionalFieldOf("pressure", PressureLevel.NONE).forGetter(Extras::pressure)
        ).apply(i, Extras::new));
    }

    /** Create's fields (read by its own codec, which ignores keys it doesn't know) and the optional extras. */
    public static final MapCodec<DistillingParams> CODEC = Codec.mapPair(
            ProcessingRecipeParams.codec(DistillingParams::new), Extras.CODEC)
        .xmap(pair -> {
            DistillingParams params = pair.getFirst();
            params.levels = List.copyOf(pair.getSecond().levels());
            params.itemLevels = List.copyOf(pair.getSecond().itemLevels());
            params.ultra = pair.getSecond().ultra();
            params.cold = pair.getSecond().cold();
            params.vacuum = pair.getSecond().vacuum();
            params.pressure = pair.getSecond().pressure();
            return params;
        }, params -> Pair.of(params, new Extras(params.levels, params.itemLevels, params.ultra, params.cold, params.vacuum,
            params.pressure)));

    public static final StreamCodec<RegistryFriendlyByteBuf, DistillingParams> STREAM_CODEC =
        ProcessingRecipeParams.streamCodec(DistillingParams::new);

    /** One level per fluid result, or empty (result i -> level i + 1). */
    public List<Integer> levels = List.of();
    /** One level requirement per item result (0 = always), or empty (all 0). */
    public List<Integer> itemLevels = List.of();
    /** True if the recipe needs an Ultra-heated Extreme Blaze Burner. */
    public boolean ultra;
    /** The cold the recipe needs from a Cold Plate beside the column (none for every heat recipe; never both). */
    public ColdLevel cold = ColdLevel.NONE;
    /** True if the recipe only runs while the tower holds an active Vacuum Segment (Oil Works). */
    public boolean vacuum;
    /** The pressure the recipe needs from a booster beside the column. */
    public PressureLevel pressure = PressureLevel.NONE;

    @Override
    protected void encode(RegistryFriendlyByteBuf buffer) {
        super.encode(buffer);
        writeInts(buffer, levels);
        writeInts(buffer, itemLevels);
        buffer.writeBoolean(ultra);
        buffer.writeVarInt(cold.ordinal());
        buffer.writeBoolean(vacuum);
        buffer.writeVarInt(pressure.ordinal());
    }

    @Override
    protected void decode(RegistryFriendlyByteBuf buffer) {
        super.decode(buffer);
        levels = readInts(buffer);
        itemLevels = readInts(buffer);
        ultra = buffer.readBoolean();
        cold = ColdLevel.byOrdinal(buffer.readVarInt());
        vacuum = buffer.readBoolean();
        pressure = PressureLevel.byOrdinal(buffer.readVarInt());
    }

    private static void writeInts(RegistryFriendlyByteBuf buffer, List<Integer> values) {
        buffer.writeVarInt(values.size());
        for (int value : values)
            buffer.writeVarInt(value);
    }

    private static List<Integer> readInts(RegistryFriendlyByteBuf buffer) {
        int size = buffer.readVarInt();
        List<Integer> values = new ArrayList<>(size);
        for (int i = 0; i < size; i++)
            values.add(buffer.readVarInt());
        return List.copyOf(values);
    }
}
