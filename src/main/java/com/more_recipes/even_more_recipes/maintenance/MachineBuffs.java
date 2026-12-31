package com.more_recipes.even_more_recipes.maintenance;

import com.simibubi.create.content.kinetics.base.BlockBreakingKineticBlockEntity;
import java.util.ArrayList;
import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.hardware.upgrade.CrystalEffect;
import com.more_recipes.even_more_recipes.lubrication.Lubricant;
import com.more_recipes.even_more_recipes.lubrication.Lubrications;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity;
import com.simibubi.create.content.fluids.pump.PumpBlockEntity;
import com.simibubi.create.content.kinetics.base.GeneratingKineticBlockEntity;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.content.kinetics.crusher.CrushingWheelBlockEntity;
import com.simibubi.create.content.kinetics.motor.CreativeMotorBlockEntity;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlockEntity;
import com.simibubi.create.content.processing.recipe.ProcessingOutput;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;

/**
 * The Maintenance update's rules (guide: {@code guide/systems/maintenance.md}). Every buff is a bonus with a
 * duration, stored per channel on the block entity ({@link BuffState}, added to every {@code SmartBlockEntity}).
 *
 * <ul>
 * <li><b>Stacking</b> (as Lubrication): a better grade replaces a worse one; the same rank adds time up to the
 * channel's {@link BuffChannel#maxTicks()} (or the application's own length if longer); a worse one is refused.</li>
 * <li><b>Speed</b>: Lubrication x Cooling x Cutting Fluid's cutting bonus x Overdrive x Fully Serviced, clamped to the
 * machine's cap ({@link #BASE_CAP} plus raisers, at most {@link #MAX_CAP}).</li>
 * <li><b>Stress</b>: Damping on machines (floored with Bearing Kits at {@link #STRESS_FLOOR}), capacity
 * {@code 2 - value} on generators; both applied in the network ({@code KineticNetworkBuffMixin}), pushed on apply
 * and on expiry ({@link #serverTick}).</li>
 * </ul>
 */
public final class MachineBuffs {

    public static final float BASE_CAP = 4.0f;
    public static final float MAX_CAP = 6.0f;
    /** The most any Hyper grade lifts the ceiling to (Superfluid Coolant: {@link #MAX_CAP} + 2). */
    public static final float HYPER_CAP = 8.0f;
    public static final float PRISMATIC_CAP = 0.5f;
    public static final float CUTTING_SPEED = 1.15f;
    public static final float SERVICED_SPEED = 1.1f;
    public static final int SERVICED_CHANNELS = 4;
    public static final float STRESS_FLOOR = 0.5f;
    /** Byproduct Recovery x Verdant crystal never passes this. */
    public static final float CHANCE_CAP = 1.5f;
    /** Ember Lining x Fuel Economy never passes this. */
    public static final float BURN_CAP = 4.0f;
    /**
     * A Burner Bellows Extension turns its boost (1.5 / 2 / 3, Thermal 2.25 / 3 / 4.5) into fuel economy at this share of
     * the gain: x1.25 / 1.5 / 2 (Thermal 1.625 / 2 / 2.75). Fuel never lasts more than {@link #BURN_CAP} times as long,
     * the Ember Lining counted.
     */
    public static final float EXTENSION_BURN_SHARE = 0.5f;
    /** A Crushing Wheel Extension turns its boost into a chance multiplier at this share of the gain (x1.1 / 1.2 / 1.4). */
    public static final float EXTENSION_CHANCE_SHARE = 0.2f;
    public static final int CAP_CACHE_TICKS = 20;
    /** How often an Extension block re-offers its boost to its host (the offer lasts 3x as long). */
    public static final int EXTENSION_REFRESH_TICKS = 20;
    public static final int EXTENSION_OFFER_TICKS = 3 * EXTENSION_REFRESH_TICKS;
    /** Attachments (Coolant Jacket, Cutting Fluid Nozzle, Service Bay): as Drip Oilers. */
    public static final int GRANT_TICKS = Lubrications.GRANT_TICKS;
    public static final int TOP_UP_BELOW = Lubrications.TOP_UP_BELOW;

    private MachineBuffs() {}

    // ---- What takes which channel ---------------------------------------------------------------------------------

    /** Create's Blaze Burners (and the Extreme one) or a {@link BuffHeater}. */
    public static boolean isHeater(@Nullable BlockEntity be) {
        return be instanceof BlazeBurnerBlockEntity || be instanceof BuffHeater;
    }

