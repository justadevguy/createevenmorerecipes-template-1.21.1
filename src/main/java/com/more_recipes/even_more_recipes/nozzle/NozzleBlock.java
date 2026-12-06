package com.more_recipes.even_more_recipes.nozzle;

import java.util.Map;

import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.PipeBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

/**
 * Extension / Pressurized Nozzle: a full-block hub that spreads the air current ending on it out of its other sides.
 * Blockstate: one vent boolean per side ({@code north ... down}, true = open) and {@code powered} (redstone shuts
 * every vent). The full collision box is what stops the feeding current on the nozzle (see {@link NozzleFeeds}).
 */
public class NozzleBlock extends Block implements IBE<NozzleBlockEntity>, IWrenchable {
    public static final Map<Direction, BooleanProperty> VENTS = PipeBlock.PROPERTY_BY_DIRECTION;
    public static final BooleanProperty POWERED = BlockStateProperties.POWERED;

    public final NozzleTier tier;

    public NozzleBlock(Properties properties, NozzleTier tier) {
        super(properties);
        this.tier = tier;
        BlockState state = stateDefinition.any().setValue(POWERED, false);
        for (BooleanProperty vent : VENTS.values())
            state = state.setValue(vent, true);
        registerDefaultState(state);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(VENTS.values().toArray(BooleanProperty[]::new));
        builder.add(POWERED);
        super.createBlockStateDefinition(builder);
    }

    public static boolean isVentOpen(BlockState state, Direction side) {
        return state.getValue(VENTS.get(side));
    }

    @Override
    public Class<NozzleBlockEntity> getBlockEntityClass() {
        return NozzleBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends NozzleBlockEntity> getBlockEntityType() {
        return Nozzles.NOZZLE_BE.get();
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(POWERED, context.getLevel().hasNeighborSignal(context.getClickedPos()));
    }

    @Override
    public void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos fromPos,
                                boolean isMoving) {
        if (level.isClientSide)
            return;
        boolean powered = level.hasNeighborSignal(pos);
        if (powered != state.getValue(POWERED))
            level.setBlock(pos, state.setValue(POWERED, powered), 2);
    }

    /** Wrenching a face opens or shuts that vent. */
    @Override
    public InteractionResult onWrenched(BlockState state, UseOnContext context) {
        Level level = context.getLevel();
        BooleanProperty vent = VENTS.get(context.getClickedFace());
        if (!level.isClientSide)
            level.setBlock(context.getClickedPos(), state.cycle(vent), 3);
        IWrenchable.playRotateSound(level, context.getClickedPos());
        return InteractionResult.SUCCESS;
    }
}
