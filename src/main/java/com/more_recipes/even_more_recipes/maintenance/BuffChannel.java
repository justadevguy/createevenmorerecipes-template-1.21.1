package com.more_recipes.even_more_recipes.maintenance;

import net.minecraft.ChatFormatting;

/**
 * The buff channels of the Maintenance update (Lubrication is the older, separate channel in {@code lubrication/}).
 * Inside a channel only one grade is active; channels multiply. {@link #lowerIsBetter} channels (Damping, Cutting
 * Fluid) rank a grade by how small its value is. {@link #maxTicks} caps stacking the same grade (an application
 * longer than that still lasts its own length). COOLDOWN and GOVERNOR are internal: no item or fluid gives them.
 */
public enum BuffChannel {
    COOLING(36_000, false, ChatFormatting.AQUA),
    DAMPING(72_000, true, ChatFormatting.DARK_GREEN),
    CUTTING(36_000, true, ChatFormatting.YELLOW),
    FUEL(72_000, false, ChatFormatting.RED),
    OVERDRIVE(1_200, false, ChatFormatting.LIGHT_PURPLE),
    COOLDOWN(4_800, false, ChatFormatting.DARK_GRAY),
    BYPRODUCT(72_000, false, ChatFormatting.GREEN),
    GOVERNOR(400, false, ChatFormatting.BLUE),
    /** Nature update: work rate of the farming area machines (jobs per pass). */
    FERTILE(72_000, false, ChatFormatting.GOLD),
    /** Booster Fluids update: the Hyper channel (speed that lifts the hard ceiling past 6; only Booster Injectors give it). */
    HYPER(36_000, false, ChatFormatting.DARK_AQUA),
    /** Booster Fluids: Hydraulic Assist, the speed of the stroke machines (Trip Hammer, Stamping Presses, Mechanical Press). */
    ASSIST(36_000, false, ChatFormatting.GOLD),
    /** Booster Fluids: Catalysis, the speed of the chemical machines (Autoclave, Centrifuge, Flotation Cell, Reactor, ...). */
    CATALYSIS(36_000, false, ChatFormatting.DARK_PURPLE);

    public static final BuffChannel[] VALUES = values();

    private final int maxTicks;
    private final boolean lowerIsBetter;
    private final ChatFormatting color;

    BuffChannel(int maxTicks, boolean lowerIsBetter, ChatFormatting color) {
        this.maxTicks = maxTicks;
        this.lowerIsBetter = lowerIsBetter;
        this.color = color;
    }

    public int maxTicks() {
        return maxTicks;
    }

    public boolean lowerIsBetter() {
        return lowerIsBetter;
    }

    public ChatFormatting color() {
        return color;
    }

    /** Lang key of the channel name ("Cooling", ...). */
    public String langKey() {
        return "createevenmorerecipes.maintenance.channel." + name().toLowerCase(java.util.Locale.ROOT);
    }

    /** Counts towards Fully Serviced (with Lubrication): every player-facing channel except Fuel Economy. */
    public boolean countsForService() {
        return this == COOLING || this == DAMPING || this == CUTTING || this == OVERDRIVE || this == BYPRODUCT;
    }
}
