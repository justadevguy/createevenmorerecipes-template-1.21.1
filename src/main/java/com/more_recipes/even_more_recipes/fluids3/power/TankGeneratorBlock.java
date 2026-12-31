package com.more_recipes.even_more_recipes.fluids3.power;

import java.util.function.Supplier;

import com.more_recipes.even_more_recipes.fluids3.Tiered;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.simibubi.create.content.kinetics.base.HorizontalKineticBlock;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.particles.SimpleParticleType;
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
 * The block of a {@link TankGeneratorBlockEntity}: like the Gas Turbine, the intake is on the front ({@code FACING}) and the
 * shaft on the back. {@code LIT} while it runs (a different front texture and some particles).
 */
public class TankGeneratorBlock extends HorizontalKineticBlock implements IBE<TankGeneratorBlockEntity>, Tiered {

    public static final net.minecraft.world.level.block.state.properties.Property<Direction> FACING = HORIZONTAL_FACING;
    public static final BooleanProperty LIT = BlockStateProperties.LIT;

    private final Supplier<BlockEntityType<? extends TankGeneratorBlockEntity>> type;
    private final SimpleParticleType particle;
    private final boolean compressed;

    public TankGeneratorBlock(Properties properties, SimpleParticleType particle,
                              Supplier<BlockEntityType<? extends TankGeneratorBlockEntity>> type, boolean compressed) {
        super(properties);
        this.particle = particle;
        this.type = type;
        this.compressed = compressed;
        registerDefaultState(defaultBlockState().setValue(LIT, false));
    }

    @Override
    public boolean compressedTier() {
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
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (!state.getValue(LIT) || random.nextInt(3) != 0)
            return;
        Direction front = state.getValue(FACING);
        level.addParticle(particle, pos.getX() + 0.5 + front.getStepX() * 0.55, pos.getY() + 0.3 + random.nextDouble() * 0.4,
            pos.getZ() + 0.5 + front.getStepZ() * 0.55, front.getStepX() * 0.03, 0.02, front.getStepZ() * 0.03);
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType pathComputationType) {
        return false;
    }

    @Override
    public Class<TankGeneratorBlockEntity> getBlockEntityClass() {
        return TankGeneratorBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends TankGeneratorBlockEntity> getBlockEntityType() {
        return WorkshopMachines.typeOf(this, type.get());
    }
}
