package com.more_recipes.even_more_recipes.pyro.weapons;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.compat.sable.SableCompat;
import com.more_recipes.even_more_recipes.traps.TrapBlockHelper;
import com.more_recipes.even_more_recipes.traps.TrapDamageHelper;
import com.more_recipes.even_more_recipes.traps.TrapTier;
import com.simibubi.create.content.equipment.wrench.IWrenchable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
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
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.fluids.FluidUtil;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

/**
 * A shallow pit of Napalm. A target the filter accepts standing in it, or a redstone signal, sets it off: {@link #COST} mB burn for
 * {@link #BURN_TICKS}, and everything the filter accepts within {@link #RADIUS} burns. It places no fire blocks.
 */
public class NapalmPitBlock extends Block implements EntityBlock, IWrenchable {

    public static final BooleanProperty LIT = BlockStateProperties.LIT;
    public static final int COST = 250;
    public static final int BURN_TICKS = 200;
    public static final int INTERVAL = 10;
    public static final double RADIUS = 2.5;
    public static final float DAMAGE = 5;
    public static final int BURN_SECONDS = 8;
    private static final VoxelShape SHAPE = Block.box(0, 0, 0, 16, 2, 16);

    public NapalmPitBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(LIT, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(LIT);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new NapalmPitBlockEntity(PyroWeapons.NAPALM_PIT_BE.get(), pos, state);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        TrapBlockHelper.onTrapPlaced(level, pos, placer);
    }

    /** Lights the pit when it holds enough Napalm and is not already burning. */
    private boolean light(ServerLevel level, BlockPos pos, BlockState state) {
        if (state.getValue(LIT) || !(level.getBlockEntity(pos) instanceof NapalmPitBlockEntity be) || be.tank.getFluidAmount() < COST)
            return false;
        be.tank.drain(COST, IFluidHandler.FluidAction.EXECUTE);
        be.burnLeft = BURN_TICKS;
        level.setBlock(pos, state.setValue(LIT, true), Block.UPDATE_ALL);
        level.playSound(null, pos, SoundEvents.FIRECHARGE_USE, SoundSource.BLOCKS, 1.0f, 0.5f);
        level.scheduleTick(pos, this, 1);
        return true;
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos fromPos, boolean isMoving) {
        if (level instanceof ServerLevel server && level.hasNeighborSignal(pos))
            light(server, pos, state);
    }

    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        if (level instanceof ServerLevel server && !state.getValue(LIT) && TrapBlockHelper.shouldTrigger(level, pos, entity))
            light(server, pos, state);
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!state.getValue(LIT) || !(level.getBlockEntity(pos) instanceof NapalmPitBlockEntity be))
            return;
        if (be.burnLeft <= 0) {
            level.setBlock(pos, state.setValue(LIT, false), Block.UPDATE_ALL);
            return;
        }
        be.burnLeft -= INTERVAL;
        be.setChanged();
        level.sendParticles(ParticleTypes.FLAME, pos.getX() + 0.5, pos.getY() + 0.6, pos.getZ() + 0.5, 30, 0.9, 0.5, 0.9, 0.02);
        Vec3 centre = SableCompat.toGlobal(level, pos, Vec3.atCenterOf(pos));
        boolean exec = TrapBlockHelper.isExecutioner(level, pos);
        for (LivingEntity living : level.getEntitiesOfClass(LivingEntity.class, new AABB(centre, centre).inflate(RADIUS))) {
            if (living.distanceToSqr(centre) <= RADIUS * RADIUS && !living.fireImmune() && TrapBlockHelper.shouldTrigger(level, pos, living)) {
                TrapDamageHelper.dealTrapDamage(level, pos, living, DAMAGE, TrapTier.STEEL, exec);
                living.igniteForSeconds(BURN_SECONDS);
            }
        }
        level.scheduleTick(pos, this, INTERVAL);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hit) {
        if (FluidUtil.interactWithFluidHandler(player, hand, level, pos, hit.getDirection()))
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        return TrapBlockHelper.handleCommonUse(level, pos, player, stack, TrapTier.STEEL);
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof NapalmPitBlockEntity be
            ? (int) Math.ceil(15.0 * be.tank.getFluidAmount() / be.tank.getCapacity()) : 0;
    }
}
