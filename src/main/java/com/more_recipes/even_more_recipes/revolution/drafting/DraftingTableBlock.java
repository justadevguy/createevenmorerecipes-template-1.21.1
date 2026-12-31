package com.more_recipes.even_more_recipes.revolution.drafting;

import java.util.List;

import com.more_recipes.even_more_recipes.revolution.RevolutionItems;
import com.more_recipes.even_more_recipes.util.Rotations;
import com.simibubi.create.content.equipment.wrench.IWrenchable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;

/**
 * Bronze-tier Drafting Table: right-click with a Machining Blueprint to cycle its imprinted pattern
 * (or sneak-right-click to clear it).
 */
public class DraftingTableBlock extends Block implements IWrenchable {

    public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;

    public static final List<ResourceLocation> PATTERNS = List.of(
        ResourceLocation.fromNamespaceAndPath("createevenmorerecipes", "precision_assembly"),
        ResourceLocation.fromNamespaceAndPath("createevenmorerecipes", "thermal_assembly"),
        ResourceLocation.fromNamespaceAndPath("createevenmorerecipes", "casting_assembly"),
        ResourceLocation.fromNamespaceAndPath("createevenmorerecipes", "kinetic_assembly"),
        ResourceLocation.fromNamespaceAndPath("createevenmorerecipes", "industrial_assembly"),
        ResourceLocation.fromNamespaceAndPath("createevenmorerecipes", "steel_casing_weld"),
        ResourceLocation.fromNamespaceAndPath("createevenmorerecipes", "bulk_pipes_weld"),
        ResourceLocation.fromNamespaceAndPath("createevenmorerecipes", "heavy_frame_weld")
    );

    public DraftingTableBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH));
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
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                              Player player, InteractionHand hand, BlockHitResult hit) {
        if (!stack.is(RevolutionItems.MACHINING_BLUEPRINT.get())) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (level.isClientSide) {
            return ItemInteractionResult.SUCCESS;
        }
        if (player.isShiftKeyDown()) {
            RevolutionItems.setPattern(stack, null);
            player.displayClientMessage(
                Component.translatable("block.createevenmorerecipes.drafting_table.cleared"), true);
        } else {
            ResourceLocation current = RevolutionItems.getPattern(stack);
            int idx = current == null ? -1 : PATTERNS.indexOf(current);
            ResourceLocation next = PATTERNS.get((idx + 1) % PATTERNS.size());
            RevolutionItems.setPattern(stack, next);
            player.displayClientMessage(
                Component.translatable("block.createevenmorerecipes.drafting_table.set", next.getPath()), true);
        }
        level.playSound(null, pos, SoundEvents.UI_CARTOGRAPHY_TABLE_TAKE_RESULT, SoundSource.BLOCKS, 0.7f, 1.1f);
        return ItemInteractionResult.SUCCESS;
    }
}
