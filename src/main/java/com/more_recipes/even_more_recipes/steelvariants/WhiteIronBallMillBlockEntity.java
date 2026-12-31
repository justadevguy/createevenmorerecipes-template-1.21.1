package com.more_recipes.even_more_recipes.steelvariants;

import com.more_recipes.even_more_recipes.revolution.cast_iron.BallMillBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * White Iron Ball Mill: a Ball Mill that also takes a charge of White Iron Grinding Balls (2.5x, one ball lost in 64 items
 * on average). The Compressed one grinds up to 16 items per cycle.
 */
public class WhiteIronBallMillBlockEntity extends BallMillBlockEntity {

    public static final float BALL_SPEED = 2.5f;
    public static final int BALL_WEAR_CHANCE = 64;
    public static final int COMPRESSED_BATCH = 16;

    private final boolean compressed;

    public WhiteIronBallMillBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, boolean compressed) {
        super(type, pos, state);
        this.compressed = compressed;
    }

    @Override
    protected boolean isMedia(ItemStack stack) {
        return stack.is(WhiteIron.grindingBall()) || super.isMedia(stack);
    }

    @Override
    protected float mediaMultiplier(ItemStack balls) {
        return balls.is(WhiteIron.grindingBall()) ? BALL_SPEED : super.mediaMultiplier(balls);
    }

    @Override
    protected int batch() {
        return compressed ? COMPRESSED_BATCH : 1;
    }

    @Override
    protected void wear(ItemStack balls) {
        if (!balls.is(WhiteIron.grindingBall())) {
            super.wear(balls);
        } else if (level != null && level.random.nextInt(BALL_WEAR_CHANCE) == 0) {
            balls.shrink(1);
            setChanged();
            sendData();
        }
    }
}
