package com.more_recipes.even_more_recipes.lubrication;

import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.maintenance.MachineBuffs;
import com.simibubi.create.content.fluids.pump.PumpBlockEntity;
import com.simibubi.create.content.kinetics.fan.EncasedFanBlockEntity;
import com.simibubi.create.content.kinetics.mechanicalArm.ArmBlockEntity;

import com.more_recipes.even_more_recipes.hardware.upgrade.CrystalEffect;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity;
import com.simibubi.create.content.kinetics.base.BlockBreakingKineticBlockEntity;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.content.kinetics.crafter.MechanicalCrafterBlockEntity;
import com.simibubi.create.content.kinetics.crusher.CrushingWheelBlockEntity;
import com.simibubi.create.content.kinetics.deployer.DeployerBlockEntity;
import com.simibubi.create.content.kinetics.millstone.MillstoneBlockEntity;
import com.simibubi.create.content.kinetics.mixer.MechanicalMixerBlockEntity;
import com.simibubi.create.content.kinetics.press.MechanicalPressBlockEntity;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;

/**
 * The Lubrication update's rules, in one place. A machine's lubrication is a {@link Lubricant} and a game time it lasts
 * until (stored by {@link Lubricated} on every {@code KineticBlockEntity}); while it lasts, the machine works
 * {@link Lubricant#speed()} times as fast. Speed only, never output.
 * <p>
 * <b>Stacking</b> ({@link #apply}): a faster grade replaces a slower one (the slower one's time is lost); the same speed
 * adds its time, up to {@link #MAX_TICKS} (or the single application's own length, if longer); a slower grade is
 * refused while a faster one lasts, so nothing is spent on it.
 * <p>
 * <b>Coolant</b>: a Workshop-base machine with a Coolant (or Prismatic) Tuning Crystal gets every application twice as
 * long (and may stack to twice the cap); oilers pay the same, so they run it for half the fluid.
 * <p>
 * <b>Oilers</b> ({@link #topUpCost}): every {@link #CHECK_INTERVAL} ticks, a turning machine whose lubrication runs out
 * within {@link #TOP_UP_BELOW} ticks is given {@link #GRANT_TICKS} more, costing {@code GRANT_TICKS / ticksPerMb} mB
 * times {@link #costMultiplier} (Compressed x2, Parallel / Routed x3).
 */
public final class Lubrications {

    /** Longest lubrication from stacking the same grade: 30 minutes. */
    public static final int MAX_TICKS = 36000;
    /** How often oilers check their machines. */
    public static final int CHECK_INTERVAL = 20;
    /** Lubrication an oiler grants at a time (12 s). */
    public static final int GRANT_TICKS = 240;
    /** An oiler tops a machine up when its lubrication runs out within this many ticks. */
    public static final int TOP_UP_BELOW = 100;
    /** mB of Spent Oil an oiler outputs per mB of oil it uses. */
    public static final float SPENT_OIL_FRACTION = 0.5f;

    private static final Map<Block, Integer> COST_MULTIPLIERS = new IdentityHashMap<>();

    private Lubrications() {}

    // ---- Reading ------------------------------------------------------------------------------------------------

    /** The lubricant {@code be} is lubricated with right now, or null. */
    public static @Nullable Lubricant active(@Nullable BlockEntity be) {
        if (!(be instanceof Lubricated lubricated))
            return null;
        Lubricant lubricant = lubricated.createevenmorerecipes$getLubricant();
        Level level = be.getLevel();
        if (lubricant == null || level == null || level.getGameTime() > lubricated.createevenmorerecipes$getLubricatedUntil())
            return null;
        return lubricant;
    }

    /**
     * Working-speed multiplier of {@code be}: its lubricant's speed times every Maintenance speed buff, clamped to the
     * machine's speed cap ({@link MachineBuffs#speedFactor}). Cheap enough for every tick.
     */
    public static float speedFactor(@Nullable BlockEntity be) {
        return MachineBuffs.speedFactor(be);
    }

    /** The Trip Hammer's multiplier: its lubricant's {@link Lubricant#hammerSpeed()} times the Maintenance buffs. */
    public static float hammerFactor(@Nullable BlockEntity be) {
        return MachineBuffs.hammerFactor(be);
    }

