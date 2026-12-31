package com.more_recipes.even_more_recipes.supply.contracts;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.function.BooleanSupplier;

import com.more_recipes.even_more_recipes.supply.tracking.Tracking;
import com.simibubi.create.content.logistics.box.PackageItem;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import net.minecraft.ChatFormatting;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;

/** The clipboards a delivery block holds: item and fluid intake, progress, vouchers. */
public final class ContractBay {
    private final SmartBlockEntity host;
    private final boolean terminal;
    private final ItemStack[] clipboards;
    private BooleanSupplier open = () -> true;
    private int vouchers;
    public final IItemHandler items = new Items();
    public final IFluidHandler fluids = new Fluids();

    public ContractBay(SmartBlockEntity host, int slots, boolean terminal) {
        this.host = host;
        this.terminal = terminal;
        clipboards = new ItemStack[slots];
        Arrays.fill(clipboards, ItemStack.EMPTY);
    }

    /** Nothing is taken in while this says no. */
    public void openWhen(BooleanSupplier condition) {
        open = condition;
    }

    public List<ContractRef> refs() {
        return Arrays.stream(clipboards).filter(s -> !s.isEmpty()).map(ContractClipboardItem::ref)
            .filter(Objects::nonNull).toList();
    }

    public ContractRef ref() {
        List<ContractRef> refs = refs();
        return refs.isEmpty() ? null : refs.getFirst();
    }

    public int signal() {
        ContractRef ref = ref();
        return vouchers > 0 ? 15 : ref == null ? 0 : ref.percent() * 14 / 100;
    }

    private Level level() {
        return host.getLevel();
    }

    private static void say(Player player, String key) {
        player.displayClientMessage(Component.translatable("createevenmorerecipes.contract." + key), true);
    }

    public void insertClipboard(Player player, ItemStack stack) {
        ContractRef ref = ContractClipboardItem.ref(stack);
        ContractRef live = ref == null ? null
            : ContractLedger.get(level().getServer()).find(ref.owner(), ref.instance());
        if (live == null) {
            say(player, "closed");
            return;
        }
        if (live.terms().freight() && !terminal) {
            say(player, "needs_terminal");
            return;
        }
        for (int i = 0; i < clipboards.length; i++) {
            if (!clipboards[i].isEmpty())
                continue;
            if (refs().stream().anyMatch(held -> held.instance().equals(live.instance())))
                break;
            clipboards[i] = ContractClipboardItem.of(live);
            stack.shrink(1);
            changed();
            return;
        }
        say(player, "dock_busy");
    }

    public ItemStack takeClipboard() {
        for (int i = clipboards.length - 1; i >= 0; i--) {
            ItemStack taken = clipboards[i];
            if (!taken.isEmpty()) {
                clipboards[i] = ItemStack.EMPTY;
                changed();
                return taken;
            }
        }
        return ItemStack.EMPTY;
    }

    public ItemStack takeVouchers(int max) {
        int count = Math.min(Math.min(max, vouchers), 64);
        if (count <= 0)
            return ItemStack.EMPTY;
        vouchers -= count;
        changed();
        return new ItemStack(Contracts.VOUCHER.get(), count);
    }

    /** The ledger's copy of the clipboard in a slot, or null when there is none or it was closed. */
    private ContractRef live(int slot) {
        ContractRef ref = clipboards[slot].isEmpty() ? null : ContractClipboardItem.ref(clipboards[slot]);
        Level level = level();
        if (ref == null || level == null || level.isClientSide || !open.getAsBoolean())
            return null;
        return ContractLedger.get(level.getServer()).find(ref.owner(), ref.instance());
    }

    private static ContractDefs.Contract defOf(ContractRef ref) {
        ContractDefs.Contract contract = ref == null ? null : ContractDefs.contracts().get(ref.contract());
        return contract == null || ref.lines().size() < contract.items().size() + contract.fluids().size()
            ? null : contract;
    }

