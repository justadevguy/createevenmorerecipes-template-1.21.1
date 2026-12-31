package com.more_recipes.even_more_recipes.traps.blocks;

import javax.annotation.Nullable;

import com.more_recipes.even_more_recipes.compat.sable.SableCompat;
import com.more_recipes.even_more_recipes.traps.TrapBlockHelper;
import com.more_recipes.even_more_recipes.traps.TrapDamageHelper;
import com.more_recipes.even_more_recipes.traps.TrapOwnerBlockEntity;
import com.more_recipes.even_more_recipes.traps.TrapTier;
import com.more_recipes.even_more_recipes.util.Rotations;
import com.simibubi.create.content.equipment.wrench.IWrenchable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Directional Claymore mine (Steel, Titanium, Blazesteel): scans a 6-block forward cone every 10 ticks
 * while armed (using SableCompat) and blasts a directional shrapnel cone on trigger.
 */
public class ClaymoreBlock extends Block implements EntityBlock, IWrenchable, DisarmableTrap {

    public static final BooleanProperty ARMED = BooleanProperty.create("armed");
    private static final VoxelShape SHAPE = Block.box(2, 0, 2, 14, 8, 14);
    private static final int CONE_RANGE = 6;

    public final TrapTier tier;

    public ClaymoreBlock(TrapTier tier, Properties properties) {
        super(properties);
        this.tier = tier;
        registerDefaultState(defaultBlockState()
                .setValue(HorizontalDirectionalBlock.FACING, Direction.NORTH)
                .setValue(ARMED, true));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(HorizontalDirectionalBlock.FACING, ARMED);
    }

    @Override
    public BlockState rotate(BlockState state, Rotation rotation) {
        return Rotations.facing(state, HorizontalDirectionalBlock.FACING, rotation);
    }

    @Override
    public BlockState mirror(BlockState state, Mirror mirror) {
        return Rotations.facing(state, HorizontalDirectionalBlock.FACING, mirror);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    public void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        if (!level.isClientSide && state.getValue(ARMED)) {
            level.scheduleTick(pos, this, 10);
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
        if (!state.getValue(ARMED) && stack.is(Items.GUNPOWDER)) {
            if (!level.isClientSide) {
                if (!player.isCreative()) {
                    stack.shrink(1);
                }
                level.setBlock(pos, state.setValue(ARMED, true), Block.UPDATE_ALL);
                level.scheduleTick(pos, this, 10);
                level.playSound(null, pos, SoundEvents.IRON_TRAPDOOR_CLOSE, SoundSource.BLOCKS, 0.7f, 1.3f);
                player.displayClientMessage(Component.translatable("createevenmorerecipes.traps.rearmed"), true);
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        return TrapBlockHelper.handleCommonUse(level, pos, player, stack, tier);
    }

    @Override
    public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!state.getValue(ARMED)) {
            return;
        }
        Direction facing = state.getValue(HorizontalDirectionalBlock.FACING);
        Vec3 origin = Vec3.atCenterOf(pos);
        Vec3 dirVec = new Vec3(facing.getStepX(), 0, facing.getStepZ());
        AABB scanBox = new AABB(pos).expandTowards(facing.getStepX() * CONE_RANGE, 2, facing.getStepZ() * CONE_RANGE).inflate(2);

        boolean triggered = false;
        for (LivingEntity living : level.getEntitiesOfClass(LivingEntity.class, scanBox)) { // perf-ok: scheduled block tick every 10t
            if (!TrapBlockHelper.shouldTrigger(level, pos, living)) {
                continue;
            }
            Vec3 local = SableCompat.toFrameOf(level, pos, living.position());
            Vec3 toTarget = local.subtract(origin);
            double distSq = toTarget.lengthSqr();
            if (distSq <= CONE_RANGE * CONE_RANGE && toTarget.normalize().dot(dirVec) > 0.5) {
                triggered = true;
                break;
            }
        }

        if (triggered) {
            detonateCone(level, pos, state, origin, dirVec, scanBox);
        } else {
            level.scheduleTick(pos, this, 10);
        }
    }

    private void detonateCone(ServerLevel level, BlockPos pos, BlockState state, Vec3 origin, Vec3 dirVec, AABB scanBox) {
        level.setBlock(pos, state.setValue(ARMED, false), Block.UPDATE_ALL);
        level.playSound(null, pos, SoundEvents.GENERIC_EXPLODE.value(), SoundSource.BLOCKS, 1.2f, 1.2f);
        level.sendParticles(ParticleTypes.EXPLOSION_EMITTER, origin.x + dirVec.x * 2, origin.y + 0.5,
                origin.z + dirVec.z * 2, 1, 0.2, 0.2, 0.2, 0);

        boolean exec = TrapBlockHelper.isExecutioner(level, pos);
        for (LivingEntity living : level.getEntitiesOfClass(LivingEntity.class, scanBox)) {
            Vec3 local = SableCompat.toFrameOf(level, pos, living.position());
            Vec3 toTarget = local.subtract(origin);
            if (toTarget.lengthSqr() <= (CONE_RANGE + 1) * (CONE_RANGE + 1) && toTarget.normalize().dot(dirVec) > 0.4) {
                TrapDamageHelper.dealTrapDamage(level, pos, living, tier.mineDamage * 1.3f, tier, exec);
            }
        }
    }
}
