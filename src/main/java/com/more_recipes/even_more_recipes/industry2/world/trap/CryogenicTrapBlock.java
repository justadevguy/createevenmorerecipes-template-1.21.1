package com.more_recipes.even_more_recipes.industry2.world.trap;

import com.mojang.serialization.MapCodec;
import com.more_recipes.even_more_recipes.fluids.cold.ColdLevel;
import com.more_recipes.even_more_recipes.fluids.cold.ColdPlateBlock;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.fluids.FluidUtil;

/**
 * The Cryogenic Trap: a Cold source that shares the Cold Plate's {@link ColdPlateBlock#COLD} property, so
 * {@link ColdLevel#around} reads it with no change. It is {@link ColdLevel#CRYOGENIC} while it holds Coolant, else none.
 */
public class CryogenicTrapBlock extends Block implements IBE<CryogenicTrapBlockEntity> {

    public static final MapCodec<CryogenicTrapBlock> CODEC = simpleCodec(CryogenicTrapBlock::new);

    public CryogenicTrapBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(ColdPlateBlock.COLD, ColdLevel.NONE));
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder.add(ColdPlateBlock.COLD));
    }

    /** Fluid containers pour Coolant in. */
    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hit) {
        if (stack.isEmpty())
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (FluidUtil.interactWithFluidHandler(player, hand, level, pos, hit.getDirection()))
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        IBE.onRemove(state, level, pos, newState);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (state.getValue(ColdPlateBlock.COLD) == ColdLevel.NONE || random.nextInt(5) != 0)
            return;
        level.addParticle(ParticleTypes.CLOUD, pos.getX() + random.nextDouble(), pos.getY() + 1.0,
            pos.getZ() + random.nextDouble(), 0, 0.01, 0);
    }

    @Override
    public Class<CryogenicTrapBlockEntity> getBlockEntityClass() {
        return CryogenicTrapBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends CryogenicTrapBlockEntity> getBlockEntityType() {
        return CryogenicTraps.CRYOGENIC_TRAP_BE.get();
    }
}
