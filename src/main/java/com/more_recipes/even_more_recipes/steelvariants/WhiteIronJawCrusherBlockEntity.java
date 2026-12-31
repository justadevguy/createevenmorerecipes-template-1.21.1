package com.more_recipes.even_more_recipes.steelvariants;

import com.more_recipes.even_more_recipes.frontier.FrontierTier;
import com.more_recipes.even_more_recipes.frontier.jaw_crusher.JawCrusherBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** White Iron Jaw Crusher: the Jaw Crusher with wear-proof jaws, at twice its speed. */
public class WhiteIronJawCrusherBlockEntity extends JawCrusherBlockEntity {

    public static final float SPEED = 2.0f;

    public WhiteIronJawCrusherBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, FrontierTier.BASE);
    }

    @Override
    protected float speedMultiplier() {
        return SPEED;
    }
}
