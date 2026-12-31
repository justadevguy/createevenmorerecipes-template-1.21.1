package com.more_recipes.even_more_recipes.pyro.heat;

import java.util.ArrayList;
import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.pyro.PyroGoggles;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.content.processing.basin.BasinBlockEntity;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The Heat Vent's block entity: every {@value #CHECK_INTERVAL} ticks it walks the conduit line below ({@link HeatConduits#findSource})
 * and sets its heat to what the heater shows, cooled by distance ({@link HeatConduits#carried}). It also remembers the heater, so
 * {@link HeatConduits#demandThrough} hands the work on the vent only to that heater.
 */
public class HeatVentBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation, HeatReadout {

    public static final int CHECK_INTERVAL = 20;

    private @Nullable BlockPos source;
    private int conduits;
    private int cooldown;

    public HeatVentBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public @Nullable BlockPos sourcePos() {
        return source;
    }

    private int superheatReach() {
        return getBlockState().getBlock() instanceof HeatVentBlock vent ? vent.superheatReach() : HeatConduits.SEETHING_REACH;
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {}

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide || cooldown-- > 0)
            return;
        cooldown = CHECK_INTERVAL - 1;
        HeatConduits.Source found = HeatConduits.findSource(level, worldPosition);
        BlockPos newSource = found == null ? null : found.pos();
        int newConduits = found == null ? 0 : found.conduits();
        HeatLevel heat = found == null ? HeatLevel.NONE
            : HeatConduits.carried(BasinBlockEntity.getHeatLevelOf(level.getBlockState(found.pos())), found.conduits(),
                superheatReach());
        boolean changed = newConduits != conduits || (newSource == null ? source != null : !newSource.equals(source));
        source = newSource;
        conduits = newConduits;
        BlockState state = getBlockState();
        if (state.getBlock() instanceof HeatVentBlock && state.getValue(BlazeBurnerBlock.HEAT_LEVEL) != heat)
            level.setBlock(worldPosition, state.setValue(BlazeBurnerBlock.HEAT_LEVEL, heat), Block.UPDATE_ALL);
        if (changed)
            sendData();
    }

    @Override
    protected void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(compound, registries, clientPacket);
        if (source != null)
            compound.put("Source", NbtUtils.writeBlockPos(source));
        compound.putInt("Conduits", conduits);
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(compound, registries, clientPacket);
        source = NbtUtils.readBlockPos(compound, "Source").orElse(null);
        conduits = compound.getInt("Conduits");
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        PyroGoggles.title(tooltip, "heat_vent");
        HeatLevel heat = getBlockState().getValue(BlazeBurnerBlock.HEAT_LEVEL);
        PyroGoggles.value(tooltip, "heat", Component.translatable("createevenmorerecipes.pyro.heat." + HeatWork.key(heat)),
            heat == HeatLevel.SEETHING ? ChatFormatting.AQUA : heat == HeatLevel.KINDLED ? ChatFormatting.GOLD : ChatFormatting.RED);
        for (MutableComponent line : heatReadout())
            tooltip.add(Component.literal("     ").append(line).withStyle(ChatFormatting.GRAY));
        return true;
    }

    @Override
    public List<MutableComponent> heatReadout() {
        List<MutableComponent> lines = new ArrayList<>();
        if (source == null || level == null) {
            lines.add(Component.translatable("createevenmorerecipes.goggles.pyro.vent_no_source"));
            return lines;
        }
        lines.add(Component.translatable("createevenmorerecipes.goggles.pyro.vent_source", level.getBlockState(source).getBlock().getName(), conduits));
        if (conduits > superheatReach())
            lines.add(Component.translatable("createevenmorerecipes.goggles.pyro.vent_cooled", superheatReach()));
        return lines;
    }
}
