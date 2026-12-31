package com.more_recipes.even_more_recipes.logext;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.logext.link.LinkExt;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBehaviour;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBlockEntity;
import com.simibubi.create.content.logistics.packager.PackagerBlockEntity;
import com.simibubi.create.content.logistics.packagerLink.PackagerLinkBlockEntity;
import com.simibubi.create.content.logistics.vault.ItemVaultBlockEntity;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.items.IItemHandler;

/**
 * Extension Readout Gauge: a comparator signal (0 to 15) for what the host's extensions add up to, on any host. A vault: how
 * full it is, counting a Vault Stack's bigger slots. A Stock Link: how many item kinds it offers right now (through its Link
 * Filter, Gate, Reserve and Quota; 15 for 15 or more). A Factory Gauge: how many of its panels that have an item have it in
 * stock, as a share of 15. The reading is taken once a second and sent to the client only when it changes.
 */
public class ReadoutBlockEntity extends LogExtBlockEntity {

    public static final int CHECK_TICKS = 20;
    /** Which kind the last reading came from (for the text): 0 none, 1 vault, 2 link, 3 gauge. */
    private int source;
    private int signal;
    /** Vault: percent full; link: kinds offered; gauge: satisfied panels. */
    private int value;
    /** Gauge: panels with an item. */
    private int of;
    private int checkIn = 1;

    public ReadoutBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, LogExtKind.ANY);
    }

    @Override
    protected @Nullable BlockEntity resolve(@Nullable BlockEntity host) {
        return host instanceof ItemVaultBlockEntity vault ? vault.getControllerBE() : host;
    }

    @Override
    protected void attach(BlockEntity newTarget) {
        checkIn = 1;
    }

    @Override
    public int comparatorSignal() {
        return signal;
    }

    /** Fraction of the vault's slots in use, each slot against its real size (a Vault Stack's multiplier counts). */
    private static float fill(ItemVaultBlockEntity vault, IItemHandler inventory) {
        com.more_recipes.even_more_recipes.logext.vault.VaultExt ext = com.more_recipes.even_more_recipes.logext.vault.VaultExt.of(vault);
        int slots = inventory.getSlots();
        if (slots == 0)
            return 0;
        float fill = 0;
        for (int slot = 0; slot < slots; slot++) {
            ItemStack stack = inventory.getStackInSlot(slot);
            if (!stack.isEmpty())
                fill += Math.min(1f, (float) stack.getCount() / Math.max(1, ext.slotLimitFor(stack)));
        }
        return fill / slots;
    }

    private void read() {
        BlockEntity host = target();
        int newSource = 0, newSignal = 0, newValue = 0, newOf = 0;
        if (host instanceof ItemVaultBlockEntity vault) {
            IItemHandler inventory = level.getCapability(Capabilities.ItemHandler.BLOCK, vault.getBlockPos(), null);
            if (inventory != null) {
                float fill = fill(vault, inventory);
                newSource = 1;
                newSignal = Mth.lerpDiscrete(fill, 0, 15);
                newValue = Math.round(fill * 100);
            }
        } else if (host instanceof PackagerLinkBlockEntity link) {
            PackagerBlockEntity packager = link.getPackager();
            newSource = 2;
            if (packager != null) {
                newValue = LinkExt.of(link).filterSummary(packager.getAvailableItems()).getStacks().size();
                newSignal = Math.min(15, newValue);
            }
        } else if (host instanceof FactoryPanelBlockEntity gauge) {
            newSource = 3;
            int satisfied = 0, withItem = 0;
            for (FactoryPanelBehaviour panel : gauge.panels.values()) {
                if (!panel.isActive() || panel.getFilter().isEmpty())
                    continue;
                withItem++;
                if (panel.satisfied)
                    satisfied++;
            }
            newValue = satisfied;
            newOf = withItem;
            newSignal = withItem == 0 ? 0 : Math.round(15f * satisfied / withItem);
        }
        boolean changed = newSource != source || newSignal != signal || newValue != value || newOf != of;
        source = newSource;
        value = newValue;
        of = newOf;
        if (newSignal != signal) {
            signal = newSignal;
            level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
        }
        if (changed) {
            setChanged();
            sendData();
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide || --checkIn > 0)
            return;
        checkIn = CHECK_TICKS;
        read();
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putInt("Signal", signal);
        tag.putInt("Source", source);
        tag.putInt("Value", value);
        tag.putInt("Of", of);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        signal = tag.getInt("Signal");
        source = tag.getInt("Source");
        value = tag.getInt("Value");
        of = tag.getInt("Of");
    }

    private MutableComponent state() {
        return switch (source) {
            case 1 -> Component.translatable(KEY + "readout.vault", value, signal);
            case 2 -> Component.translatable(KEY + "readout.link", value, signal);
            case 3 -> Component.translatable(KEY + "readout.gauge", value, of, signal);
            default -> Component.translatable(KEY + "readout.none");
        };
    }

    @Override
    public List<MutableComponent> readout() {
        return List.of(state());
    }

    @Override
    protected void addDetails(List<Component> tooltip) {
        tooltip.add(line(state(), ChatFormatting.AQUA));
    }
}
