package com.more_recipes.even_more_recipes.workshop.composter;

import org.jetbrains.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BoneMealItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Rich Compost, a stronger Bone Meal. Used on a block (by hand, by a Deployer or from a Dispenser) it turns Dirt, Coarse
 * Dirt and Grass Blocks into Podzol and Podzol into Mycelium; on anything Bone Meal grows (crops, saplings, flowers...)
 * it acts like two Bone Meal applications.
 */
public class RichCompostItem extends Item {

    public RichCompostItem(Properties properties) {
        super(properties);
    }

    /** What a block becomes under Rich Compost, or null. */
    @Nullable
    public static BlockState converted(BlockState state) {
        if (state.is(Blocks.DIRT) || state.is(Blocks.GRASS_BLOCK) || state.is(Blocks.COARSE_DIRT))
            return Blocks.PODZOL.defaultBlockState();
        if (state.is(Blocks.PODZOL))
            return Blocks.MYCELIUM.defaultBlockState();
        return null;
    }

    /** Whether {@link #applyAt} would do anything to the block at {@code pos}. */
    public static boolean canApply(Level level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        return converted(state) != null
            || state.getBlock() instanceof BonemealableBlock growable && growable.isValidBonemealTarget(level, pos, state);
    }

    /** Applies one Rich Compost to the block at {@code pos} (server side), consuming it on success. */
    public static boolean applyAt(Level level, BlockPos pos, ItemStack stack, @Nullable Player player) {
        if (level.isClientSide)
            return false;
        BlockState state = level.getBlockState(pos);
        BlockState converted = converted(state);
        boolean done = false;
        if (converted != null) {
            level.setBlockAndUpdate(pos, converted);
            level.playSound(null, pos, SoundEvents.COMPOSTER_FILL_SUCCESS, SoundSource.BLOCKS, 1, 1);
            level.levelEvent(1505, pos, 10);
            done = true;
        } else if (canApply(level, pos)) {
            // Two Bone Meals' worth: the second does nothing if the first already finished the plant.
            ItemStack boneMeal = new ItemStack(Items.BONE_MEAL, 2);
            if (BoneMealItem.applyBonemeal(boneMeal, level, pos, player)) {
                BoneMealItem.applyBonemeal(boneMeal, level, pos, player);
                level.levelEvent(1505, pos, 15);
                done = true;
            }
        }
        if (done && (player == null || !player.getAbilities().instabuild))
            stack.shrink(1);
        return done;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        if (!canApply(level, pos))
            return InteractionResult.PASS;
        applyAt(level, pos, context.getItemInHand(), context.getPlayer());
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
