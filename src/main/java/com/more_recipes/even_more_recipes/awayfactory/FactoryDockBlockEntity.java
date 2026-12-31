package com.more_recipes.even_more_recipes.awayfactory;

import net.minecraft.server.level.ServerLevel;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import com.simibubi.create.content.fluids.tank.FluidTankBlockEntity;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;
import org.jetbrains.annotations.Nullable;

/**
 * The dock's link to its Ledger and how much of the Ledger's away time its storage was already paid for. Both belong to this very
 * block: a dock that was moved, copied or printed from a schematic starts unlinked.
 */
public class FactoryDockBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation {

    private @Nullable UUID ledgerId;
    private @Nullable BlockPos ledgerPos;
    private long paidUpTo;
    /** A freight link: an Output Dock sends its away pay here, an Input Dock with the same id receives it. */
    private @Nullable UUID channel;
    /** The storage's items at the last look while the Ledger measures; null = the next look only starts the count. */
    private @Nullable Map<Object, Long> last;

    public FactoryDockBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {}

    public FactoryDockBlock.Kind kind() {
        return getBlockState().getBlock() instanceof FactoryDockBlock dock ? dock.kind : FactoryDockBlock.Kind.INPUT;
    }

    public boolean isInput() {
        return kind().input;
    }

    public @Nullable UUID channel() {
        return channel;
    }

    void setChannel(@Nullable UUID id) {
        channel = id;
        notifyUpdate();
    }

    @Override
    public void tick() {
        super.tick();
        if (channel == null || !isInput() || !(level instanceof ServerLevel server) || server.getGameTime() % 20 != 0)
            return;
        IItemHandler storage = storage();
        if (storage != null)
            AwayClock.get(server.getServer()).deliver(channel, storage);
    }

    public @Nullable UUID ledgerId() {
        return ledgerId;
    }

    public @Nullable BlockPos ledgerPos() {
        return ledgerPos;
    }

    public long paidUpTo() {
        return paidUpTo;
    }

    void setPaidUpTo(long count) {
        paidUpTo = count;
        setChanged();
    }

    void link(FactoryLedgerBlockEntity ledger, long count) {
        ledgerId = ledger.id();
        ledgerPos = ledger.getBlockPos();
        paidUpTo = count;
        last = null;
        notifyUpdate();
    }

    /** Leaves the Ledger; the Ledger then needs to be measured again. */
    void unlink() {
        if (level != null && !level.isClientSide && ledgerPos != null && level.isLoaded(ledgerPos)
            && level.getBlockEntity(ledgerPos) instanceof FactoryLedgerBlockEntity ledger && ledger.id().equals(ledgerId))
            ledger.dockGone(worldPosition);
        clearLink();
    }

    void clearLink() {
        ledgerId = null;
        ledgerPos = null;
        channel = null;
        last = null;
        if (level != null && !isRemoved())
            notifyUpdate();
    }

    public BlockPos storagePos() {
        return worldPosition.relative(getBlockState().getValue(FactoryDockBlock.FACING));
    }

    public @Nullable IItemHandler storage() {
        return level == null || kind().fluid ? null
            : DockStorage.handler(level, storagePos(), getBlockState().getValue(FactoryDockBlock.FACING).getOpposite());
    }

    public @Nullable IFluidHandler tank() {
        return level == null || !kind().fluid ? null
            : DockStorage.tank(level, storagePos(), getBlockState().getValue(FactoryDockBlock.FACING).getOpposite());
    }

    boolean hasStorage() {
        return kind().fluid ? tank() != null : storage() != null;
    }

    void startCount() {
        last = null;
    }

    /** Compares the storage with the last look: an Input Dock tells what left it, an Output Dock what came in. */
    /** False if the storage is gone. */
    boolean sample(Measurement into) {
        if (!hasStorage())
            return false;
        Map<Object, Long> now = kind().fluid ? DockStorage.count(tank()) : DockStorage.count(storage());
        if (last != null) {
            Map<Object, Long> from = isInput() ? now : last;
            Map<Object, Long> to = isInput() ? last : now;
            to.forEach((item, count) -> {
                long moved = count - from.getOrDefault(item, 0L);
                if (moved <= 0)
                    return;
                if (isInput())
                    into.took(item, moved);
                else if (kind() != FactoryDockBlock.Kind.HARVEST)
                    into.made(worldPosition, item, moved);
                else if (item instanceof Item found && found.builtInRegistryHolder().is(DockStorage.RENEWABLES))
                    into.harvested(worldPosition, item, moved);
            });
        }
        last = now;
        return true;
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        if (ledgerId == null || ledgerPos == null)
            return;
        tag.putUUID("LedgerId", ledgerId);
        tag.putLong("LedgerPos", ledgerPos.asLong());
        tag.putLong("Paid", paidUpTo);
        tag.putLong("Own", worldPosition.asLong());
        if (channel != null)
            tag.putUUID("Channel", channel);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        boolean own = tag.hasUUID("LedgerId") && tag.getLong("Own") == worldPosition.asLong();
        ledgerId = own ? tag.getUUID("LedgerId") : null;
        ledgerPos = own ? BlockPos.of(tag.getLong("LedgerPos")) : null;
        paidUpTo = own ? tag.getLong("Paid") : 0;
        channel = own && tag.hasUUID("Channel") ? tag.getUUID("Channel") : null;
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(getBlockState().getBlock().getName().withStyle(ChatFormatting.WHITE)));
        tooltip.add(Component.literal("    ").append(ledgerPos == null
            ? AwayFactory.text("dock.unlinked").withStyle(ChatFormatting.GRAY)
            : AwayFactory.text("dock.linked", ledgerPos.toShortString()).withStyle(ChatFormatting.GREEN)));
        if (channel != null)
            tooltip.add(Component.literal("    ").append(AwayFactory.text(isInput() ? "dock.receives" : "dock.sends")
                .withStyle(ChatFormatting.AQUA)));
        if (kind().fluid ? !(level.getBlockEntity(storagePos()) instanceof FluidTankBlockEntity)
            : !level.getBlockState(storagePos()).is(DockStorage.DOCKABLE))
            tooltip.add(Component.literal("    ").append(AwayFactory.text("problem.no_storage").withStyle(ChatFormatting.RED)));
        return true;
    }
}
