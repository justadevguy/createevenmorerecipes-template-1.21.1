package com.more_recipes.even_more_recipes.traps.blocks;

import javax.annotation.Nullable;

import com.more_recipes.even_more_recipes.compat.sable.SableCompat;
import com.more_recipes.even_more_recipes.traps.TrapBlockHelper;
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
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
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
 * Pressure-triggered Landmine (standard or cluster) across all metal tiers.
 * Can be disarmed with Wire Cutters and re-armed with Gunpowder.
 */
public class LandmineBlock extends Block implements EntityBlock, IWrenchable, DisarmableTrap {

    public static final BooleanProperty ARMED = BooleanProperty.create("armed");
    private static final VoxelShape SHAPE = Block.box(3, 0, 3, 13, 2, 13);

    public final TrapTier tier;
    public final boolean cluster;

    public LandmineBlock(TrapTier tier, boolean cluster, Properties properties) {
        super(properties);
        this.tier = tier;
        this.cluster = cluster;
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
        if (!state.getValue(ARMED) && stack.is(Items.GUNPOWDER)) {
            if (!level.isClientSide) {
                if (!player.isCreative()) {
                    stack.shrink(1);
                }
                level.setBlock(pos, state.setValue(ARMED, true), Block.UPDATE_ALL);
                level.playSound(null, pos, SoundEvents.IRON_TRAPDOOR_CLOSE, SoundSource.BLOCKS, 0.7f, 1.3f);
                player.displayClientMessage(Component.translatable("createevenmorerecipes.traps.rearmed"), true);
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        return TrapBlockHelper.handleCommonUse(level, pos, player, stack, tier);
    }

    @Override
    public void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        if (!(level instanceof ServerLevel server) || !state.getValue(ARMED)) {
            return;
        }
        if (!TrapBlockHelper.shouldTrigger(level, pos, entity)) {
            return;
        }
        detonate(server, pos, state);
    }

    protected void detonate(ServerLevel level, BlockPos pos, BlockState state) {
        level.setBlock(pos, state.setValue(ARMED, false), Block.UPDATE_ALL);
        Vec3 center = Vec3.atCenterOf(pos);
        level.explode(null, center.x, center.y, center.z, tier.mineRadius,
                tier.fireproof, Level.ExplosionInteraction.NONE);

        // Shrapnel / armor-piercing direct damage within radius using SableCompat
        double rSq = tier.mineRadius * tier.mineRadius;
        AABB box = new AABB(pos).inflate(tier.mineRadius);
        for (LivingEntity living : level.getEntitiesOfClass(LivingEntity.class, box)) {
            if (SableCompat.distanceSqr(level, center, living.position()) <= rSq) {
                living.hurt(level.damageSources().explosion(null, null), tier.mineDamage);
            }
        }

        if (cluster) {
            int subCount = tier == TrapTier.CRYOSTEEL ? 8 : tier == TrapTier.BLAZESTEEL ? 6 : 4;
            for (int i = 0; i < subCount; i++) {
                double angle = (Math.PI * 2.0 * i) / subCount;
                PrimedTnt sub = new PrimedTnt(level, center.x, center.y + 0.3, center.z, null);
                sub.setFuse(25 + i * 3);
                sub.setDeltaMovement(Math.cos(angle) * 0.35, 0.45, Math.sin(angle) * 0.35);
                level.addFreshEntity(sub);
            }
        }
    }
}
