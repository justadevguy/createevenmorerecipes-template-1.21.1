package com.more_recipes.even_more_recipes.fluids.scrubber;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.fluids.pyrolysis.PyrolysisRetortBlockEntity;
import com.more_recipes.even_more_recipes.foundry.blast_furnace.BlastFurnaceBlockEntity;
import com.more_recipes.even_more_recipes.foundry.blast_furnace.BlastFurnacePartBlockEntity;
import com.more_recipes.even_more_recipes.foundry.blast_furnace.BlastFurnaceStructure;
import com.more_recipes.even_more_recipes.industry.crucible.CrucibleBlockEntity;
import com.more_recipes.even_more_recipes.infrastructure.smokestack.Smokestacks;
import com.more_recipes.even_more_recipes.workshop.coke_oven.CokeOvenBlockEntity;
import com.more_recipes.even_more_recipes.workshop.coke_oven.CokeOvenStructure;
import com.more_recipes.even_more_recipes.workshop.coke_oven.CokeOvenValveBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Finds what a Flue Gas Scrubber sits on and whether it is working. From the block under the scrubber it walks down
 * through Smokestacks (the scrubber sits on top of a column), then reads the block there:
 * <ul>
 * <li>Steel Crucible and Pyrolysis Retort: {@code isRunning()}.</li>
 * <li>Coke Oven valve, or any shell block inside a formed Coke Oven cube: the controller bakes.</li>
 * <li>Blast Furnace Tuyere / Tap, or any block of a formed Blast Furnace box (its top): the furnace is burning.</li>
 * </ul>
 * Shell blocks without a block entity are matched by a search for a formed controller whose structure contains the
 * block; the found controller position is cached by the caller and searched again at most once a second.
 */
final class ScrubberHosts {

    private static final int COLUMN_CAP = 32;

    private ScrubberHosts() {}

    /** The block under the column the scrubber tops (the host block), or null if it is not loaded. */
    static @Nullable BlockPos hostPos(Level level, BlockPos scrubber) {
        BlockPos.MutableBlockPos pos = scrubber.below().mutable();
        for (int i = 0; i < COLUMN_CAP; i++) {
            if (!level.isLoaded(pos))
                return null;
            BlockState state = level.getBlockState(pos);
            if (state.is(Smokestacks.SMOKESTACK.get()) || state.is(Smokestacks.COMPRESSED_SMOKESTACK.get()))
                pos.move(0, -1, 0);
            else
                return pos.immutable();
        }
        return null;
    }

    /** True if the BE at {@code host} (or the formed multiblock containing it) is working. */
    static boolean working(Level level, BlockPos host, ScrubberCache cache) {
        BlockEntity be = level.getBlockEntity(host);
        if (be instanceof CrucibleBlockEntity crucible)
            return crucible.isRunning();
        if (be instanceof PyrolysisRetortBlockEntity retort)
            return retort.isRunning();
        if (be instanceof CokeOvenValveBlockEntity valve) {
            CokeOvenBlockEntity oven = valve.controller();
            return oven != null && oven.state() == CokeOvenBlockEntity.State.BAKING;
        }
        if (be instanceof BlastFurnacePartBlockEntity part) {
            BlastFurnaceBlockEntity furnace = part.controller();
            return furnace != null && furnace.isBurning();
        }
        if (be instanceof BlastFurnaceBlockEntity furnace)
            return furnace.isFormed() && furnace.isBurning();
        if (be instanceof CokeOvenBlockEntity oven)
            return oven.state() == CokeOvenBlockEntity.State.BAKING;
        return shell(level, host, cache);
    }

    /** A plain shell block: look for a formed Coke Oven or Blast Furnace whose cube / box contains it. */
    private static boolean shell(Level level, BlockPos host, ScrubberCache cache) {
        if (level.getBlockState(host).isAir())
            return false;
        if (cache.controller != null) {
            Boolean known = controllerWorking(level, cache.controller, host);
            if (known != null)
                return known;
            cache.controller = null;
        }
        long time = level.getGameTime();
        if (time - cache.lastSearch < 20)
            return false;
        cache.lastSearch = time;
        int reach = BlastFurnaceStructure.size(true);
        for (BlockPos p : BlockPos.betweenClosed(host.offset(-reach, -reach, -reach), host.offset(reach, reach, reach))) {
            BlockEntity found = level.isLoaded(p) ? level.getBlockEntity(p) : null;
            if (!(found instanceof CokeOvenBlockEntity) && !(found instanceof BlastFurnaceBlockEntity))
                continue;
            Boolean result = controllerWorking(level, p, host);
            if (result != null) {
                cache.controller = p.immutable();
                return result;
            }
        }
        return false;
    }

    /** null if the controller at {@code pos} is gone, not formed or does not contain {@code host}. */
    private static @Nullable Boolean controllerWorking(Level level, BlockPos pos, BlockPos host) {
        if (!level.isLoaded(pos))
            return null;
        BlockEntity be = level.getBlockEntity(pos);
        if (be instanceof CokeOvenBlockEntity oven && oven.isFormed()
            && CokeOvenStructure.roleOf(pos, oven.front(), oven.compressed, host) != null)
            return oven.state() == CokeOvenBlockEntity.State.BAKING;
        if (be instanceof BlastFurnaceBlockEntity furnace && furnace.isFormed()
            && BlastFurnaceStructure.roleOf(pos, furnace.front(), furnace.compressed, host) != null)
            return furnace.isBurning();
        return null;
    }

    /** Per scrubber: the multiblock controller found for a plain shell host. */
    static final class ScrubberCache {
        @Nullable BlockPos controller;
        long lastSearch = Long.MIN_VALUE / 2;
    }
}
