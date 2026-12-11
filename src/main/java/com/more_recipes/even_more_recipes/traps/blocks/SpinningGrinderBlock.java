package com.more_recipes.even_more_recipes.traps.blocks;

import javax.annotation.Nullable;

import com.more_recipes.even_more_recipes.traps.TrapDamageHelper;
import com.more_recipes.even_more_recipes.traps.TrapTier;
import com.more_recipes.even_more_recipes.traps.Traps;
import com.simibubi.create.AllItems;
import com.simibubi.create.content.kinetics.base.HorizontalKineticBlock;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/**
 * SU-powered Spinning Grinder barricade: shreds non-whitelisted entities on contact when rotating.
 */
public class SpinningGrinderBlock extends HorizontalKineticBlock implements IBE<TrapKineticBlockEntity> {

    public final TrapTier tier;

    public SpinningGrinderBlock(TrapTier tier, Properties properties) {
        super(properties);
        this.tier = tier;
    }

    @Override
    public Direction.Axis getRotationAxis(BlockState state) {
        return state.getValue(HORIZONTAL_FACING).getClockWise().getAxis();
    }

    @Override
    public boolean hasShaftTowards(LevelReader world, BlockPos pos, BlockState state, Direction face) {
        return face.getAxis() == getRotationAxis(state);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (!level.isClientSide && placer != null) {
            withBlockEntityDo(level, pos, be -> be.setOwner(placer.getUUID()));
        }
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                              Player player, InteractionHand hand, BlockHitResult hit) {
        if (AllItems.WRENCH.isIn(stack)) {
            if (!level.isClientSide) {
                withBlockEntityDo(level, pos, be -> {
                    be.cycleFilterMode();
                    player.displayClientMessage(
                            Component.translatable("createevenmorerecipes.traps.mode." + be.getFilterMode().id), true);
                });
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        if (stack.is(Traps.EXECUTIONER_MODULE.get())) {
            if (!level.isClientSide) {
                withBlockEntityDo(level, pos, be -> {
                    if (tier.isPlayerKillByDefault()) {
                        player.displayClientMessage(
                                Component.translatable("createevenmorerecipes.traps.executioner_redundant"), true);
                    } else if (be.installExecutioner()) {
                        if (!player.isCreative()) {
                            stack.shrink(1);
                        }
                        level.playSound(null, pos, SoundEvents.ANVIL_USE, SoundSource.BLOCKS, 0.5f, 1.4f);
                        player.displayClientMessage(
                                Component.translatable("createevenmorerecipes.traps.executioner_installed"), true);
                    }
                });
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        return super.useItemOn(stack, state, level, pos, player, hand, hit);
    }

    @Override
    public void stepOn(Level level, BlockPos pos, BlockState state, Entity entity) {
        damageEntity(level, pos, entity);
    }

    @Override
    public void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        damageEntity(level, pos, entity);
    }

    private void damageEntity(Level level, BlockPos pos, Entity entity) {
        if (!(level instanceof ServerLevel server) || !(entity instanceof LivingEntity living)) {
            return;
        }
        withBlockEntityDo(level, pos, be -> {
            float speed = Math.abs(be.getSpeed());
            if (speed < 16.0f || !be.shouldTrigger(entity)) {
                return;
            }
            if (!TrapDamageHelper.checkAndSetCooldown(entity, level.getGameTime(), 10)) {
                return;
            }
            float dmg = tier.spikeDamage * (0.75f + Math.min(2.0f, speed / 64.0f));
            TrapDamageHelper.dealTrapDamage(server, pos, living, dmg, tier, be.isExecutioner());
        });
    }

    @Override
    public Class<TrapKineticBlockEntity> getBlockEntityClass() {
        return TrapKineticBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends TrapKineticBlockEntity> getBlockEntityType() {
        return Traps.TRAP_KINETIC_BE.get();
    }
}
