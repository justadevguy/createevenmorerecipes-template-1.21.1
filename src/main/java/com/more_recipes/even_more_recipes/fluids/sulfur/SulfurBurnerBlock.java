package com.more_recipes.even_more_recipes.fluids.sulfur;

import com.mojang.serialization.MapCodec;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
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
 * Sulfur Burner: burns Sulfur into Sulfur Dioxide. It reuses {@link BlazeBurnerBlock#HEAT_LEVEL} like the Heat Exchanger
 * so Basins and every {@code AutoclaveHeat} reader above see it: KINDLED (Heated) while burning, NONE otherwise.
 */
public class SulfurBurnerBlock extends Block implements IBE<SulfurBurnerBlockEntity> {

    public static final MapCodec<SulfurBurnerBlock> CODEC = simpleCodec(SulfurBurnerBlock::new);

    public SulfurBurnerBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(BlazeBurnerBlock.HEAT_LEVEL, HeatLevel.NONE));
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder.add(BlazeBurnerBlock.HEAT_LEVEL));
    }

    public static boolean isLit(BlockState state) {
        return state.hasProperty(BlazeBurnerBlock.HEAT_LEVEL) && state.getValue(BlazeBurnerBlock.HEAT_LEVEL) == HeatLevel.KINDLED;
    }

    /** Fluid containers fill it with a click (fill only); sulfur items go in through the capability or a click. */
    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hit) {
        if (stack.isEmpty())
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (FluidUtil.interactWithFluidHandler(player, hand, level, pos, hit.getDirection()))
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        if (level.isClientSide)
            return ItemInteractionResult.SUCCESS;
        return onBlockEntityUseItemOn(level, pos, burner -> {
            ItemStack left = burner.fuelInv.insertItem(0, stack.copy(), false);
            if (left.getCount() == stack.getCount())
                return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
            if (!player.isCreative())
                stack.setCount(left.getCount());
            return ItemInteractionResult.SUCCESS;
        });
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        IBE.onRemove(state, level, pos, newState);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (!isLit(state))
            return;
        if (random.nextInt(4) == 0)
            level.addParticle(ParticleTypes.FLAME, pos.getX() + 0.2 + random.nextDouble() * 0.6, pos.getY() + 1.0,
                pos.getZ() + 0.2 + random.nextDouble() * 0.6, 0, 0.02, 0);
        if (random.nextInt(6) == 0 && level.getBlockState(pos.above()).getCollisionShape(level, pos.above()).isEmpty())
            level.addParticle(ParticleTypes.SMOKE, pos.getX() + 0.25 + random.nextDouble() * 0.5, pos.getY() + 1.0,
                pos.getZ() + 0.25 + random.nextDouble() * 0.5, 0, 0.03, 0);
        if (random.nextInt(60) == 0)
            level.playLocalSound(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, SoundEvents.FIRE_AMBIENT,
                SoundSource.BLOCKS, 0.3f, 0.8f + random.nextFloat() * 0.4f, false);
    }

    @Override
    public Class<SulfurBurnerBlockEntity> getBlockEntityClass() {
        return SulfurBurnerBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends SulfurBurnerBlockEntity> getBlockEntityType() {
        return SulfurBurners.SULFUR_BURNER_BE.get();
    }
}
