package com.more_recipes.even_more_recipes.millworks.kinetic;

import java.util.List;

import com.more_recipes.even_more_recipes.millworks.api.StressReducers;
import com.simibubi.create.content.kinetics.simpleRelays.SimpleKineticBlockEntity;
import com.simibubi.create.foundation.utility.CreateLang;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The Bronze Shaft Bushing's grease: {@value #GREASE_TICKS} ticks per application. While greased and turning it
 * reports {@value #REDUCTION} to {@link StressReducers} every lazy tick (every {@value #LAZY_TICK_RATE} ticks).
 */
public class BronzeShaftBushingBlockEntity extends SimpleKineticBlockEntity {

    /** How long one grease item lasts. Quoted in lang text. */
    public static final int GREASE_TICKS = 24000;
    /** Stress reduction of one greased, turning bushing (2%). Quoted in lang text. */
    public static final float REDUCTION = 0.02f;
    private static final int LAZY_TICK_RATE = 20;

    private int greaseTicks;
    /** The network's total reduction, as of the last lazy tick (synced for the goggles). */
    private float networkReduction;

    public BronzeShaftBushingBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        setLazyTickRate(LAZY_TICK_RATE);
    }

    public boolean canGrease() {
        return greaseTicks < GREASE_TICKS;
    }

    /** Greases the bushing for {@link #GREASE_TICKS}; false when it already is. */
    public boolean grease() {
        if (!canGrease())
            return false;
        greaseTicks = GREASE_TICKS;
        setGreasedState(true);
        notifyUpdate();
        return true;
    }

    private void setGreasedState(boolean greased) {
        BlockState state = getBlockState();
        if (state.getValue(BronzeShaftBushingBlock.GREASED) != greased && level != null)
            level.setBlock(worldPosition, state.setValue(BronzeShaftBushingBlock.GREASED, greased), 3);
    }

    @Override
    public void lazyTick() {
        super.lazyTick();
        if (level == null || level.isClientSide)
            return;
        if (greaseTicks > 0) {
            greaseTicks = Math.max(0, greaseTicks - LAZY_TICK_RATE);
            if (greaseTicks == 0)
                setGreasedState(false);
        }
        if (greaseTicks > 0 && getSpeed() != 0)
            StressReducers.report(this, REDUCTION);
        else
            StressReducers.withdraw(this);
        float reduction = hasNetwork() ? StressReducers.reductionOf(getOrCreateNetwork()) : 0;
        if (Math.abs(reduction - networkReduction) > 1.0e-4f || greaseTicks % 200 < LAZY_TICK_RATE) {
            networkReduction = reduction;
            sendData();
        }
    }

    @Override
    public void onSpeedChanged(float previousSpeed) {
        super.onSpeedChanged(previousSpeed);
        if (getSpeed() == 0)
            StressReducers.withdraw(this);
    }

    @Override
    public void remove() {
        StressReducers.withdraw(this);
        super.remove();
    }

    @Override
    protected void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(compound, registries, clientPacket);
        compound.putInt("GreaseTicks", greaseTicks);
        compound.putFloat("NetworkReduction", networkReduction);
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(compound, registries, clientPacket);
        greaseTicks = compound.getInt("GreaseTicks");
        networkReduction = compound.getFloat("NetworkReduction");
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        boolean added = super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        if (!added)
            CreateLang.translate("gui.goggles.kinetic_stats").forGoggles(tooltip);
        if (greaseTicks > 0) {
            int seconds = greaseTicks / 20;
            CreateLang.builder().add(Component.translatable("createevenmorerecipes.millworks.bronze_shaft_bushing.greased",
                String.format("%d:%02d", seconds / 60, seconds % 60)).withStyle(ChatFormatting.GOLD)).forGoggles(tooltip);
        } else {
            CreateLang.builder().add(Component.translatable("createevenmorerecipes.millworks.bronze_shaft_bushing.dry")
                .withStyle(ChatFormatting.GRAY)).forGoggles(tooltip);
        }
        CreateLang.builder().add(Component.translatable("createevenmorerecipes.millworks.bronze_shaft_bushing.reduction",
            Math.round(networkReduction * 100)).withStyle(ChatFormatting.AQUA)).forGoggles(tooltip);
        return true;
    }
}