    /** Machines Cutting Fluid also speeds up: Create's Saws and Drills (and their tiers) and every {@link CuttingMachine}. */
    public static boolean isCuttingMachine(@Nullable BlockEntity be) {
        return be instanceof CuttingMachine || be instanceof BlockBreakingKineticBlockEntity;
    }

    /** Stroke machines Hydraulic Assist speeds up: Create's Mechanical Press and every {@link HydraulicMachine}. */
    public static boolean isHydraulicMachine(@Nullable BlockEntity be) {
        return be instanceof HydraulicMachine || be instanceof com.simibubi.create.content.kinetics.press.MechanicalPressBlockEntity;
    }

    /** Any generator except the Creative Motor. */
    public static boolean isGenerator(@Nullable BlockEntity be) {
        return be instanceof GeneratingKineticBlockEntity && !(be instanceof CreativeMotorBlockEntity);
    }

    public static boolean accepts(@Nullable BlockEntity be, BuffChannel channel) {
        if (!(be instanceof Buffed))
            return false;
        return switch (channel) {
            case COOLING, OVERDRIVE, COOLDOWN, GOVERNOR, HYPER -> Lubrications.isMachine(be);
            case CUTTING -> Lubrications.isProcessingMachine(be) || isWearMachine(be);
            case BYPRODUCT -> Lubrications.isProcessingMachine(be);
            case DAMPING -> Lubrications.isMachine(be) || isGenerator(be);
            case FUEL -> isHeater(be);
            case FERTILE -> be instanceof com.more_recipes.even_more_recipes.nature.farm.CropAreaBlockEntity;
            case ASSIST -> isHydraulicMachine(be);
            case CATALYSIS -> be instanceof ChemicalMachine;
        };
    }

    /**
     * Fluid Expansion machines whose only Cutting Fluid effect is slower wear (B12): chemical machines (catalysts), the
     * Oxy-Hydrogen Burner (nozzles). The Reactor and Electrolyzer are already processing machines.
     */
    public static boolean isWearMachine(@Nullable BlockEntity be) {
        return be instanceof com.more_recipes.even_more_recipes.fluids.steelb.ChemMachine
            || be instanceof com.more_recipes.even_more_recipes.fluids.oxyburner.OxyBurnerBlockEntity;
    }

    /** The block entity at {@code pos} that takes {@code channel} (Lubrication proxies followed), or null. */
    public static @Nullable BlockEntity targetAt(Level level, BlockPos pos, BuffChannel channel) {
        BlockEntity be = Lubrications.resolve(level.getBlockEntity(pos));
        return accepts(be, channel) ? be : null;
    }

    // ---- Reading --------------------------------------------------------------------------------------------------

    public static @Nullable BuffState state(@Nullable BlockEntity be) {
        return be instanceof Buffed buffed ? buffed.createevenmorerecipes$getBuffs() : null;
    }

    private static long now(BlockEntity be) {
        Level level = be.getLevel();
        return level == null ? 0 : level.getGameTime();
    }

    public static @Nullable BuffGrade active(@Nullable BlockEntity be, BuffChannel channel) {
        BuffState state = state(be);
        return state == null ? null : state.active(channel, now(be));
    }

    public static int remainingTicks(@Nullable BlockEntity be, BuffChannel channel) {
        BuffState state = state(be);
        if (state == null || state.active(channel, now(be)) == null)
            return 0;
        return (int) Math.max(0, Math.min(Integer.MAX_VALUE, state.until(channel) - now(be)));
    }

    /** Channels counting for Fully Serviced that are active, Lubrication included. */
    public static int servicedCount(@Nullable BlockEntity be) {
        int count = Lubrications.active(be) != null ? 1 : 0;
        BuffState state = state(be);
        if (state == null)
            return count;
        long now = now(be);
        for (BuffChannel channel : BuffChannel.VALUES)
            if (channel.countsForService() && state.active(channel, now) != null)
                count++;
        return count;
    }

    /** Working-speed multiplier of {@code be} from every consumable buff (Lubrication included), cap applied. */
    public static float speedFactor(@Nullable BlockEntity be) {
        Lubricant lubricant = Lubrications.active(be);
        return combined(be, lubricant == null ? 1 : lubricant.speed());
    }

    /** As {@link #speedFactor}, with the lubricant's Trip Hammer speed. */
    public static float hammerFactor(@Nullable BlockEntity be) {
        Lubricant lubricant = Lubrications.active(be);
        return combined(be, lubricant == null ? 1 : lubricant.hammerSpeed());
    }

