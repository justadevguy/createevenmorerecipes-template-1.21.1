package com.more_recipes.even_more_recipes.traps.blocks;

import javax.annotation.Nullable;

import com.more_recipes.even_more_recipes.traps.TrapBlockHelper;
import com.more_recipes.even_more_recipes.traps.TrapDamageHelper;
import com.more_recipes.even_more_recipes.traps.TrapOwnerBlockEntity;
import com.more_recipes.even_more_recipes.traps.TrapTier;
import com.simibubi.create.content.equipment.wrench.IWrenchable;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Bear / Snap Trap across all 7 metal tiers: clamps shut on targets, rooting them and applying bleed.
 * Re-arm by right-clicking (empty hand or Wrench) or disarm with Wire Cutters.
 */
public class BearTrapBlock extends Block implements EntityBlock, IWrenchable, DisarmableTrap {

    public static final BooleanProperty ARMED = BooleanProperty.create("armed");
    private static final VoxelShape SHAPE = Block.box(2, 0, 2, 14, 3, 14);

    public final TrapTier tier;

    public BearTrapBlock(TrapTier tier, Properties properties) {
        super(properties);
        this.tier = tier;
        registerDefaultState(defaultBlockState().setValue(ARMED, true));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(ARMED);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        TrapBlockHelper.onTrapPlaced(level, pos, placer);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new TrapOwnerBlockEntity(pos, state);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public boolean isArmed(BlockState state) {
        return state.getValue(ARMED);
    }

    @Override
    public boolean disarmWithCutters(BlockState state, Level level, BlockPos pos, @Nullable Player player) {
        if (!state.getValue(ARMED)) {
            return false;
        }
        level.setBlock(pos, state.setValue(ARMED, false), Block.UPDATE_ALL);
        if (player != null) {
            player.displayClientMessage(Component.translatable("createevenmorerecipes.traps.disarmed"), true);
        }
        return true;
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                              Player player, InteractionHand hand, BlockHitResult hit) {
        if (!state.getValue(ARMED) && stack.isEmpty()) {
            if (!level.isClientSide) {
                level.setBlock(pos, state.setValue(ARMED, true), Block.UPDATE_ALL);
                level.playSound(null, pos, SoundEvents.IRON_TRAPDOOR_CLOSE, SoundSource.BLOCKS, 0.7f, 1.1f);
                player.displayClientMessage(Component.translatable("createevenmorerecipes.traps.rearmed"), true);
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        return TrapBlockHelper.handleCommonUse(level, pos, player, stack, tier);
    }

    @Override
    public void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        if (!(level instanceof ServerLevel server) || !state.getValue(ARMED) || !(entity instanceof LivingEntity living)) {
            return;
        }
        if (!TrapBlockHelper.shouldTrigger(level, pos, entity)) {
            return;
        }
        level.setBlock(pos, state.setValue(ARMED, false), Block.UPDATE_ALL);
        level.playSound(null, pos, SoundEvents.IRON_TRAPDOOR_OPEN, SoundSource.BLOCKS, 0.9f, 0.7f);
        TrapDamageHelper.dealTrapDamage(server, pos, living, tier.spikeDamage * 1.25f, tier,
                TrapBlockHelper.isExecutioner(level, pos));
        living.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, tier.bearTrapRootTicks, 6));
        living.addEffect(new MobEffectInstance(MobEffects.WITHER, tier.bearTrapRootTicks, 0));
    }
}
