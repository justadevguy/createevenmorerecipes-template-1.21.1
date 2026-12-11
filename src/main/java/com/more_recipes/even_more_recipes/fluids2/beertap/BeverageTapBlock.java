package com.more_recipes.even_more_recipes.fluids2.beertap;

import com.more_recipes.even_more_recipes.fluids2.drinks.Fluids2Drinks;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import com.mojang.serialization.MapCodec;

/**
 * The Beverage Tap: sits against a cask, tank or any block with a fluid handler (the block BEHIND it, opposite to its
 * facing). A right click with a Glass Bottle or a Mug draws {@value Fluids2Drinks#SERVING} mB of a drink (a fluid of the
 * {@code drinks} tag) from that handler and hands over the filled drink.
 */
public class BeverageTapBlock extends HorizontalDirectionalBlock {

    public static final MapCodec<BeverageTapBlock> CODEC = simpleCodec(BeverageTapBlock::new);

    /** The tap facing north (its spout points north, the plate is on the south edge), per facing. */
    private static final VoxelShape[] SHAPES = new VoxelShape[4];

    static {
        for (Direction dir : Direction.Plane.HORIZONTAL)
            SHAPES[dir.get2DDataValue()] = shape(dir);
    }

    public BeverageTapBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    private static VoxelShape shape(Direction facing) {
        // box of the north tap, rotated about the block centre
        double[] box = {5, 3, 5, 11, 12, 16};
        double x1, z1, x2, z2;
        switch (facing) {
            case SOUTH -> { x1 = 16 - box[3]; z1 = 16 - box[5]; x2 = 16 - box[0]; z2 = 16 - box[2]; }
            case EAST -> { x1 = 16 - box[5]; z1 = box[0]; x2 = 16 - box[2]; z2 = box[3]; }
            case WEST -> { x1 = box[2]; z1 = 16 - box[3]; x2 = box[5]; z2 = 16 - box[0]; }
            default -> { x1 = box[0]; z1 = box[2]; x2 = box[3]; z2 = box[5]; }
        }
        return Block.box(x1, box[1], z1, x2, box[4], z2);
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    /** Placed on the side of a block it faces away from that block; on a floor or ceiling it faces the player. */
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction clicked = context.getClickedFace();
        Direction facing = clicked.getAxis().isHorizontal() ? clicked : context.getHorizontalDirection().getOpposite();
        return defaultBlockState().setValue(FACING, facing);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPES[state.getValue(FACING).get2DDataValue()];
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
        if (!stack.is(Items.GLASS_BOTTLE) && !stack.is(Fluids2Drinks.MUG.get()))
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (level.isClientSide)
            return ItemInteractionResult.SUCCESS;
        Direction facing = state.getValue(FACING);
        IFluidHandler handler = level.getCapability(Capabilities.FluidHandler.BLOCK, pos.relative(facing.getOpposite()), facing);
        if (handler == null) {
            player.displayClientMessage(Component.translatable("createevenmorerecipes.beverage_tap.no_tank"), true);
            return ItemInteractionResult.SUCCESS;
        }
        ItemStack drink = Fluids2Drinks.pour(handler, stack);
        if (drink.isEmpty()) {
            player.displayClientMessage(Component.translatable("createevenmorerecipes.beverage_tap.no_drink"), true);
            return ItemInteractionResult.SUCCESS;
        }
        if (!player.getAbilities().instabuild)
            stack.shrink(1);
        player.getInventory().placeItemBackInInventory(drink);
        level.playSound(null, pos, SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS, 1f, 1f);
        return ItemInteractionResult.SUCCESS;
    }
}
