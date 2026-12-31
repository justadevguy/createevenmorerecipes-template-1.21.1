package com.more_recipes.even_more_recipes.trolley;

import java.util.ArrayList;
import java.util.List;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** Every {@value #CYCLE} ticks reads the open orders of the line's ordering parts. */
public class FreightBoardBlockEntity extends RailPartBlockEntity implements IHaveGoggleInformation {

    public static final int CYCLE = 20;
    /** Most lines kept for the goggles and Display Links. */
    public static final int LINES = 8;

    private final List<Component> lines = new ArrayList<>();
    private int open;

    public FreightBoardBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public int open() {
        return open;
    }

    public List<Component> lines() {
        return lines;
    }

    @Override
    protected void serverTick() {
        super.serverTick();
        if ((level.getGameTime() + worldPosition.asLong()) % CYCLE != 0)
            return;
        List<Component> next = new ArrayList<>();
        int count = 0;
        for (long key : network().partPositions()) {
            BlockPos pos = BlockPos.of(key);
            if (!level.isLoaded(pos))
                continue;
            BlockEntity part = level.getBlockEntity(pos);
            if (part instanceof OrderSource source)
                for (OrderSource.OpenLine line : source.openLines()) {
                    count++;
                    if (next.size() < LINES)
                        next.add(line.describe());
                }
        }
        if (count == open && next.equals(lines))
            return;
        open = count;
        lines.clear();
        lines.addAll(next);
        setChanged();
        sendData();
        level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
    }

    /** The Display Link lines: the header, then the orders. */
    List<MutableComponent> displayLines(int maxRows) {
        List<MutableComponent> shown = new ArrayList<>();
        shown.add(Component.translatable("createevenmorerecipes.trolley.board.open", open));
        for (Component line : lines) {
            if (shown.size() >= maxRows)
                break;
            shown.add(line.copy());
        }
        return shown;
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putInt("Open", open);
        if (!clientPacket)
            return;
        ListTag list = new ListTag();
        for (Component line : lines)
            list.add(StringTag.valueOf(Component.Serializer.toJson(line, registries)));
        tag.put("Lines", list);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        open = tag.getInt("Open");
        if (!clientPacket)
            return;
        lines.clear();
        ListTag list = tag.getList("Lines", Tag.TAG_STRING);
        for (int i = 0; i < list.size(); i++) {
            Component line = Component.Serializer.fromJson(list.getString(i), registries);
            if (line != null)
                lines.add(line);
        }
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(getBlockState().getBlock().getName()));
        tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.trolley.board.open", open))
            .withStyle(ChatFormatting.AQUA));
        for (Component line : lines)
            tooltip.add(Component.literal("    ").append(line).withStyle(ChatFormatting.GRAY));
        return true;
    }
}
