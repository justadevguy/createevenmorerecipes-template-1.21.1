package com.more_recipes.even_more_recipes.travel.zip;

import java.util.ArrayList;
import java.util.List;

import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** The cables of one anchor. Both ends hold the link, as an offset so that a moved build keeps its shape. */
public class CableAnchorBlockEntity extends SmartBlockEntity {

    public static final int MAX_LINKS = 4;

    public record Link(BlockPos offset, boolean steel, int cost) {}

    private final List<Link> links = new ArrayList<>();

    public CableAnchorBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {}

    public int maxLinks() {
        return getBlockState().getBlock() instanceof CableJunctionBlock ? CableJunctionBlock.MAX_LINKS : MAX_LINKS;
    }

    public List<Link> links() {
        return links;
    }

    public Link linkTo(BlockPos other) {
        BlockPos offset = other.subtract(worldPosition);
        for (Link link : links)
            if (link.offset().equals(offset))
                return link;
        return null;
    }

    public void add(BlockPos other, boolean steel, int cost) {
        links.add(new Link(other.subtract(worldPosition), steel, cost));
        notifyUpdate();
    }

    private void remove(BlockPos other) {
        if (links.remove(linkTo(other)))
            notifyUpdate();
    }

    /** Takes down every cable, dropping the items at this anchor; returns how many dropped. */
    public int cutAll() {
        int rope = 0, steel = 0;
        for (Link link : List.copyOf(links)) {
            if (link.steel())
                steel += link.cost();
            else
                rope += link.cost();
            if (level.getBlockEntity(worldPosition.offset(link.offset())) instanceof CableAnchorBlockEntity other)
                other.remove(worldPosition);
        }
        links.clear();
        notifyUpdate();
        if (rope > 0)
            Block.popResource(level, worldPosition, new ItemStack(Ziplines.ROPE_CABLE.get(), rope));
        if (steel > 0)
            Block.popResource(level, worldPosition, new ItemStack(Ziplines.STEEL_CABLE.get(), steel));
        return rope + steel;
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        ListTag list = new ListTag();
        for (Link link : links) {
            CompoundTag entry = new CompoundTag();
            entry.putLong("Offset", link.offset().asLong());
            entry.putBoolean("Steel", link.steel());
            entry.putInt("Cost", link.cost());
            list.add(entry);
        }
        tag.put("Links", list);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        links.clear();
        for (Tag raw : tag.getList("Links", Tag.TAG_COMPOUND)) {
            CompoundTag entry = (CompoundTag) raw;
            links.add(new Link(BlockPos.of(entry.getLong("Offset")), entry.getBoolean("Steel"), entry.getInt("Cost")));
        }
    }
}
