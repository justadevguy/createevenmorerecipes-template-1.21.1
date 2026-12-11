package com.more_recipes.even_more_recipes.fluids2.soulstill;

import java.util.function.Supplier;

import com.more_recipes.even_more_recipes.fluids2.brewing.KettleBlock;
import com.more_recipes.even_more_recipes.fluids2.brewing.KettleBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** The Soul Still: a Kettle block without the top shaft (it needs no rotation, only a burner below). */
public class SoulStillBlock extends KettleBlock {

    public SoulStillBlock(Properties properties, boolean compressed,
                          Supplier<? extends BlockEntityType<? extends KettleBlockEntity>> type) {
        super(properties, compressed, type);
    }

    @Override
    public boolean hasShaftTowards(LevelReader world, BlockPos pos, BlockState state, Direction face) {
        return false;
    }
}