    /** The product before the cap (for goggles and the Overclocked advancement). */
    public static float uncappedSpeed(@Nullable BlockEntity be) {
        Lubricant lubricant = Lubrications.active(be);
        float lube = lubricant == null ? 1 : lubricant.speed();
        BuffState state = state(be);
        return state == null ? lube : product(be, state, lube);
    }

    private static float combined(@Nullable BlockEntity be, float lube) {
        BuffState state = state(be);
        if (state == null)
            return lube;
        float factor = product(be, state, lube);
        return factor <= BASE_CAP ? factor : Math.min(factor, cap(be));
    }

    private static float product(BlockEntity be, BuffState state, float lube) {
        long now = now(be);
        float factor = lube;
        int serviced = lube > 1 ? 1 : 0;
        BuffGrade cooling = state.active(BuffChannel.COOLING, now);
        if (cooling != null) {
            factor *= cooling.value();
            serviced++;
        }
        if (state.active(BuffChannel.CUTTING, now) != null) {
            if (isCuttingMachine(be))
                factor *= CUTTING_SPEED;
            serviced++;
        }
        BuffGrade overdrive = state.active(BuffChannel.OVERDRIVE, now);
        if (overdrive != null) {
            factor *= overdrive.value();
            serviced++;
        }
        BuffGrade hyper = state.active(BuffChannel.HYPER, now);
        if (hyper != null)
            factor *= hyper.value();
        BuffGrade assist = state.active(BuffChannel.ASSIST, now);
        if (assist != null)
            factor *= assist.value();
        BuffGrade catalysis = state.active(BuffChannel.CATALYSIS, now);
        if (catalysis != null)
            factor *= catalysis.value();
        if (state.active(BuffChannel.DAMPING, now) != null)
            serviced++;
        if (state.active(BuffChannel.BYPRODUCT, now) != null)
            serviced++;
        if (serviced >= SERVICED_CHANNELS)
            factor *= SERVICED_SPEED;
        float extension = state.extension();
        if (extension > 1 && !isHeater(be)) // a heater's extension is its fuel economy, not a speed
            factor *= extension;
        return factor;
    }

    /**
     * The speed cap: {@link #BASE_CAP} + the best adjacent {@link CapRaiser} + active grades' cap bonus (Cryo Coolant,
     * Overclock Governor, Hyper grade) + the Prismatic Tuning Crystal, at most {@link #MAX_CAP}, or while a Hyper grade is
     * active {@link #MAX_CAP} + that grade's cap bonus (at most {@link #HYPER_CAP}). Cached for {@link #CAP_CACHE_TICKS}
     * on machines with buff state; computed fresh for the rest.
     */
    public static float cap(@Nullable BlockEntity be) {
        if (be == null || be.getLevel() == null)
            return BASE_CAP;
        BuffState state = state(be);
        long now = now(be);
        if (state != null && state.capCheckedAt != Long.MIN_VALUE && now >= state.capCheckedAt
            && now - state.capCheckedAt < CAP_CACHE_TICKS)
            return state.capCache;
        float cap = BASE_CAP;
        Level level = be.getLevel();
        BlockPos pos = be.getBlockPos();
        float sink = 0;
        for (Direction direction : Direction.values()) {
            BlockPos neighbour = pos.relative(direction);
            if (!level.isLoaded(neighbour))
                continue;
            Block block = level.getBlockState(neighbour).getBlock();
            if (block instanceof CapRaiser raiser)
                sink = Math.max(sink, raiser.capBonus());
        }
        cap += sink;
        if (state != null)
            for (BuffChannel channel : BuffChannel.VALUES) {
                BuffGrade grade = state.active(channel, now);
                if (grade != null)
                    cap += grade.capBonus();
            }
        if (be instanceof WorkshopMachineBlockEntity<?> machine && machine.upgrades.hasEffect(CrystalEffect.PRISMATIC))
            cap += PRISMATIC_CAP;
        BuffGrade hyper = state == null ? null : state.active(BuffChannel.HYPER, now);
        cap = Math.min(hyper == null ? MAX_CAP : Math.min(HYPER_CAP, MAX_CAP + hyper.capBonus()), cap);
        // Without buff state nothing can reach the cap (only goggles and the Tablet ask), so it is not cached.
        if (state != null) {
            state.capCache = cap;
            state.capCheckedAt = now;
        }
        return cap;
    }

