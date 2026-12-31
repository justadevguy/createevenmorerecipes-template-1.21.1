package com.more_recipes.even_more_recipes.casing_expansion.gauge;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.compat.sable.SableCompat;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBehaviour;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBlockEntity;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.utility.CreateLang;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Predictive Factory Gauge monitor: refreshes cached nearby gauge positions slowly, computes the top 3 starved
 * items for Display Links and Goggles, and emits a comparator urgency level (0 = all healthy, 15 = severe starvation).
 */
public class TitaniumGaugeControllerBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation {

    public static final int MAX_GAUGES = 32;
    public static final int SCAN_RADIUS = 16;

    private final List<BlockPos> cachedGauges = new ArrayList<>();
    private final List<String> topBottlenecks = new ArrayList<>();
    private int urgency;
    private int rescanCooldown;

    public TitaniumGaugeControllerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        setLazyTickRate(20);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {}

    public int urgencySignal() {
        return urgency;
    }

    public List<String> topBottlenecks() {
        return topBottlenecks;
    }

    public void rescanNearby() {
        if (level == null || level.isClientSide)
            return;
        cachedGauges.clear();
        for (int dx = -SCAN_RADIUS; dx <= SCAN_RADIUS && cachedGauges.size() < MAX_GAUGES; dx++) {
            for (int dy = -8; dy <= 8 && cachedGauges.size() < MAX_GAUGES; dy++) {
                for (int dz = -SCAN_RADIUS; dz <= SCAN_RADIUS && cachedGauges.size() < MAX_GAUGES; dz++) {
                    BlockPos p = worldPosition.offset(dx, dy, dz);
                    if (!level.isLoaded(p))
                        continue;
                    if (level.getBlockEntity(p) instanceof FactoryPanelBlockEntity
                        && SableCompat.distanceSqr(level, worldPosition, p) <= SCAN_RADIUS * SCAN_RADIUS) {
                        cachedGauges.add(p.immutable());
                    }
                }
            }
        }
    }

    @Override
    public void lazyTick() {
        super.lazyTick();
        if (level == null || level.isClientSide)
            return;
        if (rescanCooldown-- <= 0 || cachedGauges.isEmpty()) {
            rescanCooldown = 10;
            rescanNearby();
        }
        List<String> starved = new ArrayList<>();
        int total = 0;
        int unsatisfied = 0;
        for (BlockPos p : cachedGauges) {
            if (!level.isLoaded(p) || !(level.getBlockEntity(p) instanceof FactoryPanelBlockEntity be))
                continue;
            for (FactoryPanelBehaviour panel : be.panels.values()) {
                if (panel == null || !panel.isActive())
                    continue;
                total++;
                if (!panel.satisfied) {
                    unsatisfied++;
                    if (starved.size() < 3) {
                        ItemStack filter = panel.getFilter();
                        if (!filter.isEmpty())
                            starved.add(filter.getHoverName().getString());
                    }
                }
            }
        }
        int newUrgency = total == 0 ? 0 : Math.min(15, Math.round(15f * unsatisfied / total));
        if (newUrgency != urgency || !starved.equals(topBottlenecks)) {
            urgency = newUrgency;
            topBottlenecks.clear();
            topBottlenecks.addAll(starved);
            level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
            sendData();
        }
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putInt("Urgency", urgency);
        ListTag list = new ListTag();
        for (String name : topBottlenecks)
            list.add(StringTag.valueOf(name));
        tag.put("Bottlenecks", list);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        urgency = tag.getInt("Urgency");
        topBottlenecks.clear();
        ListTag list = tag.getList("Bottlenecks", Tag.TAG_STRING);
        for (int i = 0; i < list.size(); i++)
            topBottlenecks.add(list.getString(i));
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        CreateLang.builder().add(Component.translatable("tooltip.createevenmorerecipes.titanium_gauge_controller.title")
            .withStyle(ChatFormatting.AQUA)).forGoggles(tooltip);
        if (topBottlenecks.isEmpty()) {
            CreateLang.builder().add(Component.translatable("tooltip.createevenmorerecipes.titanium_gauge_controller.healthy")
                .withStyle(ChatFormatting.GREEN)).forGoggles(tooltip);
        } else {
            CreateLang.builder().add(Component.translatable("tooltip.createevenmorerecipes.titanium_gauge_controller.bottlenecks")
                .withStyle(ChatFormatting.GOLD)).forGoggles(tooltip);
            for (String item : topBottlenecks)
                CreateLang.builder().add(Component.literal(" - " + item).withStyle(ChatFormatting.GRAY)).forGoggles(tooltip);
        }
        return true;
    }
}
