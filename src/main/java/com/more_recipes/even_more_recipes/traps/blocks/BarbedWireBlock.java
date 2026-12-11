package com.more_recipes.even_more_recipes.traps.blocks;

import javax.annotation.Nullable;

import com.more_recipes.even_more_recipes.traps.TrapBlockHelper;
import com.more_recipes.even_more_recipes.traps.TrapDamageHelper;
import com.more_recipes.even_more_recipes.traps.TrapOwnerBlockEntity;
import com.more_recipes.even_more_recipes.traps.TrapTier;
import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.foundation.block.ProperWaterloggedBlock;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Barbed Wire and Electrified Barbed Wire across the metal tiers.
 * Slows entities and deals periodic cutting (and optional Redstone shock) damage.
 */
public class BarbedWireBlock extends Block implements EntityBlock, IWrenchable, ProperWaterloggedBlock {

    public static final BooleanProperty WATERLOGGED = ProperWaterloggedBlock.WATERLOGGED;
    public static final BooleanProperty POWERED = BooleanProperty.create("powered");
    private static final VoxelShape SHAPE = Block.box(1, 0, 1, 15, 14, 15);

    public final TrapTier tier;
    public final boolean electrified;

    public BarbedWireBlock(TrapTier tier, boolean electrified, Properties properties) {
        super(properties);
        this.tier = tier;
        this.electrified = electrified;
        registerDefaultState(defaultBlockState()
                .setValue(POWERED, false)
                .setValue(WATERLOGGED, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(POWERED, WATERLOGGED);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        boolean powered = electrified && context.getLevel().hasNeighborSignal(context.getClickedPos());
        return withWater(defaultBlockState().setValue(POWERED, powered), context);
    }

    @Override
    public FluidState getFluidState(BlockState state) {
        return fluidState(state);
    }

    @Override
    public BlockState updateShape(BlockState state, Direction dir, BlockState neighbor, LevelAccessor level,
                                  BlockPos pos, BlockPos neighborPos) {
        updateWater(level, state, pos);
        return super.updateShape(state, dir, neighbor, level, pos, neighborPos);
    }

    @Override
    public void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos fromPos, boolean isMoving) {
        if (electrified && !level.isClientSide) {
            boolean powered = level.hasNeighborSignal(pos);
            if (powered != state.getValue(POWERED)) {
                level.setBlock(pos, state.setValue(POWERED, powered), Block.UPDATE_ALL);
            }
        }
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
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                              Player player, InteractionHand hand, BlockHitResult hit) {
        return TrapBlockHelper.handleCommonUse(level, pos, player, stack, tier);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        if (!TrapBlockHelper.shouldTrigger(level, pos, entity)) {
            return;
        }
        double slow = Math.max(0.15, 0.45 - tier.grade * 0.035);
        entity.makeStuckInBlock(state, new Vec3(slow, slow, slow));

        if (level instanceof ServerLevel server && entity instanceof LivingEntity living
                && TrapDamageHelper.checkAndSetCooldown(entity, level.getGameTime(), 15)) {
            boolean powered = electrified && state.getValue(POWERED);
            float dmg = tier.wireDamage + (powered ? 2.5f : 0.0f);
            TrapDamageHelper.dealTrapDamage(server, pos, living, dmg, tier, TrapBlockHelper.isExecutioner(level, pos));
            if (powered) {
                living.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 30, 2));
            }
        }
    }
}