    /** Damping on a machine: the stress multiplier (with Bearing Kits never below {@link #STRESS_FLOOR}), else 1. */
    public static float stressFactor(@Nullable BlockEntity be) {
        BuffGrade damping = active(be, BuffChannel.DAMPING);
        if (damping == null || isGenerator(be))
            return 1;
        float factor = damping.value();
        if (be instanceof WorkshopMachineBlockEntity<?> machine) {
            float bearing = machine.upgrades.stressFactor();
            if (bearing > 0 && factor * bearing < STRESS_FLOOR)
                factor = STRESS_FLOOR / bearing;
        }
        return factor;
    }

    /** Damping on a generator: the capacity multiplier ({@code 2 - value}), else 1. */
    public static float capacityFactor(@Nullable BlockEntity be) {
        BuffGrade damping = active(be, BuffChannel.DAMPING);
        return damping == null || !isGenerator(be) ? 1 : 2 - damping.value();
    }

    /** Cutting Fluid: how many of {@code amount} points of tool damage to apply (each skipped with 1 - wear). */
    public static int wearDamage(@Nullable BlockEntity be, int amount, RandomSource random) {
        BuffGrade cutting = active(be, BuffChannel.CUTTING);
        if (cutting == null || amount <= 0)
            return amount;
        int damage = 0;
        for (int i = 0; i < amount; i++)
            if (random.nextFloat() < cutting.value())
                damage++;
        return damage;
    }

    /** The Fuel Economy factor of a heater (1 when none). */
    public static float burnFactor(@Nullable BlockEntity be) {
        markBurn(be);
        BuffState state = state(be);
        return state == null ? 1 : fuelValue(be, state, now(be));
    }

    /**
     * Fuel Economy grade x the Burner Bellows Extension (heaters only), at most {@link #BURN_CAP} together with the Ember
     * Lining's halving of a Blaze Burner's fuel. 1 when neither is there.
     */
    private static float fuelValue(@Nullable BlockEntity be, BuffState state, long now) {
        BuffGrade fuel = state.active(BuffChannel.FUEL, now);
        float value = fuel == null ? 1 : fuel.value();
        float extension = state.extension();
        if (extension > 1 && isHeater(be)) {
            value *= burnShare(extension);
            float lining = be instanceof BlazeBurnerBlockEntity burner
                && com.more_recipes.even_more_recipes.quartz.ember.EmberLining.halvesFuel(burner) ? 2 : 1;
            value = Math.min(value, Math.max(1, BURN_CAP / lining));
        }
        return value;
    }

    /** The fuel economy a Burner Bellows Extension with boost {@code extension} gives. */
    public static float burnShare(float extension) {
        return 1 + (extension - 1) * EXTENSION_BURN_SHARE;
    }

    /** The bonus-output chance multiplier a Crushing Wheel Extension with boost {@code extension} gives. */
    public static float chanceShare(float extension) {
        return 1 + (extension - 1) * EXTENSION_CHANCE_SHARE;
    }

    /**
     * Fuel Economy, for a heater counting its fuel down one tick at a time: true when this tick's decrement should
     * happen (the fraction is carried). Always true without the buff.
     */
    public static boolean burnStep(@Nullable BlockEntity be) {
        BuffState state = state(be);
        if (state == null)
            return true;
        state.lastBurn = now(be);
        float fuel = fuelValue(be, state, now(be));
        if (fuel <= 1)
            return true;
        state.fuelCarry += 1 / fuel;
        if (state.fuelCarry >= 1) {
            state.fuelCarry -= 1;
            return true;
        }
        return false;
    }

    /** Fuel Economy for a heater using {@code amount} at once (fuel ticks, mB): the amount to really use. */
    public static int burnScale(@Nullable BlockEntity be, int amount) {
        BuffState state = state(be);
        if (state == null || amount <= 0)
            return amount;
        state.lastBurn = now(be);
        float fuel = fuelValue(be, state, now(be));
        if (fuel <= 1)
            return amount;
        float exact = amount / fuel + state.fuelCarry;
        int whole = Mth.floor(exact);
        state.fuelCarry = exact - whole;
        return whole;
    }

    /** Fertile (Nature): the jobs-per-pass multiplier of a farming area machine (1 when none). */
    public static float workFactor(@Nullable BlockEntity be) {
        BuffGrade fertile = active(be, BuffChannel.FERTILE);
        return fertile == null ? 1 : fertile.value();
    }

    /** Byproduct Recovery: the chance multiplier (1 when none). Combine with Verdant through {@link #boostChances}. */
    public static float chanceFactor(@Nullable BlockEntity be) {
        BuffGrade byproduct = active(be, BuffChannel.BYPRODUCT);
        float factor = byproduct == null ? 1 : byproduct.value();
        // A Crushing Wheel Extension adds a bonus-output chance (recipes with a metal output are skipped by the callers).
        if (be instanceof CrushingWheelBlockEntity) {
            float extension = extensionFactor(be);
            if (extension > 1)
                factor *= chanceShare(extension);
        }
        return factor;
    }

