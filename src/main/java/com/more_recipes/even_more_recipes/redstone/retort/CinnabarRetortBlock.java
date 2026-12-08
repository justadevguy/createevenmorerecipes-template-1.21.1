package com.more_recipes.even_more_recipes.redstone.retort;

import java.util.function.Supplier;

import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.foundation.block.IBE;
import com.simibubi.create.foundation.item.ItemHelper;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.items.ItemHandlerHelper;

/**
 * The Cinnabar Retort block. FACING is the side of the firebox door and the long condenser neck points the other way;
 * LIT while a Coke burns (light 12). Right-click with Coke or an ingredient puts it in, an empty hand takes the
 * outputs. The comparator reads how full the output slots are.
 */
public class CinnabarRetortBlock extends Block implements IBE<CinnabarRetortBlockEntity>, IWrenchable {

    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final BooleanProperty LIT = BlockStateProperties.LIT;

    private final Supplier<? extends BlockEntityType<? extends CinnabarRetortBlockEntity>> type;

    public CinnabarRetortBlock(Properties properties) {
        this(properties, () -> CinnabarRetorts.RETORT.type().get());
    }

    /** Any tier: the block entity type is passed in. */
    public CinnabarRetortBlock(Properties properties, Supplier<? extends BlockEntityType<? extends CinnabarRetortBlockEntity>> type) {
        super(properties);
        this.type = type;
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(LIT, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, LIT);
    }

    /** The door faces the player. */
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hit) {
        if (stack.isEmpty() || !(level.getBlockEntity(pos) instanceof CinnabarRetortBlockEntity retort))
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        boolean coke = stack.is(CinnabarRetortBlockEntity.COKE);
        if (!coke && !RetortRecipes.isIngredient(level, stack))
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (level.isClientSide)
            return ItemInteractionResult.SUCCESS;
        ItemStack left = coke ? ItemHandlerHelper.insertItem(retort.fuelTarget(), stack.copy(), false)
            : ItemHandlerHelper.insertItem(retort.inputInv, stack.copy(), false);
        int moved = stack.getCount() - left.getCount();
        if (moved > 0 && !player.getAbilities().instabuild)
            stack.shrink(moved);
        return moved > 0 ? ItemInteractionResult.SUCCESS : ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    /** Empty hand: take everything in the output slots. */
    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level.isClientSide)
            return InteractionResult.SUCCESS;
        withBlockEntityDo(level, pos, retort -> {
            for (int slot = 0; slot < retort.outputInv.getSlots(); slot++) {
                ItemStack inSlot = retort.outputInv.getStackInSlot(slot);
                if (inSlot.isEmpty())
                    continue;
                player.getInventory().placeItemBackInInventory(inSlot.copy());
                retort.outputInv.setStackInSlot(slot, ItemStack.EMPTY);
            }
        });
        return InteractionResult.SUCCESS;
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (!state.getValue(LIT))
            return;
        Direction front = state.getValue(FACING);
        if (random.nextInt(6) == 0)
            level.addParticle(ParticleTypes.FLAME, pos.getX() + 0.5 + front.getStepX() * 0.55 + (random.nextDouble() - 0.5) * 0.3,
                pos.getY() + 0.3 + random.nextDouble() * 0.15,
                pos.getZ() + 0.5 + front.getStepZ() * 0.55 + (random.nextDouble() - 0.5) * 0.3, 0, 0.01, 0);
        if (random.nextInt(10) == 0)
            level.addParticle(ParticleTypes.SMOKE, pos.getX() + 0.5 - front.getStepX() * 0.45,
                pos.getY() + 0.85, pos.getZ() + 0.5 - front.getStepZ() * 0.45, 0, 0.03, 0);
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return getBlockEntityOptional(level, pos).map(be -> ItemHelper.calcRedstoneFromInventory(be.outputInv)).orElse(0);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        IBE.onRemove(state, level, pos, newState);
    }

    @Override
    public Class<CinnabarRetortBlockEntity> getBlockEntityClass() {
        return CinnabarRetortBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends CinnabarRetortBlockEntity> getBlockEntityType() {
        return type.get();
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }
}
