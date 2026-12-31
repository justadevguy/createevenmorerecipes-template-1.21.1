package com.more_recipes.even_more_recipes.trolley;

import java.util.List;
import java.util.Optional;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.more_recipes.even_more_recipes.trolley.TrolleyUpgrade.Family;

import net.minecraft.ChatFormatting;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;

/** The upgrades of one trolley as an Upgrade Template remembers them: the mask, the Address Plate's address and the Cargo Filter. */
public record UpgradeSetup(int mask, String plate, Optional<CargoFilter> filter) {

    public static final Codec<UpgradeSetup> CODEC = RecordCodecBuilder.create(i -> i.group(
        Codec.INT.fieldOf("upgrades").forGetter(UpgradeSetup::mask),
        Codec.STRING.optionalFieldOf("address", "").forGetter(UpgradeSetup::plate),
        CargoFilter.CODEC.optionalFieldOf("filter").forGetter(UpgradeSetup::filter)).apply(i, UpgradeSetup::new));
    public static final StreamCodec<RegistryFriendlyByteBuf, UpgradeSetup> STREAM_CODEC = StreamCodec.composite(
        ByteBufCodecs.VAR_INT, UpgradeSetup::mask, ByteBufCodecs.STRING_UTF8, UpgradeSetup::plate,
        ByteBufCodecs.optional(CargoFilter.STREAM_CODEC), UpgradeSetup::filter, UpgradeSetup::new);

    public static UpgradeSetup of(ItemStack trolley) {
        return new UpgradeSetup(trolley.getOrDefault(Trolleys.UPGRADES, 0), trolley.getOrDefault(Trolleys.PLATE, ""),
            Optional.ofNullable(trolley.get(Trolleys.FILTER)));
    }

    /** The upgrade this setup wants of a family (null = none). */
    public TrolleyUpgrade wanted(Family family) {
        return TrolleyUpgrade.in(mask, family);
    }

    /** Whether the trolley's upgrade of {@code family} is exactly what this setup says (the same address and filter too). */
    public boolean matches(ItemStack trolley, Family family) {
        TrolleyUpgrade wanted = wanted(family);
        if (wanted != TrolleyUpgrade.on(trolley, family))
            return false;
        if (wanted == TrolleyUpgrade.ADDRESS_PLATE)
            return plate.equals(trolley.getOrDefault(Trolleys.PLATE, ""));
        if (wanted == TrolleyUpgrade.CARGO_FILTER)
            return filter.equals(Optional.ofNullable(trolley.get(Trolleys.FILTER)));
        return true;
    }

    /** A copy of an upgrade item with this setup's address or filter written on it (other upgrades are unchanged). */
    public ItemStack written(ItemStack upgrade) {
        ItemStack out = upgrade.copyWithCount(1);
        TrolleyUpgrades.write(out, plate, filter.orElse(null));
        return out;
    }

    public void appendTo(List<Component> tooltip) {
        for (TrolleyUpgrade upgrade : TrolleyUpgrade.values())
            if ((mask & upgrade.bit()) != 0)
                tooltip.add(TrolleyUpgrades.describe(upgrade, plate, filter.orElse(null)).copy().withStyle(ChatFormatting.GREEN));
    }
}
