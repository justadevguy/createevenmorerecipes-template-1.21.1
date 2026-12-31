package com.more_recipes.even_more_recipes.multiblocks;

import org.jetbrains.annotations.Nullable;

import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.BlockHitResult;

import com.more_recipes.even_more_recipes.postal.PostalGauges;
import com.more_recipes.even_more_recipes.supply.FluidMarkerItem;
import com.more_recipes.even_more_recipes.supply.FluidStock;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;

/**
 * Controller block for one of the 33 Grand Multiblocks. Only the controller ticks (and only while
 * forming or running); all wall blocks and hatches are passive.
 */
public class MultiblockControllerBlock extends HorizontalDirectionalBlock
        implements IBE<MultiblockControllerBlockEntity>, IWrenchable {

    public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;
    public static final BooleanProperty FORMED = BooleanProperty.create("formed");
    public static final BooleanProperty ACTIVE = BooleanProperty.create("active");

    public final MultiblockDef def;

    public MultiblockControllerBlock(Properties properties, MultiblockDef def) {
        super(properties);
        this.def = def;
        registerDefaultState(stateDefinition.any()
            .setValue(FACING, Direction.NORTH)
            .setValue(FORMED, false)
            .setValue(ACTIVE, false));
    }

    @Override
    protected com.mojang.serialization.MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return null; // unused in NeoForge block registry
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, FORMED, ACTIVE);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    public void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        super.onPlace(state, level, pos, oldState, movedByPiston);
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof MultiblockControllerBlockEntity c)
            c.requestScan();
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighborBlock,
            BlockPos neighborPos, boolean movedByPiston) {
        super.neighborChanged(state, level, pos, neighborBlock, neighborPos, movedByPiston);
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof MultiblockControllerBlockEntity c)
            c.requestScan();
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof MultiblockControllerBlockEntity c) {
            c.unlinkHatches();
            c.dropContents();
        }
        super.onRemove(state, level, pos, newState, isMoving);
    }

    /** A Recipe Card or a set Fluid Marker: what the structure should make. */
    public static boolean isChooser(ItemStack stack) {
        return stack.is(PostalGauges.RECIPE_CARD_ITEM.get())
            || stack.getItem() instanceof FluidMarkerItem && !FluidStock.fluid(stack).isEmpty();
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
            InteractionHand hand, BlockHitResult hit) {
        if (!isChooser(stack) || !(level.getBlockEntity(pos) instanceof MultiblockControllerBlockEntity c))
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (!level.isClientSide)
            c.choose(stack, player);
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    /** Sneaking with an empty hand forgets the chosen recipe. */
    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
            BlockHitResult hit) {
        if (!player.isShiftKeyDown() || !(level.getBlockEntity(pos) instanceof MultiblockControllerBlockEntity c))
            return InteractionResult.PASS;
        if (!level.isClientSide) {
            c.clearChoice();
            player.displayClientMessage(net.minecraft.network.chat.Component
                .translatable("createevenmorerecipes.gm.supply.choice_cleared"), true);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public InteractionResult onWrenched(BlockState state, UseOnContext context) {
        Level level = context.getLevel();
        if (!level.isClientSide && level.getBlockEntity(context.getClickedPos()) instanceof MultiblockControllerBlockEntity c)
            c.scanNow();
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        BlockEntity be = level.getBlockEntity(pos);
        return be instanceof MultiblockControllerBlockEntity c ? c.comparatorOutput() : 0;
    }

    @Override
    public Class<MultiblockControllerBlockEntity> getBlockEntityClass() {
        return MultiblockControllerBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends MultiblockControllerBlockEntity> getBlockEntityType() {
        return GrandMultiblocks.CONTROLLER_BE.get(def.id).get();
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new MultiblockControllerBlockEntity(GrandMultiblocks.CONTROLLER_BE.get(def.id).get(), pos, state, def);
    }
}
