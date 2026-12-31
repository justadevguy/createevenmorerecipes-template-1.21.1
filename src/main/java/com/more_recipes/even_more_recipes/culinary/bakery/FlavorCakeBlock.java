package com.more_recipes.even_more_recipes.culinary.bakery;

import java.util.function.Supplier;

import com.more_recipes.even_more_recipes.culinary.chocolate.ChocolateBliss;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.items.ItemHandlerHelper;

/**
 * A placeable flavour cake (Bakery chat 1): seven bites like the vanilla cake ({@code bites} 0 to 6). An empty hand (or any item but a
 * Cake Knife) eats one bite when you are hungry and gives the food of one slice; a {@link CakeKnifeItem} cuts one slice instead and
 * puts it in your inventory. Eating or cutting never gives the cake back: slices never turn into cakes or ingredients. The comparator
 * reads the bites left. Event driven only: no tick, no block entity.
 */
public class FlavorCakeBlock extends Block {

    public static final IntegerProperty BITES = BlockStateProperties.BITES;
    public static final int MAX_BITES = 6;

    protected static final VoxelShape[] SHAPES = new VoxelShape[MAX_BITES + 1];
    static {
        for (int bites = 0; bites <= MAX_BITES; bites++)
            SHAPES[bites] = Block.box(1 + 2 * bites, 0, 1, 15, 8, 15);
    }

    private final Supplier<Item> slice;

    public FlavorCakeBlock(Properties properties, Supplier<Item> slice) {
        super(properties);
        this.slice = slice;
        registerDefaultState(stateDefinition.any().setValue(BITES, 0));
    }

    /** What the next bite or cut gives. */
    protected Item slice(BlockState state) {
        return slice.get();
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(BITES);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPES[state.getValue(BITES)];
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hit) {
        if (CakeSupport.blockedByDome(level, pos, player))
            return ItemInteractionResult.CONSUME;
        if (!(stack.getItem() instanceof CakeKnifeItem))
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (!level.isClientSide) {
            ItemHandlerHelper.giveItemToPlayer(player, new ItemStack(slice(state)));
            stack.hurtAndBreak(1, player, net.minecraft.world.entity.LivingEntity.getSlotForHand(hand));
            level.playSound(null, pos, SoundEvents.SHEEP_SHEAR, SoundSource.BLOCKS, 0.8f, 1.2f);
            takeBite(level, pos, state);
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (CakeSupport.blockedByDome(level, pos, player))
            return InteractionResult.CONSUME;
        if (!player.canEat(false))
            return InteractionResult.PASS;
        if (!level.isClientSide) {
            FoodProperties food = slice(state).components().get(DataComponents.FOOD);
            if (food != null)
                player.getFoodData().eat(food);
            if (player instanceof ServerPlayer serverPlayer) {
                SugarRush.onEaten(serverPlayer, new ItemStack(slice(state)));
                ChocolateBliss.onEaten(serverPlayer, new ItemStack(slice(state)));
            }
            level.playSound(null, pos, SoundEvents.GENERIC_EAT, SoundSource.PLAYERS, 0.5f, level.random.nextFloat() * 0.1f + 0.9f);
            takeBite(level, pos, state);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    protected void takeBite(Level level, BlockPos pos, BlockState state) {
        int bites = state.getValue(BITES);
        level.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(state));
        if (bites < MAX_BITES) {
            level.setBlock(pos, state.setValue(BITES, bites + 1), Block.UPDATE_ALL);
        } else {
            level.removeBlock(pos, false);
            level.gameEvent(GameEvent.BLOCK_DESTROY, pos, GameEvent.Context.of(state));
        }
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction direction, BlockState neighbour, LevelAccessor level, BlockPos pos,
                                     BlockPos neighbourPos) {
        return direction == Direction.DOWN && !state.canSurvive(level, pos) ? Blocks.AIR.defaultBlockState()
            : super.updateShape(state, direction, neighbour, level, pos, neighbourPos);
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        return CakeSupport.canSit(level, pos);
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return (MAX_BITES + 1 - state.getValue(BITES)) * 2;
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }
}
