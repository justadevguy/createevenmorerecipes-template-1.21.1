package com.more_recipes.even_more_recipes.trolley;

import com.simibubi.create.content.equipment.wrench.IWrenchable;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * The Colour Sorter: a rail switch that sorts by the paint of the trolley. Click a face with a dye to give that exit the colour
 * (the dye is not used up); a trolley painted that colour leaves through the exits of that colour, every other trolley
 * through the open exits. A wrench click on a face (or an empty sneaking hand) clears it. The six {@code sorted_<dir>}
 * properties (shared with the Sorting Yard) only draw a marker on the exits that have a colour; goggles list the colours.
 */
public class ColourSorterBlock extends RailPartBlock<ColourSorterBlockEntity> {

    private static final VoxelShape CORE = Block.box(3, 3, 3, 13, 13, 13);

    public ColourSorterBlock(Properties properties) {
        super(properties);
        BlockState state = defaultBlockState();
        for (net.minecraft.core.Direction dir : net.minecraft.core.Direction.values())
            state = state.setValue(SortingYardBlock.SORTED.get(dir), false);
        registerDefaultState(state);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        for (net.minecraft.core.Direction dir : net.minecraft.core.Direction.values())
            builder.add(SortingYardBlock.SORTED.get(dir));
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return withConnections(defaultBlockState(), context.getLevel(), context.getClickedPos());
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hit) {
        if (!(stack.getItem() instanceof DyeItem dye))
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (!level.isClientSide)
            withBlockEntityDo(level, pos, sorter -> sorter.setColour(hit.getDirection(), dye.getDyeColor()));
        return ItemInteractionResult.SUCCESS;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!player.isShiftKeyDown() || !player.getMainHandItem().isEmpty())
            return InteractionResult.PASS;
        if (!level.isClientSide)
            withBlockEntityDo(level, pos, sorter -> sorter.setColour(hit.getDirection(), null));
        return InteractionResult.SUCCESS;
    }

    @Override
    public InteractionResult onWrenched(BlockState state, UseOnContext context) {
        Level level = context.getLevel();
        if (!level.isClientSide) {
            withBlockEntityDo(level, context.getClickedPos(), sorter -> sorter.setColour(context.getClickedFace(), null));
            IWrenchable.playRotateSound(level, context.getClickedPos());
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    protected VoxelShape coreShape(BlockState state) {
        return CORE;
    }

    @Override
    public Class<ColourSorterBlockEntity> getBlockEntityClass() {
        return ColourSorterBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends ColourSorterBlockEntity> getBlockEntityType() {
        return Trolleys.SORTER_BE.get();
    }
}
