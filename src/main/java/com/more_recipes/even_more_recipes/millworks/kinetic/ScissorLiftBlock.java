package com.more_recipes.even_more_recipes.millworks.kinetic;

import com.simibubi.create.content.kinetics.base.HorizontalAxisKineticBlock;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/**
 * Steel base of a Scissor Lift: a horizontal shaft through its sides. Whatever sits on its platform (the block above,
 * with everything attached to it) rises 1 to 8 blocks as a contraption. A right-click with an empty hand tries to
 * assemble, as with Create's piston.
 */
public class ScissorLiftBlock extends HorizontalAxisKineticBlock implements IBE<ScissorLiftBlockEntity> {

    public ScissorLiftBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hitResult) {
        if (!player.mayBuild() || player.isShiftKeyDown() || !stack.isEmpty())
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        withBlockEntityDo(level, pos, be -> be.assembleNextTick = true);
        return ItemInteractionResult.SUCCESS;
    }

    @Override
    public Class<ScissorLiftBlockEntity> getBlockEntityClass() {
        return ScissorLiftBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends ScissorLiftBlockEntity> getBlockEntityType() {
        return MillKinetics.SCISSOR_LIFT_BE.get();
    }
}