    /** Game time the lubrication of {@code be} lasts until (meaningless when not lubricated). */
    public static long lubricatedUntil(BlockEntity be) {
        return be instanceof Lubricated lubricated ? lubricated.createevenmorerecipes$getLubricatedUntil() : 0;
    }

    /** Ticks of lubrication left (0 when not lubricated). */
    public static int remainingTicks(@Nullable BlockEntity be) {
        if (active(be) == null)
            return 0;
        long left = ((Lubricated) be).createevenmorerecipes$getLubricatedUntil() - be.getLevel().getGameTime();
        return (int) Math.max(0, Math.min(Integer.MAX_VALUE, left));
    }

    /**
     * Whether lubricant can be put on {@code be}: Create's processing machines (Millstone, Press, Mixer, Saw, Drill,
     * Deployer, Mechanical Crafter, Crushing Wheel, and every subclass: the Compressed and Parallel tiers) and this
     * mod's {@link LubricatedMachine}s. Shafts, cogs and generators are not machines.
     */
    public static boolean isMachine(@Nullable BlockEntity be) {
        return isProcessingMachine(be) || be instanceof Lubricated && (be instanceof EncasedFanBlockEntity
            || be instanceof ArmBlockEntity || be instanceof PumpBlockEntity);
    }

    /** {@link #isMachine} without the Maintenance update's fans, arms and pumps (Cutting Fluid, Byproduct Recovery). */
    public static boolean isProcessingMachine(@Nullable BlockEntity be) {
        return be instanceof Lubricated && (be instanceof LubricatedMachine
            || be instanceof MillstoneBlockEntity || be instanceof MechanicalPressBlockEntity
            || be instanceof MechanicalMixerBlockEntity || be instanceof BlockBreakingKineticBlockEntity
            || be instanceof DeployerBlockEntity || be instanceof MechanicalCrafterBlockEntity
            || be instanceof CrushingWheelBlockEntity);
    }

    /** {@code be}, or the block entity it stands in for ({@link LubricationProxy}); may be null. */
    public static @Nullable BlockEntity resolve(@Nullable BlockEntity be) {
        for (int i = 0; i < 4 && be instanceof LubricationProxy proxy; i++) {
            BlockEntity next = proxy.lubricationTarget();
            if (next == null || next == be)
                return next;
            be = next;
        }
        return be;
    }

    /** The lubricable machine at {@code pos} (proxies followed), or null. */
    public static @Nullable BlockEntity machineAt(Level level, BlockPos pos) {
        BlockEntity be = resolve(level.getBlockEntity(pos));
        return isMachine(be) ? be : null;
    }

    /**
     * How many times the base oil cost a machine pays, from its block id: {@code compressed_parallel_*},
     * {@code parallel_*} and {@code routed_*} 3, {@code supercompressed_*} 3, other {@code compressed_*} 2, else 1. Cached per
     * block.
     */
    public static int costMultiplier(BlockEntity be) {
        return COST_MULTIPLIERS.computeIfAbsent(be.getBlockState().getBlock(), block -> {
            String path = BuiltInRegistries.BLOCK.getKey(block).getPath();
            if (path.startsWith("parallel_") || path.startsWith("routed_") || path.startsWith("compressed_parallel_")
                || path.startsWith("supercompressed_"))
                return 3;
            return path.startsWith("compressed_") ? 2 : 1;
        });
    }

    // ---- Writing ------------------------------------------------------------------------------------------------

    /** Whether {@link #apply} would accept {@code lubricant} on {@code be} now (proxies followed). */
    public static boolean canApply(@Nullable BlockEntity be, Lubricant lubricant) {
        be = resolve(be);
        if (!isMachine(be) || be.getLevel() == null)
            return false;
        Lubricant current = active(be);
        return current == null || lubricant.speed() >= current.speed();
    }

