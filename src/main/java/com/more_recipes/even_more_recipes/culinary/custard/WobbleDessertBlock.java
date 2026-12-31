package com.more_recipes.even_more_recipes.culinary.custard;

import com.more_recipes.even_more_recipes.culinary.bakery.CakeSupport;
import com.more_recipes.even_more_recipes.culinary.bakery.SugarRush;
import com.more_recipes.even_more_recipes.culinary.eating.FoodEvents;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * A plated dessert that wobbles for half a second when it is placed or poked (sneak-click). A plain click eats it whole. The wobble
 * is {@link #WOBBLE} counting down by scheduled ticks, one model per step: no block entity and nothing ticks at rest.
 */
public class WobbleDessertBlock extends Block {

    public static final IntegerProperty WOBBLE = IntegerProperty.create("wobble", 0, 5);
    private static final VoxelShape SHAPE = Block.box(3, 0, 3, 13, 8, 13);

    public WobbleDessertBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(WOBBLE, 0));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(WOBBLE);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean moved) {
        if (!oldState.is(this))
            wobble(level, pos, state);
    }

    private void wobble(Level level, BlockPos pos, BlockState state) {
        if (level.isClientSide)
            return;
        level.setBlock(pos, state.setValue(WOBBLE, WOBBLE.getPossibleValues().size() - 1), Block.UPDATE_CLIENTS);
        level.scheduleTick(pos, this, 2);
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        int step = state.getValue(WOBBLE);
        if (step == 0)
            return;
        level.setBlock(pos, state.setValue(WOBBLE, step - 1), Block.UPDATE_CLIENTS);
        if (step > 1)
            level.scheduleTick(pos, this, 2);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (player.isSecondaryUseActive()) {
            wobble(level, pos, state);
            level.playSound(player, pos, SoundEvents.SLIME_BLOCK_STEP, SoundSource.BLOCKS, 0.6f, 1.4f);
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        ItemStack eaten = new ItemStack(this);
        FoodProperties food = eaten.getFoodProperties(player);
        if (food == null || !player.canEat(food.canAlwaysEat()))
            return InteractionResult.PASS;
        if (player instanceof ServerPlayer server) {
            server.getFoodData().eat(food);
            SugarRush.onEaten(server, eaten);
            FoodEvents.record(server, eaten);
            level.removeBlock(pos, false);
            level.playSound(null, pos, SoundEvents.GENERIC_EAT, SoundSource.PLAYERS, 0.8f, 1.0f);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction direction, BlockState neighbour, LevelAccessor level, BlockPos pos,
            BlockPos neighbourPos) {
        return direction == Direction.DOWN && !canSurvive(state, level, pos) ? Blocks.AIR.defaultBlockState()
            : super.updateShape(state, direction, neighbour, level, pos, neighbourPos);
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        return CakeSupport.canSit(level, pos);
    }
}
