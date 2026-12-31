package com.more_recipes.even_more_recipes.supply.contracts;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import com.more_recipes.even_more_recipes.supply.tracking.Tracking;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.content.logistics.box.PackageItem;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.ItemStackHandler;

public class PlayerOrderBoardBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation {
    public static final int LINES = 6;
    public static final int PAYMENT_STACKS = 9;
    public static final int MAX_WANTED = 999;

    private static final class Want {
        final ItemStack stack;
        int need;
        int have;

        Want(ItemStack stack, int need, int have) {
            this.stack = stack;
            this.need = need;
            this.have = have;
        }
    }

    private UUID owner;
    private String ownerName = "";
    private UUID courier;
    private String courierName = "";
    private boolean done;
    private final List<Want> wants = new ArrayList<>();
    private final List<ItemStack> payment = new ArrayList<>();
    private final List<ItemStack> goods = new ArrayList<>();
    private final IItemHandler handler = new Handler();

    public PlayerOrderBoardBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    IItemHandler handler() {
        return handler;
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {}

    public void setOwner(Player player) {
        owner = player.getUUID();
        ownerName = player.getGameProfile().getName();
        notifyUpdate();
    }

    public boolean mayBreak(Player player) {
        return owner == null || player.getUUID().equals(owner) || player.isCreative();
    }

    public int signal() {
        if (done)
            return 15;
        int need = wants.stream().mapToInt(w -> w.need).sum();
        return need == 0 ? 0 : wants.stream().mapToInt(w -> w.have).sum() * 14 / need;
    }

    private static void say(Player player, String key, Object... args) {
        player.displayClientMessage(Component.translatable("createevenmorerecipes.player_order." + key, args), true);
    }

    public void useItem(Player player, ItemStack stack, boolean tray) {
        if (player.getUUID().equals(courier)) {
            int taken = deliver(stack, false);
            if (taken == 0)
                say(player, "not_wanted");
            stack.shrink(taken);
        } else if (!player.getUUID().equals(owner))
            say(player, "not_yours");
        else if (courier != null || done)
            say(player, "locked", courierName);
        else if (tray) {
            if (add(payment, stack, PAYMENT_STACKS)) {
                stack.setCount(0);
                say(player, "paid");
                changed();
            } else
                say(player, "full");
        } else
            ask(player, stack);
    }

    private void ask(Player player, ItemStack stack) {
        Want want = wants.stream().filter(w -> ItemStack.isSameItemSameComponents(w.stack, stack)).findFirst().orElse(null);
        if (want == null) {
            if (wants.size() >= LINES) {
                say(player, "full");
                return;
            }
            want = new Want(stack.copyWithCount(1), 0, 0);
            wants.add(want);
        }
        want.need = Math.min(MAX_WANTED, want.need + stack.getCount());
        say(player, "asked", want.need, want.stack.getHoverName());
        changed();
    }

    public void useEmpty(Player player) {
        boolean mine = player.getUUID().equals(owner);
        if (done) {
            collect(player);
            return;
        }
        if (!player.isShiftKeyDown()) {
            lines().forEach(player::sendSystemMessage);
            return;
        }
        if (mine) {
            if (courier != null && wants.stream().anyMatch(w -> w.have > 0))
                say(player, "locked", courierName);
            else {
                payment.forEach(s -> ItemHandlerHelper.giveItemToPlayer(player, s.copy()));
                clear();
                say(player, "cancelled");
            }
        } else if (player.getUUID().equals(courier)) {
            courier = null;
            courierName = "";
            say(player, "quit");
            changed();
        } else if (courier != null)
            say(player, "taken", courierName);
        else if (wants.isEmpty() || payment.isEmpty())
            say(player, "not_ready");
        else {
            courier = player.getUUID();
            courierName = player.getGameProfile().getName();
            say(player, "accepted");
            changed();
        }
    }

    private void collect(Player player) {
        if (player.getUUID().equals(courier)) {
            payment.forEach(s -> ItemHandlerHelper.giveItemToPlayer(player, s));
            payment.clear();
        }
        if (player.getUUID().equals(owner)) {
            goods.forEach(s -> ItemHandlerHelper.giveItemToPlayer(player, s));
            goods.clear();
        }
        finish();
        changed();
    }

    /** Goods and payment both collected: the board is free again. */
    private void finish() {
        if (done && goods.isEmpty() && payment.isEmpty())
            clear();
    }

    private void clear() {
        wants.clear();
        payment.clear();
        goods.clear();
        courier = null;
        courierName = "";
        done = false;
        changed();
    }

    private static boolean add(List<ItemStack> list, ItemStack stack, int limit) {
        ItemStack rest = stack.copy();
        List<ItemStack> next = new ArrayList<>(list.stream().map(ItemStack::copy).toList());
        for (ItemStack each : next)
            if (ItemStack.isSameItemSameComponents(each, rest)) {
                int moved = Math.min(rest.getCount(), each.getMaxStackSize() - each.getCount());
                each.grow(moved);
                rest.shrink(moved);
            }
        if (!rest.isEmpty())
            next.add(rest);
        if (next.size() > limit)
            return false;
        list.clear();
        list.addAll(next);
        return true;
    }

    /** How many of the stack the order takes. A package is taken only when all of it is wanted. */
    private int deliver(ItemStack stack, boolean simulate) {
        if (courier == null || done || stack.isEmpty())
            return 0;
        boolean box = PackageItem.isPackage(stack);
        List<ItemStack> incoming = new ArrayList<>();
        if (box) {
            ItemStackHandler contents = PackageItem.getContents(stack);
            for (int i = 0; i < contents.getSlots(); i++)
                if (!contents.getStackInSlot(i).isEmpty())
                    incoming.add(contents.getStackInSlot(i).copy());
        } else
            incoming.add(stack.copy());
        int[] have = wants.stream().mapToInt(w -> w.have).toArray();
        List<ItemStack> accepted = new ArrayList<>();
        for (ItemStack each : incoming) {
            int left = each.getCount();
            for (int i = 0; i < wants.size() && left > 0; i++) {
                if (!ItemStack.isSameItemSameComponents(wants.get(i).stack, each))
                    continue;
                int moved = Math.min(left, wants.get(i).need - have[i]);
                have[i] += moved;
                left -= moved;
            }
            if (box && left > 0)
                return 0;
            if (left < each.getCount())
                accepted.add(each.copyWithCount(each.getCount() - left));
        }
        int taken = box ? (accepted.isEmpty() ? 0 : 1) : accepted.stream().mapToInt(ItemStack::getCount).sum();
        if (simulate || taken == 0)
            return taken;
        if (box)
            Tracking.delivered(level, worldPosition, stack);
        accepted.forEach(s -> add(goods, s, Integer.MAX_VALUE));
        boolean full = true;
        for (int i = 0; i < have.length; i++) {
            wants.get(i).have = have[i];
            full &= have[i] >= wants.get(i).need;
        }
        if (full) {
            done = true;
            for (UUID id : new UUID[] {owner, courier}) {
                ServerPlayer player = level.getServer().getPlayerList().getPlayer(id);
                if (player != null)
                    player.sendSystemMessage(Component.translatable("createevenmorerecipes.player_order.done",
                        ownerName, courierName).withStyle(ChatFormatting.GOLD));
            }
        }
        changed();
        return taken;
    }

    @Override
    public void destroy() {
        super.destroy();
        for (List<ItemStack> list : List.of(payment, goods))
            list.forEach(s -> Containers.dropItemStack(level, worldPosition.getX(), worldPosition.getY(),
                worldPosition.getZ(), s.copy()));
    }

    private void changed() {
        notifyUpdate();
        if (level != null)
            level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
    }

    /** Couriers' funnels fill slot 0; once done the goods can be pulled out. The payment is never exposed. */
    private final class Handler implements IItemHandler {
        @Override
        public int getSlots() {
            return 1 + (done ? goods.size() : 0);
        }

        @Override
        public ItemStack getStackInSlot(int slot) {
            return slot > 0 && done && slot <= goods.size() ? goods.get(slot - 1) : ItemStack.EMPTY;
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            if (slot != 0)
                return stack;
            int taken = deliver(stack, simulate);
            return taken == 0 ? stack : stack.copyWithCount(stack.getCount() - taken);
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            ItemStack in = getStackInSlot(slot);
            if (in.isEmpty() || amount <= 0)
                return ItemStack.EMPTY;
            ItemStack out = in.copyWithCount(Math.min(amount, in.getCount()));
            if (!simulate) {
                in.shrink(out.getCount());
                goods.removeIf(ItemStack::isEmpty);
                finish();
                changed();
            }
            return out;
        }

        @Override
        public int getSlotLimit(int slot) {
            return 64;
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return slot == 0;
        }
    }

    private List<Component> lines() {
        List<Component> lines = new ArrayList<>();
        lines.add(Component.translatable("createevenmorerecipes.player_order.of", ownerName).withStyle(ChatFormatting.GOLD));
        if (wants.isEmpty())
            lines.add(Component.translatable("createevenmorerecipes.player_order.empty"));
        for (Want want : wants)
            lines.add(Component.literal(want.have + "/" + want.need + " ").append(want.stack.getHoverName()));
        for (ItemStack stack : payment)
            lines.add(Component.translatable("createevenmorerecipes.player_order.pays", stack.getCount(),
                stack.getHoverName()).withStyle(ChatFormatting.AQUA));
        if (courier != null)
            lines.add(Component.translatable("createevenmorerecipes.player_order.courier", courierName));
        if (done)
            lines.add(Component.translatable("createevenmorerecipes.player_order.ready").withStyle(ChatFormatting.GREEN));
        return lines;
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        lines().forEach(line -> tooltip.add(Component.literal("    ").append(line)));
        return true;
    }

    private static ListTag stacks(List<ItemStack> list, HolderLookup.Provider registries) {
        ListTag tags = new ListTag();
        list.stream().filter(s -> !s.isEmpty()).forEach(s -> {
            CompoundTag tag = new CompoundTag();
            tag.put("Item", s.copyWithCount(1).save(registries));
            tag.putInt("Count", s.getCount());
            tags.add(tag);
        });
        return tags;
    }

    private static void readStacks(List<ItemStack> list, ListTag tags, HolderLookup.Provider registries) {
        list.clear();
        for (Tag each : tags) {
            CompoundTag tag = (CompoundTag) each;
            ItemStack stack = ItemStack.parseOptional(registries, tag.getCompound("Item"));
            if (!stack.isEmpty())
                list.add(stack.copyWithCount(tag.getInt("Count")));
        }
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        if (owner != null)
            tag.putUUID("Owner", owner);
        if (courier != null)
            tag.putUUID("Courier", courier);
        tag.putString("OwnerName", ownerName);
        tag.putString("CourierName", courierName);
        tag.putBoolean("Done", done);
        ListTag list = new ListTag();
        for (Want want : wants) {
            CompoundTag entry = new CompoundTag();
            entry.put("Item", want.stack.save(registries));
            entry.putInt("Need", want.need);
            entry.putInt("Have", want.have);
            list.add(entry);
        }
        tag.put("Wants", list);
        tag.put("Payment", stacks(payment, registries));
        tag.put("Goods", stacks(goods, registries));
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        owner = tag.hasUUID("Owner") ? tag.getUUID("Owner") : null;
        courier = tag.hasUUID("Courier") ? tag.getUUID("Courier") : null;
        ownerName = tag.getString("OwnerName");
        courierName = tag.getString("CourierName");
        done = tag.getBoolean("Done");
        wants.clear();
        for (Tag each : tag.getList("Wants", Tag.TAG_COMPOUND)) {
            CompoundTag entry = (CompoundTag) each;
            ItemStack stack = ItemStack.parseOptional(registries, entry.getCompound("Item"));
            if (!stack.isEmpty())
                wants.add(new Want(stack, entry.getInt("Need"), entry.getInt("Have")));
        }
        readStacks(payment, tag.getList("Payment", Tag.TAG_COMPOUND), registries);
        readStacks(goods, tag.getList("Goods", Tag.TAG_COMPOUND), registries);
    }
}
