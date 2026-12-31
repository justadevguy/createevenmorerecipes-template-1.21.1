package com.more_recipes.even_more_recipes.trades.late;

import com.more_recipes.even_more_recipes.frontier2.textile.ShapedBlock;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * The Telescope (chat 10, Brass; stretch): right-click to read the sky overhead on the action bar: the weather, the time of day and
 * the moon. A one-off read of the level on use: no block entity, no ticking, no scanning. Only the block position and the level
 * are used (Sable-safe).
 */
public class TelescopeBlock extends ShapedBlock {

    public TelescopeBlock(Properties properties, VoxelShape shape) {
        super(properties, shape);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide) {
            long t = level.getDayTime() % 24000L;
            String when = t < 1000 ? "dawn" : t < 11500 ? "day" : t < 13000 ? "dusk" : "night";
            String weather = level.isThundering() ? "thunder" : level.isRaining() ? "rain" : "clear";
            boolean sky = level.canSeeSky(pos.above());
            player.displayClientMessage(Component.translatable("createevenmorerecipes.telescope.read",
                Component.translatable("createevenmorerecipes.telescope.when." + when),
                Component.translatable("createevenmorerecipes.telescope.weather." + weather),
                Component.translatable("createevenmorerecipes.telescope.moon." + level.getMoonPhase()),
                Component.translatable("createevenmorerecipes.telescope.sky." + (sky ? "open" : "blocked"))), true);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
