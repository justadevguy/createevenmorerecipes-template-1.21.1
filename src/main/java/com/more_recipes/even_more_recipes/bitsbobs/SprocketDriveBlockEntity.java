package com.more_recipes.even_more_recipes.bitsbobs;

import java.util.ArrayList;
import java.util.List;

import com.simibubi.create.content.kinetics.base.IRotate;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

/**
 * A Sprocket Chain Drive: a kinetic block that is also connected to up to {@link SprocketDrives.Tier#maxLinks} other
 * sprockets by chains. Create's propagator reaches them through {@link #addPropagationLocations}; a chain passes the
 * rotation on at ratio 1 (same speed, same direction, {@link #propagateRotationTo}). Both ends of a link hold it. Links
 * are only positions in the same level, so nothing here compares a block with a global position (Sable-safe).
 */
public class SprocketDriveBlockEntity extends KineticBlockEntity {

    private final SprocketDrives.Tier tier;
    private final List<BlockPos> links = new ArrayList<>();

    public SprocketDriveBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, SprocketDrives.Tier tier) {
        super(type, pos, state);
        this.tier = tier;
    }

    public SprocketDrives.Tier tier() {
        return tier;
    }

    /** The linked sprockets' positions, oldest first. */
    public List<BlockPos> links() {
        return List.copyOf(links);
    }

    public boolean hasLinkTo(BlockPos other) {
        return links.contains(other);
    }

    public boolean hasRoom() {
        return links.size() < tier.maxLinks();
    }

    // ---- Links --------------------------------------------------------------------------------------------------

    /** Server: holds a link to {@code other} and lets the rotation propagator see it (the caller adds the other end). */
    public void addLink(BlockPos other) {
        if (links.contains(other))
            return;
        detachKinetics();
        links.add(other.immutable());
        linksChanged();
        attachKinetics();
    }

    /** Server: drops the link to {@code other}; the networks on both sides split again. */
    public void removeLink(BlockPos other) {
        if (!links.contains(other))
            return;
        detachKinetics();
        links.remove(other);
        linksChanged();
        attachKinetics();
    }

    private void linksChanged() {
        invalidateRenderBoundingBox();
        setChanged();
        sendData();
    }

    /** Server: cuts the newest link at both ends and returns the chains it cost (the caller hands them out). */
    public int cutNewestLink() {
        if (links.isEmpty() || level == null)
            return 0;
        BlockPos other = links.get(links.size() - 1);
        int cost = SprocketDrives.chainCost(worldPosition.distManhattan(other));
        if (level.getBlockEntity(other) instanceof SprocketDriveBlockEntity partner)
            partner.removeLink(worldPosition);
        removeLink(other);
        return cost;
    }

    /** The block was broken or replaced (server): every link is cut and its chains drop here. */
    @Override
    public void destroy() {
        super.destroy();
        if (level == null || level.isClientSide)
            return;
        for (BlockPos other : List.copyOf(links)) {
            int cost = SprocketDrives.chainCost(worldPosition.distManhattan(other));
            if (level.getBlockEntity(other) instanceof SprocketDriveBlockEntity partner)
                partner.removeLink(worldPosition);
            Block.popResource(level, worldPosition, new ItemStack(Items.CHAIN, cost));
        }
        links.clear();
    }

    // ---- Create's propagator ------------------------------------------------------------------------------------

    @Override
    public List<BlockPos> addPropagationLocations(IRotate block, BlockState state, List<BlockPos> neighbours) {
        super.addPropagationLocations(block, state, neighbours);
        if (level != null)
            for (BlockPos other : links)
                if (level.isLoaded(other))
                    neighbours.add(other);
        return neighbours;
    }

    @Override
    public float propagateRotationTo(KineticBlockEntity target, BlockState stateFrom, BlockState stateTo, BlockPos diff,
                                     boolean connectedViaAxes, boolean connectedViaCogs) {
        return target instanceof SprocketDriveBlockEntity && links.contains(target.getBlockPos()) ? 1f : 0f;
    }

    @Override
    public boolean isCustomConnection(KineticBlockEntity other, BlockState state, BlockState otherState) {
        return other instanceof SprocketDriveBlockEntity && links.contains(other.getBlockPos());
    }

    // ---- Data, rendering, goggles -------------------------------------------------------------------------------

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        long[] packed = new long[links.size()];
        for (int i = 0; i < packed.length; i++)
            packed[i] = links.get(i).asLong();
        tag.putLongArray("Links", packed);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        links.clear();
        for (long packed : tag.getLongArray("Links"))
            links.add(BlockPos.of(packed));
        invalidateRenderBoundingBox();
    }

    /** The span of every link, so the chains stay drawn while only the far end is in view. */
    @Override
    protected AABB createRenderBoundingBox() {
        AABB box = new AABB(worldPosition);
        for (BlockPos other : links)
            box = box.minmax(new AABB(other));
        return box.inflate(1);
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.sprocket.goggles",
            links.size(), tier.maxLinks(), tier.range()).withStyle(ChatFormatting.GRAY)));
        return true;
    }
}
