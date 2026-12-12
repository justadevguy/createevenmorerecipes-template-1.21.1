package com.more_recipes.even_more_recipes.workshop.vacuum;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.IntConsumer;
import java.util.function.IntSupplier;
import java.util.function.Predicate;
import java.util.function.ToDoubleFunction;

import org.jetbrains.annotations.Nullable;

import com.simibubi.create.AllItems;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;

/**
 * The pulling and swallowing shared by a placed Item Vacuum ({@link ItemVacuumBlockEntity}, which swallows into its own
 * buffer) and one on a moving contraption ({@link ItemVacuumMovement}, which swallows into the contraption's storage).
 * One call is one scan: find the item entities and experience orbs in reach, swallow those close enough into the
 * {@code sink}, steer the rest towards the block.
 *
 * @param world      the centre of the vacuum in world space (entities live there)
 * @param distSqr    squared distance from the vacuum to a world position (through Sable for a placed block)
 * @param radius     the pull radius in blocks
 * @param forward    the unit direction a moving contraption travels in, or null: items in a 60 degree cone ahead of it
 *                   are reached {@link VacuumTier#FORWARD_FACTOR} times further
 * @param filter     which item stacks count (experience is never filtered)
 * @param sink       where swallowed items go; an item is only taken while some of it fits here
 * @param xp         experience points kept back until they make a whole nugget
 * @param rpm        the speed, for how hard things are pulled
 */
