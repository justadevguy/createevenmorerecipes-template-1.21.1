package com.more_recipes.even_more_recipes.culinary.bakery;

import java.util.function.Supplier;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * The Wedding Cake (Bakery chat 3): a stack of up to three tiers in one block. Right click it with another Wedding Cake (while the
 * top tier is whole) to add a tier; every tier gives 7 slices from the top down, each a Feast-sized slice. {@code tiers} 1 to 3 and the
 * inherited {@code bites} 0 to 6 describe the top tier; when it is gone the tier below becomes the top. Same cutting and eating rules
 * as {@link FlavorCakeBlock}; the comparator reads the slices left (up to 21 give 15). Event driven, no tick, no block entity.
 */
public class WeddingCakeBlock extends FlavorCakeBlock {

    public static final IntegerProperty TIERS = IntegerProperty.create("tiers", 1, 3);
    public static final int MAX_TIERS = 3;

    /** Tier {@code i}: x/z from LO to HI, 5 pixels tall (the model generator uses the same numbers). */
    private static final double[] LO = {1, 3, 5};
    private static final double[] HI = {15, 13, 11};
    private static final VoxelShape[][] WEDDING_SHAPES = new VoxelShape[MAX_TIERS + 1][MAX_BITES + 1];
    static {
        for (int tiers = 1; tiers <= MAX_TIERS; tiers++)
            for (int bites = 0; bites <= MAX_BITES; bites++) {
                VoxelShape shape = Shapes.empty();
                for (int t = 0; t < tiers; t++) {
                    double x0 = LO[t] + (t == tiers - 1 ? (HI[t] - LO[t]) * bites / 7.0 : 0);
                    shape = Shapes.or(shape, Block.box(x0, 5 * t, LO[t], HI[t], 5 * t + 5, HI[t]));
                }
                WEDDING_SHAPES[tiers][bites] = shape;
            }
    }

    public WeddingCakeBlock(Properties properties, Supplier<Item> slice) {
        super(properties, slice);
        registerDefaultState(stateDefinition.any().setValue(BITES, 0).setValue(TIERS, 1));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(TIERS);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return WEDDING_SHAPES[state.getValue(TIERS)][state.getValue(BITES)];
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hit) {
        if (stack.is(asItem()) && !CakeSupport.blockedByDome(level, pos, player)) {
            if (state.getValue(TIERS) >= MAX_TIERS || state.getValue(BITES) != 0)
                return ItemInteractionResult.CONSUME;
            if (!level.isClientSide) {
                level.setBlock(pos, state.setValue(TIERS, state.getValue(TIERS) + 1), Block.UPDATE_ALL);
                level.playSound(null, pos, SoundEvents.WOOL_PLACE, SoundSource.BLOCKS, 1.0f, 0.9f);
                level.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(player, state));
                if (!player.getAbilities().instabuild)
                    stack.shrink(1);
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        return super.useItemOn(stack, state, level, pos, player, hand, hit);
    }

    @Override
    protected void takeBite(Level level, BlockPos pos, BlockState state) {
        int bites = state.getValue(BITES);
        int tiers = state.getValue(TIERS);
        if (bites >= MAX_BITES && tiers > 1) {
            level.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(state));
            level.setBlock(pos, state.setValue(TIERS, tiers - 1).setValue(BITES, 0), Block.UPDATE_ALL);
        } else {
            super.takeBite(level, pos, state);
        }
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        int left = (state.getValue(TIERS) - 1) * (MAX_BITES + 1) + (MAX_BITES + 1 - state.getValue(BITES));
        return (left * 15 + 20) / ((MAX_BITES + 1) * MAX_TIERS);
    }
}
