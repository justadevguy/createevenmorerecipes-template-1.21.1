package com.more_recipes.even_more_recipes.multiblocks;

import java.util.ArrayList;
import java.util.List;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Factory Floor Board: the state of the structures the Link Tool listed on it, re-read once a second from the listed
 * positions only. The comparator counts the structures with a problem.
 */
public class FloorBoardBlockEntity extends BlockEntity implements IHaveGoggleInformation {

    public static final int MAX_STRUCTURES = 8;
    /** Blocks between the board and a controller it lists. */
    public static final int RANGE = 64;
    public static final int INTERVAL = 20;

    private final List<BlockPos> listed = new ArrayList<>();
    private List<Component> lines = new ArrayList<>();
    private int problems;

    public FloorBoardBlockEntity(BlockPos pos, BlockState state) {
        super(FloorBoard.BLOCK_ENTITY.get(), pos, state);
    }

    public List<Component> lines() {
        return lines;
    }

    public int problems() {
        return problems;
    }

    /** Adds the controller; false when the board is full (listing it twice just succeeds). */
    public boolean add(BlockPos controller) {
        if (listed.contains(controller))
            return true;
        if (listed.size() >= MAX_STRUCTURES)
            return false;
        listed.add(controller.immutable());
        refresh();
        setChanged();
        return true;
    }

    public void clear() {
        listed.clear();
        refresh();
        setChanged();
    }

    public static void tick(Level level, BlockPos pos, BlockState state, FloorBoardBlockEntity board) {
        if (level.getGameTime() % INTERVAL == Math.floorMod(pos.hashCode(), INTERVAL))
            board.refresh();
    }

    private void refresh() {
        if (level == null || level.isClientSide)
            return;
        List<Component> next = new ArrayList<>();
        int bad = 0;
        for (var each = listed.iterator(); each.hasNext();) {
            BlockPos at = each.next();
            if (!level.isLoaded(at)) {
                next.add(Component.translatable("createevenmorerecipes.gm.board.unloaded",
                    at.getX(), at.getY(), at.getZ()).withStyle(ChatFormatting.DARK_GRAY));
                continue;
            }
            if (!(level.getBlockEntity(at) instanceof MultiblockControllerBlockEntity controller)) {
                each.remove();
                setChanged();
                continue;
            }
            MultiblockControllerBlockEntity.State now = controller.state();
            Component supply = controller.supplyProblem();
            boolean trouble = supply != null || now != MultiblockControllerBlockEntity.State.RUNNING
                && now != MultiblockControllerBlockEntity.State.IDLE && now != MultiblockControllerBlockEntity.State.PAUSED;
            MutableComponent line = Component.literal(controller.def().displayName + ": " + now.name()
                + (now == MultiblockControllerBlockEntity.State.RUNNING ? " " + controller.progressPercent() + "%" : ""));
            if (supply != null)
                line.append(" - ").append(supply);
            next.add(line.withStyle(trouble ? ChatFormatting.RED : ChatFormatting.GRAY));
            if (trouble)
                bad++;
        }
        if (bad != problems) {
            problems = bad;
            level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
        }
        if (!next.equals(lines)) {
            lines = next;
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 2);
        }
    }

    public void report(Player player) {
        refresh();
        if (lines.isEmpty())
            player.sendSystemMessage(Component.translatable("createevenmorerecipes.gm.board.empty")
                .withStyle(ChatFormatting.GRAY));
        lines.forEach(player::sendSystemMessage);
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(getBlockState().getBlock().getName()));
        if (lines.isEmpty())
            tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.gm.board.empty")
                .withStyle(ChatFormatting.GRAY)));
        for (Component line : lines)
            tooltip.add(Component.literal("    ").append(line));
        return true;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        ListTag positions = new ListTag();
        for (BlockPos p : listed)
            positions.add(NbtUtils.writeBlockPos(p));
        tag.put("Listed", positions);
        ListTag text = new ListTag();
        for (Component line : lines)
            text.add(net.minecraft.nbt.StringTag.valueOf(Component.Serializer.toJson(line, registries)));
        tag.put("Lines", text);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        listed.clear();
        for (Tag t : tag.getList("Listed", Tag.TAG_INT_ARRAY)) {
            int[] at = ((net.minecraft.nbt.IntArrayTag) t).getAsIntArray();
            listed.add(new BlockPos(at[0], at[1], at[2]));
        }
        List<Component> text = new ArrayList<>();
        for (Tag t : tag.getList("Lines", Tag.TAG_STRING)) {
            Component line = Component.Serializer.fromJson(t.getAsString(), registries);
            if (line != null)
                text.add(line);
        }
        lines = text;
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveCustomOnly(registries);
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