    private static int book(ContractDefs.Contract contract, ContractRef ref, int[] have, ItemStack stack, int amount) {
        int left = amount;
        for (int i = 0; i < contract.items().size() && i < have.length && left > 0; i++) {
            SizedIngredient need = contract.items().get(i);
            if (!need.ingredient().test(stack))
                continue;
            int taken = Math.max(0, Math.min(left, ref.lines().get(i).need() - have[i]));
            have[i] += taken;
            left -= taken;
        }
        return amount - left;
    }

    private static int[] have(ContractRef ref) {
        return ref.lines().stream().mapToInt(ContractRef.Line::have).toArray();
    }

    private void commit(int slot, ContractRef ref, int[] have) {
        List<ContractRef.Line> lines = new ArrayList<>();
        boolean done = true;
        for (int i = 0; i < have.length; i++) {
            ContractRef.Line line = ref.lines().get(i);
            lines.add(new ContractRef.Line(line.icon(), line.need(), have[i]));
            done &= have[i] >= line.need();
        }
        ContractRef updated = ref.withLines(lines);
        Level level = level();
        ContractLedger ledger = ContractLedger.get(level.getServer());
        if (!done) {
            ledger.update(updated);
            clipboards[slot] = ContractClipboardItem.of(updated);
            changed();
            return;
        }
        boolean levelUp = ledger.complete(updated);
        vouchers += updated.vouchers();
        clipboards[slot] = updated.terms().standing() ? ContractClipboardItem.of(updated.restarted()) : ItemStack.EMPTY;
        ServerPlayer owner = level.getServer().getPlayerList().getPlayer(updated.owner());
        if (owner != null) {
            owner.sendSystemMessage(Component.translatable("createevenmorerecipes.contract.done", updated.title(),
                updated.vouchers(), updated.reputation()).withStyle(ChatFormatting.GOLD));
            if (levelUp)
                owner.sendSystemMessage(Component.translatable("createevenmorerecipes.contract.level_up",
                    Component.translatable("createevenmorerecipes.contract.level."
                        + ledger.account(updated.owner()).level())).withStyle(ChatFormatting.AQUA));
        }
        changed();
    }

    private void changed() {
        host.notifyUpdate();
        if (level() != null)
            level().updateNeighbourForOutputSignal(host.getBlockPos(), host.getBlockState().getBlock());
    }

    /** How much of the stack one contract takes; books it unless simulating. */
    private int offer(int slot, ItemStack stack, boolean simulate) {
        ContractRef ref = live(slot);
        ContractDefs.Contract contract = defOf(ref);
        if (contract == null)
            return 0;
        int[] have = have(ref);
        if (contract.courier() > 0 && stack.is(Contracts.CRATE.get())) {
            if (!SealedCrateItem.delivers(stack, ref, level(), host.getBlockPos()) || have[have.length - 1] > 0)
                return 0;
            if (!simulate) {
                have[have.length - 1] = 1;
                commit(slot, ref, have);
            }
            return 1;
        }
        if (PackageItem.isPackage(stack)) {
            ItemStackHandler contents = PackageItem.getContents(stack);
            for (int i = 0; i < contents.getSlots(); i++) {
                ItemStack inside = contents.getStackInSlot(i);
                if (!inside.isEmpty() && book(contract, ref, have, inside, inside.getCount()) < inside.getCount())
                    return 0;
            }
            if (!simulate) {
                Tracking.delivered(level(), host.getBlockPos(), stack);
                commit(slot, ref, have);
            }
            return 1;
        }
        int taken = book(contract, ref, have, stack, stack.getCount());
        if (taken > 0 && !simulate)
            commit(slot, ref, have);
        return taken;
    }

    private final class Items implements IItemHandler {
        @Override
        public int getSlots() {
            return 2;
        }

