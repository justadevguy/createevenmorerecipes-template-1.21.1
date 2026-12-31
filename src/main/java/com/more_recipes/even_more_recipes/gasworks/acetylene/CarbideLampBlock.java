package com.more_recipes.even_more_recipes.gasworks.acetylene;

import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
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
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * The Carbide Lamp: each Calcium Carbide put in burns for {@link #BURN_TICKS} ticks (up to {@link #MAX_FUEL} at once),
 * at light level 14. Timed with scheduled ticks, so no block entity.
 */
public class CarbideLampBlock extends Block {

    public static final MapCodec<CarbideLampBlock> CODEC = simpleCodec(CarbideLampBlock::new);
    public static final int MAX_FUEL = 4;
    public static final int BURN_TICKS = 6000;
    public static final IntegerProperty FUEL = IntegerProperty.create("fuel", 0, MAX_FUEL);
    private static final VoxelShape SHAPE = Block.box(5, 0, 5, 11, 11, 11);

    public CarbideLampBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FUEL, 0));
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FUEL);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hit) {
        int fuel = state.getValue(FUEL);
        if (!stack.is(Acetylene.CALCIUM_CARBIDE.get()) || fuel >= MAX_FUEL)
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (!level.isClientSide) {
            level.setBlock(pos, state.setValue(FUEL, fuel + 1), 3);
            if (fuel == 0)
                level.scheduleTick(pos, this, BURN_TICKS);
            stack.consume(1, player);
            level.playSound(null, pos, SoundEvents.FIRECHARGE_USE, SoundSource.BLOCKS, 0.5f, 1.8f);
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        int fuel = state.getValue(FUEL);
        if (fuel <= 0)
            return;
        level.setBlock(pos, state.setValue(FUEL, fuel - 1), 3);
        if (fuel > 1)
            level.scheduleTick(pos, this, BURN_TICKS);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (state.getValue(FUEL) > 0 && random.nextInt(3) == 0)
            level.addParticle(ParticleTypes.SMALL_FLAME, pos.getX() + 0.5, pos.getY() + 0.75, pos.getZ() + 0.5, 0, 0, 0);
    }
}
