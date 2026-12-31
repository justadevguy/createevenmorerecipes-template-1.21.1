package com.more_recipes.even_more_recipes.frontier.kettle;

import com.more_recipes.even_more_recipes.frontier.FrontierTier;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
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
 * The Copper Kettle. The firebox door is on the front ({@code FACING}), the shaft comes out of the back. A click with a
 * water or fuel container fills the matching tank, a click with a furnace fuel loads the slot. {@code LIT} (the glowing
 * firebox) is set while it makes steam.
 */
public class CopperKettleBlock extends HorizontalKineticBlock implements IBE<CopperKettleBlockEntity> {

    public static final net.minecraft.world.level.block.state.properties.Property<Direction> FACING = HORIZONTAL_FACING;
    public static final BooleanProperty LIT = BlockStateProperties.LIT;

    private final FrontierTier tier;

    public CopperKettleBlock(Properties properties, FrontierTier tier) {
        super(properties);
        this.tier = tier;
        registerDefaultState(defaultBlockState().setValue(LIT, false));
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
        // Water and liquid fuel containers (buckets, Fluid Canisters, ...) fill their tank.
        if (FluidUtil.interactWithFluidHandler(player, hand, level, pos, hitResult.getDirection()))
            return ItemInteractionResult.SUCCESS;
        if (!CopperKettleBlockEntity.isFuel(stack))
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (level.isClientSide)
            return ItemInteractionResult.SUCCESS;
        withBlockEntityDo(level, pos, kettle -> {
            ItemStack rest = ItemHandlerHelper.insertItem(kettle.itemHandler(), stack.copy(), false);
            if (!player.getAbilities().instabuild)
                player.setItemInHand(hand, rest);
        });
        return ItemInteractionResult.SUCCESS;
    }

    /** Client side only, a few particles every few ticks and only while lit: steam from the spout, a flame at the door. */
    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (!state.getValue(LIT))
            return;
        Direction facing = state.getValue(FACING);
        if (random.nextInt(12) == 0)
            level.playLocalSound(pos.getX() + .5, pos.getY() + .5, pos.getZ() + .5, SoundEvents.FURNACE_FIRE_CRACKLE,
                SoundSource.BLOCKS, 0.6f, 1f, false);
        // Steam from the spout on the front.
        if (random.nextInt(3) == 0) {
            double x = pos.getX() + .5 + facing.getStepX() * .6;
            double z = pos.getZ() + .5 + facing.getStepZ() * .6;
            level.addParticle(ParticleTypes.CLOUD, x, pos.getY() + .72, z,
                facing.getStepX() * .03 + (random.nextDouble() - .5) * .01, 0.04,
                facing.getStepZ() * .03 + (random.nextDouble() - .5) * .01);
        }
        // Flames licking out of the firebox door.
        if (random.nextInt(5) == 0) {
            double x = pos.getX() + .5 + facing.getStepX() * .52 + (random.nextDouble() - .5) * .4 * Math.abs(facing.getStepZ());
            double z = pos.getZ() + .5 + facing.getStepZ() * .52 + (random.nextDouble() - .5) * .4 * Math.abs(facing.getStepX());
            level.addParticle(ParticleTypes.FLAME, x, pos.getY() + .15 + random.nextDouble() * .1, z, 0, 0.005, 0);
        }
    }

    @Override
    public Class<CopperKettleBlockEntity> getBlockEntityClass() {
        return CopperKettleBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends CopperKettleBlockEntity> getBlockEntityType() {
        return WorkshopMachines.typeOf(this, switch (tier) {
            case BASE -> CopperKettles.COPPER_KETTLE_BE.get();
            case CALLOY -> CopperKettles.CALLOY_COPPER_KETTLE_BE.get();
            case COMPRESSED -> CopperKettles.COMPRESSED_COPPER_KETTLE_BE.get();
        });
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }
}
