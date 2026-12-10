package com.more_recipes.even_more_recipes.fluids.utility;

import org.jetbrains.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.fluids.FluidUtil;

/**
 * Cryo Diffuser: consumes Dry Ice or Liquid Nitrogen to freeze water nearby, cool/extinguish entities, and act as a
 * Bulk Freezing fan booster when placed adjacent to a Freezing catalyst.
 */
public class CryoDiffuserBlock extends Block implements EntityBlock {

    public static final BooleanProperty LIT = BlockStateProperties.LIT;

    public CryoDiffuserBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(LIT, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(LIT);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hitResult) {
        if (!stack.isEmpty() && FluidUtil.interactWithFluidHandler(player, hand, level, pos, hitResult.getDirection()))
            return ItemInteractionResult.SUCCESS;
        if (level.isClientSide)
            return ItemInteractionResult.SUCCESS;
        if (level.getBlockEntity(pos) instanceof CryoDiffuserBlockEntity be) {
            if (stack.isEmpty()) {
                ItemStack prev = be.takeDryIce();
                if (!prev.isEmpty()) {
                    player.setItemInHand(hand, prev);
                    return ItemInteractionResult.SUCCESS;
                }
            } else if (be.insertDryIce(stack, player.getAbilities().instabuild)) {
                return ItemInteractionResult.SUCCESS;
            }
        }
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof CryoDiffuserBlockEntity be)
            be.dropItems();
        super.onRemove(state, level, pos, newState, isMoving);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (!state.getValue(LIT) || random.nextInt(3) != 0)
            return;
        level.addParticle(ParticleTypes.SNOWFLAKE,
            pos.getX() + 0.5 + (random.nextDouble() - 0.5) * 2.0,
            pos.getY() + 0.8 + random.nextDouble() * 0.4,
            pos.getZ() + 0.5 + (random.nextDouble() - 0.5) * 2.0, 0, -0.01, 0);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new CryoDiffuserBlockEntity(FluidUtilities.CRYO_DIFFUSER_BE.get(), pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide || type != FluidUtilities.CRYO_DIFFUSER_BE.get() ? null
            : (lvl, pos, st, be) -> ((CryoDiffuserBlockEntity) be).serverTick();
    }
}
