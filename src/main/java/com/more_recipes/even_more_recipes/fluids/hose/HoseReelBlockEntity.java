package com.more_recipes.even_more_recipes.fluids.hose;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidUtil;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

/**
 * A Hose Reel. Linked in pairs (each stores the other's position and the number of hoses the link cost). The reel set
 * to OUT pulls up to {@value #RATE} mB per tick from the fluid handler behind it and pushes it into the handler behind
 * its IN partner. The link is not part of any Create pipe network. It breaks when the partner block is gone (hoses
 * drop at the breaking reel); an unloaded partner only pauses the flow.
 */
public class HoseReelBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation {

    /** mB moved per tick by a linked pair (500 mB/s). */
    public static final int RATE = 25;
    /** Longest link, in blocks between the two reels' centres. */
    public static final int MAX_RANGE = 16;
    public static final int BLOCKS_PER_HOSE = 4;

    private @Nullable BlockPos partner;
    private boolean out;
    /** Client copy of the partner's direction, so exactly one of the two reels draws the hose. */
    private boolean partnerOut;
    private int hoses;
    private boolean moving;

    public HoseReelBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {}

    /** Hoses a link of this length costs: one per {@value #BLOCKS_PER_HOSE} blocks, rounded up (at least 1). */
    public static int hosesFor(double distance) {
        return Math.max(1, (int) Math.ceil(distance / BLOCKS_PER_HOSE));
    }

    public boolean isLinked() {
        return partner != null;
    }

    public @Nullable BlockPos partner() {
        return partner;
    }

    public boolean isOut() {
        return out;
    }

    public int hoses() {
        return hoses;
    }

    public boolean isMoving() {
        return moving;
    }

    /** Client: true if this reel is the one that draws the hose (the OUT one; the lower position if both agree). */
    public boolean drawsHose() {
        if (partner == null)
            return false;
        if (out != partnerOut)
            return out;
        return worldPosition.asLong() < partner.asLong();
    }

    /** Links two unlinked reels: {@code from} becomes OUT, {@code to} IN. */
    public static void link(HoseReelBlockEntity from, HoseReelBlockEntity to, int hoses) {
        from.partner = to.worldPosition;
        to.partner = from.worldPosition;
        from.hoses = hoses;
        to.hoses = hoses;
        from.out = true;
        to.out = false;
        from.partnerOut = false;
        to.partnerOut = true;
        from.changed();
        to.changed();
    }

    /** Breaks the link on both ends; the hoses drop at this reel when {@code dropHoses}. */
    public void unlink(boolean dropHoses) {
        if (partner == null || level == null)
            return;
        BlockPos other = partner;
        int count = hoses;
        partner = null;
        hoses = 0;
        moving = false;
        if (level.isLoaded(other) && level.getBlockEntity(other) instanceof HoseReelBlockEntity reel
            && worldPosition.equals(reel.partner)) {
            reel.partner = null;
            reel.hoses = 0;
            reel.moving = false;
            reel.changed();
        }
        if (dropHoses && count > 0 && !level.isClientSide) {
            while (count > 0) {
                int stack = Math.min(count, 64);
                Containers.dropItemStack(level, worldPosition.getX() + 0.5, worldPosition.getY() + 0.5,
                    worldPosition.getZ() + 0.5, new ItemStack(Hoses.HOSE.get(), stack));
                count -= stack;
            }
        }
        changed();
    }

    /** Wrench: flips this reel between OUT and IN (its partner keeps its own direction). */
    public void toggleDirection() {
        out = !out;
        changed();
        if (partner != null && level != null && level.getBlockEntity(partner) instanceof HoseReelBlockEntity reel
            && worldPosition.equals(reel.partner)) {
            reel.partnerOut = out;
            reel.changed();
        }
    }

    private void changed() {
        setChanged();
        if (level != null && !level.isClientSide)
            sendData();
    }

    public Direction facing() {
        return getBlockState().getValue(HoseReelBlock.FACING);
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide || partner == null)
            return;
        if (level.getGameTime() % 20 == 0 && level.isLoaded(partner)) {
            // The partner reel is gone (replaced, or no longer linked back to us): the link breaks.
            if (!(level.getBlockEntity(partner) instanceof HoseReelBlockEntity reel)) {
                unlink(true);
                return;
            }
            if (!worldPosition.equals(reel.partner)) {
                partner = null;
                hoses = 0;
                changed();
                return;
            }
        }
        boolean nowMoving = out && transfer();
        if (nowMoving != moving) {
            moving = nowMoving;
            changed();
        }
    }

    /** Moves up to {@value #RATE} mB from the handler behind this reel into the one behind the partner; true if any moved. */
    private boolean transfer() {
        if (!level.isLoaded(partner) || !(level.getBlockEntity(partner) instanceof HoseReelBlockEntity reel) || reel.out)
            return false;
        IFluidHandler source = handlerBehind(this);
        IFluidHandler target = handlerBehind(reel);
        if (source == null || target == null)
            return false;
        return !FluidUtil.tryFluidTransfer(target, source, RATE, true).isEmpty();
    }

    private static @Nullable IFluidHandler handlerBehind(HoseReelBlockEntity reel) {
        Direction face = reel.facing();
        return reel.level.getCapability(Capabilities.FluidHandler.BLOCK, reel.worldPosition.relative(face),
            face.getOpposite());
    }

    @Override
    public void destroy() {
        super.destroy();
        unlink(true);
    }

    @Override
    public AABB getRenderBoundingBox() {
        return partner == null ? super.getRenderBoundingBox()
            : AABB.encapsulatingFullBlocks(worldPosition, partner).inflate(1);
    }

    @Override
    public void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        compound.putBoolean("Out", out);
        compound.putBoolean("PartnerOut", partnerOut);
        compound.putInt("Hoses", hoses);
        compound.putBoolean("Moving", moving);
        if (partner != null)
            compound.put("Partner", NbtUtils.writeBlockPos(partner));
        super.write(compound, registries, clientPacket);
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        out = compound.getBoolean("Out");
        partnerOut = compound.getBoolean("PartnerOut");
        hoses = compound.getInt("Hoses");
        moving = compound.getBoolean("Moving");
        partner = compound.contains("Partner") ? NbtUtils.readBlockPos(compound, "Partner").orElse(null) : null;
        super.read(compound, registries, clientPacket);
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(getBlockState().getBlock().getName()));
        Component status = partner == null ? Component.translatable("createevenmorerecipes.hose_reel.status.unlinked")
            : Component.translatable(out ? "createevenmorerecipes.hose_reel.status.out" : "createevenmorerecipes.hose_reel.status.in");
        tooltip.add(Component.literal("    ").append(status).withStyle(partner == null ? ChatFormatting.GRAY : ChatFormatting.GOLD));
        if (partner != null) {
            tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.hose_reel.status.hoses",
                hoses, (int) Math.round(Math.sqrt(worldPosition.distSqr(partner))))).withStyle(ChatFormatting.GRAY));
            if (out)
                tooltip.add(Component.literal("    ").append(Component.translatable(
                    moving ? "createevenmorerecipes.hose_reel.status.flowing" : "createevenmorerecipes.hose_reel.status.idle"))
                    .withStyle(moving ? ChatFormatting.GREEN : ChatFormatting.DARK_GRAY));
        }
        return true;
    }
}
