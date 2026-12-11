package com.more_recipes.even_more_recipes.revolution.power;

import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;

/**
 * Steel-tier Waste-Heat Recovery Boiler (HRSG): captures adjacent engine/furnace waste heat
 * to distill Water and supply Heated status to boilers/basins above.
 */
public class HrsgBoilerBlock extends Block implements IBE<HrsgBoilerBlockEntity>, IWrenchable {

    public static final EnumProperty<HeatLevel> HEAT_LEVEL = BlazeBurnerBlock.HEAT_LEVEL;

    public HrsgBoilerBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(HEAT_LEVEL, HeatLevel.NONE));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(HEAT_LEVEL);
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos fromPos, boolean isMoving) {
        super.neighborChanged(state, level, pos, block, fromPos, isMoving);
        if (!level.isClientSide) {
            withBlockEntityDo(level, pos, HrsgBoilerBlockEntity::requestScan);
        }
    }

    @Override
    public Class<HrsgBoilerBlockEntity> getBlockEntityClass() {
        return HrsgBoilerBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends HrsgBoilerBlockEntity> getBlockEntityType() {
        return SteelPower.HRSG_BOILER.type().get();
    }
}
