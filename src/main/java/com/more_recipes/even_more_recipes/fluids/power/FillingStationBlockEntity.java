package com.more_recipes.even_more_recipes.fluids.power;

import com.more_recipes.even_more_recipes.oilworks.fuel.JerrycanItem;
import com.more_recipes.even_more_recipes.util.device.SmartDevice;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidActionResult;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidUtil;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

/** A fuel tank, a price and a till. */
public class FillingStationBlockEntity extends SmartDevice {

    private static final String KEY = "createevenmorerecipes.filling_station.";

    private final FluidTank fuel;
    private final ItemStackHandler till;
    private ItemStack price = ItemStack.EMPTY;
    private @Nullable UUID owner;

    public FillingStationBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        fuel = parts.input("fuel", 8000, JerrycanItem::canCarry);
        till = parts.outputSlots("till", 4);
    }

    public void setOwner(UUID id) {
        owner = id;
        setChanged();
        sendData();
    }

    public boolean isOwner(Player player) {
        return owner == null || owner.equals(player.getUUID());
    }

    /** A click with an item: a container is filled (and paid for), anything else from the owner sets the price. */
    public void use(Player player, InteractionHand hand, ItemStack stack) {
        boolean container = FluidUtil.getFluidHandler(stack.copyWithCount(1)).isPresent();
        if (!container) {
            if (!isOwner(player)) {
                say(player, "not_owner");
                return;
            }
            price = stack.copy();
            setChanged();
            sendData();
            player.displayClientMessage(Component.translatable(KEY + "price", price.getCount(), price.getHoverName()), true);
            return;
        }
        boolean free = isOwner(player);
        if (!free && price.isEmpty()) {
            say(player, "no_price");
            return;
        }
        FluidActionResult trial = FluidUtil.tryFillContainer(stack.copyWithCount(1), fuel, Integer.MAX_VALUE, player, false);
        if (!trial.isSuccess()) {
            // an owner with a full container tops the station up instead
            if (free)
                FluidUtil.interactWithFluidHandler(player, hand, fuel);
            else
                say(player, "empty");
            return;
        }
        int amount = FluidUtil.getFluidContained(trial.getResult()).map(FluidStack::getAmount).orElse(0)
            - FluidUtil.getFluidContained(stack.copyWithCount(1)).map(FluidStack::getAmount).orElse(0);
        int cost = price.getCount() * Math.max(1, (amount + 999) / 1000);
        if (!free) {
            if (count(player) < cost) {
                player.displayClientMessage(Component.translatable(KEY + "cannot_pay", cost, price.getHoverName()), true);
                return;
            }
            if (!bank(price.copyWithCount(cost), true)) {
                say(player, "till_full");
                return;
            }
        }
        FluidActionResult done = FluidUtil.tryFillContainer(stack.copyWithCount(1), fuel, Integer.MAX_VALUE, player, true);
        if (!done.isSuccess())
            return;
        if (!free) {
            take(player, cost);
            bank(price.copyWithCount(cost), false);
        }
        if (stack.getCount() == 1) {
            player.setItemInHand(hand, done.getResult());
        } else {
            stack.shrink(1);
            player.getInventory().placeItemBackInInventory(done.getResult());
        }
    }

    private static void say(Player player, String key) {
        player.displayClientMessage(Component.translatable(KEY + key), true);
    }

    private boolean matches(ItemStack stack) {
        return ItemStack.isSameItemSameComponents(stack, price);
    }

    private int count(Player player) {
        int found = 0;
        for (ItemStack stack : player.getInventory().items)
            if (matches(stack))
                found += stack.getCount();
        return found;
    }

    private void take(Player player, int amount) {
        for (ItemStack stack : player.getInventory().items) {
            if (amount <= 0)
                return;
            if (matches(stack)) {
                int n = Math.min(amount, stack.getCount());
                stack.shrink(n);
                amount -= n;
            }
        }
    }

    private boolean bank(ItemStack stack, boolean simulate) {
        ItemStack left = stack;
        for (int i = 0; i < till.getSlots() && !left.isEmpty(); i++) {
            ItemStack part = left.copyWithCount(Math.min(left.getCount(), left.getMaxStackSize()));
            ItemStack rest = till.insertItem(i, part, simulate);
            left = left.copyWithCount(left.getCount() - part.getCount() + rest.getCount());
        }
        return left.isEmpty();
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        tooltip.add(Component.literal("     ").append(price.isEmpty()
            ? Component.translatable(KEY + "no_price")
            : Component.translatable(KEY + "price", price.getCount(), price.getHoverName())));
        return true;
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.put("Price", price.saveOptional(registries));
        if (owner != null)
            tag.putUUID("Owner", owner);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        price = ItemStack.parseOptional(registries, tag.getCompound("Price"));
        owner = tag.hasUUID("Owner") ? tag.getUUID("Owner") : null;
    }
}
