package com.more_recipes.even_more_recipes.supply.contracts;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/** Re-reads its owner's contracts from the ledger every second. */
public class ContractBoardBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation {

    private UUID owner;
    private String ownerName = "";
    private List<ContractRef> contracts = List.of();

    public ContractBoardBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        setLazyTickRate(20);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {}

    public void setOwner(Player player) {
        owner = player.getUUID();
        ownerName = player.getGameProfile().getName();
        refresh();
        notifyUpdate();
    }

    public List<ContractRef> contracts() {
        return contracts;
    }

    public int signal() {
        return Math.min(15, contracts.size());
    }

    @Override
    public void lazyTick() {
        super.lazyTick();
        if (level != null && !level.isClientSide)
            refresh();
    }

    protected void refresh() {
        if (owner == null)
            return;
        List<ContractRef> now = List.copyOf(ContractLedger.get(level.getServer()).account(owner).active.values());
        if (now.equals(contracts))
            return;
        contracts = now;
        notifyUpdate();
        level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
    }

    protected List<Component> lines() {
        List<Component> lines = new ArrayList<>();
        lines.add(Component.translatable("createevenmorerecipes.contract.board_of", ownerName)
            .withStyle(ChatFormatting.GOLD));
        if (contracts.isEmpty())
            lines.add(Component.translatable("createevenmorerecipes.contract.none"));
        for (ContractRef ref : contracts)
            lines.add(Component.literal(ref.percent() + "% ").append(ref.title()));
        return lines;
    }

    public void report(Player player) {
        lines().forEach(player::sendSystemMessage);
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        lines().forEach(line -> tooltip.add(Component.literal("    ").append(line)));
        return true;
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        if (owner != null)
            tag.putUUID("Owner", owner);
        tag.putString("OwnerName", ownerName);
        var ops = registries.createSerializationContext(NbtOps.INSTANCE);
        ListTag list = new ListTag();
        contracts.forEach(ref -> ContractRef.CODEC.encodeStart(ops, ref).result().ifPresent(list::add));
        tag.put("Contracts", list);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        owner = tag.hasUUID("Owner") ? tag.getUUID("Owner") : null;
        ownerName = tag.getString("OwnerName");
        var ops = registries.createSerializationContext(NbtOps.INSTANCE);
        List<ContractRef> loaded = new ArrayList<>();
        for (Tag entry : tag.getList("Contracts", Tag.TAG_COMPOUND))
            ContractRef.CODEC.parse(ops, entry).result().ifPresent(loaded::add);
        contracts = loaded;
    }
}
