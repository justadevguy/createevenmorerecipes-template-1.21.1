package com.more_recipes.even_more_recipes.fluids.crude;

import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;

/** The Seismic Surveyor: a charge (right-click or a redstone pulse) starts a scan of the 5x5 chunks around it. */
public class SeismicSurveyorBlock extends Block implements IBE<SeismicSurveyorBlockEntity> {

    public static final BooleanProperty POWERED = BlockStateProperties.POWERED;

    public SeismicSurveyorBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(POWERED, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(POWERED);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              net.minecraft.world.InteractionHand hand, BlockHitResult hit) {
        if (!stack.is(CrudeWorks.SEISMIC_CHARGE.get()))
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (level.isClientSide)
            return ItemInteractionResult.SUCCESS;
        withBlockEntityDo(level, pos, be -> {
            if (be.insertCharge() && !player.isCreative())
                stack.shrink(1);
            be.start();
        });
        return ItemInteractionResult.CONSUME;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level.isClientSide)
            return InteractionResult.SUCCESS;
        withBlockEntityDo(level, pos, be -> {
            if (!be.hasReport())
                player.displayClientMessage(Component.translatable(SeismicSurveyorBlockEntity.KEY + "no_report"), true);
            else
                be.reportLines().forEach(player::sendSystemMessage);
        });
        return InteractionResult.CONSUME;
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos fromPos, boolean moving) {
        if (level.isClientSide)
            return;
        boolean powered = level.hasNeighborSignal(pos);
        if (powered == state.getValue(POWERED))
            return;
        level.setBlock(pos, state.setValue(POWERED, powered), Block.UPDATE_CLIENTS);
        if (powered)
            withBlockEntityDo(level, pos, SeismicSurveyorBlockEntity::start);
    }

    @Override
    public Class<SeismicSurveyorBlockEntity> getBlockEntityClass() {
        return SeismicSurveyorBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends SeismicSurveyorBlockEntity> getBlockEntityType() {
        return CrudeWorks.SURVEYOR_BE.get();
    }
}
