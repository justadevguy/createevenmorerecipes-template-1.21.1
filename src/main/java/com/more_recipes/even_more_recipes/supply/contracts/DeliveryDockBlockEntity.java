package com.more_recipes.even_more_recipes.supply.contracts;

import java.util.List;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

public class DeliveryDockBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation {
    protected final ContractBay bay;

    public DeliveryDockBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        this(type, pos, state, 1, false);
    }

    protected DeliveryDockBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, int slots,
                                      boolean terminal) {
        super(type, pos, state);
        bay = new ContractBay(this, slots, terminal);
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, Contracts.DOCK_BE.get(), (be, side) -> be.bay.items);
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, Contracts.DOCK_BE.get(), (be, side) -> be.bay.fluids);
    }

    public ContractBay bay() {
        return bay;
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {}

    public ContractRef ref() {
        return bay.ref();
    }

    public int signal() {
        return bay.signal();
    }

    public void insertClipboard(Player player, ItemStack stack) {
        bay.insertClipboard(player, stack);
    }

    public ItemStack takeClipboard() {
        return bay.takeClipboard();
    }

    public ItemStack takeVouchers(int max) {
        return bay.takeVouchers(max);
    }

    public List<Component> lines() {
        return bay.lines();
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
        bay.write(tag, registries);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        bay.read(tag, registries);
    }
}
