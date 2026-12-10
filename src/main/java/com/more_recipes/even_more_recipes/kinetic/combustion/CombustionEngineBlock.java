package com.more_recipes.even_more_recipes.kinetic.combustion;

import com.more_recipes.even_more_recipes.kinetic.KineticTier;
import com.simibubi.create.content.kinetics.base.HorizontalKineticBlock;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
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
 * Combustion Engine and Compressed Combustion Engine. The firebox is on the front ({@code FACING}), the shaft comes
 * out of the back. A click with a fuel item loads the slot; a click with a lava or Molten Blaze container fills the
 * tank.
 */
public class CombustionEngineBlock extends HorizontalKineticBlock implements IBE<CombustionEngineBlockEntity> {

    public static final net.minecraft.world.level.block.state.properties.Property<Direction> FACING = HORIZONTAL_FACING;
    public static final BooleanProperty LIT = BlockStateProperties.LIT;

    private final boolean compressed;

    public CombustionEngineBlock(Properties properties, boolean compressed) {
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
        // Put the shaft against a neighbouring shaft or cogwheel, if there is exactly one axis of them.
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
        if (stack.isEmpty())
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        // Lava and Molten Blaze containers (buckets, Fluid Canisters, ...) fill the tank.
        if (FluidUtil.interactWithFluidHandler(player, hand, level, pos, hitResult.getDirection()))
            return ItemInteractionResult.SUCCESS;
        if (!CombustionEngineBlockEntity.isSlotItem(stack))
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
        Direction facing = state.getValue(FACING);
        if (random.nextInt(10) == 0)
            level.playLocalSound(pos.getX() + .5, pos.getY() + .5, pos.getZ() + .5, SoundEvents.FURNACE_FIRE_CRACKLE,
                SoundSource.BLOCKS, 1f, 1f, false);
        // Flames licking out of the firebox.
        if (random.nextInt(3) == 0) {
            double x = pos.getX() + .5 + facing.getStepX() * .52 + (random.nextDouble() - .5) * .5 * Math.abs(facing.getStepZ());
            double z = pos.getZ() + .5 + facing.getStepZ() * .52 + (random.nextDouble() - .5) * .5 * Math.abs(facing.getStepX());
            level.addParticle(ParticleTypes.FLAME, x, pos.getY() + .2 + random.nextDouble() * .25, z, 0, 0.005, 0);
        }
        // Smoke from the chimney, on the back left (see the block model).
        Direction right = facing.getClockWise();
        double cx = pos.getX() + .5 - facing.getStepX() * .25 + right.getStepX() * .25;
        double cz = pos.getZ() + .5 - facing.getStepZ() * .25 + right.getStepZ() * .25;
        if (random.nextInt(2) == 0)
            level.addParticle(random.nextInt(4) == 0 ? ParticleTypes.LARGE_SMOKE : ParticleTypes.SMOKE, cx, pos.getY() + 1.05, cz,
                (random.nextDouble() - .5) * .01, 0.03, (random.nextDouble() - .5) * .01);
    }

    @Override
    public Class<CombustionEngineBlockEntity> getBlockEntityClass() {
        return CombustionEngineBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends CombustionEngineBlockEntity> getBlockEntityType() {
        return compressed ? KineticTier.COMPRESSED_COMBUSTION_ENGINE_BE.get() : KineticTier.COMBUSTION_ENGINE_BE.get();
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }
}
