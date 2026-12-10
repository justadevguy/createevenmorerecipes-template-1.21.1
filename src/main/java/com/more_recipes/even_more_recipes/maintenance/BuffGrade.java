package com.more_recipes.even_more_recipes.maintenance;

import net.minecraft.network.chat.Component;

/**
 * One grade of a buff channel (numbers hand-copied into lang, JEI info pages, Ponder and
 * {@code guide/systems/maintenance.md}). {@code value} is the channel's factor: speed (Cooling, Overdrive), stress
 * (Damping; a generator gets {@code 2 - value} capacity), wear (Cutting Fluid), burn time (Fuel Economy) or chance
 * (Byproduct Recovery). An item grade lasts {@code ticks} per item; a fluid grade costs 1 mB per {@code ticksPerMb}.
 * {@code capBonus} raises the machine's speed cap while the grade is active (Cryo Coolant).
 */
public record BuffGrade(String id, BuffChannel channel, float value, int ticks, int ticksPerMb, float capBonus) {

    public boolean isFluid() {
        return ticksPerMb > 0;
    }

    /** Rank inside the channel: higher is better (Damping and Cutting Fluid rank the smaller value higher). */
    public float rank() {
        return channel.lowerIsBetter() ? 1 / value : value;
    }

    public Component displayName() {
        return Component.translatable("createevenmorerecipes.maintenance.grade." + id);
    }
}
