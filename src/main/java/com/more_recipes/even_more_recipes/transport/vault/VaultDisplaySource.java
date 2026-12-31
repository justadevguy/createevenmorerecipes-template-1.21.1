package com.more_recipes.even_more_recipes.transport.vault;

import java.util.ArrayList;
import java.util.List;

import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.content.logistics.vault.ItemVaultBlockEntity;
import com.simibubi.create.content.redstone.displayLink.DisplayLinkContext;
import com.simibubi.create.content.redstone.displayLink.target.DisplayTargetStats;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandler;

/** What a Display Link on a vault shows: how full the whole multiblock is, in stacks and percent. */
public class VaultDisplaySource extends DisplaySource {

    private static final String KEY = "createevenmorerecipes.display_source.vault.";

    @Override
    public List<MutableComponent> provideText(DisplayLinkContext context, DisplayTargetStats stats) {
        if (!(context.getSourceBlockEntity() instanceof ItemVaultBlockEntity vault))
            return EMPTY;
        ItemVaultBlockEntity controller = vault.getControllerBE();
        if (controller == null)
            return EMPTY;
        IItemHandler handler = controller.getLevel() == null ? null : controller.getLevel().getCapability(
            net.neoforged.neoforge.capabilities.Capabilities.ItemHandler.BLOCK, controller.getBlockPos(), null);
        if (handler == null)
            return EMPTY;
        int slots = handler.getSlots();
        int used = 0;
        float fill = 0;
        for (int slot = 0; slot < slots; slot++) {
            ItemStack stack = handler.getStackInSlot(slot);
            if (stack.isEmpty())
                continue;
            used++;
            // a Vault Stack's bigger slots count as full only when they are really full
            fill += Math.min(1f, (float) stack.getCount() / Math.max(1, Math.min(handler.getSlotLimit(slot),
                com.more_recipes.even_more_recipes.logext.vault.VaultExt.of(controller).slotLimitFor(stack))));
        }
        List<MutableComponent> lines = new ArrayList<>();
        lines.add(Component.translatable(KEY + "slots", used, slots));
        lines.add(Component.translatable(KEY + "full", Math.round(fill / Math.max(1, slots) * 100)));
        return lines;
    }

    @Override
    public int getPassiveRefreshTicks() {
        return 20;
    }
}