    /**
     * Lubricates {@code be} (proxies followed) with {@code lubricant} for {@code ticks}, by the stacking rules in the
     * class comment. Server side; sends the new state to the client. Returns false (and changes nothing) when refused.
     */
    public static boolean apply(@Nullable BlockEntity be, Lubricant lubricant, int ticks) {
        be = resolve(be);
        if (!isMachine(be) || ticks <= 0)
            return false;
        Level level = be.getLevel();
        if (level == null || level.isClientSide)
            return false;
        Lubricated lubricated = (Lubricated) be;
        // Coolant Tuning Crystal: the lubricant lasts twice as long (this application, and the stacking cap).
        int lasts = be instanceof WorkshopMachineBlockEntity<?> machine && machine.upgrades.hasEffect(CrystalEffect.COOLANT) ? 2 : 1;
        ticks *= lasts;
        long now = level.getGameTime();
        Lubricant current = active(be);
        long until;
        if (current == null || lubricant.speed() > current.speed()) {
            until = now + ticks;
        } else if (lubricant.speed() == current.speed()) {
            long old = lubricated.createevenmorerecipes$getLubricatedUntil();
            until = Math.min(now + Math.max(MAX_TICKS * lasts, ticks), Math.max(old, now) + ticks);
            if (until <= old)
                return false;
        } else {
            return false;
        }
        lubricated.createevenmorerecipes$setLubrication(lubricant, until);
        be.setChanged();
        if (be instanceof SmartBlockEntity smart)
            smart.sendData();
        MachineBuffs.lubricationChanged(be);
        return true;
    }

    /**
     * For oilers (Drip Oilers, the Central Lubricator): mB of {@code lubricant} it takes to top {@code be} up by
     * {@link #GRANT_TICKS} now, or 0 when it needs nothing (not a machine, standing still, enough time left, or a
     * faster lubricant on it). The caller drains that much, then calls {@link #apply} with {@link #GRANT_TICKS}.
     */
    public static int topUpCost(@Nullable BlockEntity be, Lubricant lubricant) {
        be = resolve(be);
        if (!lubricant.isFluid() || !isMachine(be) || !(be instanceof KineticBlockEntity kinetic) || kinetic.getSpeed() == 0)
            return 0;
        Lubricant current = active(be);
        if (current != null) {
            if (current.speed() > lubricant.speed())
                return 0;
            if (current.speed() == lubricant.speed() && remainingTicks(be) >= TOP_UP_BELOW)
                return 0;
        }
        return Mth.ceil((float) GRANT_TICKS / lubricant.ticksPerMb()) * costMultiplier(be);
    }

    // ---- Client and goggles -------------------------------------------------------------------------------------

    /** Goggles: one line while lubricated. Called for every kinetic block entity; true when a line was added. */
    public static boolean addGoggleLines(BlockEntity be, List<Component> tooltip) {
        Lubricant lubricant = active(be);
        if (lubricant == null || !isMachine(be))
            return false;
        int seconds = remainingTicks(be) / 20;
        String time = seconds >= 60 ? (seconds / 60) + ":" + String.format("%02d", seconds % 60) : seconds + "s";
        tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.lubrication.goggles",
            lubricant.displayName(), formatFactor(lubricant.speed()), time).withStyle(ChatFormatting.GOLD)));
        return true;
    }

    /** "1.25", "1.5", "2". */
    public static String formatFactor(float factor) {
        String text = String.format(java.util.Locale.ROOT, "%.2f", factor);
        while (text.endsWith("0"))
            text = text.substring(0, text.length() - 1);
        return text.endsWith(".") ? text.substring(0, text.length() - 1) : text;
    }

    /** Client tick of every kinetic block entity: now and then an oil drip under a lubricated, turning machine. */
    public static void clientTick(BlockEntity be) {
        if (!(be instanceof Lubricated lubricated) || lubricated.createevenmorerecipes$getLubricant() == null)
            return;
        Level level = be.getLevel();
        if (level == null)
            return;
        RandomSource random = level.random;
        if (random.nextInt(40) != 0 || active(be) == null || !isMachine(be)
            || be instanceof WorkshopMachineBlockEntity<?> silent && silent.isSilent()
            || !(be instanceof KineticBlockEntity kinetic) || kinetic.getSpeed() == 0)
            return;
        BlockPos pos = be.getBlockPos();
        level.addParticle(ParticleTypes.DRIPPING_HONEY, pos.getX() + 0.15 + random.nextDouble() * 0.7,
            pos.getY() + 0.05, pos.getZ() + 0.15 + random.nextDouble() * 0.7, 0, 0, 0);
    }
}
