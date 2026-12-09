package com.more_recipes.even_more_recipes.fluids.argonlamp;

import org.jetbrains.annotations.Nullable;

import com.mojang.serialization.MapCodec;

import net.createmod.catnip.math.VoxelShaper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.FaceAttachedHorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** The Argon Lamp: a Bronze-caged lantern on a floor, wall or ceiling with a 100 mB Argon tank. LIT while it has Argon and is not powered. */
public class ArgonLampBlock extends FaceAttachedHorizontalDirectionalBlock implements EntityBlock {

    public static final MapCodec<ArgonLampBlock> CODEC = simpleCodec(ArgonLampBlock::new);
    public static final BooleanProperty LIT = BlockStateProperties.LIT;

    private static final VoxelShaper SHAPE = VoxelShaper.forDirectional(Block.box(4, 0, 4, 12, 11, 12), Direction.UP);

    public ArgonLampBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(FACE, AttachFace.FLOOR)
            .setValue(LIT, false));
    }

    @Override
    protected MapCodec<? extends FaceAttachedHorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, FACE, LIT);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE.get(getConnectedDirection(state));
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos fromPos, boolean moving) {
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof ArgonLampBlockEntity be)
            be.refresh();
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (!state.getValue(LIT) || random.nextInt(10) != 0)
            return;
        Direction up = getConnectedDirection(state);
        level.addParticle(ParticleTypes.WITCH, pos.getX() + 0.5 + up.getStepX() * 0.15 + (random.nextDouble() - 0.5) * 0.3,
            pos.getY() + 0.5 + up.getStepY() * 0.15 + (random.nextDouble() - 0.5) * 0.3,
            pos.getZ() + 0.5 + up.getStepZ() * 0.15 + (random.nextDouble() - 0.5) * 0.3, 0, 0.01, 0);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new ArgonLampBlockEntity(ArgonLamps.ARGON_LAMP_BE.get(), pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide || type != ArgonLamps.ARGON_LAMP_BE.get() ? null
            : (lvl, pos, st, be) -> ((ArgonLampBlockEntity) be).serverTick();
    }
}
