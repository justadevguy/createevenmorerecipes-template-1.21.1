package com.more_recipes.even_more_recipes.millworks.storage;

import org.jetbrains.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.Container;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;

/**
 * Container slots: 0-8 outgoing, 9 address paper, 10-27 incoming. Every 100 ticks one outgoing stack is mailed to the
 * postbox whose name is on the address paper (within range, same dimension); mail arrives after 20 + distance / 4 ticks.
 */
public class PostboxBlockEntity extends BlockEntity implements MenuProvider {

    public static final int ADDRESS = MillStorage.POSTBOX_OUT;
    public static final int IN_START = ADDRESS + 1;
    public static final int SLOTS = IN_START + MillStorage.POSTBOX_IN;
    /** Ticks between delivery checks. */
    private static final int DELIVER_INTERVAL = 20;

    private final SimpleContainer inv = new SimpleContainer(SLOTS) {
        @Override
        public boolean stillValid(Player player) {
            return Container.stillValidBlockEntity(PostboxBlockEntity.this, player);
        }

        @Override
        public void setChanged() {
            super.setChanged();
            PostboxBlockEntity.this.setChanged();
        }
    };
    private final IItemHandler handler = new Handler();
    @Nullable
    private String name;
    private boolean registered;
    private boolean nameTaken;

    public PostboxBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public SimpleContainer inventory() {
        return inv;
    }

    public IItemHandler handler() {
        return handler;
    }

    @Nullable
    public String name() {
        return name;
    }

    public boolean nameTaken() {
        return nameTaken;
    }

    @Override
    public void onLoad() {
        super.onLoad();
        if (level instanceof ServerLevel)
            refreshName();
    }

    /** Claims this postbox's name in the dimension's registry (a taken name leaves it unnamed). */
    void refreshName() {
        if (!(level instanceof ServerLevel server))
            return;
        if (name == null) {
            registered = false;
            nameTaken = false;
            return;
        }
        registered = PostboxData.get(server).claim(server, name, worldPosition);
        nameTaken = !registered;
    }

    void release() {
        if (name != null && registered && level instanceof ServerLevel server)
            PostboxData.get(server).release(name, worldPosition);
        registered = false;
    }

    void serverTick() {
        if (!(level instanceof ServerLevel server))
            return;
        long phase = server.getGameTime() + Math.floorMod(worldPosition.hashCode(), 100);
        if (phase % DELIVER_INTERVAL == 0 && registered && name != null)
            deliver(server);
        if (phase % MillStorage.POSTBOX_SEND_INTERVAL == 0)
            send(server);
    }

    private void send(ServerLevel server) {
        ItemStack address = inv.getItem(ADDRESS);
        if (address.isEmpty() || !address.is(Items.PAPER) || !address.has(DataComponents.CUSTOM_NAME))
            return;
        int slot = -1;
        for (int i = 0; i < MillStorage.POSTBOX_OUT; i++)
            if (!inv.getItem(i).isEmpty()) {
                slot = i;
                break;
            }
        if (slot < 0)
            return;
        String target = address.get(DataComponents.CUSTOM_NAME).getString().trim();
        PostboxData data = PostboxData.get(server);
        BlockPos to = data.find(target);
        if (to == null || to.equals(worldPosition))
            return;
        double distSqr = to.distSqr(worldPosition);
        double range = MillStorage.POSTBOX_RANGE;
        if (distSqr > range * range)
            return;
        ItemStack stack = inv.removeItemNoUpdate(slot);
        inv.setChanged();
        data.addMail(target, stack, server.getGameTime() + 20 + (long) (Math.sqrt(distSqr) / 4));
    }

    private void deliver(ServerLevel server) {
        PostboxData data = PostboxData.get(server);
        if (!data.hasMailFor(name))
            return;
        long now = server.getGameTime();
        for (PostboxData.Mail mail : data.takeDue(name, now)) {
            ItemStack rest = insertIncoming(mail.stack());
            if (!rest.isEmpty())
                data.addMail(name, rest, now + DELIVER_INTERVAL);
        }
    }

