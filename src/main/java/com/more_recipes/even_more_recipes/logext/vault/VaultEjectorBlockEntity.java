package com.more_recipes.even_more_recipes.logext.vault;

import java.util.List;

import com.more_recipes.even_more_recipes.logext.LogExtLockBlock;
import com.simibubi.create.content.logistics.vault.ItemVaultBlockEntity;

import dev.ryanhcode.sable.companion.SableCompanion;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;

/**
 * Vault Ejector: every {@value #EJECT_TICKS} ticks it takes one kind of item out of the vault, up to {@value #INVENTORY_ITEMS}
 * into an inventory in front of the plate or {@value #DROP_ITEMS} dropped into the open space there. A ghost filter slot chooses
 * the item; without one it empties the vault into inventories only and never drops anything (so a plain Ejector can not
 * litter the floor). A redstone signal pauses it, and a powered Vault Lock stops it too (it takes through the vault's own
 * inventory). Drops stop while {@value #DROP_CAP} items already lie in front.
 */
public class VaultEjectorBlockEntity extends VaultFilteredExtBlockEntity {

    public static final int EJECT_TICKS = 20;
    public static final int INVENTORY_ITEMS = 16;
    public static final int DROP_ITEMS = 4;
    public static final int DROP_CAP = 8;

    private int ejectIn;

    public VaultEjectorBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        this.ejectIn = 1 + Math.floorMod(pos.hashCode(), EJECT_TICKS);
    }

    public boolean paused() {
        return LogExtLockBlock.isPowered(getBlockState());
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide || --ejectIn > 0)
            return;
        ejectIn = EJECT_TICKS;
        ItemVaultBlockEntity vault = vault();
        if (vault != null && !vault.isRemoved() && !paused())
            eject(vault);
    }

    private void eject(ItemVaultBlockEntity vault) {
        IItemHandler inventory = level.getCapability(Capabilities.ItemHandler.BLOCK, vault.getBlockPos(), null);
        if (inventory == null)
            return;
        IItemHandler target = frontInventory();
        boolean dropping = target == null && hasChoice() && canDrop();
        if (target == null && !dropping)
            return;
        for (int slot = 0, slots = inventory.getSlots(); slot < slots; slot++) {
            ItemStack inSlot = inventory.getStackInSlot(slot);
            if (inSlot.isEmpty() || hasChoice() && !filtering.test(inSlot))
                continue;
            int want = Math.min(inSlot.getCount(), dropping ? DROP_ITEMS : INVENTORY_ITEMS);
            ItemStack offered = inventory.extractItem(slot, want, true);
            if (offered.isEmpty())
                continue; // locked
            int moved = offered.getCount();
            if (target != null) {
                moved -= ItemHandlerHelper.insertItemStacked(target, offered, true).getCount();
                if (moved <= 0)
                    continue; // the target has no room for this kind: try the next one
            }
            ItemStack taken = inventory.extractItem(slot, moved, false);
            if (taken.isEmpty())
                continue;
            if (target != null) {
                ItemStack rest = ItemHandlerHelper.insertItemStacked(target, taken, false);
                if (!rest.isEmpty())
                    ItemHandlerHelper.insertItemStacked(inventory, rest, false); // should not happen (simulated first)
            } else {
                drop(taken);
            }
            return;
        }
    }

    /** Whether the space in front is open and not yet crowded with dropped items. */
    private boolean canDrop() {
        BlockPos front = frontPos();
        if (!level.getBlockState(front).getCollisionShape(level, front).isEmpty())
            return false;
        Vec3 centre = SableCompanion.INSTANCE.projectOutOfSubLevel(level, Vec3.atCenterOf(front));
        return level.getEntitiesOfClass(ItemEntity.class, new AABB(centre, centre).inflate(0.75)).size() < DROP_CAP;
    }

    private void drop(ItemStack stack) {
        Direction out = facing().getOpposite();
        Vec3 centre = SableCompanion.INSTANCE.projectOutOfSubLevel(level, Vec3.atCenterOf(frontPos()));
        ItemEntity entity = new ItemEntity(level, centre.x, centre.y - 0.25, centre.z, stack);
        entity.setDeltaMovement(out.getStepX() * 0.05, out.getStepY() * 0.05, out.getStepZ() * 0.05);
        entity.setDefaultPickUpDelay();
        level.addFreshEntity(entity);
    }

    private Component targetLine() {
        if (paused())
            return Component.translatable(KEY + "ejector.paused");
        if (frontInventory() != null)
            return Component.translatable(KEY + "ejector.inventory", INVENTORY_ITEMS);
        return Component.translatable(KEY + (hasChoice() ? "ejector.drops" : "ejector.needs_filter"), DROP_ITEMS);
    }

    @Override
    public List<MutableComponent> readout() {
        return List.of(targetLine().copy());
    }

    @Override
    protected void addDetails(List<Component> tooltip) {
        tooltip.add(line(targetLine().copy(), paused() ? ChatFormatting.GOLD : ChatFormatting.GREEN));
        ItemStack choice = chosen();
        tooltip.add(line(choice.isEmpty() ? Component.translatable(KEY + "filter.any")
            : Component.translatable(KEY + "ejector.item", choice.getHoverName()), ChatFormatting.GRAY));
    }
}
