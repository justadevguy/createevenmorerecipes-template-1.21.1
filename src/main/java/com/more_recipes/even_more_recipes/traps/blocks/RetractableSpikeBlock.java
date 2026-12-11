package com.more_recipes.even_more_recipes.traps.blocks;

import javax.annotation.Nullable;

import com.more_recipes.even_more_recipes.traps.TrapBlockHelper;
import com.more_recipes.even_more_recipes.traps.TrapDamageHelper;
import com.more_recipes.even_more_recipes.traps.TrapOwnerBlockEntity;
import com.more_recipes.even_more_recipes.traps.TrapTier;
import com.simibubi.create.content.equipment.wrench.IWrenchable;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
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
 * Redstone-powered retractable floor spikes: flush when retracted, extending on Redstone signal
 * or auto-extending briefly when stepped on while armed.
 */
public class RetractableSpikeBlock extends Block implements EntityBlock, IWrenchable {

    public static final BooleanProperty EXTENDED = BooleanProperty.create("extended");
    private static final VoxelShape RETRACTED_SHAPE = Block.box(0, 0, 0, 16, 15, 16);
    private static final VoxelShape EXTENDED_SHAPE = Block.box(0, 0, 0, 16, 16, 16);

    public final TrapTier tier;

    public RetractableSpikeBlock(TrapTier tier, Properties properties) {
        super(properties);
        this.tier = tier;
        registerDefaultState(defaultBlockState().setValue(EXTENDED, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(EXTENDED);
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
    public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return RETRACTED_SHAPE;
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return state.getValue(EXTENDED) ? EXTENDED_SHAPE : RETRACTED_SHAPE;
    }

    @Override
    public void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos fromPos, boolean isMoving) {
        if (!level.isClientSide) {
            boolean powered = level.hasNeighborSignal(pos);
            if (powered != state.getValue(EXTENDED)) {
                level.setBlock(pos, state.setValue(EXTENDED, powered), Block.UPDATE_ALL);
                level.playSound(null, pos, powered ? SoundEvents.PISTON_EXTEND : SoundEvents.PISTON_CONTRACT,
                        SoundSource.BLOCKS, 0.5f, 1.3f);
            }
        }
    }

    @Override
    public void stepOn(Level level, BlockPos pos, BlockState state, Entity entity) {
        if (!(level instanceof ServerLevel server) || !(entity instanceof LivingEntity living)) {
            return;
        }
        if (!TrapBlockHelper.shouldTrigger(level, pos, entity)) {
            return;
        }
        if (!state.getValue(EXTENDED)) {
            level.setBlock(pos, state.setValue(EXTENDED, true), Block.UPDATE_ALL);
            level.playSound(null, pos, SoundEvents.PISTON_EXTEND, SoundSource.BLOCKS, 0.5f, 1.4f);
            level.scheduleTick(pos, this, 30);
        }
        if (TrapDamageHelper.checkAndSetCooldown(entity, level.getGameTime(), 15)) {
            TrapDamageHelper.dealTrapDamage(server, pos, living, tier.spikeDamage, tier,
                    TrapBlockHelper.isExecutioner(level, pos));
        }
    }

    @Override
    public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (state.getValue(EXTENDED) && !level.hasNeighborSignal(pos)) {
            level.setBlock(pos, state.setValue(EXTENDED, false), Block.UPDATE_ALL);
            level.playSound(null, pos, SoundEvents.PISTON_CONTRACT, SoundSource.BLOCKS, 0.4f, 1.2f);
        }
    }
}
