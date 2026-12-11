package com.more_recipes.even_more_recipes.revolution.power;

import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/**
 * Steel-tier Baghouse / Electrostatic Precipitator: scrubs Smokestack or furnace exhaust into Basic Slag & Sulfur.
 */
public class BaghouseBlock extends Block implements IBE<BaghouseBlockEntity>, IWrenchable {

    public BaghouseBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos fromPos, boolean isMoving) {
        super.neighborChanged(state, level, pos, block, fromPos, isMoving);
        if (!level.isClientSide) {
            withBlockEntityDo(level, pos, BaghouseBlockEntity::requestScan);
        }
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }
        withBlockEntityDo(level, pos, be -> be.extractToPlayer(player));
        return InteractionResult.SUCCESS;
    }

    @Override
    public Class<BaghouseBlockEntity> getBlockEntityClass() {
        return BaghouseBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends BaghouseBlockEntity> getBlockEntityType() {
        return SteelPower.BAGHOUSE.type().get();
    }
}
