package com.more_recipes.even_more_recipes.ruins;

import java.util.ArrayList;
import java.util.List;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;

/**
 * A lever of a Buried Engine. Once every lever near the one pulled is down, the engine turns over: its braziers light and the
 * Rime Seals around melt. It stays pulled.
 */
public class EngineLeverBlock extends Block {
    public static final MapCodec<EngineLeverBlock> CODEC = simpleCodec(EngineLeverBlock::new);
    public static final BooleanProperty PULLED = BooleanProperty.create("pulled");
    private static final int REACH = 14, UP = 3, MELT = 14;

    public EngineLeverBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(PULLED, false));
    }

    @Override
    protected MapCodec<EngineLeverBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(PULLED);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (state.getValue(PULLED))
            return InteractionResult.PASS;
        if (!level.isClientSide)
            pull((ServerLevel) level, pos, player);
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    /** Pulls the lever at pos; the last one thaws the room. */
    public static void pull(ServerLevel level, BlockPos pos, Player player) {
        level.setBlockAndUpdate(pos, level.getBlockState(pos).setValue(PULLED, true));
        level.playSound(null, pos, SoundEvents.LEVER_CLICK, SoundSource.BLOCKS, 1.5F, 0.6F);
        int left = 0;
        List<BlockPos> braziers = new ArrayList<>();
        for (BlockPos at : BlockPos.betweenClosed(pos.offset(-REACH, -UP, -REACH), pos.offset(REACH, UP, REACH))) {
            BlockState other = level.getBlockState(at);
            if (other.getBlock() instanceof EngineLeverBlock && !other.getValue(PULLED))
                left++;
            else if (other.getBlock() instanceof RimeBrazierBlock && !other.getValue(RimeBrazierBlock.LIT))
                braziers.add(at.immutable());
        }
        if (left > 0) {
            player.displayClientMessage(Component.translatable("createevenmorerecipes.engine_lever.more", left), true);
            return;
        }
        for (BlockPos at : braziers)
            level.setBlockAndUpdate(at, level.getBlockState(at).setValue(RimeBrazierBlock.LIT, true));
        RimeBrazierBlock.melt(level, pos, MELT);
        level.playSound(null, pos, SoundEvents.PISTON_EXTEND, SoundSource.BLOCKS, 2.0F, 0.5F);
        level.sendParticles(ParticleTypes.CLOUD, pos.getX() + 0.5, pos.getY() + 1.5, pos.getZ() + 0.5, 60, 2.0, 1.0, 2.0, 0.02);
        player.displayClientMessage(Component.translatable("createevenmorerecipes.engine_lever.thawed"), true);
    }
}
