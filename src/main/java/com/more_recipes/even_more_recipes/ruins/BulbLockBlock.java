package com.more_recipes.even_more_recipes.ruins;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ButtonBlock;
import net.minecraft.world.level.block.CopperBulbBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/**
 * The lock of a Copper Bulb Vault. Every bulb with a button on it has a bulb two blocks above that shows how it should be;
 * when all match, the iron bars round the lock go. Rotation does not matter, so the lock works however the room is turned.
 */
public class BulbLockBlock extends Block {
    private static final int REACH = 7, UP = 4;

    public BulbLockBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level.isClientSide)
            return InteractionResult.SUCCESS;
        if (!matches(level, pos)) {
            player.displayClientMessage(Component.translatable("createevenmorerecipes.bulb_lock.wrong"), true);
            level.playSound(null, pos, SoundEvents.VAULT_INSERT_ITEM_FAIL, SoundSource.BLOCKS, 1.0F, 1.0F);
            return InteractionResult.CONSUME;
        }
        int opened = 0;
        for (BlockPos at : BlockPos.betweenClosed(pos.offset(-REACH, -UP, -REACH), pos.offset(REACH, UP, REACH)))
            if (level.getBlockState(at).is(Blocks.IRON_BARS)) {
                level.destroyBlock(at, false);
                opened++;
            }
        player.displayClientMessage(Component.translatable("createevenmorerecipes.bulb_lock." + (opened > 0 ? "open" : "done")), true);
        return InteractionResult.CONSUME;
    }

    /** Whether every switchable bulb near the lock shows what the bulb above it shows; false if there is none. */
    public static boolean matches(Level level, BlockPos pos) {
        int bulbs = 0;
        for (BlockPos at : BlockPos.betweenClosed(pos.offset(-REACH, -UP, -REACH), pos.offset(REACH, UP, REACH))) {
            BlockState bulb = level.getBlockState(at);
            if (!(bulb.getBlock() instanceof CopperBulbBlock) || !switchable(level, at))
                continue;
            BlockState shown = level.getBlockState(at.above(2));
            if (!(shown.getBlock() instanceof CopperBulbBlock)
                || shown.getValue(CopperBulbBlock.LIT) != bulb.getValue(CopperBulbBlock.LIT))
                return false;
            bulbs++;
        }
        return bulbs > 0;
    }

    private static boolean switchable(Level level, BlockPos bulb) {
        for (var side : net.minecraft.core.Direction.values())
            if (level.getBlockState(bulb.relative(side)).getBlock() instanceof ButtonBlock)
                return true;
        return false;
    }
}
