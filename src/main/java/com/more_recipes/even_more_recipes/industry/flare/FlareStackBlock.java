package com.more_recipes.even_more_recipes.industry.flare;

import com.mojang.serialization.MapCodec;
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
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.fluids.FluidUtil;

/**
 * Flare Stack: a steel stack with a burner tip that burns surplus fuel fluids away (see {@link FlareStackBlockEntity}).
 * {@link #LIT} is true while it burns: light level 15, flames and smoke at the top, an occasional crackle.
 */
public class FlareStackBlock extends Block implements IBE<FlareStackBlockEntity> {

    public static final MapCodec<FlareStackBlock> CODEC = simpleCodec(FlareStackBlock::new);
    public static final BooleanProperty LIT = BlockStateProperties.LIT;

    /** A flange at the foot and the narrow stack above it. */
    private static final VoxelShape SHAPE = Shapes.or(Block.box(2, 0, 2, 14, 2, 14), Block.box(5, 2, 5, 11, 16, 11));

    public FlareStackBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(LIT, false));
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder.add(LIT));
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    /** Fluid containers pour in with a click (fill only, flare fuels only). */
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
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    /** The tank fill, 0 to 15 (at least 1 while there is any fluid). */
    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return getBlockEntityOptional(level, pos).map(FlareStackBlockEntity::comparatorSignal).orElse(0);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (!state.getValue(LIT))
            return;
        double x = pos.getX() + 0.5;
        double z = pos.getZ() + 0.5;
        double y = pos.getY() + 1.0;
        for (int i = 0; i < 2; i++)
            level.addParticle(ParticleTypes.FLAME, x + (random.nextDouble() - 0.5) * 0.25, y - 0.05,
                z + (random.nextDouble() - 0.5) * 0.25, 0, 0.04, 0);
        if (random.nextInt(3) == 0)
            level.addAlwaysVisibleParticle(ParticleTypes.CAMPFIRE_COSY_SMOKE, true, x + (random.nextDouble() - 0.5) * 0.2,
                y + 0.2, z + (random.nextDouble() - 0.5) * 0.2, 0, 0.07, 0);
        if (random.nextInt(24) == 0)
            level.playLocalSound(x, pos.getY() + 0.5, z, SoundEvents.FIRE_AMBIENT, SoundSource.BLOCKS,
                1.0f + random.nextFloat(), random.nextFloat() * 0.7f + 0.3f, false);
    }

    @Override
    public Class<FlareStackBlockEntity> getBlockEntityClass() {
        return FlareStackBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends FlareStackBlockEntity> getBlockEntityType() {
        return FlareStacks.FLARE_STACK_BE.get();
    }
}
