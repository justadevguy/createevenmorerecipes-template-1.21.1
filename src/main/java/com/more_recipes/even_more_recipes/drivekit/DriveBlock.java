package com.more_recipes.even_more_recipes.drivekit;

import java.util.function.Supplier;

import com.more_recipes.even_more_recipes.kinetic.transmission.TransmissionBlock;
import com.more_recipes.even_more_recipes.kinetic.transmission.TransmissionBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

public class DriveBlock extends TransmissionBlock {

    public static final BooleanProperty POWERED = BlockStateProperties.POWERED;
    /** The drive is doing its work: reversed, holding the speed down or open. */
    public static final BooleanProperty ACTIVE = BooleanProperty.create("active");

    private final DriveSpec spec;
    private final Supplier<? extends BlockEntityType<? extends TransmissionBlockEntity>> type;

    public DriveBlock(Properties properties, DriveSpec spec, Supplier<? extends BlockEntityType<? extends TransmissionBlockEntity>> type) {
        super(properties);
        this.spec = spec;
        this.type = type;
        registerDefaultState(defaultBlockState().setValue(POWERED, false).setValue(ACTIVE, false));
    }

    public DriveSpec spec() {
        return spec;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(POWERED, ACTIVE);
        super.createBlockStateDefinition(builder);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState state = super.getStateForPlacement(context);
        return state == null ? null : state.setValue(POWERED, context.getLevel().hasNeighborSignal(context.getClickedPos()));
    }

    @Override
    public void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos fromPos, boolean isMoving) {
        if (level.isClientSide)
            return;
        boolean powered = level.hasNeighborSignal(pos);
        if (state.getValue(POWERED) == powered)
            return;
        detachKinetics(level, pos, true);
        level.setBlock(pos, state.setValue(POWERED, powered), Block.UPDATE_CLIENTS);
        if (powered && level.getBlockEntity(pos) instanceof DriveBlockEntity drive)
            drive.reset();
    }

    @Override
    public BlockEntityType<? extends TransmissionBlockEntity> getBlockEntityType() {
        return type.get();
    }
}
