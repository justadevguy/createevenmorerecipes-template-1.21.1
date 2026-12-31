package com.more_recipes.even_more_recipes.trolley;

import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * The Trolley Painter: click it holding a trolley in one hand and a dye in the other (either way round) to paint the
 * trolley that colour (one dye per trolley; painting over a paint costs another). Clicking with a trolley and an empty
 * off-hand while sneaking scrapes the paint off. The paint is a {@code dyed_color} band on the trolley model and the
 * colour the {@link ColourSorterBlock} sorts by. No block entity.
 */
public class TrolleyPainterBlock extends Block {

    private static final VoxelShape SHAPE = Block.box(0, 0, 0, 16, 12, 16);

    public TrolleyPainterBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hit) {
        boolean trolleyHere = stack.getItem() instanceof TrolleyItem;
        if (!trolleyHere && !(stack.getItem() instanceof DyeItem))
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        ItemStack other = player.getItemInHand(hand == InteractionHand.MAIN_HAND ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND);
        ItemStack trolley = trolleyHere ? stack : other;
        ItemStack dye = trolleyHere ? other : stack;
        if (!(trolley.getItem() instanceof TrolleyItem))
            return fail(level, player, "createevenmorerecipes.trolley.painter.needs_trolley");
        if (level.isClientSide)
            return ItemInteractionResult.SUCCESS;
        if (dye.getItem() instanceof DyeItem dyeItem) {
            DyeColor colour = dyeItem.getDyeColor();
            TrolleyPaint.paint(trolley, colour);
            if (!player.getAbilities().instabuild)
                dye.shrink(1);
            level.playSound(null, pos, SoundEvents.DYE_USE, SoundSource.BLOCKS, 1.0f, 1.0f);
            player.displayClientMessage(Component.translatable("createevenmorerecipes.trolley.painter.painted",
                Component.translatable("color.minecraft." + colour.getName())), true);
            return ItemInteractionResult.SUCCESS;
        }
        if (player.isShiftKeyDown() && dye.isEmpty()) {
            if (!trolley.has(DataComponents.DYED_COLOR))
                return ItemInteractionResult.SUCCESS;
            TrolleyPaint.clear(trolley);
            level.playSound(null, pos, SoundEvents.AXE_SCRAPE, SoundSource.BLOCKS, 0.6f, 1.2f);
            player.displayClientMessage(Component.translatable("createevenmorerecipes.trolley.painter.cleared"), true);
            return ItemInteractionResult.SUCCESS;
        }
        player.displayClientMessage(Component.translatable("createevenmorerecipes.trolley.painter.needs_dye"), true);
        return ItemInteractionResult.SUCCESS;
    }

    private static ItemInteractionResult fail(Level level, Player player, String key) {
        if (!level.isClientSide)
            player.displayClientMessage(Component.translatable(key), true);
        return ItemInteractionResult.SUCCESS;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide)
            player.displayClientMessage(Component.translatable("createevenmorerecipes.trolley.painter.help"), true);
        return InteractionResult.SUCCESS;
    }
}
