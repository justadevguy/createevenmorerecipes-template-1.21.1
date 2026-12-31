package com.more_recipes.even_more_recipes.pyro.weapons;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.pyro.Ignitable;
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
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** A shallow bed of embers: fuelled with coal or charcoal and lit, it burns what the filter accepts when walked on. */
public class EmberBedBlock extends Block implements EntityBlock, IWrenchable, Ignitable {

    public static final BooleanProperty LIT = BlockStateProperties.LIT;
    public static final float DAMAGE = 2;
    public static final int BURN_SECONDS = 3;
    private static final VoxelShape SHAPE = Block.box(0, 0, 0, 16, 4, 16);

    public EmberBedBlock(Properties properties) {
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
        return new EmberBedBlockEntity(PyroWeapons.EMBER_BED_BE.get(), pos, state);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        TrapBlockHelper.onTrapPlaced(level, pos, placer);
    }

    @Override
    public boolean canIgnite(Level level, BlockPos pos, BlockState state) {
        return !state.getValue(LIT) && level.getBlockEntity(pos) instanceof EmberBedBlockEntity be && be.fuel() > 0;
    }

    @Override
    public boolean ignite(Level level, BlockPos pos, BlockState state, @Nullable Player player) {
        if (!(level.getBlockEntity(pos) instanceof EmberBedBlockEntity be) || be.fuel() <= 0)
            return false;
        level.setBlock(pos, state.setValue(LIT, true), Block.UPDATE_ALL);
        level.playSound(null, pos, SoundEvents.FLINTANDSTEEL_USE, SoundSource.BLOCKS, 1.0f, 0.9f);
        level.scheduleTick(pos, this, EmberBedBlockEntity.INTERVAL);
        return true;
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!state.getValue(LIT) || !(level.getBlockEntity(pos) instanceof EmberBedBlockEntity be))
            return;
        if (be.burn(EmberBedBlockEntity.INTERVAL))
            level.scheduleTick(pos, this, EmberBedBlockEntity.INTERVAL);
        else
            level.setBlock(pos, state.setValue(LIT, false), Block.UPDATE_ALL);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hit) {
        if (level.getBlockEntity(pos) instanceof EmberBedBlockEntity be && EmberBedBlockEntity.isFuel(stack)) {
            if (!level.isClientSide && be.addFuel()) {
                if (!player.isCreative())
                    stack.shrink(1);
                level.playSound(null, pos, SoundEvents.GRAVEL_PLACE, SoundSource.BLOCKS, 0.8f, 1.0f);
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        return TrapBlockHelper.handleCommonUse(level, pos, player, stack, TrapTier.IRON);
    }

    @Override
    public void stepOn(Level level, BlockPos pos, BlockState state, Entity entity) {
        if (level instanceof ServerLevel server && state.getValue(LIT) && entity instanceof LivingEntity living
            && !living.fireImmune() && TrapBlockHelper.shouldTrigger(level, pos, living)
            && TrapDamageHelper.checkAndSetCooldown(living, level.getGameTime(), 20)) {
            TrapDamageHelper.dealTrapDamage(server, pos, living, DAMAGE, TrapTier.IRON, TrapBlockHelper.isExecutioner(level, pos));
            living.igniteForSeconds(BURN_SECONDS);
        }
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (state.getValue(LIT) && random.nextInt(4) == 0)
            level.addParticle(random.nextInt(3) == 0 ? ParticleTypes.LAVA : ParticleTypes.SMOKE, pos.getX() + random.nextDouble(),
                pos.getY() + 0.3, pos.getZ() + random.nextDouble(), 0, 0.02, 0);
    }
}
