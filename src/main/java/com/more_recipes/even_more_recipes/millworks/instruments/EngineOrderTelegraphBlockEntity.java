package com.more_recipes.even_more_recipes.millworks.instruments;

import java.util.List;

import javax.annotation.Nullable;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.content.redstone.link.LinkBehaviour;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.ValueBoxTransform;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The Engine Order Telegraph. Two Redstone Link frequency slots put it on the same network as a Redstone Link. The dial has
 * {@link #SIGNALS}.length positions; in send mode the position's signal goes out on the network, in receive mode the dial
 * follows the received strength (nearest position) and the block emits that strength as redstone.
 */
public class EngineOrderTelegraphBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation {

    /** Full astern, half astern, slow astern, stop, slow ahead, half ahead, full ahead. */
    public static final int[] SIGNALS = {1, 4, 6, 0, 9, 12, 15};
    public static final int STOP = 3;
    /** Lever angle per position, in degrees. */
    public static final float ANGLE_STEP = 20;

    private static final String[] NAMES = {"full_astern", "half_astern", "slow_astern", "stop", "slow_ahead", "half_ahead", "full_ahead"};

    /** A Redstone Link behaviour whose direction (send or receive) the block can switch. */
    private static final class DialLink extends LinkBehaviour {
        private final EngineOrderTelegraphBlockEntity dial;

        DialLink(EngineOrderTelegraphBlockEntity be) {
            super(be, ValueBoxTransform.Dual.makeSlots(first -> new FaceSlot(first, first ? 5 : 11, 5.5f, 4, .35f)));
            this.dial = be;
        }

        @Override
        public boolean isListening() {
            return !dial.send;
        }

        @Override
        public int getTransmittedStrength() {
            return dial.send ? SIGNALS[dial.position] : 0;
        }

        @Override
        public void setReceivedStrength(int networkPower) {
            dial.onReceived(networkPower);
        }
    }

    private boolean send = true;
    private int position = STOP;
    private int received;
    private DialLink link;
    /** Client: lever angle now and last tick, chasing the target. */
    public float angle, prevAngle;

    public EngineOrderTelegraphBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        link = new DialLink(this);
        behaviours.add(link);
    }

    public boolean isSending() {
        return send;
    }

    public int position() {
        return position;
    }

    /** The strength emitted as redstone (receive mode only). */
    public int redstoneOut() {
        return send ? 0 : received;
    }

    /** The dial position nearest to a signal strength. */
    public static int nearest(int strength) {
        int best = STOP;
        int bestDiff = Integer.MAX_VALUE;
        for (int i = 0; i < SIGNALS.length; i++) {
            int diff = Math.abs(SIGNALS[i] - strength);
            if (diff < bestDiff) {
                bestDiff = diff;
                best = i;
            }
        }
        return best;
    }

    private void onReceived(int strength) {
        if (send || (strength == received && position == nearest(strength)))
            return;
        received = strength;
        moveTo(nearest(strength));
        changed();
    }

    /** One step ahead (+1) or back (-1) in send mode. */
    public void step(int direction, @Nullable Player player) {
        if (!send) {
            if (player != null)
                player.displayClientMessage(Component.translatable("createevenmorerecipes.millworks.engine_order_telegraph.receiving"), true);
            return;
        }
        int target = Mth.clamp(position + direction, 0, SIGNALS.length - 1);
        if (target == position)
            return;
        moveTo(target);
        if (player != null)
            player.displayClientMessage(Component.translatable("createevenmorerecipes.millworks.engine_order_telegraph.position."
                + NAMES[position]), true);
        link.notifySignalChange();
        changed();
    }

    private void moveTo(int target) {
        position = target;
        if (level != null)
            level.playSound(null, worldPosition, SoundEvents.BELL_BLOCK, SoundSource.BLOCKS, .6f, .8f + target * .08f);
    }

    public void toggleMode(@Nullable Player player) {
        send = !send;
        received = 0;
        if (player != null)
            player.displayClientMessage(Component.translatable("createevenmorerecipes.millworks.engine_order_telegraph.mode."
                + (send ? "send" : "receive")), true);
        link.notifySignalChange();
        changed();
    }

    private void changed() {
        if (level == null)
            return;
        level.updateNeighborsAt(worldPosition, getBlockState().getBlock());
        setChanged();
        sendData();
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || !level.isClientSide)
            return;
        prevAngle = angle;
        float target = (position - STOP) * ANGLE_STEP;
        angle += (target - angle) * .35f;
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putBoolean("Send", send);
        tag.putInt("Position", position);
        tag.putInt("Received", received);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        send = !tag.contains("Send") || tag.getBoolean("Send");
        position = tag.contains("Position") ? Mth.clamp(tag.getInt("Position"), 0, SIGNALS.length - 1) : STOP;
        received = tag.getInt("Received");
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        String key = "createevenmorerecipes.millworks.engine_order_telegraph.";
        tooltip.add(Component.literal("    ").append(Component.translatable(key + "title")));
        tooltip.add(Component.literal("    ").append(Component.translatable(key + "mode",
            Component.translatable(key + "mode." + (send ? "send" : "receive")).withStyle(ChatFormatting.AQUA))
            .withStyle(ChatFormatting.GRAY)));
        tooltip.add(Component.literal("    ").append(Component.translatable(key + "dial",
            Component.translatable(key + "position." + NAMES[position]).withStyle(ChatFormatting.AQUA),
            Component.literal(String.valueOf(SIGNALS[position])).withStyle(ChatFormatting.AQUA))
            .withStyle(ChatFormatting.GRAY)));
        return true;
    }
}
