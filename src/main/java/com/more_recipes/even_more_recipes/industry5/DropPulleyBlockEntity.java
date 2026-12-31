package com.more_recipes.even_more_recipes.industry5;

import java.util.List;

import com.simibubi.create.content.kinetics.base.HorizontalAxisKineticBlock;
import com.simibubi.create.content.kinetics.base.IRotate;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import javax.annotation.Nullable;

/**
 * Links itself to one other Drop Pulley straight below or above (within {@link #MAX_DROP} blocks, nothing solid between), and
 * gives Create's propagator that partner at ratio 1. Looks once a second along its own column only, so it is Sable-safe.
 */
public class DropPulleyBlockEntity extends KineticBlockEntity {

    public static final int MAX_DROP = 6;

    /** Partner's height minus ours, 0 when there is no belt. */
    private int drop;

    public DropPulleyBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        setLazyTickRate(20);
    }

    public int drop() {
        return drop;
    }

    private void setDrop(int value) {
        if (drop == value)
            return;
        detachKinetics();
        drop = value;
        invalidateRenderBoundingBox();
        setChanged();
        sendData();
        attachKinetics();
    }

    @Override
    public void lazyTick() {
        super.lazyTick();
        if (level == null || level.isClientSide)
            return;
        if (drop != 0) {
            DropPulleyBlockEntity partner = partnerAt(drop);
            if (partner == null || partner.drop != -drop || !clear(drop))
                setDrop(0);
            return;
        }
        // Down first: a pulley on the line shaft looks for the one beside the machine.
        for (int sign : new int[] {-1, 1})
            for (int distance = 1; distance <= MAX_DROP; distance++) {
                int offset = sign * distance;
                DropPulleyBlockEntity partner = partnerAt(offset);
                if (partner != null) {
                    if (distance >= 2 && partner.drop == 0) {
                        setDrop(offset);
                        partner.setDrop(-offset);
                        return;
                    }
                    break;
                }
                if (!level.getBlockState(worldPosition.above(offset)).canBeReplaced())
                    break;
            }
    }

    private @Nullable DropPulleyBlockEntity partnerAt(int offset) {
        if (level.getBlockEntity(worldPosition.above(offset)) instanceof DropPulleyBlockEntity other && !other.isRemoved()
            && other.getBlockState().getValue(HorizontalAxisKineticBlock.HORIZONTAL_AXIS)
                == getBlockState().getValue(HorizontalAxisKineticBlock.HORIZONTAL_AXIS))
            return other;
        return null;
    }

    private boolean clear(int offset) {
        for (int step = 1; step < Math.abs(offset); step++)
            if (!level.getBlockState(worldPosition.above(step * Integer.signum(offset))).canBeReplaced())
                return false;
        return true;
    }

    @Override
    public void destroy() {
        super.destroy();
        if (level == null || level.isClientSide || drop == 0)
            return;
        DropPulleyBlockEntity partner = partnerAt(drop);
        if (partner != null)
            partner.setDrop(0);
    }

    @Override
    public List<BlockPos> addPropagationLocations(IRotate block, BlockState state, List<BlockPos> neighbours) {
        super.addPropagationLocations(block, state, neighbours);
        if (drop != 0)
            neighbours.add(worldPosition.above(drop));
        return neighbours;
    }

    @Override
    public float propagateRotationTo(KineticBlockEntity target, BlockState stateFrom, BlockState stateTo, BlockPos diff,
                                     boolean connectedViaAxes, boolean connectedViaCogs) {
        return isBelted(target) ? 1f : 0f;
    }

    @Override
    public boolean isCustomConnection(KineticBlockEntity other, BlockState state, BlockState otherState) {
        return isBelted(other);
    }

    private boolean isBelted(KineticBlockEntity other) {
        return drop != 0 && other instanceof DropPulleyBlockEntity && other.getBlockPos().equals(worldPosition.above(drop));
    }

    @Override
    protected AABB createRenderBoundingBox() {
        return super.createRenderBoundingBox().expandTowards(0, drop, 0);
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        String key = drop == 0 ? "createevenmorerecipes.drop_pulley.no_belt"
            : drop < 0 ? "createevenmorerecipes.drop_pulley.below" : "createevenmorerecipes.drop_pulley.above";
        tooltip.add(Component.literal("    ").append(Component.translatable(key, Math.abs(drop)).withStyle(ChatFormatting.GRAY)));
        return true;
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putInt("Drop", drop);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        drop = tag.getInt("Drop");
        invalidateRenderBoundingBox();
    }
}
