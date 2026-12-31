package com.more_recipes.even_more_recipes.traps.blocks;

import javax.annotation.Nullable;

import com.more_recipes.even_more_recipes.compat.sable.SableCompat;
import com.more_recipes.even_more_recipes.traps.TrapBlockHelper;
import com.more_recipes.even_more_recipes.traps.TrapDamageHelper;
import com.more_recipes.even_more_recipes.traps.TrapTier;
import com.more_recipes.even_more_recipes.util.Rotations;
import com.simibubi.create.content.equipment.wrench.IWrenchable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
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
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidUtil;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

/**
 * Pressurized Fluid Sprayer Trap (Bronze, Steel, Titanium): sprays fluid in a 5-block cone when powered by Redstone.
 */
public class FluidSprayerTrapBlock extends Block implements EntityBlock, IWrenchable {

    public static final BooleanProperty POWERED = BooleanProperty.create("powered");
    public final TrapTier tier;

    public FluidSprayerTrapBlock(TrapTier tier, Properties properties) {
        super(properties);
        this.tier = tier;
        registerDefaultState(defaultBlockState()
                .setValue(HorizontalDirectionalBlock.FACING, Direction.NORTH)
                .setValue(POWERED, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(HorizontalDirectionalBlock.FACING, POWERED);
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
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        TrapBlockHelper.onTrapPlaced(level, pos, placer);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new FluidSprayerTrapBlockEntity(pos, state);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                              Player player, InteractionHand hand, BlockHitResult hit) {
        if (FluidUtil.interactWithFluidHandler(player, hand, level, pos, hit.getDirection())) {
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        return TrapBlockHelper.handleCommonUse(level, pos, player, stack, tier);
    }

    @Override
    public void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos fromPos, boolean isMoving) {
        if (!level.isClientSide) {
            boolean powered = level.hasNeighborSignal(pos);
            if (powered != state.getValue(POWERED)) {
                level.setBlock(pos, state.setValue(POWERED, powered), Block.UPDATE_ALL);
                if (powered) {
                    level.scheduleTick(pos, this, 5);
                }
            }
        }
    }

    @Override
    public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!state.getValue(POWERED)) {
            return;
        }
        if (!(level.getBlockEntity(pos) instanceof FluidSprayerTrapBlockEntity be)) {
            return;
        }
        FluidStack drained = be.tank.drain(25, IFluidHandler.FluidAction.EXECUTE);
        if (!drained.isEmpty()) {
            sprayCone(level, pos, state, drained);
        }
        level.scheduleTick(pos, this, 10);
    }

    private void sprayCone(ServerLevel level, BlockPos pos, BlockState state, FluidStack fluid) {
        Direction facing = state.getValue(HorizontalDirectionalBlock.FACING);
        Vec3 origin = Vec3.atCenterOf(pos);
        Vec3 dir = new Vec3(facing.getStepX(), 0, facing.getStepZ());
        String fluidId = BuiltInRegistries.FLUID.getKey(fluid.getFluid()).getPath();

        level.playSound(null, pos, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.4f, 1.4f);
        for (int i = 1; i <= 5; i++) {
            level.sendParticles(ParticleTypes.CLOUD, origin.x + dir.x * i, origin.y + 0.1,
                    origin.z + dir.z * i, 3, 0.25, 0.2, 0.25, 0.02);
        }

        AABB box = new AABB(pos).expandTowards(dir.x * 5, 1.5, dir.z * 5).inflate(1.5);
        boolean exec = TrapBlockHelper.isExecutioner(level, pos);
        for (LivingEntity living : level.getEntitiesOfClass(LivingEntity.class, box)) {
            if (!TrapBlockHelper.shouldTrigger(level, pos, living)) {
                continue;
            }
            Vec3 local = SableCompat.toFrameOf(level, pos, living.position());
            Vec3 toTarget = local.subtract(origin);
            if (toTarget.lengthSqr() <= 30 && toTarget.normalize().dot(dir) > 0.5) {
                if (fluidId.contains("acid") || fluidId.contains("chlorine")) {
                    TrapDamageHelper.dealTrapDamage(level, pos, living, 4.0f + tier.grade, tier, exec);
                    living.addEffect(new MobEffectInstance(MobEffects.POISON, 60, 1));
                } else if (fluidId.contains("molten") || fluidId.contains("lava") || fluidId.contains("naphtha")) {
                    TrapDamageHelper.dealTrapDamage(level, pos, living, 5.0f + tier.grade, tier, exec);
                    living.igniteForSeconds(4);
                } else if (fluidId.contains("coolant") || fluidId.contains("nitrogen") || fluidId.contains("cryo")) {
                    living.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 80, 2));
                    TrapDamageHelper.dealTrapDamage(level, pos, living, 2.5f + tier.grade * 0.5f, tier, exec);
                } else {
                    living.push(dir.x * 0.6, 0.2, dir.z * 0.6);
                    living.hurtMarked = true;
                }
            }
        }
    }
}
