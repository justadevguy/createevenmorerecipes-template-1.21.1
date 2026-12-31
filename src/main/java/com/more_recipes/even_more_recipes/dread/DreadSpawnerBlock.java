package com.more_recipes.even_more_recipes.dread;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.TrialSpawnerBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import javax.annotation.Nullable;

/**
 * The purple trial spawner: a vanilla trial spawner that is always ominous and uses the harder Dread config. When the ominous cooldown
 * ends (vanilla clears {@code OMINOUS}) it turns back into the block it replaced.
 */
public class DreadSpawnerBlock extends TrialSpawnerBlock {

    public DreadSpawnerBlock(Properties properties) {
        super(properties);
    }

    @Override
    @Nullable
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        BlockEntityTicker<T> vanilla = super.getTicker(level, state, type);
        if (vanilla == null)
            return null;
        return (l, pos, s, be) -> {
            vanilla.tick(l, pos, s, be);
            if (l instanceof ServerLevel server) {
                BlockState now = server.getBlockState(pos);
                if (now.getBlock() == this && !now.getValue(OMINOUS))
                    DreadSwap.restoreSpawner(server, pos);
            } else if (l.random.nextInt(3) == 0) {
                l.addParticle(ParticleTypes.WITCH, pos.getX() + l.random.nextDouble(), pos.getY() + 0.3 + l.random.nextDouble() * 0.9,
                    pos.getZ() + l.random.nextDouble(), 0, 0.02, 0);
            }
        };
    }
}
