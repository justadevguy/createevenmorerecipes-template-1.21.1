package com.more_recipes.even_more_recipes.pyro.fireworks;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;

/**
 * The shells of a Mortar Tube (1 slot) or Rack (4 slots) and what is queued to fire. A signal change to a non-zero strength fires
 * (a Tube any strength; a Rack slot {@code strength} for 1-4, every loaded slot for 15); an ignition tool fires every loaded slot after a
 * {@value #FUSE}-tick fuse. Queued slots go off {@value #GAP} ticks apart. Only ticks while something is queued. A shell whose way up is
 * blocked stays in the tube.
 */
public class MortarBlockEntity extends BlockEntity implements IHaveGoggleInformation {

    public static final int FUSE = 20;
    public static final int GAP = 6;
    public static final int SIGNAL_DELAY = 2;
    /** Signal strength that fires every loaded slot of a Rack. */
    public static final int ALL = 15;

    private final NonNullList<ItemStack> shells;
    private int queue;
    private int delay;
    private int lastSignal;

    public MortarBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        shells = NonNullList.withSize(state.getBlock() instanceof MortarBlock block ? block.kind().slots() : 1, ItemStack.EMPTY);
    }

    public int slots() {
        return shells.size();
    }

    public ItemStack shell(int slot) {
        return shells.get(slot);
    }

    public int loadedCount() {
        int n = 0;
        for (ItemStack stack : shells)
            if (!stack.isEmpty())
                n++;
        return n;
    }

    public boolean isQueued() {
        return queue != 0;
    }

    /** Loads one shell into the first empty slot; true when it fitted. */
    public boolean load(ItemStack stack) {
        for (int i = 0; i < shells.size(); i++)
            if (shells.get(i).isEmpty()) {
                shells.set(i, stack.copyWithCount(1));
                changed();
                return true;
            }
        return false;
    }

    /** Takes the last loaded shell out (empty when none). */
    public ItemStack unload() {
        for (int i = shells.size() - 1; i >= 0; i--)
            if (!shells.get(i).isEmpty()) {
                ItemStack taken = shells.get(i);
                shells.set(i, ItemStack.EMPTY);
                queue &= ~(1 << i);
                changed();
                return taken;
            }
        return ItemStack.EMPTY;
    }

    public List<ItemStack> drops() {
        return shells.stream().filter(s -> !s.isEmpty()).toList();
    }

    /** Queues every loaded slot (the fuse of an ignition tool). */
    public void queueAll(int wait) {
        for (int i = 0; i < shells.size(); i++)
            if (!shells.get(i).isEmpty())
                queue |= 1 << i;
        if (queue != 0 && delay <= 0)
            delay = wait;
        setChanged();
    }

    /** A new redstone strength next to the block (server side). */
    public void onSignal(int strength) {
        if (strength == lastSignal)
            return;
        lastSignal = strength;
        if (strength <= 0 || level == null)
            return;
        if (shells.size() == 1 || strength == ALL)
            queueAll(SIGNAL_DELAY);
        else if (strength <= shells.size() && !shells.get(strength - 1).isEmpty()) {
            queue |= 1 << (strength - 1);
            if (delay <= 0)
                delay = SIGNAL_DELAY;
            setChanged();
        }
    }

    public void serverTick() {
        if (queue == 0 || level == null)
            return;
        if (--delay > 0)
            return;
        int slot = Integer.numberOfTrailingZeros(queue);
        queue &= ~(1 << slot);
        fire(slot);
        delay = GAP;
    }

    private void fire(int slot) {
        ItemStack shell = shells.get(slot);
        if (shell.isEmpty() || !(level instanceof ServerLevel server))
            return;
        BlockState above = server.getBlockState(worldPosition.above());
        if (!above.getCollisionShape(server, worldPosition.above(), CollisionContext.empty()).isEmpty()) {
            server.playSound(null, worldPosition, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.7f, 1f);
            return; // blocked: the shell stays loaded
        }
        shells.set(slot, ItemStack.EMPTY);
        double x = worldPosition.getX() + (shells.size() == 1 ? 0.5 : slot % 2 == 0 ? 0.25 : 0.75);
        double z = worldPosition.getZ() + (shells.size() == 1 ? 0.5 : slot < 2 ? 0.25 : 0.75);
        MortarShots.launch(server, x, worldPosition.getY() + 1.0, z, shell);
        changed();
    }

    private void changed() {
        setChanged();
        if (level == null)
            return;
        BlockState state = getBlockState();
        BlockState next = state;
        for (int i = 0; i < MortarBlock.LOADED.length; i++)
            next = next.setValue(MortarBlock.LOADED[i], i < shells.size() && !shells.get(i).isEmpty());
        if (next != state)
            level.setBlock(worldPosition, next, 3);
        else
            level.sendBlockUpdated(worldPosition, state, state, 3);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        ContainerHelper.saveAllItems(tag, shells, registries);
        tag.putInt("Queue", queue);
        tag.putInt("Delay", delay);
        tag.putInt("LastSignal", lastSignal);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        ContainerHelper.loadAllItems(tag, shells, registries);
        queue = tag.getInt("Queue");
        delay = tag.getInt("Delay");
        lastSignal = tag.getInt("LastSignal");
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveWithoutMetadata(registries);
    }

    @Nullable
    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.goggles.pyro.mortar")).withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.literal("     ").append(Component.translatable("createevenmorerecipes.goggles.pyro.mortar_loaded", loadedCount(), shells.size()))
            .withStyle(ChatFormatting.GOLD));
        for (ItemStack shell : shells)
            if (!shell.isEmpty())
                tooltip.add(Component.literal("      ").append(shell.getHoverName()).withStyle(ChatFormatting.DARK_GRAY));
        return true;
    }
}
