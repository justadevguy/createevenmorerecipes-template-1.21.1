package com.more_recipes.even_more_recipes.indlog.floor;

import java.util.Map;

import com.more_recipes.even_more_recipes.millworks.conveyance.RollerConveyorBlock;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * A Roller Conveyor ramp that needs no power: a sloped block of four steps (16, 12, 8 and 4 px high, highest at the back)
 * whose rollers carry what stands on it down the slope, along FACING, at the tier's {@link #speed} (blocks per tick).
 * Everything else (feeding the inventory in front, the centre-line pull) is {@link RollerConveyorBlock#carry}. Place the next
 * ramp one block lower in front of it to keep going down; a flat Roller Conveyor takes over at the foot.
 */
public class GravityRollerBlock extends RollerConveyorBlock {

    /** Step tops in pixels from the back to the front. */
    private static final int[] STEPS = {16, 12, 8, 4};
    private static final Map<Direction, VoxelShape> SHAPES;

    static {
        VoxelShape north = Shapes.empty();
        for (int i = 0; i < STEPS.length; i++) {
            // FACING = north: the back is z = 16, the front z = 0, each step 4 px deep.
            north = Shapes.or(north, Block.box(0, 0, 16 - (i + 1) * 4, 16, STEPS[i], 16 - i * 4));
        }
        SHAPES = FloorShapes.horizontal(north);
    }

    private final double speed;

    public GravityRollerBlock(Properties properties, double speed) {
        super(properties);
        this.speed = speed;
    }

    public double speed() {
        return speed;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPES.get(state.getValue(FACING));
    }

    @Override
    public void stepOn(Level level, BlockPos pos, BlockState state, Entity entity) {
        carry(level, pos, entity, state.getValue(FACING), speed);
    }
}
