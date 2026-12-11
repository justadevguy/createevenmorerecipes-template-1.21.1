package com.more_recipes.even_more_recipes.revolution.cast_iron;

import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/**
 * Cast Iron-tier Producer Gasifier: converts Coal/Charcoal + Water into Producer Gas (syngas) when heated.
 */
public class ProducerGasifierBlock extends Block implements IBE<ProducerGasifierBlockEntity>, IWrenchable {

    public ProducerGasifierBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos fromPos, boolean isMoving) {
        super.neighborChanged(state, level, pos, block, fromPos, isMoving);
        if (!level.isClientSide) {
            withBlockEntityDo(level, pos, ProducerGasifierBlockEntity::requestScan);
        }
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                              Player player, InteractionHand hand, BlockHitResult hit) {
        if (stack.isEmpty()) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (level.isClientSide) {
            return ItemInteractionResult.SUCCESS;
        }
        withBlockEntityDo(level, pos, be -> be.insertFromPlayer(player, hand, stack));
        return ItemInteractionResult.SUCCESS;
    }

    @Override
    public Class<ProducerGasifierBlockEntity> getBlockEntityClass() {
        return ProducerGasifierBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends ProducerGasifierBlockEntity> getBlockEntityType() {
        return CastIronMachines.PRODUCER_GASIFIER.type().get();
    }
}
