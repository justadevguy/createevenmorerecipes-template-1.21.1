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
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * SU-powered Catapult / Flingshot Pad: flings non-whitelisted entities forward and upward when rotating.
 */
public class CatapultPadBlock extends HorizontalKineticBlock implements IBE<TrapKineticBlockEntity> {

    private static final VoxelShape SHAPE = Block.box(0, 0, 0, 16, 8, 16);
    public final TrapTier tier;

    public CatapultPadBlock(TrapTier tier, Properties properties) {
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
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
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
        return super.useItemOn(stack, state, level, pos, player, hand, hit);
    }

    @Override
    public void stepOn(Level level, BlockPos pos, BlockState state, Entity entity) {
        if (level.isClientSide) {
            return;
        }
        withBlockEntityDo(level, pos, be -> {
            float speed = Math.abs(be.getSpeed());
            if (speed < 16.0f || !be.shouldTrigger(entity)) {
                return;
            }
            if (!TrapDamageHelper.checkAndSetCooldown(entity, level.getGameTime(), 15)) {
                return;
            }
            Direction facing = state.getValue(HORIZONTAL_FACING);
            double power = (0.75 + tier.grade * 0.2) * Math.min(2.0, speed / 64.0);
            Vec3 launch = new Vec3(facing.getStepX() * power, 0.55 + power * 0.3, facing.getStepZ() * power);
            entity.setDeltaMovement(launch);
            entity.hurtMarked = true;
            level.playSound(null, pos, SoundEvents.PISTON_EXTEND, SoundSource.BLOCKS, 0.7f, 1.3f);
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
