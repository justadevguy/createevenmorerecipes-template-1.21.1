package com.more_recipes.even_more_recipes.workshop.trip_hammer;

import com.simibubi.create.AllItems;
import com.simibubi.create.AllShapes;
import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.content.kinetics.base.HorizontalKineticBlock;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.EntityCollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * The Trip Hammer block: shaped and turned like a Mechanical Press (shaft along its facing axis). A click on one of
 * the two side faces (not the shaft ends, top or bottom, so cogs and funnels still place there) swaps the held item
 * with the supply slot, like a Deployer's hand; sneak-click to place against those faces instead.
 */
public class TripHammerBlock extends HorizontalKineticBlock implements IBE<TripHammerBlockEntity> {

    /** The Compressed Trip Hammer: whole stacks per strike, 2x speed, its own block entity type. */
    protected final boolean compressed;

    public TripHammerBlock(Properties properties) {
        this(properties, false);
    }

    public TripHammerBlock(Properties properties, boolean compressed) {
        super(properties);
        this.compressed = compressed;
    }

    /** Whether a click on {@code face} swaps the held item with the supply slot (the two side faces). */
    protected boolean isSupplyFace(BlockState state, Direction face) {
        return face.getAxis().isHorizontal() && face.getAxis() != getRotationAxis(state);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        if (context instanceof EntityCollisionContext entity && entity.getEntity() instanceof Player)
            return AllShapes.CASING_14PX.get(Direction.DOWN);
        return AllShapes.MECHANICAL_PROCESSOR_SHAPE;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction preferred = getPreferredHorizontalFacing(context);
        if (preferred != null)
            return defaultBlockState().setValue(HORIZONTAL_FACING, preferred);
        return super.getStateForPlacement(context);
    }

    @Override
    public Axis getRotationAxis(BlockState state) {
        return state.getValue(HORIZONTAL_FACING).getAxis();
    }

    @Override
    public boolean hasShaftTowards(LevelReader level, BlockPos pos, BlockState state, Direction face) {
        return face.getAxis() == state.getValue(HORIZONTAL_FACING).getAxis();
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hitResult) {
        Direction face = hitResult.getDirection();
        if (player.isShiftKeyDown() || !player.mayBuild() || !isSupplyFace(state, face) || AllItems.WRENCH.isIn(stack))
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (level.isClientSide)
            return ItemInteractionResult.SUCCESS;
        withBlockEntityDo(level, pos, hammer -> {
            ItemStackHandler supply = hammer.supplyInventory();
            ItemStack inSupply = supply.getStackInSlot(0);
            if (stack.isEmpty() && inSupply.isEmpty())
                return;
            if (!stack.isEmpty() && ItemStack.isSameItemSameComponents(stack, inSupply)) {
                // Top up rather than swap.
                ItemStack remainder = supply.insertItem(0, stack.copy(), false);
                player.setItemInHand(hand, remainder);
            } else {
                player.setItemInHand(hand, inSupply.copy());
                supply.setStackInSlot(0, stack.copy());
            }
            level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, .2f, 1f + level.random.nextFloat());
        });
        return ItemInteractionResult.SUCCESS;
    }

    /**
     * A non-sneaking wrench click takes a fitted head (the Grinding Wheel) off and gives its item back; with the plain
     * hammer head fitted it rotates the block as usual. Sneak-wrenching picks the block up, and breaking it drops the
     * wheel ({@link TripHammerBlockEntity#destroy}).
     */
    @Override
    public InteractionResult onWrenched(BlockState state, UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        if (level.getBlockEntity(pos) instanceof TripHammerBlockEntity hammer && hammer.head() != HammerHeads.HAMMER) {
            ItemStack headItem = hammer.head().headItem();
            if (!headItem.isEmpty()) {
                if (!level.isClientSide) {
                    hammer.setHead(HammerHeads.HAMMER);
                    Player player = context.getPlayer();
                    if (player == null)
                        Block.popResource(level, pos, headItem);
                    else if (!player.isCreative())
                        player.getInventory().placeItemBackInInventory(headItem);
                    IWrenchable.playRemoveSound(level, pos);
                }
                return InteractionResult.SUCCESS;
            }
        }
        return super.onWrenched(state, context);
    }

    @Override
    public Class<TripHammerBlockEntity> getBlockEntityClass() {
        return TripHammerBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends TripHammerBlockEntity> getBlockEntityType() {
        return compressed ? HammerTiers.COMPRESSED_TRIP_HAMMER_BE.get() : TripHammers.TRIP_HAMMER_BE.get();
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }
}
