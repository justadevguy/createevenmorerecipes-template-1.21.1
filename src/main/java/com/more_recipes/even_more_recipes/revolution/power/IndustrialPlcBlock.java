package com.more_recipes.even_more_recipes.revolution.power;

import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

/**
 * Steel-tier Industrial PLC: monitors adjacent fluid tanks and kinetic networks, emitting redstone above threshold.
 */
public class IndustrialPlcBlock extends Block implements IBE<IndustrialPlcBlockEntity>, IWrenchable {

    public static final BooleanProperty POWERED = BlockStateProperties.POWERED;

    public IndustrialPlcBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(POWERED, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(POWERED);
    }

    @Override
    public boolean isSignalSource(BlockState state) {
        return true;
    }

    @Override
    public int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return state.getValue(POWERED) ? 15 : 0;
    }

    @Override
    public Class<IndustrialPlcBlockEntity> getBlockEntityClass() {
        return IndustrialPlcBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends IndustrialPlcBlockEntity> getBlockEntityType() {
        return SteelPower.INDUSTRIAL_PLC.type().get();
    }
}
