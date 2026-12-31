package com.more_recipes.even_more_recipes.supercompressed;

import com.more_recipes.even_more_recipes.fluids.glass.GlassTankFurnaceBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Supercompressed Glass Tank Furnace BE: 4x the Compressed tank (256,000 mB) and 1.5x the Compressed speed (3x Create's: the plain
 * tick runs three times, as the Compressed one runs it twice).
 */
public class SupercompressedGlassTankFurnaceBlockEntity extends GlassTankFurnaceBlockEntity {

    public static final int SUPER_CAPACITY = TANK_CAPACITY * 8 * 4;
    /** Plain ticks per game tick (the Compressed furnace runs 2). */
    public static final int SPEED = 3;

    public SupercompressedGlassTankFurnaceBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        tank.setCapacity(SUPER_CAPACITY);
    }

    @Override
    public void tick() {
        super.tick();
        if (level != null && !level.isClientSide) {
            for (int i = 1; i < SPEED; i++)
                super.tick();
        }
    }
}
