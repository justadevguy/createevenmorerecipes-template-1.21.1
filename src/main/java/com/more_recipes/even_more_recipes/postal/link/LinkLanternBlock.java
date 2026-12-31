package com.more_recipes.even_more_recipes.postal.link;

import java.util.function.Supplier;

import com.more_recipes.even_more_recipes.logext.LogExtBlockEntity;
import com.more_recipes.even_more_recipes.logext.LogExtKind;
import com.more_recipes.even_more_recipes.logext.LogExtSignalBlock;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

/**
 * Link Lantern: a Stock Link plate (Logistics Extensions framework) that lights up and gives a redstone pulse while its link
 * answers a request. {@code LIT} carries the light ({@value #LIGHT}); the block entity switches it.
 */
public class LinkLanternBlock extends LogExtSignalBlock {

    public static final BooleanProperty LIT = BlockStateProperties.LIT;
    public static final int LIGHT = 15;

    public LinkLanternBlock(BlockBehaviour.Properties properties, LogExtKind kind,
                            Supplier<BlockEntityType<LogExtBlockEntity>> type) {
        super(properties, kind, type);
        registerDefaultState(defaultBlockState().setValue(LIT, false).setValue(FACING, Direction.DOWN));
    }

    public static BlockBehaviour.Properties light(BlockBehaviour.Properties properties) {
        return properties.lightLevel(state -> state.getValue(LIT) ? LIGHT : 0);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(LIT);
    }
}