    /** {@code outputs} with every chance below 1 multiplied by {@code factor} (capped at {@link #CHANCE_CAP}, at most 1). */
    public static List<ProcessingOutput> boostChances(List<ProcessingOutput> outputs, float factor) {
        factor = Math.min(CHANCE_CAP, factor);
        List<ProcessingOutput> boosted = new ArrayList<>(outputs.size());
        for (ProcessingOutput output : outputs) {
            float chance = output.getChance();
            boosted.add(chance >= 1 ? output : new ProcessingOutput(output.getStack(), Math.min(1, chance * factor)));
        }
        return boosted;
    }

    /** True if any output is metal (ingot, nugget, raw material, dust, plate): Byproduct Recovery never touches those. */
    public static boolean hasMetalOutput(List<ProcessingOutput> outputs) {
        for (ProcessingOutput output : outputs) {
            ItemStack stack = output.getStack();
            if (WorkshopMachineBlockEntity.isMetal(stack))
                return true;
        }
        return false;
    }

    // ---- Writing --------------------------------------------------------------------------------------------------

    /** Why {@link #apply} would refuse, or null when it would accept. */
    public enum Refusal { NOT_ACCEPTED, BETTER_ACTIVE, FULL, COOLDOWN }

    public static @Nullable Refusal check(@Nullable BlockEntity be, BuffGrade grade) {
        be = Lubrications.resolve(be);
        if (!accepts(be, grade.channel()) || !fits(be, grade) || be.getLevel() == null)
            return Refusal.NOT_ACCEPTED;
        BuffState state = state(be);
        if (state == null)
            return null;
        long now = now(be);
        if (grade.channel() == BuffChannel.OVERDRIVE)
            return state.active(BuffChannel.COOLDOWN, now) != null ? Refusal.COOLDOWN : null;
        BuffGrade current = state.active(grade.channel(), now);
        if (current == null)
            return null;
        if (current.rank() > grade.rank() + 1e-4f)
            return Refusal.BETTER_ACTIVE;
        if (Math.abs(current.rank() - grade.rank()) <= 1e-4f && state.until(grade.channel()) - now >= limit(be, grade))
            return Refusal.FULL;
        return null;
    }

    /**
     * Booster Fluids chat 3: a Fertile grade for one family only. Liquid Experience is for the animal machines (Breeder,
     * Milker, Shearer, Egg Collector, Apiary), Liquid Light for the crop ones (the rest of the farming area machines).
     */
    public static boolean fits(@Nullable BlockEntity be, BuffGrade grade) {
        if (grade == BuffGrades.LIQUID_EXPERIENCE)
            return be instanceof com.more_recipes.even_more_recipes.nature.farm.CropAreaBlockEntity farm && farm.isAnimalMachine();
        if (grade == BuffGrades.LIQUID_LIGHT)
            return be instanceof com.more_recipes.even_more_recipes.nature.farm.CropAreaBlockEntity farm && !farm.isAnimalMachine();
        return true;
    }

    public static boolean canApply(@Nullable BlockEntity be, BuffGrade grade) {
        return check(be, grade) == null;
    }

    /** The Coolant Tuning Crystal doubles fluid buffs (Lubrication's own rule lives in {@code Lubrications.apply}). */
    private static int lasts(BlockEntity be, BuffGrade grade) {
        return grade.isFluid() && be instanceof WorkshopMachineBlockEntity<?> machine
            && machine.upgrades.hasEffect(CrystalEffect.COOLANT) ? 2 : 1;
    }

    private static long limit(BlockEntity be, BuffGrade grade) {
        return (long) grade.channel().maxTicks() * lasts(be, grade);
    }

