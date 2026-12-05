package com.more_recipes.even_more_recipes.thermal.heater;

import com.mojang.serialization.MapCodec;
import com.more_recipes.even_more_recipes.thermal.Thermal;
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
import net.neoforged.neoforge.fluids.FluidUtil;

/**
 * A heater for basins and boilers that burns lava piped (or poured) into it instead of a Blaze Burner's fuel. It
 * reuses Create's {@link BlazeBurnerBlock#HEAT_LEVEL} property because Create's basins read the heat of the block
 * below through it; here it is only ever {@link HeatLevel#NONE} (no lava) or {@link HeatLevel#KINDLED} (has lava).
 * It never superheats.
 */
public class LavaHeaterBlock extends Block implements IBE<LavaHeaterBlockEntity> {

    public static final MapCodec<LavaHeaterBlock> CODEC = simpleCodec(LavaHeaterBlock::new);

    public LavaHeaterBlock(Properties properties) {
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

    /** Lava buckets and other fluid containers pour in with a click (fill only, lava only). */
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
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (!isLit(state))
            return;
        if (random.nextInt(10) == 0)
            level.addParticle(ParticleTypes.LAVA, pos.getX() + random.nextDouble(), pos.getY() + 1.0,
                pos.getZ() + random.nextDouble(), 0, 0, 0);
        if (random.nextInt(6) == 0 && level.getBlockState(pos.above()).getCollisionShape(level, pos.above()).isEmpty())
            level.addParticle(ParticleTypes.SMOKE, pos.getX() + 0.25 + random.nextDouble() * 0.5, pos.getY() + 1.0,
                pos.getZ() + 0.25 + random.nextDouble() * 0.5, 0, 0.03, 0);
        if (random.nextInt(60) == 0)
            level.playLocalSound(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5,
                net.minecraft.sounds.SoundEvents.LAVA_AMBIENT, net.minecraft.sounds.SoundSource.BLOCKS,
                0.3f, 0.8f + random.nextFloat() * 0.4f, false);
    }

    @Override
    public Class<LavaHeaterBlockEntity> getBlockEntityClass() {
        return LavaHeaterBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends LavaHeaterBlockEntity> getBlockEntityType() {
        return Thermal.LAVA_HEATER_BE.get();
    }
}
