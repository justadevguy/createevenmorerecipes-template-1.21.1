package com.more_recipes.even_more_recipes.tacz.gunsmith;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** Compressed Mechanical Gunsmith: twice the speed, four crafts' worth of materials buffered, four times the stress. */
public class CompressedMechanicalGunsmithBlockEntity extends MechanicalGunsmithBlockEntity {

    public static final float SPEED = 2;
    public static final int BUFFERED = 4;
    public static final double STRESS_IMPACT = MechanicalGunsmithBlockEntity.STRESS_IMPACT * 4;

    public CompressedMechanicalGunsmithBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    protected float speedMultiplier() {
        return SPEED;
    }

    @Override
    protected int bufferedCrafts() {
        return BUFFERED;
    }
}
