package com.more_recipes.even_more_recipes.ruins;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HalfTransparentBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Ice over the Frozen Cistern: it gives way under a player who does not sneak, and leaves water behind. */
public class ThinIceBlock extends HalfTransparentBlock {
    public static final MapCodec<ThinIceBlock> CODEC = simpleCodec(ThinIceBlock::new);
    private static final int BREAKS_AFTER = 12;

    public ThinIceBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<ThinIceBlock> codec() {
        return CODEC;
    }

    /** Seen through, so that what waits below can see who walks above. */
    @Override
    protected VoxelShape getVisualShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return Shapes.empty();
    }

    @Override
    public void stepOn(Level level, BlockPos pos, BlockState state, Entity entity) {
        if (!level.isClientSide && entity instanceof Player player && !player.isSteppingCarefully() && !player.isSpectator()
            && !level.getBlockTicks().hasScheduledTick(pos, this)) {
            level.playSound(null, pos, net.minecraft.sounds.SoundEvents.GLASS_HIT, net.minecraft.sounds.SoundSource.BLOCKS, 1.0F, 0.6F);
            level.scheduleTick(pos, this, BREAKS_AFTER);
        }
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        level.levelEvent(2001, pos, net.minecraft.world.level.block.Block.getId(state));
        level.setBlockAndUpdate(pos, Blocks.WATER.defaultBlockState());
    }
}
