package com.more_recipes.even_more_recipes.water;

import java.util.function.Supplier;

import com.more_recipes.even_more_recipes.util.device.DeviceBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

public class DistrictRadiatorBlock extends DeviceBlock<DistrictRadiatorBlockEntity> {
    public static final BooleanProperty WARM = BooleanProperty.create("warm");

    public DistrictRadiatorBlock(Properties properties, Supplier<BlockEntityType<? extends DistrictRadiatorBlockEntity>> type) {
        super(properties, DistrictRadiatorBlockEntity.class, type);
        registerDefaultState(defaultBlockState().setValue(WARM, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder.add(WARM));
    }
}
