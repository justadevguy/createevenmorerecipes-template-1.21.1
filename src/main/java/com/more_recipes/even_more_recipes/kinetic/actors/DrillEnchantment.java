package com.more_recipes.even_more_recipes.kinetic.actors;

import java.util.Optional;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.core.Holder;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.Mth;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.item.enchantment.Enchantments;

/**
 * The one enchantment a Steel Drill can carry: Fortune (I to III) or Silk Touch, never both. It lives in the
 * {@code createevenmorerecipes:drill_enchantment} data component on the item and in the block entity's NBT (so it
 * also travels with the drill on a contraption, in {@code MovementContext.blockEntityData}). The drill breaks
 * blocks as if mined with a netherite pickaxe carrying it, see {@link #tool}.
 */
public record DrillEnchantment(Kind kind, int level) {

    public static final int MAX_FORTUNE = 3;
    /** Key in a block entity's (or contraption's) NBT. */
    public static final String TAG = "SteelDrillEnchantment";

    public enum Kind implements StringRepresentable {
        FORTUNE("fortune", Enchantments.FORTUNE),
        SILK_TOUCH("silk_touch", Enchantments.SILK_TOUCH);

        public static final Codec<Kind> CODEC = StringRepresentable.fromEnum(Kind::values);

        private final String id;
        private final ResourceKey<Enchantment> key;

        Kind(String id, ResourceKey<Enchantment> key) {
            this.id = id;
            this.key = key;
        }

        @Override
        public String getSerializedName() {
            return id;
        }

        public ResourceKey<Enchantment> key() {
            return key;
        }
    }

    public DrillEnchantment {
        level = kind == Kind.SILK_TOUCH ? 1 : Mth.clamp(level, 1, MAX_FORTUNE);
    }

    public static final Codec<DrillEnchantment> CODEC = RecordCodecBuilder.create(i -> i.group(
        Kind.CODEC.fieldOf("kind").forGetter(DrillEnchantment::kind),
        Codec.INT.fieldOf("level").forGetter(DrillEnchantment::level)
    ).apply(i, DrillEnchantment::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, DrillEnchantment> STREAM_CODEC = StreamCodec.composite(
        ByteBufCodecs.BOOL, e -> e.kind == Kind.SILK_TOUCH,
        ByteBufCodecs.VAR_INT, DrillEnchantment::level,
        (silk, level) -> new DrillEnchantment(silk ? Kind.SILK_TOUCH : Kind.FORTUNE, level));

    public static DrillEnchantment fortune(int level) {
        return new DrillEnchantment(Kind.FORTUNE, level);
    }

    public static DrillEnchantment silkTouch() {
        return new DrillEnchantment(Kind.SILK_TOUCH, 1);
    }

    /** What an Enchanted Book gives a drill: Silk Touch if it has it, else its Fortune (capped at III). */
    public static Optional<DrillEnchantment> fromBook(ItemStack book) {
        ItemEnchantments stored = book.get(DataComponents.STORED_ENCHANTMENTS);
        if (stored == null)
            return Optional.empty();
        int fortune = 0;
        boolean silk = false;
        for (Holder<Enchantment> holder : stored.keySet()) {
            if (holder.is(Enchantments.SILK_TOUCH))
                silk = true;
            else if (holder.is(Enchantments.FORTUNE))
                fortune = Math.max(fortune, stored.getLevel(holder));
        }
        if (silk)
            return Optional.of(silkTouch());
        return fortune > 0 ? Optional.of(fortune(fortune)) : Optional.empty();
    }

    /**
     * The tool the drill mines with in loot contexts: a netherite pickaxe with the enchantment, which is what makes
     * Fortune's bonus and Silk Touch's conditions in the loot tables (and mods' loot modifiers) work.
     */
    public ItemStack tool(RegistryAccess access) {
        ItemStack pickaxe = new ItemStack(Items.NETHERITE_PICKAXE);
        access.registry(Registries.ENCHANTMENT).flatMap(r -> r.getHolder(kind.key()))
            .ifPresent(holder -> pickaxe.enchant(holder, level));
        return pickaxe;
    }

    /** The tool for an optional enchantment: a bare hand when there is none. */
    public static ItemStack toolFor(DrillEnchantment enchantment, RegistryAccess access) {
        return enchantment == null ? ItemStack.EMPTY : enchantment.tool(access);
    }

    /** "Fortune III" or "Silk Touch", from vanilla's own lang keys. */
    public Component displayName() {
        Component name = Component.translatable("enchantment.minecraft." + kind.getSerializedName());
        if (kind == Kind.FORTUNE)
            return Component.empty().append(name).append(" ").append(Component.translatable("enchantment.level." + level));
        return name;
    }

    public Tag toTag() {
        return CODEC.encodeStart(NbtOps.INSTANCE, this).result().orElseThrow();
    }

    /** The enchantment stored under {@link #TAG} in a block entity's NBT, or null. */
    public static DrillEnchantment fromNbt(CompoundTag nbt) {
        if (nbt == null || !nbt.contains(TAG))
            return null;
        return CODEC.parse(NbtOps.INSTANCE, nbt.get(TAG)).result().orElse(null);
    }
}
