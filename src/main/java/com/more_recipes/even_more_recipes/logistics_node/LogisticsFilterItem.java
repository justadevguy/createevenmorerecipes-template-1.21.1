package com.more_recipes.even_more_recipes.logistics_node;

import java.util.List;

import com.simibubi.create.content.logistics.box.PackageItem;
import com.simibubi.create.content.logistics.filter.FilterItem;
import com.simibubi.create.content.logistics.filter.FilterItemStack;

import net.minecraft.core.component.DataComponentType;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.fluids.FluidStack;

/**
 * A Create filter for packages that holds several addresses (Create's Package Filter holds one) and can block instead
 * of allow. Being a {@link FilterItem}, it works in every Create filter slot (funnels, Brass Tunnels, Smart Chutes,
 * Mechanical Arms, ...): Create asks {@link #makeStackWrapper} for the matcher. Like the Package Filter it only ever
 * matches packages. Right-click opens the same screen as the Logistics Node, editing the held filter.
 */
public class LogisticsFilterItem extends FilterItem {

    public LogisticsFilterItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack held = player.getItemInHand(hand);
        if (player.isShiftKeyDown() || hand != InteractionHand.MAIN_HAND)
            return InteractionResultHolder.pass(held);
        if (player instanceof ServerPlayer serverPlayer)
            serverPlayer.openMenu(this, buf -> LogisticsNodeMenu.writeHeldData(buf, AddressFilter.of(held)));
        return InteractionResultHolder.success(held);
    }

    @Override
    public AbstractContainerMenu createMenu(int id, Inventory inventory, Player player) {
        return new LogisticsNodeMenu(id, inventory, null, null, AddressFilter.of(player.getMainHandItem()));
    }

    @Override
    public List<Component> makeSummary(ItemStack filter) {
        return LogisticsNodeItem.summary(AddressFilter.of(filter));
    }

    @Override
    public DataComponentType<?> getComponentType() {
        return LogisticsNodes.ADDRESS_FILTER.get();
    }

    @Override
    public FilterItemStack makeStackWrapper(ItemStack filter) {
        return new AddressFilterStack(filter);
    }

    @Override
    public ItemStack[] getFilterItems(ItemStack stack) {
        return new ItemStack[0];
    }

    /** What Create's filter slots test against: packages whose address the filter allows. */
    public static class AddressFilterStack extends FilterItemStack {

        private final AddressFilter filter;

        public AddressFilterStack(ItemStack stack) {
            super(stack);
            filter = AddressFilter.of(stack);
        }

        @Override
        public boolean test(Level level, ItemStack stack, boolean matchNBT) {
            return PackageItem.isPackage(stack) && filter.allows(PackageItem.getAddress(stack));
        }

        @Override
        public boolean test(Level level, FluidStack stack, boolean matchNBT) {
            return false;
        }
    }
}