    /**
     * Buffs {@code be} (proxies followed) with {@code grade} for {@code ticks} by the stacking rules. Server side;
     * syncs the client and pushes stress / capacity / pressure changes. False (nothing changed) when refused.
     */
    public static boolean apply(@Nullable BlockEntity be, BuffGrade grade, int ticks) {
        be = Lubrications.resolve(be);
        if (ticks <= 0 || check(be, grade) != null)
            return false;
        Level level = be.getLevel();
        if (level.isClientSide)
            return false;
        BuffState state = ((Buffed) be).createevenmorerecipes$buffs();
        BuffChannel channel = grade.channel();
        long now = level.getGameTime();
        ticks *= lasts(be, grade);
        if (channel == BuffChannel.OVERDRIVE) {
            int cooldown = state.active(BuffChannel.COOLING, now) != null
                ? BuffGrades.OVERDRIVE_COOLDOWN / 2 : BuffGrades.OVERDRIVE_COOLDOWN;
            state.set(BuffChannel.OVERDRIVE, grade, now + ticks);
            state.set(BuffChannel.COOLDOWN, BuffGrades.COOLDOWN, now + ticks + cooldown);
        } else {
            BuffGrade current = state.active(channel, now);
            long until;
            if (current == null || grade.rank() > current.rank() + 1e-4f) {
                until = now + ticks;
            } else {
                long old = state.until(channel);
                until = Math.min(now + Math.max(limit(be, grade), ticks), Math.max(old, now) + ticks);
                if (until <= old)
                    return false;
            }
            state.set(channel, grade, until);
        }
        changed(be);
        return true;
    }

    /** Removes {@code channel} from {@code be} (Ponder kits, tests). */
    public static void clear(@Nullable BlockEntity be, BuffChannel channel) {
        BuffState state = state(be);
        if (state == null)
            return;
        state.set(channel, null, 0);
        changed(be);
    }

    /**
     * For attachments and the Service Bay: mB of {@code grade}'s fluid it takes to top {@code be} up by
     * {@link #GRANT_TICKS} now, or 0 when it needs nothing (refused, standing still, or enough time left).
     */
    public static int topUpCost(@Nullable BlockEntity be, BuffGrade grade) {
        be = Lubrications.resolve(be);
        if (!grade.isFluid() || check(be, grade) != null || !running(be))
            return 0;
        BuffGrade current = active(be, grade.channel());
        if (current != null && Math.abs(current.rank() - grade.rank()) <= 1e-4f
            && remainingTicks(be, grade.channel()) >= TOP_UP_BELOW)
            return 0;
        return Mth.ceil((float) GRANT_TICKS / grade.ticksPerMb()) * Lubrications.costMultiplier(be);
    }

    /** Item grades for automation (Service Bay item slots): whether one item would be worth using now. */
    public static boolean wantsItem(@Nullable BlockEntity be, BuffGrade grade) {
        be = Lubrications.resolve(be);
        if (check(be, grade) != null || !running(be))
            return false;
        return remainingTicks(be, grade.channel()) < TOP_UP_BELOW;
    }

    /** How long after its last fuel use a heater still counts as {@link #running} (fed by the burn hooks). */
    public static final int HEATER_IDLE_TICKS = 40;

    /**
     * A kinetic block entity that turns; a heater that used fuel within {@link #HEATER_IDLE_TICKS} (or has never been
     * buffed, so the first top-up can start it); any other buffable block entity. Server side only.
     */
    public static boolean running(@Nullable BlockEntity be) {
        if (be instanceof KineticBlockEntity kinetic)
            return kinetic.getSpeed() != 0;
        if (isHeater(be)) {
            BuffState state = state(be);
            return state == null || state.lastBurn >= now(be) - HEATER_IDLE_TICKS;
        }
        return true;
    }

    private static void markBurn(@Nullable BlockEntity be) {
        BuffState state = state(be);
        if (state != null)
            state.lastBurn = now(be);
    }

    /** After any change: save, sync the client, push network / pump changes, schedule the expiry push. */
    public static void changed(BlockEntity be) {
        be.setChanged();
        if (be instanceof SmartBlockEntity smart && be.getLevel() != null && !be.getLevel().isClientSide)
            smart.sendData();
        BuffState state = state(be);
        if (state != null)
            state.capCheckedAt = Long.MIN_VALUE;
        push(be);
        schedule(be);
    }

    /** Pushes the current stress / capacity to the network and the pressure of a pump. Server side. */
    private static void push(BlockEntity be) {
        Level level = be.getLevel();
        if (level == null || level.isClientSide || !(be instanceof KineticBlockEntity kinetic))
            return;
        if (kinetic.hasNetwork()) {
            var network = kinetic.getOrCreateNetwork();
            network.updateStress();
            network.updateCapacity();
        }
        if (be instanceof PumpBlockEntity pump)
            pump.updatePressureChange();
    }

