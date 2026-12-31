package com.more_recipes.even_more_recipes.casing_expansion.chain;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.casing_expansion.CasingTier;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.content.kinetics.chainConveyor.ChainConveyorBlockEntity;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.utility.CreateLang;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Tracks the adjacent Chain Conveyor hub's active connections and throughput on {@code lazyTick}.
 */
public class ChainBoosterBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation {

    private final CasingTier tier;
    private String addressPrefix = "";
    private int activeConnections;
    private int packagesPerMinute;

    public ChainBoosterBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, CasingTier tier) {
        super(type, pos, state);
        this.tier = tier;
        setLazyTickRate(20);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {}

    public CasingTier tier() {
        return tier;
    }

    public String addressPrefix() {
        return addressPrefix;
    }

    public void setAddressPrefix(String prefix) {
        addressPrefix = prefix == null ? "" : prefix;
        notifyUpdate();
    }

    public int activeConnections() {
        return activeConnections;
    }

    public int packagesPerMinute() {
        return packagesPerMinute;
    }

    @Nullable
    private ChainConveyorBlockEntity adjacentConveyor() {
        if (level == null)
            return null;
        for (Direction dir : new Direction[]{Direction.UP, Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST}) {
            if (level.getBlockEntity(worldPosition.relative(dir)) instanceof ChainConveyorBlockEntity be)
                return be;
        }
        return null;
    }

    @Override
    public void lazyTick() {
        super.lazyTick();
        if (level == null || level.isClientSide)
            return;
        ChainConveyorBlockEntity be = adjacentConveyor();
        int conn = be == null ? 0 : be.connections.size();
        int ppm = be instanceof TieredChainConveyorBlockEntity tiered ? tiered.packagesPerMinute() : 0;
        if (conn != activeConnections || ppm != packagesPerMinute) {
            activeConnections = conn;
            packagesPerMinute = ppm;
            sendData();
        }
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putString("Prefix", addressPrefix);
        tag.putInt("Connections", activeConnections);
        tag.putInt("PPM", packagesPerMinute);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        addressPrefix = tag.getString("Prefix");
        activeConnections = tag.getInt("Connections");
        packagesPerMinute = tag.getInt("PPM");
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        CreateLang.builder().add(Component.translatable("tooltip.createevenmorerecipes.chain_booster.title",
            tier.displayName).withStyle(ChatFormatting.AQUA)).forGoggles(tooltip);
        CreateLang.builder().add(Component.translatable("tooltip.createevenmorerecipes.chain_booster.connections",
            activeConnections).withStyle(ChatFormatting.GRAY)).forGoggles(tooltip);
        if (packagesPerMinute > 0)
            CreateLang.builder().add(Component.translatable("tooltip.createevenmorerecipes.chain_conveyor.throughput",
                packagesPerMinute).withStyle(ChatFormatting.GREEN)).forGoggles(tooltip);
        if (!addressPrefix.isEmpty())
            CreateLang.builder().add(Component.translatable("tooltip.createevenmorerecipes.chain_booster.prefix",
                addressPrefix).withStyle(ChatFormatting.YELLOW)).forGoggles(tooltip);
        return true;
    }
}