record VacuumPull(Level level, Vec3 world, ToDoubleFunction<Vec3> distSqr, VacuumTier tier, double radius,
                  @Nullable Vec3 forward, Predicate<ItemStack> filter, IItemHandler sink, IntSupplier xp, IntConsumer setXp,
                  float rpm) {

    /** At most this many entities are pulled (the nearest) each tick, so a pile of items can't lag the server. */
    static final int MAX_PULLED = 64;
    /** Points of experience in one Nugget of Experience (Create's {@code ExperienceNuggetItem}: 3 per nugget). */
    static final int XP_PER_NUGGET = 3;
    /** The forward cone: cosine of 60 degrees. */
    private static final double CONE = 0.5;

    enum Result {
        /** Nothing in reach: the caller may back off for a few ticks. */
        NOTHING,
        /** Something was pulled, nothing swallowed. */
        PULLED,
        /** At least one item or orb was swallowed. */
        ABSORBED
    }

    /** The reach towards a world position: longer straight ahead of a moving contraption. */
    private double reachSqr(Vec3 pos) {
        double reach = radius;
        if (forward != null) {
            Vec3 dir = pos.subtract(world);
            double length = dir.length();
            if (length > 1.0E-3 && dir.dot(forward) / length > CONE)
                reach *= VacuumTier.FORWARD_FACTOR;
        }
        return reach * reach;
    }

    Result run() {
        double maxReach = forward != null ? radius * VacuumTier.FORWARD_FACTOR : radius;
        AABB box = new AABB(world, world).inflate(maxReach);
        List<ItemEntity> items = level.getEntitiesOfClass(ItemEntity.class, box,
            item -> wants(item) && distSqr.applyAsDouble(item.position()) <= reachSqr(item.position()));
        List<ExperienceOrb> orbs = level.getEntitiesOfClass(ExperienceOrb.class, box,
            orb -> orb.isAlive() && canTakeXp(orb.getValue()) && distSqr.applyAsDouble(orb.position()) <= reachSqr(orb.position()));
        if (items.isEmpty() && orbs.isEmpty())
            return Result.NOTHING;

        boolean absorbedAny = false;
        double absorbSqr = tier.absorbRange * tier.absorbRange;
        int budget = tier.perTick;
        List<Entity> pulled = new ArrayList<>();
        items.sort(Comparator.comparingDouble(item -> item.position().distanceToSqr(world)));
        for (ItemEntity item : items) {
            if (budget > 0 && item.position().distanceToSqr(world) <= absorbSqr && absorb(item, tier.perAbsorb)) {
                budget--;
                absorbedAny = true;
                if (item.isAlive())
                    pulled.add(item);
            } else {
                pulled.add(item);
            }
        }
        budget = tier.perTick;
        orbs.sort(Comparator.comparingDouble(orb -> orb.position().distanceToSqr(world)));
        for (ExperienceOrb orb : orbs) {
            if (budget > 0 && orb.position().distanceToSqr(world) <= absorbSqr && canTakeXp(orb.getValue())) {
                setXp.accept(xp.getAsInt() + orb.getValue());
                orb.discard();
                settleXp();
                budget--;
                absorbedAny = true;
            } else {
                pulled.add(orb);
            }
        }

        double strength = 0.08 + 0.22 * Math.min(1, rpm / 256);
        for (int i = 0; i < Math.min(pulled.size(), MAX_PULLED); i++)
            pull(pulled.get(i), world, strength);
        return absorbedAny ? Result.ABSORBED : Result.PULLED;
    }

    /** An item entity this vacuum would take: no pickup delay, passes the filter, and some of it fits. */
    private boolean wants(ItemEntity item) {
        if (!item.isAlive() || item.hasPickUpDelay() || item.getPersistentData().contains("PreventRemoteMovement"))
            return false;
        ItemStack stack = item.getItem();
        if (stack.isEmpty() || !filter.test(stack))
            return false;
        return ItemHandlerHelper.insertItemStacked(sink, stack.copyWithCount(1), true).isEmpty();
    }

    /** Moves up to {@code max} items of the entity into the sink; false if nothing moved. */
    private boolean absorb(ItemEntity item, int max) {
        ItemStack stack = item.getItem();
        int attempt = Math.min(max, stack.getCount());
        ItemStack left = ItemHandlerHelper.insertItemStacked(sink, stack.copyWithCount(attempt), false);
        int moved = attempt - left.getCount();
        if (moved <= 0)
            return false;
        if (moved >= stack.getCount())
            item.discard();
        else
            item.setItem(stack.copyWithCount(stack.getCount() - moved));
        return true;
    }

    private static void pull(Entity entity, Vec3 target, double strength) {
        Vec3 delta = target.subtract(entity.position().add(0, entity.getBbHeight() / 2, 0));
        double distance = delta.length();
        if (distance < 1.0E-3)
            return;
        // Gentler right at the block, so entities don't jitter against it.
        double scale = strength * Math.min(1, 0.25 + distance / 2);
        entity.setDeltaMovement(entity.getDeltaMovement().scale(0.5).add(delta.scale(scale / distance)));
        entity.hurtMarked = true;
    }

    // ---- Experience ---------------------------------------------------------------------------------------------

    private boolean canTakeXp(int value) {
        return canTakeXp(sink, xp.getAsInt(), value);
    }

    /** Whether the nuggets of {@code stored} points plus {@code value} points fit the sink. */
    static boolean canTakeXp(IItemHandler sink, int stored, int value) {
        int nuggets = (stored + value) / XP_PER_NUGGET;
        if (nuggets == 0)
            return true;
        return ItemHandlerHelper.insertItemStacked(sink, new ItemStack(AllItems.EXP_NUGGET.get(), nuggets), true).isEmpty();
    }

    private void settleXp() {
        setXp.accept(settleXp(sink, xp.getAsInt()));
    }

    /** Turns stored points into nuggets as far as the sink has room; returns the points left. */
    static int settleXp(IItemHandler sink, int stored) {
        int nuggets = stored / XP_PER_NUGGET;
        if (nuggets == 0)
            return stored;
        ItemStack left = ItemHandlerHelper.insertItemStacked(sink, new ItemStack(AllItems.EXP_NUGGET.get(), nuggets), false);
        return stored - (nuggets - left.getCount()) * XP_PER_NUGGET;
    }
}