    /** The next game time a push is due (an expiry that changes stress, capacity or pump pressure), or 0. */
    private static void schedule(BlockEntity be) {
        BuffState state = state(be);
        if (be instanceof PumpBlockEntity && state == null && Lubrications.active(be) != null)
            state = ((Buffed) be).createevenmorerecipes$buffs();
        if (state == null || !(be instanceof KineticBlockEntity))
            return;
        long now = now(be);
        long next = Long.MAX_VALUE;
        boolean pump = be instanceof PumpBlockEntity;
        for (BuffChannel channel : BuffChannel.VALUES) {
            if (!pump && channel != BuffChannel.DAMPING)
                continue;
            if (state.active(channel, now) != null)
                next = Math.min(next, state.until(channel) + 1);
        }
        if (pump && Lubrications.active(be) != null)
            next = Math.min(next, Lubrications.lubricatedUntil(be) + 1);
        state.refreshAt = next == Long.MAX_VALUE ? 0 : next;
    }

    /** Called by Lubrication when oil is applied: pumps need their pressure pushed (and the expiry scheduled). */
    public static void lubricationChanged(BlockEntity be) {
        if (be instanceof PumpBlockEntity) {
            push(be);
            schedule(be);
        }
    }

    /** Every server tick of a block entity with a state (from the mixin): runs the scheduled push. */
    public static void serverTick(BlockEntity be, BuffState state) {
        if (state.extFactor > 1 && be.getLevel() != null && be.getLevel().getGameTime() > state.extUntil) {
            state.extFactor = 1;
            state.extSource = null;
            syncExtension(be);
        }
        if (state.refreshAt == 0 || be.getLevel() == null || be.getLevel().getGameTime() < state.refreshAt)
            return;
        state.capCheckedAt = Long.MIN_VALUE;
        push(be);
        schedule(be);
    }

    // ---- Extensions (extension/ package) ------------------------------------------------------------------------------

    /**
     * An Extension block offers its boost {@code factor} to its host {@code host} (proxies not followed: the extension
     * only attaches to the host block entity itself) for {@link #EXTENSION_OFFER_TICKS}. Server side. The best offer wins,
     * the factor counts inside the machine's speed cap, and the client is only synced when the factor changes.
     */
    public static void offerExtension(@Nullable BlockEntity host, BlockPos source, float factor) {
        if (!(host instanceof Buffed buffed) || host.getLevel() == null || host.getLevel().isClientSide)
            return;
        BuffState state = buffed.createevenmorerecipes$getBuffs();
        if (state == null) {
            if (factor <= 1)
                return;
            state = buffed.createevenmorerecipes$buffs();
        }
        long now = now(host);
        if (state.offerExtension(source, factor, now + EXTENSION_OFFER_TICKS, now))
            syncExtension(host);
    }

    /** The extension at {@code source} no longer boosts {@code host}. */
    public static void releaseExtension(@Nullable BlockEntity host, BlockPos source) {
        BuffState state = state(host);
        if (state != null && host.getLevel() != null && !host.getLevel().isClientSide && state.releaseExtension(source))
            syncExtension(host);
    }

    /** The extension factor (1 when none) of {@code host}: goggles, display sources, comparators. */
    public static float extensionFactor(@Nullable BlockEntity host) {
        BuffState state = state(host);
        return state == null ? 1 : state.extension();
    }

    private static void syncExtension(BlockEntity host) {
        host.setChanged();
        if (host instanceof SmartBlockEntity smart && host.getLevel() != null && !host.getLevel().isClientSide)
            smart.sendData();
        BuffState state = state(host);
        if (state != null)
            state.capCheckedAt = Long.MIN_VALUE;
    }

    // ---- Client and goggles ---------------------------------------------------------------------------------------

