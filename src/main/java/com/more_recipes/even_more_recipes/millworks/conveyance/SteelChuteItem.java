package com.more_recipes.even_more_recipes.millworks.conveyance;

import com.simibubi.create.foundation.block.ProperWaterloggedBlock;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/** Create's {@code ChuteItem} placement (click the side of a chute to branch off diagonally), narrowed to Steel Chutes. */
public class SteelChuteItem extends BlockItem {

    public SteelChuteItem(Block block, Properties properties) {
        super(block, properties);
    }

    @Override
    public InteractionResult place(BlockPlaceContext context) {
        Direction face = context.getClickedFace();
        BlockPos placedOnPos = context.getClickedPos().relative(face.getOpposite());
        Level level = context.getLevel();
        BlockState placedOnState = level.getBlockState(placedOnPos);

        if (!SteelChuteBlock.isSteelChute(placedOnState) || context.isSecondaryUseActive())
            return super.place(context);
        if (face.getAxis().isVertical())
            return super.place(context);

        BlockPos correctPos = context.getClickedPos().above();
        BlockState blockState = level.getBlockState(correctPos);
        if (blockState.canBeReplaced()) {
            context = BlockPlaceContext.at(context, correctPos, face);
        } else {
            if (!(blockState.getBlock() instanceof SteelChuteBlock block) || level.isClientSide)
                return InteractionResult.FAIL;
            if (block.getFacing(blockState) == Direction.DOWN) {
                level.setBlockAndUpdate(correctPos, ProperWaterloggedBlock.withWater(level,
                    block.updateChuteState(blockState.setValue(SteelChuteBlock.FACING, face),
                        level.getBlockState(correctPos.above()), level, correctPos), correctPos));
                return InteractionResult.SUCCESS;
            }
            return InteractionResult.FAIL;
        }
        return super.place(context);
    }
}
