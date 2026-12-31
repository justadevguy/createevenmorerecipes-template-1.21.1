package com.more_recipes.even_more_recipes.supply.contracts;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

/** A taken contract to carry to a Delivery Dock; its lines follow the ledger. */
public class ContractClipboardItem extends Item {

    public ContractClipboardItem(Properties properties) {
        super(properties);
    }

    public static ItemStack of(ContractRef ref) {
        ItemStack stack = Contracts.CLIPBOARD.toStack();
        stack.set(Contracts.CONTRACT.get(), ref);
        return stack;
    }

    public static ContractRef ref(ItemStack stack) {
        return stack.get(Contracts.CONTRACT.get());
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
        if (level.isClientSide || entity.tickCount % 40 != 0)
            return;
        ContractRef ref = ref(stack);
        if (ref == null || ref.closed())
            return;
        ContractRef live = ContractLedger.get(level.getServer()).find(ref.owner(), ref.instance());
        if (live == null)
            stack.set(Contracts.CONTRACT.get(), ref.closedCopy());
        else if (!live.equals(ref))
            stack.set(Contracts.CONTRACT.get(), live);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        ContractRef ref = ref(stack);
        if (ref == null)
            return;
        tooltip.add(ref.title().copy().append(ref.terms().tag()).withStyle(ChatFormatting.GOLD));
        if (ref.terms().deadline() > 0 && context.level() != null)
            tooltip.add(Component.translatable("createevenmorerecipes.contract.time_left",
                Math.max(0, (ref.terms().deadline() - context.level().getGameTime()) / 20 / 60)).withStyle(ChatFormatting.RED));
        ref.lines().forEach(line -> tooltip.add(line.text().copy().withStyle(
            line.have() >= line.need() ? ChatFormatting.GREEN : ChatFormatting.GRAY)));
        tooltip.add(Component.translatable("createevenmorerecipes.contract.reward", ref.vouchers(), ref.reputation())
            .withStyle(ChatFormatting.AQUA));
        if (ref.closed())
            tooltip.add(Component.translatable("createevenmorerecipes.contract.closed").withStyle(ChatFormatting.RED));
    }
}