    /** Goggles: one line per active channel, then the cap line when the speed is clamped. */
    public static boolean addGoggleLines(BlockEntity be, List<Component> tooltip) {
        BuffState state = state(be);
        if (state == null)
            return false;
        long now = now(be);
        boolean added = false;
        for (BuffChannel channel : BuffChannel.VALUES) {
            BuffGrade grade = state.active(channel, now);
            if (grade == null)
                continue;
            Component effect = effect(be, grade);
            tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.maintenance.goggles",
                Component.translatable(channel.langKey()), grade.displayName(), effect,
                time((int) (state.until(channel) - now))).withStyle(channel.color())));
            added = true;
        }
        if (state.extension() > 1) {
            boolean heater = isHeater(be);
            tooltip.add(Component.literal("    ").append(Component.translatable(
                heater ? "createevenmorerecipes.maintenance.goggles.extension.burn"
                    : "createevenmorerecipes.maintenance.goggles.extension",
                Lubrications.formatFactor(heater ? fuelValue(be, state, now) : state.extension()))
                .withStyle(ChatFormatting.AQUA)));
            if (be instanceof CrushingWheelBlockEntity)
                tooltip.add(Component.literal("    ").append(Component.translatable(
                    "createevenmorerecipes.maintenance.goggles.extension.chance",
                    Lubrications.formatFactor(Math.min(CHANCE_CAP, chanceShare(state.extension()))))
                    .withStyle(ChatFormatting.AQUA)));
            added = true;
        }
        if (!added)
            return false;
        if (servicedCount(be) >= SERVICED_CHANNELS)
            tooltip.add(Component.literal("    ").append(Component.translatable(
                "createevenmorerecipes.maintenance.goggles.serviced").withStyle(ChatFormatting.GOLD)));
        float uncapped = uncappedSpeed(be);
        float cap = cap(be);
        if (uncapped > cap + 1e-3f)
            tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.maintenance.goggles.capped",
                Lubrications.formatFactor(cap)).withStyle(ChatFormatting.GRAY)));
        return true;
    }

    /** "x1.3 speed", "x0.8 stress", "x1.2 capacity", ... */
    public static Component effect(@Nullable BlockEntity be, BuffGrade grade) {
        String key = "createevenmorerecipes.maintenance.effect." + grade.channel().name().toLowerCase(java.util.Locale.ROOT);
        float value = grade.value();
        if (grade.channel() == BuffChannel.DAMPING && isGenerator(be)) {
            key += ".generator";
            value = 2 - value;
        }
        if (grade.channel() == BuffChannel.HYPER)
            return Component.translatable(key, Lubrications.formatFactor(value), Lubrications.formatFactor(grade.capBonus()));
        if (grade.channel() == BuffChannel.GOVERNOR || grade.capBonus() > 0 && grade.channel() != BuffChannel.COOLING)
            return Component.translatable(key, Lubrications.formatFactor(grade.capBonus()));
        return Component.translatable(key, Lubrications.formatFactor(value));
    }

    /** "1:05" or "42s". */
    public static String time(int ticks) {
        int seconds = Math.max(0, ticks) / 20;
        return seconds >= 60 ? (seconds / 60) + ":" + String.format("%02d", seconds % 60) : seconds + "s";
    }

    /** Client tick of a block entity with a state: now and then a particle for its strongest visible buff. */
    public static void clientTick(BlockEntity be, BuffState state) {
        Level level = be.getLevel();
        if (level == null)
            return;
        RandomSource random = level.random;
        if (random.nextInt(30) != 0)
            return;
        if (be instanceof WorkshopMachineBlockEntity<?> silent && silent.isSilent())
            return;
        long now = level.getGameTime();
        if (be instanceof KineticBlockEntity kinetic && kinetic.getSpeed() == 0 && !isGenerator(be))
            return;
        BlockPos pos = be.getBlockPos();
        double x = pos.getX() + 0.1 + random.nextDouble() * 0.8;
        double y = pos.getY() + 0.2 + random.nextDouble() * 0.7;
        double z = pos.getZ() + 0.1 + random.nextDouble() * 0.8;
        if (state.active(BuffChannel.HYPER, now) != null)
            level.addParticle(ParticleTypes.REVERSE_PORTAL, x, y, z, 0, 0.03, 0);
        else if (state.active(BuffChannel.OVERDRIVE, now) != null)
            level.addParticle(ParticleTypes.ELECTRIC_SPARK, x, y, z, 0, 0.02, 0);
        else if (state.active(BuffChannel.CATALYSIS, now) != null)
            level.addParticle(ParticleTypes.WITCH, x, y, z, 0, 0.02, 0);
        else if (state.active(BuffChannel.ASSIST, now) != null)
            level.addParticle(ParticleTypes.CRIT, x, y, z, 0, 0.02, 0);
        else if (servicedCount(be) >= SERVICED_CHANNELS)
            level.addParticle(ParticleTypes.END_ROD, x, pos.getY() + 1.05, z, 0, 0.01, 0);
        else if (state.active(BuffChannel.COOLING, now) != null)
            level.addParticle(ParticleTypes.SNOWFLAKE, x, y, z, 0, -0.01, 0);
        else if (state.active(BuffChannel.FUEL, now) != null)
            level.addParticle(ParticleTypes.SMOKE, x, pos.getY() + 1.0, z, 0, 0.03, 0);
        else if (state.active(BuffChannel.FERTILE, now) != null)
            level.addParticle(ParticleTypes.HAPPY_VILLAGER, x, y, z, 0, 0.01, 0);
    }
}
