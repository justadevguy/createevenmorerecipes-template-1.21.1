package com.more_recipes.even_more_recipes.supply.contracts;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.more_recipes.even_more_recipes.supply.control.RulesBlockEntity;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import java.util.List;
import java.util.UUID;

/**
 * One taken (or offered) contract: a clipboard's component. The ledger holds the true progress; this is its snapshot, so
 * the client needs no datapack.
 */
public record ContractRef(UUID owner, UUID instance, ResourceLocation contract, List<Line> lines, int vouchers,
                          int reputation, boolean closed, Terms terms) {
    /** Rush time in seconds and its end (game time), standing (restarts when filled), courier distance, completed rounds. */
    public record Terms(int time, long deadline, boolean standing, int courier, int round, boolean freight) {
        public static final Terms NONE = new Terms(0, 0, false, 0, 0, false);
        static final Codec<Terms> CODEC = RecordCodecBuilder.create(i -> i.group(
            Codec.INT.optionalFieldOf("time", 0).forGetter(Terms::time),
            Codec.LONG.optionalFieldOf("deadline", 0L).forGetter(Terms::deadline),
            Codec.BOOL.optionalFieldOf("standing", false).forGetter(Terms::standing),
            Codec.INT.optionalFieldOf("courier", 0).forGetter(Terms::courier),
            Codec.INT.optionalFieldOf("round", 0).forGetter(Terms::round),
            Codec.BOOL.optionalFieldOf("freight", false).forGetter(Terms::freight)
        ).apply(i, Terms::new));

        public Component tag() {
            MutableComponent tag = Component.empty();
            if (time > 0)
                tag.append(" ").append(Component.translatable("createevenmorerecipes.contract.tag.rush", time / 60));
            if (standing)
                tag.append(" ").append(Component.translatable("createevenmorerecipes.contract.tag.standing"));
            if (courier > 0)
                tag.append(" ").append(Component.translatable("createevenmorerecipes.contract.tag.courier", courier));
            if (freight)
                tag.append(" ").append(Component.translatable("createevenmorerecipes.contract.tag.freight"));
            return tag;
        }
    }


    /** A wanted stack (a fluid stand-in for a fluid, amounts in mB), how much and how much has arrived. */
    public record Line(ItemStack icon, int need, int have) {
        static final Codec<Line> CODEC = RecordCodecBuilder.create(i -> i.group(
            ItemStack.OPTIONAL_CODEC.fieldOf("icon").forGetter(Line::icon),
            Codec.INT.fieldOf("need").forGetter(Line::need),
            Codec.INT.fieldOf("have").forGetter(Line::have)
        ).apply(i, Line::new));

        static final StreamCodec<RegistryFriendlyByteBuf, Line> STREAM_CODEC = StreamCodec.composite(
            ItemStack.OPTIONAL_STREAM_CODEC, Line::icon, ByteBufCodecs.VAR_INT, Line::need,
            ByteBufCodecs.VAR_INT, Line::have, Line::new);

        public Component text() {
            return Component.literal(RulesBlockEntity.amount(icon, have) + "/" + RulesBlockEntity.amount(icon, need)
                + " ").append(RulesBlockEntity.name(icon));
        }

        @Override
        public boolean equals(Object other) {
            return other instanceof Line line && need == line.need && have == line.have
                && ItemStack.isSameItemSameComponents(icon, line.icon);
        }

        @Override
        public int hashCode() {
            return ItemStack.hashItemAndComponents(icon) * 31 + need * 17 + have;
        }
    }

    public static final Codec<ContractRef> CODEC = RecordCodecBuilder.create(i -> i.group(
        UUIDUtil.CODEC.fieldOf("owner").forGetter(ContractRef::owner),
        UUIDUtil.CODEC.fieldOf("instance").forGetter(ContractRef::instance),
        ResourceLocation.CODEC.fieldOf("contract").forGetter(ContractRef::contract),
        Line.CODEC.listOf().fieldOf("lines").forGetter(ContractRef::lines),
        Codec.INT.fieldOf("vouchers").forGetter(ContractRef::vouchers),
        Codec.INT.fieldOf("reputation").forGetter(ContractRef::reputation),
        Codec.BOOL.optionalFieldOf("closed", false).forGetter(ContractRef::closed),
        Terms.CODEC.optionalFieldOf("terms", Terms.NONE).forGetter(ContractRef::terms)
    ).apply(i, ContractRef::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, ContractRef> STREAM_CODEC =
        ByteBufCodecs.fromCodecWithRegistries(CODEC);

    public static Component title(ResourceLocation contract) {
        return Component.translatable("contract." + contract.getNamespace() + "." + contract.getPath().replace('/', '.'));
    }

    public Component title() {
        return title(contract);
    }

    public ContractRef closedCopy() {
        return new ContractRef(owner, instance, contract, lines, vouchers, reputation, true, terms);
    }

    public ContractRef withLines(List<Line> next) {
        return new ContractRef(owner, instance, contract, next, vouchers, reputation, false, terms);
    }

    /** A standing contract after it was filled: nothing delivered, one round more. */
    public ContractRef restarted() {
        return new ContractRef(owner, instance, contract,
            lines.stream().map(line -> new Line(line.icon(), line.need(), 0)).toList(), vouchers, reputation, false,
            new Terms(terms.time(), terms.deadline(), terms.standing(), terms.courier(), terms.round() + 1, terms.freight()));
    }

    /** Delivered share of everything asked, 0 to 100. */
    public int percent() {
        double sum = 0;
        for (Line line : lines)
            sum += line.need() == 0 ? 1 : Math.min(1.0, (double) line.have() / line.need());
        return lines.isEmpty() ? 100 : (int) (100 * sum / lines.size());
    }
}
