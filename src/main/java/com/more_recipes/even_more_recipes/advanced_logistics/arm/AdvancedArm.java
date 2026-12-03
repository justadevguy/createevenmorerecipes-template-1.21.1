package com.more_recipes.even_more_recipes.advanced_logistics.arm;

import com.more_recipes.even_more_recipes.advanced_logistics.AdvancedLogistics;
import com.more_recipes.even_more_recipes.parallel.ParallelMachines;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.content.kinetics.mechanicalArm.ArmBlockEntity;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Advanced Mechanical Arm helpers (the mixin package can't hold helper classes).
 * <ul>
 *   <li>Reach: Create only checks an arm's reach on the client, when the points selected with the arm item are sent
 *   after placement ({@code ArmInteractionPointHandler.flushSettings}, widened by
 *   {@code ArmInteractionPointHandlerMixin}). The server trusts the list.</li>
 *   <li>Speed: {@code ArmBlockEntityMixin} scales the per-tick movement progress, on both sides (the client
 *   animates from its own copy). Create's clamp at 256 RPM stays, so the arm is at most twice Create's top speed.</li>
 *   <li>Item checks: Create tests {@code AllBlocks.MECHANICAL_ARM.isIn(stack)} in the point-selection handler and in
 *   blocks that would otherwise take the arm item on right-click (depots, funnels, crafters, filter slots).</li>
 * </ul>
 */
public final class AdvancedArm {

    /** Reach as a multiple of Create's {@code mechanicalArmRange} server config (default 5, so 15). */
    public static final int RANGE_MULTIPLIER = 3;
    /** Movement speed at the same RPM. */
    public static final float SPEED_MULTIPLIER = 2f;
    /** Stress impact as a multiple of Create's arm. */
    public static final int STRESS_MULTIPLIER = 2;

    public static int range() {
        return ArmBlockEntity.getRange() * RANGE_MULTIPLIER;
    }

    /** Create's "is this a Mechanical Arm item" check, also accepting the Advanced and Dual Mechanical Arms. */
    public static boolean isArmItem(Object entry, ItemStack stack, boolean original) {
        return original || entry == AllBlocks.MECHANICAL_ARM && (stack.is(AdvancedLogistics.ADVANCED_MECHANICAL_ARM_ITEM.get())
            || stack.is(ParallelMachines.DUAL_ARM_ITEM.get()));
    }

    /** Create's "is this a Mechanical Arm" block check, also accepting the Advanced and Dual Mechanical Arms. */
    public static boolean isArm(Object entry, BlockState state, boolean original) {
        return original || entry == AllBlocks.MECHANICAL_ARM
            && (state.getBlock() instanceof AdvancedArmBlock || state.is(ParallelMachines.DUAL_ARM.get()));
    }

    private AdvancedArm() {}
}