    /** Puts a stack into the incoming slots; returns what did not fit. */
    private ItemStack insertIncoming(ItemStack stack) {
        ItemStack rest = stack.copy();
        for (int i = IN_START; i < SLOTS && !rest.isEmpty(); i++) {
            ItemStack in = inv.getItem(i);
            if (in.isEmpty()) {
                inv.setItem(i, rest);
                return ItemStack.EMPTY;
            }
            if (ItemStack.isSameItemSameComponents(in, rest)) {
                int room = Math.min(in.getMaxStackSize(), inv.getMaxStackSize()) - in.getCount();
                int moved = Math.min(room, rest.getCount());
                if (moved > 0) {
                    in.grow(moved);
                    rest.shrink(moved);
                    inv.setChanged();
                }
            }
        }
        return rest;
    }

    @Override
    public Component getDisplayName() {
        if (name == null)
            return Component.translatable("block.createevenmorerecipes.postbox");
        return nameTaken ? Component.translatable("createevenmorerecipes.millworks.postbox.title_taken", name) : Component.literal(name);
    }

    @Override
    public AbstractContainerMenu createMenu(int id, Inventory playerInventory, Player player) {
        return new PostboxMenu(id, playerInventory, inv);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("Items", inv.createTag(registries));
        if (name != null)
            tag.putString("Name", name);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        inv.fromTag(tag.getList("Items", 10), registries);
        name = tag.contains("Name") ? tag.getString("Name") : null;
    }

    @Override
    protected void collectImplicitComponents(DataComponentMap.Builder builder) {
        super.collectImplicitComponents(builder);
        if (name != null)
            builder.set(DataComponents.CUSTOM_NAME, Component.literal(name));
    }

    @Override
    protected void applyImplicitComponents(BlockEntity.DataComponentInput input) {
        super.applyImplicitComponents(input);
        Component custom = input.get(DataComponents.CUSTOM_NAME);
        String applied = custom == null ? "" : custom.getString().trim();
        name = applied.isEmpty() ? null : applied;
    }

    @Override
    public void removeComponentsFromTag(CompoundTag tag) {
        tag.remove("Name");
        tag.remove("Items");
    }

    /** Item handler: insert goes to the outgoing slots, extract comes from the incoming ones. */
    private final class Handler implements IItemHandler {
        @Override
        public int getSlots() {
            return MillStorage.POSTBOX_OUT + MillStorage.POSTBOX_IN;
        }

        private int map(int slot) {
            return slot < MillStorage.POSTBOX_OUT ? slot : slot + 1;
        }

        @Override
        public ItemStack getStackInSlot(int slot) {
            return inv.getItem(map(slot));
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            if (slot >= MillStorage.POSTBOX_OUT || stack.isEmpty())
                return stack;
            ItemStack in = inv.getItem(slot);
            int limit = Math.min(stack.getMaxStackSize(), inv.getMaxStackSize());
            if (!in.isEmpty() && !ItemStack.isSameItemSameComponents(in, stack))
                return stack;
            int moved = Mth.clamp(limit - in.getCount(), 0, stack.getCount());
            if (moved <= 0)
                return stack;
            if (!simulate) {
                if (in.isEmpty())
                    inv.setItem(slot, stack.copyWithCount(moved));
                else {
                    in.grow(moved);
                    inv.setChanged();
                }
            }
            return moved == stack.getCount() ? ItemStack.EMPTY : stack.copyWithCount(stack.getCount() - moved);
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            if (slot < MillStorage.POSTBOX_OUT || amount <= 0)
                return ItemStack.EMPTY;
            ItemStack in = inv.getItem(map(slot));
            if (in.isEmpty())
                return ItemStack.EMPTY;
            int taken = Math.min(amount, in.getCount());
            ItemStack out = in.copyWithCount(taken);
            if (!simulate) {
                in.shrink(taken);
                inv.setChanged();
            }
            return out;
        }

        @Override
        public int getSlotLimit(int slot) {
            return inv.getMaxStackSize();
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return slot < MillStorage.POSTBOX_OUT;
        }
    }
}
