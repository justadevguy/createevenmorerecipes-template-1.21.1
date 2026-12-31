package com.more_recipes.even_more_recipes.infrastructure.signals;

import java.util.List;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.CenteredSideValueBoxTransform;
import com.simibubi.create.foundation.blockEntity.behaviour.scrollValue.ScrollValueBehaviour;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Plays the siren sound every {@link #INTERVAL} ticks while powered. The range is a scroll value of 1 to 8 steps of 16 blocks
 * (default 3 = 48 blocks); the sound volume is range / 16 (a sound is audible out to 16 x volume blocks).
 */
public class FactorySirenBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation {

    public static final int INTERVAL = 60;
    public static final int STEP = 16, MIN_STEPS = 1, MAX_STEPS = 8, DEFAULT_STEPS = 3;
    public static final float PITCH = 1.3f;

    private ScrollValueBehaviour range;

    public FactorySirenBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        range = new ScrollValueBehaviour(Component.translatable("createevenmorerecipes.factory_siren.range"), this,
            new CenteredSideValueBoxTransform((state, face) -> face == state.getValue(FactorySirenBlock.FACING))) {
            { value = DEFAULT_STEPS; }
        };
        range.between(MIN_STEPS, MAX_STEPS);
        range.withFormatter(steps -> steps * STEP + " blocks");
        behaviours.add(range);
    }

    /** Audible range in blocks. */
    public int rangeBlocks() {
        return range.getValue() * STEP;
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide || level.getGameTime() % INTERVAL != 0
            || !getBlockState().getValue(FactorySirenBlock.POWERED)
            && !com.more_recipes.even_more_recipes.pyro.safety.FireControl.driven(level, worldPosition))
            return;
        level.playSound(null, worldPosition, Signals.FACTORY_SIREN_SOUND.get(), SoundSource.BLOCKS, rangeBlocks() / 16f, PITCH);
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.factory_siren.goggles.title")));
        tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.factory_siren.goggles.range",
            Component.literal(String.valueOf(rangeBlocks())).withStyle(ChatFormatting.AQUA)).withStyle(ChatFormatting.GRAY)));
        tooltip.add(Component.literal("    ").append(Component.translatable(getBlockState().getValue(FactorySirenBlock.POWERED)
            ? "createevenmorerecipes.factory_siren.goggles.sounding" : "createevenmorerecipes.factory_siren.goggles.silent")
            .withStyle(ChatFormatting.DARK_GRAY)));
        return true;
    }
}
