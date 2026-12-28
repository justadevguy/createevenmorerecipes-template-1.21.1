package com.more_recipes.even_more_recipes.ruins;

import java.util.ArrayDeque;
import java.util.Deque;

import com.mojang.serialization.MapCodec;
import com.more_recipes.even_more_recipes.compat.sable.SableCompat;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.common.ItemAbilities;

/**
 * A brazier against the cold: lit with flint and steel (or a fire charge), it takes the frost off every player near it, and
 * lighting it melts the Rime Seals around.
 */
public class RimeBrazierBlock extends Block {
    public static final MapCodec<RimeBrazierBlock> CODEC = simpleCodec(RimeBrazierBlock::new);
    public static final BooleanProperty LIT = BlockStateProperties.LIT;
    public static final int WARMTH = 5;
    private static final int MELT = 4, MOST_MELTED = 96;
    private static final VoxelShape SHAPE = Block.box(2, 0, 2, 14, 12, 14);

    public RimeBrazierBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(LIT, false));
    }

    @Override
    protected MapCodec<RimeBrazierBlock> codec() {
        return CODEC;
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
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hit) {
        if (state.getValue(LIT) || !(stack.canPerformAction(ItemAbilities.FIRESTARTER_LIGHT) || stack.is(Items.FIRE_CHARGE)))
            return super.useItemOn(stack, state, level, pos, player, hand, hit);
        if (!level.isClientSide) {
            level.setBlockAndUpdate(pos, state.setValue(LIT, true));
            level.playSound(null, pos, SoundEvents.FLINTANDSTEEL_USE, SoundSource.BLOCKS, 1.0F, 1.0F);
            melt((ServerLevel) level, pos, MELT);
            if (stack.is(Items.FIRE_CHARGE))
                stack.consume(1, player);
            else
                stack.hurtAndBreak(1, player, hand == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND);
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    /** The seals within reach, and the seals that touch those. */
    static void melt(ServerLevel level, BlockPos pos, int reach) {
        Deque<BlockPos> open = new ArrayDeque<>();
        for (BlockPos at : BlockPos.betweenClosed(pos.offset(-reach, -reach, -reach), pos.offset(reach, reach, reach)))
            if (level.getBlockState(at).is(FrozenVaults.RIME_SEAL.get()))
                open.add(at.immutable());
        for (int melted = 0; !open.isEmpty() && melted < MOST_MELTED; ) {
            BlockPos at = open.poll();
            if (!level.getBlockState(at).is(FrozenVaults.RIME_SEAL.get()))
                continue;
            level.destroyBlock(at, false);
            melted++;
            for (Direction side : Direction.values())
                open.add(at.relative(side));
        }
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState old, boolean moved) {
        if (!level.isClientSide && state.getValue(LIT))
            level.scheduleTick(pos, this, 20);
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!state.getValue(LIT))
            return;
        Vec3 centre = SableCompat.toGlobal(level, pos, pos.getCenter());
        for (ServerPlayer player : level.players())
            if (SableCompat.distanceSqr(level, player.position(), centre) <= WARMTH * WARMTH)
                player.setTicksFrozen(0);
        level.scheduleTick(pos, this, 20);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (state.getValue(LIT) && random.nextInt(4) == 0)
            level.addParticle(ParticleTypes.LAVA, pos.getX() + 0.5, pos.getY() + 0.8, pos.getZ() + 0.5, 0, 0, 0);
    }
}
