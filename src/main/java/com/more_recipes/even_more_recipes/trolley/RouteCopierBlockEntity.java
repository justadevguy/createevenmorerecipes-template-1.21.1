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

/** The Route Copier's master card: one Route Card with a route, which the block copies onto paper and blank cards. */
public class RouteCopierBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation {

    private ItemStack master = ItemStack.EMPTY;

    public RouteCopierBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {}

    public boolean hasMaster() {
        return !master.isEmpty();
    }

    /** A new Route Card with a copy of the master's route (restarted from the first stop), or empty when there is no master. */
    ItemStack copy() {
        RouteData data = Routes.of(master);
        if (data == null || data.isEmpty())
            return ItemStack.EMPTY;
        ItemStack card = new ItemStack(Trolleys.ROUTE_CARD.get());
        card.set(Trolleys.ROUTE.get(), data.restarted());
        return card;
    }

    /** Puts a card in as the master; returns the one that was there (empty if none). */
    ItemStack swapMaster(ItemStack next) {
        ItemStack previous = master;
        master = next;
        setChanged();
        if (level != null) {
            level.setBlock(worldPosition, getBlockState().setValue(RouteCopierBlock.FILLED, !next.isEmpty()), 3);
            sendData();
        }
        return previous;
    }

    @Override
    public void destroy() {
        super.destroy();
        if (level instanceof ServerLevel server && !master.isEmpty()) {
            Containers.dropItemStack(server, worldPosition.getX() + 0.5, worldPosition.getY() + 0.5,
                worldPosition.getZ() + 0.5, master);
            master = ItemStack.EMPTY;
        }
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        if (!master.isEmpty())
            tag.put("Master", master.save(registries));
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        master = tag.contains("Master") ? ItemStack.parseOptional(registries, tag.getCompound("Master")) : ItemStack.EMPTY;
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(getBlockState().getBlock().getName()));
        RouteData data = Routes.of(master);
        tooltip.add(Component.literal("    ").append(data == null || data.isEmpty()
            ? Component.translatable("createevenmorerecipes.trolley.copier.empty")
            : Component.translatable("createevenmorerecipes.trolley.copier.master", data.stops().size())));
        return true;
    }
}
