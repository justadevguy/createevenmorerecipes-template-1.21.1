package com.more_recipes.even_more_recipes.trolley;

import java.util.List;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.more_recipes.even_more_recipes.lubrication.Lubricant;

import io.netty.buffer.ByteBuf;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;

/**
 * A trolley's state of repair (component {@link Trolleys#CONDITION}; a stack without it is new): the blocks it has travelled,
 * its wear (in half blocks, so a Sealed Bearing can wear at half the rate) and a lubrication bonus that lasts a number of
 * blocks. Distance is counted once per launch from the planned route ({@link #travel}), so nothing ticks. Wear only slows a
 * trolley and never breaks it; the gamerule {@code trolleyWear} turns it off. Numbers are copied into the lang, the JEI
 * pages and {@code guide/systems/trolley.md}.
 */
public record TrolleyCondition(int odometer, int wear, int lube, int bonus) {

    /** Blocks of wear a trolley runs without slowing down; from here it counts as due for service. */
    public static final int WEAR_DUE = 2000;
    /** Blocks of wear at which the slowdown is at its worst. */
    public static final int WEAR_FULL = 8000;
    /** The worst slowdown (at {@link #WEAR_FULL}): 40 % of the speed is lost. */
    public static final float MAX_SLOW = 0.4f;

    public static final TrolleyCondition NEW = new TrolleyCondition(0, 0, 0, 0);

    public static final Codec<TrolleyCondition> CODEC = RecordCodecBuilder.create(i -> i.group(
        Codec.INT.optionalFieldOf("odometer", 0).forGetter(TrolleyCondition::odometer),
        Codec.INT.optionalFieldOf("wear", 0).forGetter(TrolleyCondition::wear),
        Codec.INT.optionalFieldOf("lube", 0).forGetter(TrolleyCondition::lube),
        Codec.INT.optionalFieldOf("bonus", 0).forGetter(TrolleyCondition::bonus)).apply(i, TrolleyCondition::new));
    public static final StreamCodec<ByteBuf, TrolleyCondition> STREAM_CODEC = StreamCodec.composite(
        ByteBufCodecs.VAR_INT, TrolleyCondition::odometer, ByteBufCodecs.VAR_INT, TrolleyCondition::wear,
        ByteBufCodecs.VAR_INT, TrolleyCondition::lube, ByteBufCodecs.VAR_INT, TrolleyCondition::bonus, TrolleyCondition::new);

    public static final GameRules.Key<GameRules.BooleanValue> WEAR_RULE =
        GameRules.register("trolleyWear", GameRules.Category.MISC, GameRules.BooleanValue.create(true));

    public static boolean wearOn(Level level) {
        return level.getGameRules().getBoolean(WEAR_RULE);
    }

    public static TrolleyCondition of(ItemStack trolley) {
        return trolley.getOrDefault(Trolleys.CONDITION, NEW);
    }

    private static void set(ItemStack trolley, TrolleyCondition condition) {
        if (condition.equals(NEW))
            trolley.remove(Trolleys.CONDITION);
        else
            trolley.set(Trolleys.CONDITION, condition);
    }

    /** Wear in blocks. */
    public int wornBlocks() {
        return wear / 2;
    }

    /** How worn, 0 to 100 % ({@link #WEAR_FULL}). */
    public int wearPercent() {
        return Math.min(100, wornBlocks() * 100 / WEAR_FULL);
    }

    public boolean due() {
        return wornBlocks() >= WEAR_DUE;
    }

    /** The speed multiplier of this condition: the slowdown of its wear (when {@code wearing}) and its lubrication bonus. */
    public float speedFactor(boolean wearing) {
        float slow = wearing ? MAX_SLOW * Math.clamp((wornBlocks() - WEAR_DUE) / (float) (WEAR_FULL - WEAR_DUE), 0f, 1f) : 0f;
        return (1f - slow) * (lube > 0 ? 1f + bonus / 100f : 1f);
    }

    /** A trolley sets off on a route of {@code blocks}: the odometer and the wear go up, the lubrication runs down. */
    public static void travel(ItemStack trolley, int blocks, boolean wearing) {
        TrolleyCondition now = of(trolley);
        int perBlock = TrolleyItem.hasUpgrade(trolley, TrolleyUpgrade.SEALED_BEARING) ? 1 : 2;
        int wear = wearing ? (int) Math.min(2L * WEAR_FULL, (long) now.wear + (long) blocks * perBlock) : now.wear;
        int lube = Math.max(0, now.lube - blocks);
        set(trolley, new TrolleyCondition((int) Math.min(Integer.MAX_VALUE, (long) now.odometer + blocks), wear, lube,
            lube > 0 ? now.bonus : 0));
    }

    /** Removes all wear (Service Bay, Maintenance Kit). */
    public static void service(ItemStack trolley) {
        TrolleyCondition now = of(trolley);
        set(trolley, new TrolleyCondition(now.odometer, 0, now.lube, now.bonus));
    }

    /** The bonus (percent) a lubricant grade gives a trolley and the blocks it lasts. */
    public record Grade(int bonus, int blocks) {}

    public static Grade grade(Lubricant lubricant) {
        if (lubricant == Lubricant.PERFLUORO_OIL)
            return new Grade(35, 4000);
        if (lubricant == Lubricant.SYNTHETIC_LUBRICANT)
            return new Grade(25, 2000);
        if (lubricant == Lubricant.GEAR_OIL)
            return new Grade(15, 1000);
        return new Grade(10, 500);
    }

    /** Whether applying {@code grade} would be worth it: a better bonus, or the same one more than half used up. */
    public static boolean wants(ItemStack trolley, Grade grade) {
        TrolleyCondition now = of(trolley);
        return now.lube == 0 || grade.bonus > now.bonus || grade.bonus == now.bonus && now.lube * 2 < grade.blocks;
    }

    public static void lubricate(ItemStack trolley, Grade grade) {
        TrolleyCondition now = of(trolley);
        set(trolley, new TrolleyCondition(now.odometer, now.wear, grade.blocks, grade.bonus));
    }

    /** The tooltip lines of a trolley's condition (none for a new trolley). */
    public static void appendTooltip(ItemStack trolley, List<Component> tooltip) {
        TrolleyCondition c = of(trolley);
        if (c.odometer > 0)
            tooltip.add(Component.translatable("createevenmorerecipes.trolley.odometer", c.odometer).withStyle(ChatFormatting.GRAY));
        if (c.wear > 0)
            tooltip.add(Component.translatable("createevenmorerecipes.trolley.wear", c.wearPercent())
                .withStyle(c.due() ? ChatFormatting.RED : ChatFormatting.GRAY));
        if (c.lube > 0)
            tooltip.add(Component.translatable("createevenmorerecipes.trolley.lubed", c.bonus, c.lube).withStyle(ChatFormatting.YELLOW));
    }
}
