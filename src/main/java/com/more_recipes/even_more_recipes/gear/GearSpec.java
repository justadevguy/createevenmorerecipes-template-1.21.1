package com.more_recipes.even_more_recipes.gear;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;

import javax.annotation.Nullable;

/** What a gear item does. Start with {@link #tool()}, {@link #spray}, {@link #thrown} or {@link #worn}, then add to it. */
public final class GearSpec {

    public enum Use { TOOL, SPRAY, THROW, WEAR, TANK, DRINK, CAST, CHARM }

    /** A block (or "#tag") a tool turns into another. */
    public record Change(String from, String to) {
        boolean matches(BlockState state) {
            return from.startsWith("#") ? state.is(TagKey.create(Registries.BLOCK, ResourceLocation.parse(from.substring(1))))
                : BuiltInRegistries.BLOCK.getKey(state.getBlock()).toString().equals(from);
        }

        Block result() {
            return BuiltInRegistries.BLOCK.getOptional(ResourceLocation.parse(to)).orElse(Blocks.AIR);
        }
    }

    final Use use;
    final double range;
    final @Nullable EquipmentSlot slot;
    final List<GearAction> actions = new ArrayList<>();
    final List<Change> changes = new ArrayList<>();
    int uses;
    @Nullable String fluid;
    int tank;
    int perUse;
    int cooldown = 10;
    boolean self;
    boolean hostile;

    private GearSpec(Use use, double range, @Nullable EquipmentSlot slot) {
        this.use = use;
        this.range = range;
        this.slot = slot;
    }

    /** Clicked on a block it changes it ({@link #changes}). */
    public static GearSpec tool() {
        return new GearSpec(Use.TOOL, 0, null);
    }

    /** Right-click: its actions hit everything in a line {@code reach} blocks long. */
    public static GearSpec spray(double reach) {
        return new GearSpec(Use.SPRAY, reach, null);
    }

    /** Thrown; its actions hit everything within {@code radius} blocks of where it lands. One item a throw. */
    public static GearSpec thrown(double radius) {
        return new GearSpec(Use.THROW, radius, null);
    }

    /** Drunk; its actions work on the drinker. One item a drink, a Glass Bottle comes back. */
    /** Right-click: the actions work on the user (a staff, a jar). */
    public static GearSpec cast() {
        return new GearSpec(Use.CAST, 0, null);
    }

    /** Held in a hand: saves its holder from a death, once, then the actions work on them. */
    public static GearSpec charm() {
        return new GearSpec(Use.CHARM, 0, null);
    }

    public static GearSpec drink() {
        return new GearSpec(Use.DRINK, 0, null);
    }

    /** Thrown: only hostile mobs are hit, never players or pets. */
    public GearSpec hostile() {
        hostile = true;
        return this;
    }

    /** Thrown: the thrower is hit too when in reach. */
    public GearSpec self() {
        self = true;
        return this;
    }

    /** Worn; its actions work on the wearer once a second and take one use each time. */
    public static GearSpec worn(EquipmentSlot slot) {
        return new GearSpec(Use.WEAR, 0, slot);
    }

    /** Worn; once a second it fills held gear that runs on its fluid, up to {@code perUse} mB. Use with {@link #fluid}. */
    public static GearSpec tank(EquipmentSlot slot) {
        return new GearSpec(Use.TANK, 0, slot);
    }

    /** Durability. Without this and {@link #fluid} it never wears out. */
    public GearSpec uses(int uses) {
        this.uses = uses;
        return this;
    }

    /** Runs on a fluid ("ns:id" or "#ns:tag") instead of durability; a Spout or a click on a tank fills it. */
    public GearSpec fluid(String fluid, int tank, int perUse) {
        this.fluid = fluid;
        this.tank = tank;
        this.perUse = perUse;
        return this;
    }

    public GearSpec cooldown(int ticks) {
        this.cooldown = ticks;
        return this;
    }

    public GearSpec does(GearAction action) {
        actions.add(action);
        return this;
    }

    public GearSpec changes(String from, String to) {
        changes.add(new Change(from, to));
        return this;
    }

    boolean accepts(FluidStack stack) {
        if (fluid == null || stack.isEmpty())
            return false;
        return fluid.startsWith("#") ? stack.is(TagKey.create(Registries.FLUID, ResourceLocation.parse(fluid.substring(1))))
            : BuiltInRegistries.FLUID.getKey(stack.getFluid()).toString().equals(fluid);
    }
}