        @Override
        public ItemStack getStackInSlot(int slot) {
            return slot == 1 && vouchers > 0 ? new ItemStack(Contracts.VOUCHER.get(), Math.min(64, vouchers))
                : ItemStack.EMPTY;
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            if (slot != 0 || stack.isEmpty())
                return stack;
            for (int i = 0; i < clipboards.length; i++) {
                int taken = offer(i, stack, simulate);
                if (taken > 0)
                    return stack.copyWithCount(stack.getCount() - taken);
            }
            return stack;
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            if (slot != 1)
                return ItemStack.EMPTY;
            if (simulate) {
                int count = Math.min(Math.min(amount, vouchers), 64);
                return count <= 0 ? ItemStack.EMPTY : new ItemStack(Contracts.VOUCHER.get(), count);
            }
            return takeVouchers(amount);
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

    private final class Fluids implements IFluidHandler {
        @Override
        public int getTanks() {
            return 1;
        }

        @Override
        public FluidStack getFluidInTank(int tank) {
            return FluidStack.EMPTY;
        }

        @Override
        public int getTankCapacity(int tank) {
            return 64000;
        }

        @Override
        public boolean isFluidValid(int tank, FluidStack stack) {
            return true;
        }

        @Override
        public int fill(FluidStack resource, FluidAction action) {
            for (int slot = 0; slot < clipboards.length && !resource.isEmpty(); slot++) {
                ContractRef ref = live(slot);
                ContractDefs.Contract contract = defOf(ref);
                if (contract == null)
                    continue;
                int[] have = have(ref);
                int left = resource.getAmount();
                for (int i = 0; i < contract.fluids().size() && left > 0; i++) {
                    SizedFluidIngredient need = contract.fluids().get(i);
                    int line = contract.items().size() + i;
                    if (!need.ingredient().test(resource))
                        continue;
                    int taken = Math.max(0, Math.min(left, ref.lines().get(line).need() - have[line]));
                    have[line] += taken;
                    left -= taken;
                }
                int accepted = resource.getAmount() - left;
                if (accepted > 0) {
                    if (action.execute())
                        commit(slot, ref, have);
                    return accepted;
                }
            }
            return 0;
        }

        @Override
        public FluidStack drain(FluidStack resource, FluidAction action) {
            return FluidStack.EMPTY;
        }

        @Override
        public FluidStack drain(int maxDrain, FluidAction action) {
            return FluidStack.EMPTY;
        }
    }

    public List<Component> lines() {
        List<Component> lines = new ArrayList<>();
        List<ContractRef> refs = refs();
        if (refs.isEmpty())
            lines.add(Component.translatable("createevenmorerecipes.contract.dock_empty"));
        for (ContractRef ref : refs) {
            lines.add(ref.title().copy().withStyle(ChatFormatting.GOLD));
            ref.lines().forEach(line -> lines.add(line.text()));
            if (ref.terms().courier() > 0)
                lines.add(Component.translatable("createevenmorerecipes.contract.courier_from", ref.terms().courier()));
        }
        if (vouchers > 0)
            lines.add(Component.translatable("createevenmorerecipes.contract.waiting_vouchers", vouchers));
        return lines;
    }

    /** Everything it holds, to drop when the block is broken. */
    public List<ItemStack> empty() {
        List<ItemStack> drops = new ArrayList<>();
        for (ItemStack held = takeClipboard(); !held.isEmpty(); held = takeClipboard())
            drops.add(held);
        for (ItemStack pay = takeVouchers(64); !pay.isEmpty(); pay = takeVouchers(64))
            drops.add(pay);
        return drops;
    }

    public void write(CompoundTag tag, HolderLookup.Provider registries) {
        for (int i = 0; i < clipboards.length; i++)
            if (!clipboards[i].isEmpty())
                tag.put("Clipboard" + (i == 0 ? "" : i), clipboards[i].save(registries));
        tag.putInt("Vouchers", vouchers);
    }

    public void read(CompoundTag tag, HolderLookup.Provider registries) {
        for (int i = 0; i < clipboards.length; i++)
            clipboards[i] = ItemStack.parseOptional(registries, tag.getCompound("Clipboard" + (i == 0 ? "" : i)));
        vouchers = tag.getInt("Vouchers");
    }
}
