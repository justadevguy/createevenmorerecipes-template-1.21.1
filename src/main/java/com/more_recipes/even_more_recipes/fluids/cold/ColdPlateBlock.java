package com.more_recipes.even_more_recipes.fluids.cold;

import com.mojang.serialization.MapCodec;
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
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.fluids.FluidUtil;

/**
 * The Cold Plate: a block whose {@link #COLD} state is the {@link ColdLevel} its tank's fluid gives. Neighbouring
 * machines that need cold read it ({@link ColdLevel#around}). Fluid containers pour in and out with a click.
 */
public class ColdPlateBlock extends Block implements IBE<ColdPlateBlockEntity> {

    public static final MapCodec<ColdPlateBlock> CODEC = simpleCodec(ColdPlateBlock::new);
    /** Blockstate property {@code cold}: none, chilled, frozen, cryogenic, absolute. */
    public static final EnumProperty<ColdLevel> COLD = EnumProperty.create("cold", ColdLevel.class);

    public ColdPlateBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(COLD, ColdLevel.NONE));
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder.add(COLD));
    }

    /** Fluid containers fill the input tank or take from the output tank. */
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

    /** Frost drifting off the plate. */
    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        ColdLevel cold = state.getValue(COLD);
        if (cold == ColdLevel.NONE || random.nextInt(8 - cold.ordinal() * 2) != 0)
            return;
        level.addParticle(cold.satisfies(ColdLevel.CRYOGENIC) ? ParticleTypes.CLOUD : ParticleTypes.SNOWFLAKE,
            pos.getX() + random.nextDouble(), pos.getY() + 1.0, pos.getZ() + random.nextDouble(),
            0, cold.satisfies(ColdLevel.CRYOGENIC) ? 0.01 : -0.01, 0);
    }

    @Override
    public Class<ColdPlateBlockEntity> getBlockEntityClass() {
        return ColdPlateBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends ColdPlateBlockEntity> getBlockEntityType() {
        return ColdPlates.COLD_PLATE_BE.get();
    }
}
