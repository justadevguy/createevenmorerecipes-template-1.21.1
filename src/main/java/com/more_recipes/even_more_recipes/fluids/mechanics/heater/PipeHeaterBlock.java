package com.more_recipes.even_more_recipes.fluids.mechanics.heater;

import com.more_recipes.even_more_recipes.tiered_fluids.FluidTier;
import com.more_recipes.even_more_recipes.tiered_fluids.TieredFluidBlock;
import com.simibubi.create.content.fluids.pipes.AxisPipeBlock;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * The Pipe Heater: a Cast Iron straight pipe (an {@link AxisPipeBlock}, like Create's Glass Fluid Pipe) with a
 * firebox in the middle. It carries fluid in its network like any pipe and, while {@link #LIT}, heats it (see
 * {@link PipeHeaterBlockEntity}). It belongs to the Cast Iron pipe network ({@link TieredFluidBlock}), so it joins
 * Cast Iron pipes only. No casing or wrench rotation: it is not a plain pipe.
 */
public class PipeHeaterBlock extends AxisPipeBlock implements IBE<PipeHeaterBlockEntity>, TieredFluidBlock {

    public static final BooleanProperty LIT = BooleanProperty.create("lit");

    // The firebox bulges 2 pixels out of the 8 pixel pipe, 10 pixels along it.
    private static final VoxelShape POLE_Y = Block.box(4, 0, 4, 12, 16, 12);
    private static final VoxelShape BODY_Y = Block.box(2, 3, 2, 14, 13, 14);
    private static final VoxelShape SHAPE_Y = Shapes.or(POLE_Y, BODY_Y);
    private static final VoxelShape SHAPE_X = Block.box(0, 4, 4, 16, 12, 12);
    private static final VoxelShape SHAPE_Z = Block.box(4, 4, 0, 12, 12, 16);
    private static final VoxelShape BODY_X = Block.box(3, 2, 2, 13, 14, 14);
    private static final VoxelShape BODY_Z = Block.box(2, 2, 3, 14, 14, 13);

    public PipeHeaterBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(LIT, false));
    }

    // PVC: no PVC pipe tier exists yet. When it does, the heater must not join it (it is Cast Iron only already).
    @Override
    public FluidTier tier() {
        return FluidTier.CAST_IRON;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder.add(LIT));
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return switch (state.getValue(AXIS)) {
            case X -> Shapes.or(SHAPE_X, BODY_X);
            case Z -> Shapes.or(SHAPE_Z, BODY_Z);
            default -> SHAPE_Y;
        };
    }

    /** A fluid container fills the fuel tank, a fuel item goes into the slot; copper casing does nothing here. */
    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hit) {
        if (stack.isEmpty())
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        PipeHeaterBlockEntity heater = level.getBlockEntity(pos) instanceof PipeHeaterBlockEntity be ? be : null;
        if (heater == null)
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (net.neoforged.neoforge.fluids.FluidUtil.interactWithFluidHandler(player, hand, heater.fluidHandler()))
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        if (PipeHeaterBlockEntity.burnTimeOf(stack) <= 0)
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (level.isClientSide)
            return ItemInteractionResult.SUCCESS;
        ItemStack left = heater.itemHandler().insertItem(0, stack.copy(), false);
        if (left.getCount() == stack.getCount())
            return ItemInteractionResult.FAIL;
        if (!player.getAbilities().instabuild)
            player.setItemInHand(hand, left);
        return ItemInteractionResult.SUCCESS;
    }

    /** Only a bracket comes off with the wrench; the pipe axis is not rotated. */
    @Override
    public InteractionResult onWrenched(BlockState state, UseOnContext context) {
        return tryRemoveBracket(context) ? InteractionResult.SUCCESS : InteractionResult.PASS;
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        if (state.getBlock() != newState.getBlock() && !level.isClientSide)
            withBlockEntityDo(level, pos, PipeHeaterBlockEntity::dropContents);
        super.onRemove(state, level, pos, newState, isMoving);
    }

    @Override
    public ItemStack getCloneItemStack(BlockState state, HitResult target, LevelReader level, BlockPos pos, Player player) {
        return new ItemStack(this);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (!state.getValue(LIT))
            return;
        Axis axis = state.getValue(AXIS);
        if (random.nextInt(5) == 0) {
            double x = pos.getX() + (axis == Axis.X ? 0.5 : random.nextDouble());
            double y = pos.getY() + (axis == Axis.Y ? 0.5 : 0.85 + random.nextDouble() * 0.2);
            double z = pos.getZ() + (axis == Axis.Z ? 0.5 : random.nextDouble());
            level.addParticle(ParticleTypes.FLAME, x, y, z, 0, 0.01, 0);
        }
        if (random.nextInt(8) == 0)
            level.addParticle(ParticleTypes.SMOKE, pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5, 0, 0.03, 0);
        if (random.nextInt(80) == 0)
            level.playLocalSound(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, SoundEvents.FURNACE_FIRE_CRACKLE,
                SoundSource.BLOCKS, 0.4f, 0.8f + random.nextFloat() * 0.4f, false);
    }

    @Override
    public Class<PipeHeaterBlockEntity> getBlockEntityClass() {
        return PipeHeaterBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends PipeHeaterBlockEntity> getBlockEntityType() {
        return PipeHeaters.PIPE_HEATER_BE.get();
    }
}
