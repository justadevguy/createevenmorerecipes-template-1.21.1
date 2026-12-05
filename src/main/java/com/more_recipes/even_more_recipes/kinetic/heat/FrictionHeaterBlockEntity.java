package com.more_recipes.even_more_recipes.kinetic.heat;

import java.util.List;

import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;
import com.simibubi.create.foundation.utility.CreateLang;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Keeps the block's {@code blaze} heat level in step with the shaft: {@code KINDLED} at {@value #MIN_RPM} RPM or
 * more while not overstressed ({@code getSpeed()} reads 0 once the network is overstressed), otherwise {@code NONE}.
 * <p>
 * The state changes on the tick after a speed change, never in the middle of Create's speed propagation, and again in
 * {@code lazyTick}, which catches the overstress that changes {@code getSpeed()} without a speed change. The block
 * stays the same block with the same axis, so Create keeps the kinetic network as it is. Basins re-read the heat
 * under them every tick, so nothing needs notifying.
 */
public class FrictionHeaterBlockEntity extends KineticBlockEntity {

    /** The RPM (either direction) at which the coil kindles. */
    public static final float MIN_RPM = 64;
    /** SU per RPM: 1024 SU at {@link #MIN_RPM}. */
    public static final float STRESS_IMPACT = 16;

    private boolean heatDirty = true;

    public FrictionHeaterBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    /** Whether the shaft is turning fast enough (and not overstressed) to heat. */
    public boolean isHot() {
        return Math.abs(getSpeed()) >= MIN_RPM;
    }

    @Override
    public void onSpeedChanged(float previousSpeed) {
        super.onSpeedChanged(previousSpeed);
        heatDirty = true;
    }

    @Override
    public void tick() {
        super.tick();
        if (heatDirty && level != null && !level.isClientSide) {
            heatDirty = false;
            updateHeat();
        }
    }

    @Override
    public void lazyTick() {
        super.lazyTick();
        if (level != null && !level.isClientSide)
            updateHeat();
    }

    private void updateHeat() {
        BlockState state = getBlockState();
        if (!state.hasProperty(BlazeBurnerBlock.HEAT_LEVEL))
            return;
        HeatLevel wanted = isHot() ? HeatLevel.KINDLED : HeatLevel.NONE;
        if (state.getValue(BlazeBurnerBlock.HEAT_LEVEL) != wanted)
            level.setBlock(worldPosition, state.setValue(BlazeBurnerBlock.HEAT_LEVEL, wanted), Block.UPDATE_ALL);
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        CreateLang.builder().add(getBlockState().getBlock().getName()).forGoggles(tooltip);
        boolean kindled = FrictionHeaterBlock.isKindled(getBlockState());
        line(tooltip, Component.translatable("createevenmorerecipes.friction_heater.heat",
            Component.translatable("createevenmorerecipes.friction_heater.heat." + (kindled ? "heated" : "cold"))
                .withStyle(kindled ? ChatFormatting.GOLD : ChatFormatting.GRAY)), ChatFormatting.GRAY);
        int rpm = Math.round(Math.abs(getSpeed()));
        line(tooltip, Component.translatable("createevenmorerecipes.friction_heater.needs", (int) MIN_RPM,
            Component.literal(rpm + " RPM").withStyle(rpm >= MIN_RPM ? ChatFormatting.GREEN : ChatFormatting.RED)),
            ChatFormatting.DARK_GRAY);
        if (isOverStressed())
            line(tooltip, Component.translatable("createevenmorerecipes.friction_heater.overstressed"), ChatFormatting.RED);
        super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        return true;
    }

    private static void line(List<Component> tooltip, Component text, ChatFormatting colour) {
        CreateLang.builder().add(text.copy().withStyle(colour)).forGoggles(tooltip);
    }
}
