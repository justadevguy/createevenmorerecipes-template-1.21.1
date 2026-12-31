package com.more_recipes.even_more_recipes.logext.vault;

import java.util.List;

import com.more_recipes.even_more_recipes.compat.sable.SableCompat;
import com.simibubi.create.content.logistics.vault.ItemVaultBlockEntity;

import dev.ryanhcode.sable.companion.SableCompanion;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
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
 * Vault Magnet I / II / III: every {@value #SCAN_TICKS} ticks it takes the item entities lying within 3 / 5 / 8 blocks of the
 * plate (at most {@value #MAX_ITEMS} per scan, nearest first) straight into the vault. The vault's own rules still apply: a
 * Vault Filter keeps unwanted items out (they stay on the ground), a full vault leaves the rest. Positions go through
 * {@link SableCompat}: on a Sable sub-level the search box and the distances are in world space.
 */
public class VaultMagnetBlockEntity extends VaultExtBlockEntity {

    public static final int SCAN_TICKS = 10;
    public static final int MAX_ITEMS = 8;
    public static final int[] RADII = {3, 5, 8};

    private final int radius;
    private int scanIn;

    public VaultMagnetBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, int radius) {
        super(type, pos, state);
        this.radius = radius;
        this.scanIn = 1 + Math.floorMod(pos.hashCode(), SCAN_TICKS);
    }

    public int radius() {
        return radius;
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide || --scanIn > 0)
            return;
        scanIn = SCAN_TICKS;
        ItemVaultBlockEntity vault = vault();
        if (vault != null && !vault.isRemoved())
            pull(vault);
    }

    private void pull(ItemVaultBlockEntity vault) {
        IItemHandler inventory = level.getCapability(Capabilities.ItemHandler.BLOCK, vault.getBlockPos(), null);
        if (inventory == null)
            return;
        Vec3 centre = Vec3.atCenterOf(worldPosition);
        // Entities live in world space; on a Sable sub-level the block's own coordinates are in a far-away plot.
        Vec3 world = SableCompanion.INSTANCE.projectOutOfSubLevel(level, centre);
        double reachSqr = (double) radius * radius;
        List<ItemEntity> items = level.getEntitiesOfClass(ItemEntity.class, new AABB(world, world).inflate(radius),
            item -> item.isAlive() && !item.hasPickUpDelay() && !item.getItem().isEmpty()
                && SableCompat.distanceSqr(level, centre, item.position()) <= reachSqr);
        if (items.isEmpty())
            return;
        items.sort((a, b) -> Double.compare(a.distanceToSqr(world), b.distanceToSqr(world)));
        int handled = 0;
        for (ItemEntity entity : items) {
            if (handled++ >= MAX_ITEMS)
                break;
            ItemStack stack = entity.getItem();
            ItemStack rest = ItemHandlerHelper.insertItemStacked(inventory, stack.copy(), false);
            int moved = stack.getCount() - rest.getCount();
            if (moved <= 0)
                continue;
            if (rest.isEmpty())
                entity.discard();
            else
                entity.setItem(rest);
        }
    }

    @Override
    public List<MutableComponent> readout() {
        return List.of(Component.translatable(KEY + "magnet.range", radius));
    }

    @Override
    protected void addDetails(List<Component> tooltip) {
        tooltip.add(line(Component.translatable(KEY + "magnet.goggles", radius, MAX_ITEMS, SCAN_TICKS / 2.0), ChatFormatting.GREEN));
    }
}
