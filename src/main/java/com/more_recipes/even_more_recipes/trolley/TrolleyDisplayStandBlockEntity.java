package com.more_recipes.even_more_recipes.trolley;

import java.util.List;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** The Trolley Display Stand's trolley (one stack of one, saved and synced so the client renderer can draw it). */
public class TrolleyDisplayStandBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation {

    private ItemStack trolley = ItemStack.EMPTY;

    public TrolleyDisplayStandBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {}

    public boolean hasTrolley() {
        return !trolley.isEmpty();
    }

    public ItemStack trolley() {
        return trolley;
    }

    /** Puts a trolley on show; returns the one that stood there (empty if none). */
    ItemStack swap(ItemStack next) {
        ItemStack previous = trolley;
        trolley = next;
        setChanged();
        if (level != null) {
            level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
            sendData();
        }
        return previous;
    }

    @Override
    public void destroy() {
        super.destroy();
        if (level instanceof ServerLevel server && !trolley.isEmpty()) {
            Containers.dropItemStack(server, worldPosition.getX() + 0.5, worldPosition.getY() + 0.5,
                worldPosition.getZ() + 0.5, trolley);
            trolley = ItemStack.EMPTY;
        }
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        if (!trolley.isEmpty())
            tag.put("Trolley", trolley.save(registries));
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        trolley = tag.contains("Trolley") ? ItemStack.parseOptional(registries, tag.getCompound("Trolley")) : ItemStack.EMPTY;
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(getBlockState().getBlock().getName()));
        tooltip.add(Component.literal("    ").append(trolley.isEmpty()
            ? Component.translatable("createevenmorerecipes.trolley.display_stand.empty")
            : trolley.getHoverName()));
        return true;
    }
}
