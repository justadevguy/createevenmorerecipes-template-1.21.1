package com.more_recipes.even_more_recipes.areakit;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.gear.GearAction;
import com.more_recipes.even_more_recipes.court.BoundVex;
import net.minecraft.world.entity.EntityType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.fluids.FluidStack;
import org.jetbrains.annotations.Nullable;

/**
 * A block that works on what is in front of it ({@link #beam}) or round it ({@link #around}): traps, jets, fans, sprayers. What it does
 * are {@link GearAction}s, as for gear. Runs on a shaft, a fluid, both or nothing.
 */
public final class AreaDeviceSpec {

    /** What the Compressed version has more of: reach, and fluid a use. Its tank is 4x, its stress 8x. */
    public static final int COMPRESSED_FACTOR = 2;

    /** When it works. PULSE: once at each new signal. NEAR: as soon as a target is in reach. */
    public enum Trigger { ALWAYS, SIGNAL, NO_SIGNAL, PULSE, NEAR }

    /** Whom it leaves alone. */
    public enum Spares { NOBODY, PLAYERS, MOBS }

    final boolean beam;
    final int reach;
    final double width;
    final List<GearAction> actions = new ArrayList<>();
    Trigger trigger = Trigger.ALWAYS;
    Spares spares = Spares.NOBODY;
    @Nullable TagKey<EntityType<?>> only;
    int every = 20;
    double stress;
    @Nullable String fluid;
    int tank;
    int perUse;
    boolean blocks;
    int spots;
    boolean clouds;
    String particle = "minecraft:cloud";
    int omenSeconds;

    private AreaDeviceSpec(boolean beam, int reach, double width) {
        this.beam = beam;
        this.reach = reach;
        this.width = width;
    }

    /** Along its front, {@code reach} blocks far and {@code width} blocks to each side; a solid block stops it. */
    public static AreaDeviceSpec beam(int reach, double width) {
        return new AreaDeviceSpec(true, reach, width);
    }

    /** Everything within {@code radius} blocks, through walls. */
    public static AreaDeviceSpec around(int radius) {
        return new AreaDeviceSpec(false, radius, radius);
    }

    public AreaDeviceSpec does(GearAction action) {
        actions.add(action);
        return this;
    }

    /** Gives players Bad Omen, of the level of the omen extract in its tank; a use with nobody to give it to costs nothing. */
    public AreaDeviceSpec omen(int seconds) {
        omenSeconds = seconds;
        return this;
    }

    public AreaDeviceSpec when(Trigger trigger) {
        this.trigger = trigger;
        return this;
    }

    public AreaDeviceSpec spares(Spares spares) {
        this.spares = spares;
        return this;
    }

    /** Works on the creatures of this entity type tag and no others. */
    public AreaDeviceSpec only(String tag) {
        only = TagKey.create(Registries.ENTITY_TYPE, ResourceLocation.parse(tag));
        return this;
    }

    /** Ticks between two uses; with a shaft that is at 64 RPM, faster and slower with its speed. */
    public AreaDeviceSpec every(int ticks) {
        every = ticks;
        return this;
    }

    /** Needs a shaft at its back. */
    public AreaDeviceSpec stress(double suPerRpm) {
        stress = suPerRpm;
        return this;
    }

    /** Needs a fluid ("ns:id" or "#ns:tag"), {@code perUse} mB each time it works. */
    public AreaDeviceSpec fluid(String fluid, int tank, int perUse) {
        this.fluid = fluid;
        this.tank = tank;
        this.perUse = perUse;
        return this;
    }

    /** Its actions also work on blocks (douse puts out fires, burn sets them). */
    public AreaDeviceSpec onBlocks() {
        blocks = true;
        return this;
    }

    /** Clears lingering clouds (gas, smoke, potions). */
    /** Blocks are worked on at this many random places a use instead of everywhere. */
    public AreaDeviceSpec spots(int count) {
        spots = count;
        return this;
    }

    public AreaDeviceSpec clearsClouds() {
        clouds = true;
        return this;
    }

    public AreaDeviceSpec particle(String particle) {
        this.particle = particle;
        return this;
    }

    boolean accepts(FluidStack stack) {
        if (fluid == null || stack.isEmpty())
            return false;
        return fluid.startsWith("#") ? stack.is(TagKey.create(Registries.FLUID, ResourceLocation.parse(fluid.substring(1))))
            : BuiltInRegistries.FLUID.getKey(stack.getFluid()).equals(ResourceLocation.parse(fluid));
    }

    boolean targets(LivingEntity entity) {
        return entity.isAlive() && !entity.isSpectator() && !BoundVex.isBound(entity)
            && (only == null || entity.getType().is(only)) && switch (spares) {
            case NOBODY -> true;
            case PLAYERS -> !(entity instanceof Player);
            case MOBS -> entity instanceof Player;
        };
    }
}
