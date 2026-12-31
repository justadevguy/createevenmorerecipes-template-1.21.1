package com.more_recipes.even_more_recipes.culinary.mithai;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.culinary.bakery.SugarRush;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;

/**
 * The refillable serving bowl: up to four jamuns (any mix). Right click with a jamun to add it, with an empty hand to eat one
 * (only when hungry, like cake; eating from the bowl also gives Sugar Rush), sneak with an empty hand to take one out. The
 * comparator reads how full it is. {@code fill} is the number of jamuns, for the model.
 */
public class JamunBowlBlock extends Block implements EntityBlock {

    public static final IntegerProperty FILL = IntegerProperty.create("fill", 0, JamunBowlBlockEntity.SLOTS);

    private static final VoxelShape SHAPE = Block.box(3, 0, 3, 13, 6, 13);

    public JamunBowlBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FILL, 0));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FILL);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    @Nullable
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new JamunBowlBlockEntity(pos, state);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hit) {
        if (!stack.is(Mithai.JAMUNS) || !(level.getBlockEntity(pos) instanceof JamunBowlBlockEntity be)
                || be.count() >= JamunBowlBlockEntity.SLOTS)
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (!level.isClientSide) {
            ItemStack left = ItemHandlerHelper.insertItem(be.handler(), stack.copyWithCount(1), false);
            if (left.isEmpty() && !player.getAbilities().instabuild)
                stack.shrink(1);
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (state.getValue(FILL) == 0 || !(level.getBlockEntity(pos) instanceof JamunBowlBlockEntity be))
            return InteractionResult.PASS;
        boolean take = player.isShiftKeyDown();
        if (!take && !player.canEat(false))
            return InteractionResult.PASS;
        if (level.isClientSide)
            return InteractionResult.SUCCESS;
        IItemHandler inv = be.handler();
        for (int slot = inv.getSlots() - 1; slot >= 0; slot--) {
            ItemStack out = inv.extractItem(slot, 1, false);
            if (out.isEmpty())
                continue;
            if (take) {
                ItemHandlerHelper.giveItemToPlayer(player, out);
            } else {
                var food = out.getFoodProperties(player);
                if (food != null)
                    player.getFoodData().eat(food);
                player.addEffect(new MobEffectInstance(SugarRush.SUGAR_RUSH, SugarRush.DURATION, 0, false, true, true));
                level.playSound(null, pos, SoundEvents.GENERIC_EAT, SoundSource.PLAYERS, 0.8f, 1.0f);
            }
            break;
        }
        return InteractionResult.CONSUME;
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        int count = state.getValue(FILL);
        return count == 0 ? 0 : 1 + count * 14 / JamunBowlBlockEntity.SLOTS;
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean moving) {
        if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof JamunBowlBlockEntity be) {
            IItemHandler inv = be.handler();
            for (int i = 0; i < inv.getSlots(); i++)
                Containers.dropItemStack(level, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, inv.getStackInSlot(i));
            level.updateNeighbourForOutputSignal(pos, this);
        }
        super.onRemove(state, level, pos, newState, moving);
    }
}
