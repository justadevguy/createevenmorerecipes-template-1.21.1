package com.more_recipes.even_more_recipes.fluids.etcher;

import java.util.function.Supplier;

import com.more_recipes.even_more_recipes.util.Rotations;
import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.fluids.FluidUtil;

/**
 * The Acid Etching Bath (and Compressed Acid Etching Bath): non-kinetic PVC/Steel-lined bath supporting JSON
 * {@code acid_etching} recipes plus built-in enchanted-item stripping with Hydrochloric Acid.
 */
public class AcidEtcherBlock extends Block implements IBE<AcidEtcherBlockEntity>, IWrenchable {

    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final VoxelShape SHAPE = Block.box(0, 0, 0, 16, 13, 16);

    private final boolean compressed;
    private final Supplier<BlockEntityType<AcidEtcherBlockEntity>> beType;

    public AcidEtcherBlock(Properties properties, boolean compressed,
                           Supplier<BlockEntityType<AcidEtcherBlockEntity>> beType) {
        super(properties);
        this.compressed = compressed;
        this.beType = beType;
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH));
    }

    public boolean isCompressed() {
        return compressed;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public BlockState rotate(BlockState state, Rotation rotation) {
        return Rotations.facing(state, FACING, rotation);
    }

    @Override
    public BlockState mirror(BlockState state, Mirror mirror) {
        return Rotations.facing(state, FACING, mirror);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hitResult) {
        if (!stack.isEmpty() && FluidUtil.interactWithFluidHandler(player, hand, level, pos, hitResult.getDirection()))
            return ItemInteractionResult.SUCCESS;
        if (level.isClientSide)
            return ItemInteractionResult.SUCCESS;
        if (level.getBlockEntity(pos) instanceof AcidEtcherBlockEntity be) {
            if (stack.isEmpty()) {
                ItemStack out = be.takeOneOutputOrInput();
                if (!out.isEmpty()) {
                    player.setItemInHand(hand, out);
                    return ItemInteractionResult.SUCCESS;
                }
            } else if (be.insertFromHand(stack, player.getAbilities().instabuild)) {
                return ItemInteractionResult.SUCCESS;
            }
        }
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        IBE.onRemove(state, level, pos, newState);
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        if (level.getBlockEntity(pos) instanceof AcidEtcherBlockEntity be)
            return be.comparatorSignal();
        return 0;
    }

    @Override
    public Class<AcidEtcherBlockEntity> getBlockEntityClass() {
        return AcidEtcherBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends AcidEtcherBlockEntity> getBlockEntityType() {
        return beType.get();
    }
}
