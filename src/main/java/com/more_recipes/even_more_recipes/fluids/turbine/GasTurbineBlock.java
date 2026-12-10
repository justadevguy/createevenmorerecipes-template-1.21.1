package com.more_recipes.even_more_recipes.fluids.turbine;

import com.simibubi.create.content.kinetics.base.HorizontalKineticBlock;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.fluids.FluidUtil;

/**
 * Steel Gas Turbine (and Compressed Gas Turbine): burns fuel gases (Fuel Gas, Petroleum Gas, Coal Gas, Wood Gas,
 * Crude/Dry Hydrogen) with optional Oxygen overdrive (x1.5 SU capacity). Intake on front ({@code FACING}), shaft on
 * the back.
 */
public class GasTurbineBlock extends HorizontalKineticBlock implements IBE<GasTurbineBlockEntity> {

    public static final net.minecraft.world.level.block.state.properties.Property<Direction> FACING = HORIZONTAL_FACING;
    public static final BooleanProperty LIT = BlockStateProperties.LIT;

    private final boolean compressed;

    public GasTurbineBlock(Properties properties, boolean compressed) {
        super(properties);
        this.compressed = compressed;
        registerDefaultState(defaultBlockState().setValue(LIT, false));
    }

    public boolean isCompressed() {
        return compressed;
    }

    @Override
    protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
        builder.add(LIT);
        super.createBlockStateDefinition(builder);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction preferred = getPreferredHorizontalFacing(context);
        if (preferred != null && (context.getPlayer() == null || !context.getPlayer().isShiftKeyDown()))
            return defaultBlockState().setValue(FACING, preferred.getOpposite());
        return super.getStateForPlacement(context);
    }

    @Override
    public boolean hasShaftTowards(LevelReader world, BlockPos pos, BlockState state, Direction face) {
        return face == state.getValue(FACING).getOpposite();
    }

    @Override
    public Axis getRotationAxis(BlockState state) {
        return state.getValue(FACING).getAxis();
    }

    @Override
    public boolean hideStressImpact() {
        return true;
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hitResult) {
        if (!stack.isEmpty() && FluidUtil.interactWithFluidHandler(player, hand, level, pos, hitResult.getDirection()))
            return ItemInteractionResult.SUCCESS;
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (!state.getValue(LIT) || random.nextInt(3) != 0)
            return;
        Direction back = state.getValue(FACING).getOpposite();
        double x = pos.getX() + 0.5 + back.getStepX() * 0.45;
        double y = pos.getY() + 0.65;
        double z = pos.getZ() + 0.5 + back.getStepZ() * 0.45;
        level.addParticle(ParticleTypes.SMOKE, x, y, z, back.getStepX() * 0.03, 0.03, back.getStepZ() * 0.03);
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType pathComputationType) {
        return false;
    }

    @Override
    public Class<GasTurbineBlockEntity> getBlockEntityClass() {
        return GasTurbineBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends GasTurbineBlockEntity> getBlockEntityType() {
        return compressed ? GasTurbines.COMPRESSED_BE.get() : GasTurbines.BE.get();
    }
}
