package com.more_recipes.even_more_recipes.trolley;

import java.util.List;

import com.more_recipes.even_more_recipes.trolley.TrolleyUpgrade.Family;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;

/**
 * The Upgrade Bench. It takes in a trolley (loaded or empty, a Tanker Trolley too) only while there is a change it can make
 * now ({@link #nextStep}), makes one change per round and sends the trolley on when nothing is left; every other trolley
 * passes through.
 * <ul>
 * <li><b>Install</b>: the best tier the inventory has for each {@link Family}; a replaced lower tier goes into the inventory.
 * With an Upgrade Template: exactly the template's setup (swaps, writes plates and filters, takes off what it does not list).</li>
 * <li><b>Remove</b>: every upgrade; with a template only those of a kind the template does not list.</li>
 * </ul>
 * A Rack stays on while the cargo would not fit without it, and nothing comes off while the inventory has no room for it.
 */
public class UpgradeBenchBlockEntity extends LoadingStationBlockEntity {

    private static final Family[] FAMILIES = Family.values();

    private ItemStack template = ItemStack.EMPTY;

    /** One change: the family's new upgrade from an inventory slot, or none (slot -1). */
    private record Step(Family family, int slot, ItemStack next) {}

    public UpgradeBenchBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public ItemStack template() {
        return template;
    }

    /** Puts a template in (empty = takes it out); returns the one that was there. */
    public ItemStack swapTemplate(ItemStack next) {
        ItemStack previous = template;
        template = next;
        notifyChange();
        return previous;
    }

    @Override
    protected boolean passThrough() {
        return true;
    }

    /** "Until loaded" and "until empty" say nothing about a bench: only a wait keeps a trolley here. */
    @Override
    protected boolean cargoConditions() {
        return false;
    }

    @Override
    protected int acceptedCount(ItemStack stack) {
        if (!(stack.getItem() instanceof TrolleyItem) || holdsTrolley() || isReserved())
            return 0;
        int route = routeCheck(stack);
        if (route < 0)
            return 0;
        IItemHandler inventory = inventory();
        if (inventory == null)
            return 0;
        return route > 0 || nextStep(stack, inventory) != null ? 1 : 0;
    }

    @Override
    protected void work() {
        IItemHandler inventory = inventory();
        Step step = inventory == null ? null : nextStep(held, inventory);
        if (step != null && apply(step, inventory)) {
            moved++;
            notifyChange();
            return;
        }
        dispatch();
    }

    // ---- Changes ------------------------------------------------------------------------------------------------

    /** The next change this bench can make to {@code trolley} right now, or null. Changes nothing. */
    private Step nextStep(ItemStack trolley, IItemHandler inventory) {
        UpgradeSetup setup = template.get(Trolleys.SETUP);
        if (mode() == StationMode.UNLOAD) {
            for (Family family : FAMILIES)
                if ((setup == null || setup.wanted(family) == null) && canTakeOff(trolley, family, null, inventory))
                    return new Step(family, -1, ItemStack.EMPTY);
            return null;
        }
        if (setup != null)
            for (Family family : FAMILIES)
                if (setup.wanted(family) == null && canTakeOff(trolley, family, null, inventory))
                    return new Step(family, -1, ItemStack.EMPTY);
        Step best = null;
        for (int slot = 0; slot < inventory.getSlots(); slot++) {
            ItemStack offered = inventory.getStackInSlot(slot);
            if (!(offered.getItem() instanceof TrolleyUpgradeItem item))
                continue;
            TrolleyUpgrade upgrade = item.upgrade();
            Family family = upgrade.family();
            if (best != null && best.family == family && ((TrolleyUpgradeItem) best.next.getItem()).upgrade().tier() >= upgrade.tier()
                || !TrolleyUpgrades.applies(trolley, family))
                continue;
            TrolleyUpgrade now = TrolleyUpgrade.on(trolley, family);
            if (setup != null ? setup.wanted(family) != upgrade || setup.matches(trolley, family)
                : now != null && now.tier() >= upgrade.tier())
                continue;
            ItemStack next = setup != null ? setup.written(offered) : offered.copyWithCount(1);
            if (!TrolleyUpgrades.written(next) || inventory.extractItem(slot, 1, true).isEmpty()
                || now != null && !canTakeOff(trolley, family, upgrade, inventory))
                continue;
            if (best == null || best.family == family)
                best = new Step(family, slot, next);
        }
        return best;
    }

    /** Whether the family's upgrade can come off (for {@code to}, or for nothing) and the inventory has room for it. */
    private static boolean canTakeOff(ItemStack trolley, Family family, TrolleyUpgrade to, IItemHandler inventory) {
        ItemStack old = TrolleyUpgrades.installed(trolley, family);
        return !old.isEmpty() && TrolleyUpgrades.canChange(trolley, family, to)
            && ItemHandlerHelper.insertItem(inventory, old, true).isEmpty();
    }

    private boolean apply(Step step, IItemHandler inventory) {
        if (step.slot >= 0) {
            ItemStack taken = inventory.extractItem(step.slot, 1, false);
            if (taken.isEmpty())
                return false;
        }
        ItemStack old = TrolleyUpgrades.change(held, step.family, step.next);
        ItemStack rest = ItemHandlerHelper.insertItem(inventory, old, false);
        if (!rest.isEmpty()) // the simulation said it fits; never lose an upgrade if the inventory disagrees
            Containers.dropItemStack(level, worldPosition.getX() + 0.5, worldPosition.getY() + 0.5, worldPosition.getZ() + 0.5, rest);
        return true;
    }

    // ---- Saving and goggles -------------------------------------------------------------------------------------

    @Override
    public void destroy() {
        super.destroy();
        if (level instanceof ServerLevel server && !template.isEmpty()) {
            Containers.dropItemStack(server, worldPosition.getX() + 0.5, worldPosition.getY() + 0.5, worldPosition.getZ() + 0.5, template);
            template = ItemStack.EMPTY;
        }
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        if (!template.isEmpty())
            tag.put("Template", template.save(registries));
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        template = tag.contains("Template") ? ItemStack.parseOptional(registries, tag.getCompound("Template")) : ItemStack.EMPTY;
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(getBlockState().getBlock().getName()));
        tooltip.add(Component.literal("    ").append(Component.translatable(
            "createevenmorerecipes.trolley.bench.mode." + (mode() == StationMode.LOAD ? "install" : "remove"))).withStyle(ChatFormatting.AQUA));
        UpgradeSetup setup = template.get(Trolleys.SETUP);
        tooltip.add(Component.literal("    ").append(template.isEmpty()
            ? Component.translatable("createevenmorerecipes.trolley.bench.no_template")
            : Component.translatable("createevenmorerecipes.trolley.bench.template", setup == null ? 0 : Integer.bitCount(setup.mask())))
            .withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.literal("    ").append(Component.translatable(holdsTrolley()
            ? "createevenmorerecipes.trolley.bench.working" : "createevenmorerecipes.trolley.station.waiting")).withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.trolley.bench.changed", moved))
            .withStyle(ChatFormatting.GRAY));
        return true;
    }
}
