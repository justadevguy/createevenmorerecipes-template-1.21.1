package com.more_recipes.even_more_recipes.nature;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BoneMealItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/**
 * A solid fertilizer: used on anything Bone Meal grows (by hand, by a Deployer or from a Dispenser) it applies Bone
 * Meal {@link #steps} times in a row (the later applications do nothing once the plant is finished). Rich Compost is 2,
 * the fertilizers are 3 / 4 / 5 / 6 (see {@link Nature}).
 */
public class FertilizerItem extends Item {

    private final int steps;

    public FertilizerItem(Properties properties, int steps) {
        super(properties);
        this.steps = steps;
    }

    public int steps() {
        return steps;
    }

    /** Whether {@link #applyAt} would do anything to the block at {@code pos}. */
    public static boolean canApply(Level level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        return state.getBlock() instanceof BonemealableBlock growable && growable.isValidBonemealTarget(level, pos, state);
    }

    /** Applies one fertilizer to the block at {@code pos} (server side), consuming it on success. */
    public static boolean applyAt(Level level, BlockPos pos, ItemStack stack, int steps, @Nullable Player player) {
        if (level.isClientSide || !canApply(level, pos))
            return false;
        ItemStack boneMeal = new ItemStack(Items.BONE_MEAL, steps);
        boolean done = BoneMealItem.applyBonemeal(boneMeal, level, pos, player);
        for (int i = 1; done && i < steps && canApply(level, pos); i++)
            BoneMealItem.applyBonemeal(boneMeal, level, pos, player);
        if (done) {
            level.levelEvent(1505, pos, 15);
            if (player == null || !player.getAbilities().instabuild)
                stack.shrink(1);
        }
        return done;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        if (!canApply(level, pos))
            return InteractionResult.PASS;
        applyAt(level, pos, context.getItemInHand(), steps, context.getPlayer());
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
