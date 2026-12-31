package com.more_recipes.even_more_recipes.pyro.engines;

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
import net.neoforged.neoforge.items.ItemHandlerHelper;

/**
 * One block class for the Pyro engines (see {@link EngineKind}). The front ({@code FACING}) is the firebox / heat plate, the shaft
 * comes out of the back like the Combustion Engine's. A click with fuel loads it (items for the Two-Stroke, a fluid container for
 * the tank engines).
 */
public class EngineBlock extends HorizontalKineticBlock implements IBE<EngineBlockEntity> {

    public static final BooleanProperty LIT = BlockStateProperties.LIT;

    private final EngineKind kind;
    private final boolean compressed;

    public EngineBlock(Properties properties, EngineKind kind) {
        this(properties, kind, false);
    }

    public EngineBlock(Properties properties, EngineKind kind, boolean compressed) {
        super(properties);
        this.kind = kind;
        this.compressed = compressed;
        registerDefaultState(defaultBlockState().setValue(LIT, false));
    }

    public boolean compressed() {
        return compressed;
    }

    public EngineKind kind() {
        return kind;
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
            return defaultBlockState().setValue(HORIZONTAL_FACING, preferred.getOpposite());
        return super.getStateForPlacement(context);
    }

    @Override
    public boolean hasShaftTowards(LevelReader world, BlockPos pos, BlockState state, Direction face) {
        return face == state.getValue(HORIZONTAL_FACING).getOpposite();
    }

    @Override
    public Axis getRotationAxis(BlockState state) {
        return state.getValue(HORIZONTAL_FACING).getAxis();
    }

    @Override
    public boolean hideStressImpact() {
        return true;
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hitResult) {
        if (stack.isEmpty())
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (kind.hasTank() && FluidUtil.interactWithFluidHandler(player, hand, level, pos, hitResult.getDirection()))
            return ItemInteractionResult.SUCCESS;
        if (!kind.itemFuel() || !EngineBlockEntity.isFuelItem(stack))
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (level.isClientSide)
            return ItemInteractionResult.SUCCESS;
        withBlockEntityDo(level, pos, engine -> {
            ItemStack rest = ItemHandlerHelper.insertItem(engine.itemHandler(), stack.copy(), false);
            if (!player.getAbilities().instabuild)
                player.setItemInHand(hand, rest);
        });
        return ItemInteractionResult.SUCCESS;
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (!state.getValue(LIT))
            return;
        Direction facing = state.getValue(HORIZONTAL_FACING);
        if (kind == EngineKind.STIRLING) {
            if (random.nextInt(4) == 0)
                level.addParticle(ParticleTypes.SMOKE, pos.getX() + .5, pos.getY() + 1.05, pos.getZ() + .5, 0, 0.02, 0);
            return;
        }
        if (random.nextInt(3) == 0) {
            double x = pos.getX() + .5 + facing.getStepX() * .52 + (random.nextDouble() - .5) * .5 * Math.abs(facing.getStepZ());
            double z = pos.getZ() + .5 + facing.getStepZ() * .52 + (random.nextDouble() - .5) * .5 * Math.abs(facing.getStepX());
            level.addParticle(ParticleTypes.FLAME, x, pos.getY() + .2 + random.nextDouble() * .25, z, 0, 0.005, 0);
        }
        // Exhaust: a chimney on the back left (Two-Stroke: dirtier, with large smoke).
        Direction right = facing.getClockWise();
        double cx = pos.getX() + .5 - facing.getStepX() * .25 + right.getStepX() * .25;
        double cz = pos.getZ() + .5 - facing.getStepZ() * .25 + right.getStepZ() * .25;
        if (random.nextInt(2) == 0)
            level.addParticle(kind == EngineKind.TWO_STROKE && random.nextInt(2) == 0 ? ParticleTypes.LARGE_SMOKE : ParticleTypes.SMOKE,
                cx, pos.getY() + 1.05, cz, (random.nextDouble() - .5) * .01, 0.03, (random.nextDouble() - .5) * .01);
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return getBlockEntityOptional(level, pos).map(EngineBlockEntity::analog).orElse(0);
    }

    @Override
    public Class<EngineBlockEntity> getBlockEntityClass() {
        return EngineBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends EngineBlockEntity> getBlockEntityType() {
        return PyroEngines.ENGINE_BE.get();
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }
}
