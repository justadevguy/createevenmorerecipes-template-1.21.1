package com.more_recipes.even_more_recipes.culinary.bakery;

import java.util.function.Supplier;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;

/**
 * The Birthday Cake (Bakery chat 3). Right click it with a Number Candle (while at most two slices are gone) to stand the digit on it
 * (a candle already there goes back to you); light it with Flint and Steel or a Fire Charge. The flame burns for
 * {@value #BURN_TICKS} ticks (one scheduled tick, then it goes out) and gives a little light. Taking the first slice (a bite or the Cake
 * Knife) blows it out with a burst of confetti; once the cake is cut so far that the candle has nothing to stand in, the candle pops
 * out. {@code digit} is 0 to 9, or 10 for no candle. Same eating and cutting rules as {@link FlavorCakeBlock}.
 */
public class BirthdayCakeBlock extends FlavorCakeBlock {

    public static final int NO_CANDLE = 10;
    public static final int BURN_TICKS = 1200;
    /** The candle stays only while the cake is cut by at most this many slices. */
    public static final int CANDLE_BITES = 2;
    public static final IntegerProperty DIGIT = IntegerProperty.create("digit", 0, NO_CANDLE);
    public static final BooleanProperty LIT = BlockStateProperties.LIT;

    public BirthdayCakeBlock(Properties properties, Supplier<Item> slice) {
        super(properties, slice);
        registerDefaultState(stateDefinition.any().setValue(BITES, 0).setValue(DIGIT, NO_CANDLE).setValue(LIT, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(DIGIT, LIT);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hit) {
        if (state.getValue(BITES) <= CANDLE_BITES && !CakeSupport.blockedByDome(level, pos, player)) {
            int digit = BakeryShowpieces.digitOf(stack);
            if (digit >= 0 && !(state.getValue(DIGIT) == digit && !state.getValue(LIT))) {
                if (!level.isClientSide) {
                    int old = state.getValue(DIGIT);
                    if (old != NO_CANDLE)
                        popResource(level, pos, new ItemStack(BakeryShowpieces.candle(old)));
                    level.setBlock(pos, state.setValue(DIGIT, digit).setValue(LIT, false), Block.UPDATE_ALL);
                    level.playSound(null, pos, SoundEvents.CANDLE_PLACE, SoundSource.BLOCKS, 1.0f, 1.0f);
                    if (!player.getAbilities().instabuild)
                        stack.shrink(1);
                }
                return ItemInteractionResult.sidedSuccess(level.isClientSide);
            }
            boolean flint = stack.is(Items.FLINT_AND_STEEL);
            if ((flint || stack.is(Items.FIRE_CHARGE)) && state.getValue(DIGIT) != NO_CANDLE && !state.getValue(LIT)) {
                if (!level.isClientSide) {
                    level.setBlock(pos, state.setValue(LIT, true), Block.UPDATE_ALL);
                    level.scheduleTick(pos, this, BURN_TICKS);
                    level.playSound(null, pos, flint ? SoundEvents.FLINTANDSTEEL_USE : SoundEvents.FIRECHARGE_USE, SoundSource.BLOCKS, 1.0f,
                        1.0f);
                    if (flint)
                        stack.hurtAndBreak(1, player, LivingEntity.getSlotForHand(hand));
                    else if (!player.getAbilities().instabuild)
                        stack.shrink(1);
                }
                return ItemInteractionResult.sidedSuccess(level.isClientSide);
            }
        }
        return super.useItemOn(stack, state, level, pos, player, hand, hit);
    }

    @Override
    protected void takeBite(Level level, BlockPos pos, BlockState state) {
        if (state.getValue(LIT)) {
            state = state.setValue(LIT, false);
            if (level instanceof ServerLevel server) {
                CakeSupport.confetti(server, pos);
                level.playSound(null, pos, SoundEvents.CANDLE_EXTINGUISH, SoundSource.BLOCKS, 1.0f, 1.0f);
            }
        }
        int digit = state.getValue(DIGIT);
        if (digit != NO_CANDLE && state.getValue(BITES) + 1 > CANDLE_BITES) {
            popResource(level, pos, new ItemStack(BakeryShowpieces.candle(digit)));
            state = state.setValue(DIGIT, NO_CANDLE);
        }
        super.takeBite(level, pos, state);
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (state.getValue(LIT)) {
            level.setBlock(pos, state.setValue(LIT, false), Block.UPDATE_ALL);
            level.playSound(null, pos, SoundEvents.CANDLE_EXTINGUISH, SoundSource.BLOCKS, 0.6f, 1.0f);
        }
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (state.getValue(LIT) && random.nextInt(3) == 0)
            level.addParticle(ParticleTypes.SMALL_FLAME, pos.getX() + 0.5, pos.getY() + 1.2, pos.getZ() + 0.5, 0, 0, 0);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean moving) {
        if (!state.is(newState.getBlock()) && !level.isClientSide && state.getValue(DIGIT) != NO_CANDLE)
            popResource(level, pos, new ItemStack(BakeryShowpieces.candle(state.getValue(DIGIT))));
        super.onRemove(state, level, pos, newState, moving);
    }
}
