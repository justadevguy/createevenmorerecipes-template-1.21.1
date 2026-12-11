package com.more_recipes.even_more_recipes.tacz.armory;

import java.util.List;

import com.more_recipes.even_more_recipes.hardware.HardwareRepairs;

import net.minecraft.network.chat.Component;
import net.minecraft.tags.TagKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

/**
 * A Rifling Die or End Mill: it is never an ingredient, only fitted in the machine's tool slot, and wears 1 durability
 * per run (so Unbreaking and Mending apply). Repaired at the Trip Anvil with bolts of its metal.
 */
public class ArmoryToolItem extends Item {
    private final TagKey<Item> repairTag;

    public ArmoryToolItem(Properties properties, String repairMetal) {
        super(properties);
        this.repairTag = TagKey.create(Registries.ITEM,
            ResourceLocation.fromNamespaceAndPath("createevenmorerecipes", "gated/bolts/" + repairMetal));
    }

    @Override
    public boolean isValidRepairItem(ItemStack toRepair, ItemStack repair) {
        return repair.is(repairTag) || HardwareRepairs.isRepairMaterial(toRepair, repair) || super.isValidRepairItem(toRepair, repair);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);
        tooltip.add(Component.translatable("createevenmorerecipes.armory.tool_hint").withStyle(net.minecraft.ChatFormatting.GRAY));
    }
}
