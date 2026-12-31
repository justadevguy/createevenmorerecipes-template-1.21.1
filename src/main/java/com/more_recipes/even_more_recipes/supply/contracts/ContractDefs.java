package com.more_recipes.even_more_recipes.supply.contracts;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.more_recipes.even_more_recipes.supply.FluidStock;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.neoforged.neoforge.event.AddReloadListenerEvent;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;
import org.slf4j.Logger;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Datapack contracts ({@code data/<ns>/freight_contract}) and voucher exchange offers ({@code freight_exchange}). */
public final class ContractDefs {

    private static final Logger LOGGER = LogUtils.getLogger();

    /** What a contract asks for and pays. {@code level}: reputation level needed to be offered it. */
    public record Contract(int level, List<SizedIngredient> items, List<SizedFluidIngredient> fluids, int vouchers,
                           int reputation, int weight, int time, boolean standing, int courier,
                           boolean freight) {
        static final Codec<Contract> CODEC = RecordCodecBuilder.create(i -> i.group(
            Codec.INT.optionalFieldOf("level", 1).forGetter(Contract::level),
            SizedIngredient.FLAT_CODEC.listOf().optionalFieldOf("items", List.of()).forGetter(Contract::items),
            SizedFluidIngredient.FLAT_CODEC.listOf().optionalFieldOf("fluids", List.of()).forGetter(Contract::fluids),
            Codec.INT.fieldOf("vouchers").forGetter(Contract::vouchers),
            Codec.INT.fieldOf("reputation").forGetter(Contract::reputation),
            Codec.INT.optionalFieldOf("weight", 1).forGetter(Contract::weight),
            Codec.INT.optionalFieldOf("time", 0).forGetter(Contract::time),
            Codec.BOOL.optionalFieldOf("standing", false).forGetter(Contract::standing),
            Codec.INT.optionalFieldOf("courier", 0).forGetter(Contract::courier),
            Codec.BOOL.optionalFieldOf("freight", false).forGetter(Contract::freight)
        ).apply(i, Contract::new));

        /** The requirement lines with nothing delivered: items first, then fluids (amounts in mB). */
        public ContractRef.Terms terms(long deadline) {
            return new ContractRef.Terms(time, deadline, standing, courier, 0, freight);
        }

        public List<ContractRef.Line> lines() {
            List<ContractRef.Line> lines = new ArrayList<>();
            for (SizedIngredient need : items) {
                ItemStack[] shown = need.getItems();
                lines.add(new ContractRef.Line(shown.length == 0 ? ItemStack.EMPTY : shown[0].copyWithCount(1),
                    need.count(), 0));
            }
            for (SizedFluidIngredient need : fluids) {
                var shown = need.getFluids();
                lines.add(new ContractRef.Line(shown.length == 0 ? ItemStack.EMPTY : FluidStock.of(shown[0]),
                    need.amount(), 0));
            }
            if (courier > 0)
                lines.add(new ContractRef.Line(Contracts.CRATE.toStack(), 1, 0));
            return lines;
        }
    }

    public record Exchange(Item item, int count, int cost, int level) {
        static final Codec<Exchange> CODEC = RecordCodecBuilder.create(i -> i.group(
            BuiltInRegistries.ITEM.byNameCodec().fieldOf("item").forGetter(Exchange::item),
            Codec.INT.optionalFieldOf("count", 1).forGetter(Exchange::count),
            Codec.INT.fieldOf("cost").forGetter(Exchange::cost),
            Codec.INT.optionalFieldOf("level", 1).forGetter(Exchange::level)
        ).apply(i, Exchange::new));

        public ItemStack result() {
            return new ItemStack(item, count);
        }
    }

    private static Map<ResourceLocation, Contract> contracts = Map.of();
    private static Map<ResourceLocation, Exchange> exchange = Map.of();

    private ContractDefs() {}

    public static Map<ResourceLocation, Contract> contracts() {
        return contracts;
    }

    public static Map<ResourceLocation, Exchange> exchange() {
        return exchange;
    }

    static void addReloadListeners(AddReloadListenerEvent event) {
        event.addListener(new Loader<>("freight_contract", Contract.CODEC, loaded -> contracts = loaded));
        event.addListener(new Loader<>("freight_exchange", Exchange.CODEC, loaded -> exchange = loaded));
    }

    private static final class Loader<T> extends SimpleJsonResourceReloadListener {
        private final Codec<T> codec;
        private final java.util.function.Consumer<Map<ResourceLocation, T>> target;

        private Loader(String folder, Codec<T> codec, java.util.function.Consumer<Map<ResourceLocation, T>> target) {
            super(new Gson(), folder);
            this.codec = codec;
            this.target = target;
        }

        @Override
        protected void apply(Map<ResourceLocation, JsonElement> files, ResourceManager manager, ProfilerFiller profiler) {
            Map<ResourceLocation, T> loaded = new LinkedHashMap<>();
            files.entrySet().stream().sorted(Map.Entry.comparingByKey()).forEach(file ->
                codec.parse(JsonOps.INSTANCE, file.getValue())
                    .resultOrPartial(error -> LOGGER.error("Bad {}: {}", file.getKey(), error))
                    .ifPresent(value -> loaded.put(file.getKey(), value)));
            target.accept(loaded);
        }
    }
}
