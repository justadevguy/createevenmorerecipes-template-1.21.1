package com.more_recipes.even_more_recipes.industry2.castiron.heater;

import com.mojang.serialization.MapCodec;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;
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
import net.neoforged.neoforge.items.ItemHandlerHelper;

/**
 * A heater that burns coal, charcoal, coke and coal blocks from its 4-slot buffer. Like the Heat Exchanger it reuses
 * {@link BlazeBurnerBlock#HEAT_LEVEL}: NONE, or KINDLED (Heated) while fuel burns. It never gives Superheated.
 */
public class CastIronHeatExchangerBlock extends Block implements IBE<CastIronHeatExchangerBlockEntity> {

    public static final MapCodec<CastIronHeatExchangerBlock> CODEC = simpleCodec(CastIronHeatExchangerBlock::new);

    public CastIronHeatExchangerBlock(Properties properties) {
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
        return state.getValue(BlazeBurnerBlock.HEAT_LEVEL) == HeatLevel.KINDLED;
    }

    /** A click with a fuel puts it into the buffer. */
    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hit) {
        if (stack.isEmpty() || !CastIronHeatExchangerBlockEntity.isFuel(stack))
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (level.isClientSide)
            return ItemInteractionResult.SUCCESS;
        withBlockEntityDo(level, pos, heater -> {
            ItemStack left = ItemHandlerHelper.insertItemStacked(heater.fuelInv, stack.copy(), false);
            if (!player.isCreative())
                stack.setCount(left.getCount());
        });
        return ItemInteractionResult.SUCCESS;
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        IBE.onRemove(state, level, pos, newState);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (!isLit(state))
            return;
        if (random.nextInt(8) == 0)
            level.addParticle(ParticleTypes.SMALL_FLAME, pos.getX() + random.nextDouble(), pos.getY() + 1.0,
                pos.getZ() + random.nextDouble(), 0, 0.01, 0);
        if (random.nextInt(5) == 0 && level.getBlockState(pos.above()).getCollisionShape(level, pos.above()).isEmpty())
            level.addParticle(ParticleTypes.SMOKE, pos.getX() + 0.25 + random.nextDouble() * 0.5, pos.getY() + 1.0,
                pos.getZ() + 0.25 + random.nextDouble() * 0.5, 0, 0.03, 0);
    }

    @Override
    public Class<CastIronHeatExchangerBlockEntity> getBlockEntityClass() {
        return CastIronHeatExchangerBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends CastIronHeatExchangerBlockEntity> getBlockEntityType() {
        return CastIronHeaters.HEAT_EXCHANGER_BE.get();
    }
}
