package com.more_recipes.even_more_recipes.fluids.scale;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.utility.CreateLang;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** Every two seconds reads the linked machines: which run, which are starved, which are blocked. */
public class ControlRoomBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation {

    private static final int RANGE = 64;
    private static final int REFRESH = 40;
    private static final String KEY = "createevenmorerecipes.control_room.";

    private record Step(BlockPos pos, ResourceLocation block, LineStatus status) {}

    private final List<BlockPos> links = new ArrayList<>();
    private List<Step> steps = List.of();
    private int timer;

    public ControlRoomBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {}

    /** Takes over the given positions that are close enough; an empty list changes nothing. */
    public void link(List<BlockPos> positions) {
        if (positions.isEmpty())
            return;
        links.clear();
        for (BlockPos pos : positions)
            if (links.size() < ControlRoomLinks.MAX && pos.closerThan(worldPosition, RANGE))
                links.add(pos);
        setChanged();
        refresh();
    }

    public int problems() {
        return (int) steps.stream().filter(step -> step.status().problem()).count();
    }

    private void refresh() {
        if (level == null)
            return;
        List<Step> found = new ArrayList<>();
        for (BlockPos pos : links) {
            if (!level.isLoaded(pos))
                continue;
            BlockState state = level.getBlockState(pos);
            LineStatus status = LineStatus.of(level.getBlockEntity(pos));
            found.add(new Step(pos, BuiltInRegistries.BLOCK.getKey(state.getBlock()),
                status == null ? LineStatus.GONE : status));
        }
        if (found.equals(steps))
            return;
        steps = found;
        setChanged();
        sendData();
        level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide || ++timer < REFRESH)
            return;
        timer = 0;
        refresh();
    }

    public List<MutableComponent> statusLines() {
        if (steps.isEmpty())
            return List.of(Component.translatable(KEY + "nothing"));
        List<MutableComponent> lines = new ArrayList<>();
        for (Step step : steps) {
            Block block = BuiltInRegistries.BLOCK.get(step.block());
            lines.add(Component.translatable(KEY + "line", block.getName(), Component.translatable(
                KEY + "state." + step.status().name().toLowerCase(java.util.Locale.ROOT)).withStyle(step.status().colour)));
        }
        return lines;
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        CreateLang.builder().add(getBlockState().getBlock().getName()).forGoggles(tooltip);
        for (MutableComponent line : statusLines())
            CreateLang.builder().add(line).forGoggles(tooltip, 1);
        return true;
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putLongArray("Links", links.stream().mapToLong(BlockPos::asLong).toArray());
        ListTag list = new ListTag();
        for (Step step : steps) {
            CompoundTag entry = new CompoundTag();
            entry.putLong("Pos", step.pos().asLong());
            entry.putString("Block", step.block().toString());
            entry.putInt("Status", step.status().ordinal());
            list.add(entry);
        }
        tag.put("Steps", list);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        links.clear();
        for (long pos : tag.getLongArray("Links"))
            links.add(BlockPos.of(pos));
        List<Step> found = new ArrayList<>();
        for (Tag raw : tag.getList("Steps", Tag.TAG_COMPOUND)) {
            CompoundTag entry = (CompoundTag) raw;
            found.add(new Step(BlockPos.of(entry.getLong("Pos")), ResourceLocation.parse(entry.getString("Block")),
                LineStatus.values()[Math.floorMod(entry.getInt("Status"), LineStatus.values().length)]));
        }
        steps = found;
    }
}
