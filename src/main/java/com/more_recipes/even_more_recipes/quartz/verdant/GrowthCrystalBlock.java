package com.more_recipes.even_more_recipes.quartz.verdant;

import com.more_recipes.even_more_recipes.frontier.sprinkler.IrrigationSprinklerBlockEntity;
import com.more_recipes.even_more_recipes.quartz.BuddingQuartzBlock;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * The Growth Crystal (Quartz Q10, early). No block entity: it lives on scheduled ticks. Every {@value #INTERVAL}
 * ticks it gives up to {@value #RANDOM_TICKS} random ticks to random growable blocks in the 7 x 3 x 7 box around it
 * (3 blocks sideways, 1 up and down): crops, stems, saplings and the other plants an Irrigation Sprinkler grows
 * ({@link IrrigationSprinklerBlockEntity#isGrowable}), and budding quartz blocks. It tries random positions
 * ({@value #ATTEMPTS} at most) and never scans the box.
 */
public class GrowthCrystalBlock extends Block {
    public static final int INTERVAL = 40;
    public static final int RANDOM_TICKS = 4;
    public static final int ATTEMPTS = 16;
    public static final int RANGE = 3;
    public static final int HEIGHT = 1;

    private static final VoxelShape SHAPE = Block.box(4, 0, 4, 12, 12, 12);

    public GrowthCrystalBlock(Properties properties) {
        super(properties);
    }

    /** Whether a block gets a random tick from a Growth Crystal. */
    public static boolean isTarget(BlockState state) {
        return IrrigationSprinklerBlockEntity.isGrowable(state)
            || (state.getBlock() instanceof BuddingQuartzBlock && state.isRandomlyTicking());
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        if (!oldState.is(this) && !level.isClientSide && !level.getBlockTicks().hasScheduledTick(pos, this))
            level.scheduleTick(pos, this, INTERVAL);
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        level.scheduleTick(pos, this, INTERVAL);
        BlockPos.MutableBlockPos target = new BlockPos.MutableBlockPos();
        int wanted = RANDOM_TICKS;
        for (int attempt = 0; attempt < ATTEMPTS && wanted > 0; attempt++) {
            target.set(pos.getX() + random.nextInt(2 * RANGE + 1) - RANGE,
                pos.getY() + random.nextInt(2 * HEIGHT + 1) - HEIGHT,
                pos.getZ() + random.nextInt(2 * RANGE + 1) - RANGE);
            if (!level.isLoaded(target))
                continue;
            BlockState targetState = level.getBlockState(target);
            if (!isTarget(targetState))
                continue;
            targetState.randomTick(level, target, random);
            if (wanted == RANDOM_TICKS)
                level.sendParticles(ParticleTypes.HAPPY_VILLAGER, target.getX() + .5, target.getY() + .5,
                    target.getZ() + .5, 2, .25, .25, .25, 0);
            wanted--;
        }
    }
}
