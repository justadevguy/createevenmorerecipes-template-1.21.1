package com.more_recipes.even_more_recipes.infrastructure.water;

import com.mojang.serialization.MapCodec;
import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.fluids.FluidUtil;

/** The Fire Hydrant: FACING is the spray direction; sprays while powered and holding water (see the block entity). */
public class FireHydrantBlock extends HorizontalDirectionalBlock implements IBE<FireHydrantBlockEntity>, IWrenchable {

    public static final MapCodec<FireHydrantBlock> CODEC = simpleCodec(FireHydrantBlock::new);
    public static final BooleanProperty ACTIVE = BooleanProperty.create("active");
    public static final BooleanProperty POWERED = BlockStateProperties.POWERED;

    private static final VoxelShape SHAPE = Block.box(3, 0, 3, 13, 14, 13);

    public FireHydrantBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH).setValue(ACTIVE, false).setValue(POWERED, false));
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder.add(FACING, ACTIVE, POWERED));
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite())
            .setValue(POWERED, context.getLevel().hasNeighborSignal(context.getClickedPos()));
    }

    @Override
    public BlockState getRotatedBlockState(BlockState state, Direction targetedFace) {
        return targetedFace.getAxis() == Direction.Axis.Y ? state.setValue(FACING, state.getValue(FACING).getClockWise()) : state;
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos fromPos, boolean moved) {
        if (level.isClientSide)
            return;
        boolean powered = level.hasNeighborSignal(pos);
        if (powered != state.getValue(POWERED))
            level.setBlock(pos, state.setValue(POWERED, powered), Block.UPDATE_CLIENTS);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    /** Fluid containers pour in with a click (not through the front). */
    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hit) {
        if (!stack.isEmpty() && hit.getDirection() != state.getValue(FACING)
            && FluidUtil.interactWithFluidHandler(player, hand, level, pos, hit.getDirection()))
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    /** A burst of spray along the cone, client only and only while ACTIVE. */
    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (!state.getValue(ACTIVE))
            return;
        Direction facing = state.getValue(FACING);
        double x = pos.getX() + .5 + facing.getStepX() * .6;
        double y = pos.getY() + .5;
        double z = pos.getZ() + .5 + facing.getStepZ() * .6;
        for (int i = 0; i < 14; i++) {
            double speed = .35 + random.nextDouble() * .35;
            level.addParticle(random.nextInt(4) == 0 ? ParticleTypes.BUBBLE_POP : ParticleTypes.SPLASH, x, y, z,
                facing.getStepX() * speed + (random.nextDouble() - .5) * .25 * speed,
                (random.nextDouble() - .5) * .25 * speed - .02,
                facing.getStepZ() * speed + (random.nextDouble() - .5) * .25 * speed);
        }
    }

    @Override
    public Class<FireHydrantBlockEntity> getBlockEntityClass() {
        return FireHydrantBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends FireHydrantBlockEntity> getBlockEntityType() {
        return WaterDevices.FIRE_HYDRANT_BE.get();
    }
}
