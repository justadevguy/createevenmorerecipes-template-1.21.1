package com.more_recipes.even_more_recipes.logext.vault;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import com.more_recipes.even_more_recipes.logext.LogExtLockBlock;
import com.simibubi.create.content.logistics.vault.ItemVaultBlockEntity;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.IItemHandlerModifiable;

/**
 * Vault Tidy: a redstone pulse (the signal turning on) sorts the whole vault: stacks of one kind are merged up to the slot
 * size (a Vault Stack's bigger slots count) and everything is laid out in order of item id, starting at the first slot. Nothing is
 * lost or made: it only rearranges what is inside. At most one sort per {@value #COOLDOWN_TICKS} ticks, done on the
 * block's next tick (not inside the neighbour update), and it does not care about a Vault Lock (nothing leaves the vault).
 */
public class VaultTidyBlockEntity extends VaultExtBlockEntity {

    public static final int COOLDOWN_TICKS = 20;

    private boolean pending;
    private int cooldown;
    private int lastKinds = -1;

    public VaultTidyBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void onStateChanged() {
        super.onStateChanged();
        if (LogExtLockBlock.isPowered(getBlockState()))
            pending = true;
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide)
            return;
        if (cooldown > 0)
            cooldown--;
        if (pending && cooldown == 0) {
            pending = false;
            cooldown = COOLDOWN_TICKS;
            ItemVaultBlockEntity vault = vault();
            if (vault != null && !vault.isRemoved())
                tidy(vault);
        }
    }

    /** Merge and sort; returns the number of stacks after sorting (-1 when the vault could not be read). */
    public int tidy(ItemVaultBlockEntity vault) {
        IItemHandler handler = level.getCapability(Capabilities.ItemHandler.BLOCK, vault.getBlockPos(), null);
        if (!(handler instanceof IItemHandlerModifiable inventory))
            return -1;
        VaultExt ext = VaultExt.of(vault);
        int slots = inventory.getSlots();
        List<ItemStack> all = new ArrayList<>();
        for (int slot = 0; slot < slots; slot++) {
            ItemStack stack = inventory.getStackInSlot(slot);
            if (stack.isEmpty())
                continue;
            boolean merged = false;
            // Merge into an earlier stack of the same kind (kinds are few, stacks are many: the list is of kinds first)
            for (ItemStack other : all)
                if (other.getCount() < ext.slotLimitFor(other) && ItemStack.isSameItemSameComponents(other, stack)) {
                    int room = ext.slotLimitFor(other) - other.getCount();
                    int move = Math.min(room, stack.getCount());
                    other.grow(move);
                    stack = stack.copyWithCount(stack.getCount() - move);
                    if (stack.isEmpty()) {
                        merged = true;
                        break;
                    }
                }
            if (!merged)
                all.add(stack.copy());
        }
        all.sort(Comparator.<ItemStack, String>comparing(stack -> BuiltInRegistries.ITEM.getKey(stack.getItem()).toString())
            .thenComparing(Comparator.comparingInt((ItemStack stack) -> stack.getCount()).reversed()));
        for (int slot = 0; slot < slots; slot++)
            inventory.setStackInSlot(slot, slot < all.size() ? all.get(slot) : ItemStack.EMPTY);
        if (lastKinds != all.size()) {
            lastKinds = all.size();
            notifyUpdate();
        }
        return all.size();
    }

    @Override
    public List<MutableComponent> readout() {
        return List.of(lastKinds < 0 ? Component.translatable(KEY + "tidy.idle")
            : Component.translatable(KEY + "tidy.done", lastKinds));
    }

    @Override
    protected void addDetails(List<Component> tooltip) {
        tooltip.add(line(Component.translatable(KEY + "tidy.goggles"), ChatFormatting.GREEN));
        tooltip.add(line(readout().get(0), ChatFormatting.GRAY));
    }
}
