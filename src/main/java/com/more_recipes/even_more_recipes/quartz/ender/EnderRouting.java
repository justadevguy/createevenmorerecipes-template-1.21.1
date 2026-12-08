package com.more_recipes.even_more_recipes.quartz.ender;

import java.util.List;

import com.more_recipes.even_more_recipes.compat.sable.SableCompat;
import com.more_recipes.even_more_recipes.quartz.tuning.TuningCrystals;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;

/**
 * The Ender Tuning Crystal's effect (Quartz Q9): a Workshop-base machine with a bound crystal sends its item outputs to
 * the Ender Receptacle the crystal is bound to. Called from {@code WorkshopMachineBlockEntity#routeOutput} only when
 * the machine has the {@code ENDER} effect. The receptacle must be in the same dimension, in a loaded chunk and within
 * {@value #RANGE} blocks (measured through {@link SableCompat}, so a machine or receptacle on a sub-level counts in
 * world space); otherwise nothing is routed and the machine keeps its outputs. Whatever the receptacle can not take
 * stays in the machine's own output buffer.
 */
public final class EnderRouting {

    /** The farthest a bound receptacle may be, in blocks. */
    public static final int RANGE = 64;

    private EnderRouting() {}

    /** The receptacle {@code machine}'s crystal reaches, or null (no crystal, not bound, other dimension, unloaded, too far, gone). */
    public static EnderReceptacleBlockEntity target(WorkshopMachineBlockEntity<?> machine) {
        if (!(machine.getLevel() instanceof ServerLevel level))
            return null;
        ItemStack crystal = machine.upgrades.fittedStack(TuningCrystals.ENDER.get());
        if (crystal == null)
            return null;
        EnderBinding binding = crystal.get(Ender.BINDING.get());
        if (binding == null || !binding.dimension().equals(level.dimension()))
            return null;
        BlockPos pos = binding.pos();
        if (!level.isLoaded(pos) || SableCompat.distanceSqr(level, machine.getBlockPos(), pos) > (double) RANGE * RANGE)
            return null;
        return level.getBlockEntity(pos) instanceof EnderReceptacleBlockEntity receptacle ? receptacle : null;
    }

    /** Offers {@code items} to the bound receptacle; returns what it did not take (all of it when there is no target). */
    public static List<ItemStack> route(WorkshopMachineBlockEntity<?> machine, List<ItemStack> items, boolean simulate) {
        EnderReceptacleBlockEntity receptacle = target(machine);
        return receptacle == null ? items : receptacle.receive(items, simulate);
    }
}
