package com.more_recipes.even_more_recipes.workshop.sifter;

import java.util.List;

import com.more_recipes.even_more_recipes.hardware.HardwareRepairs;
import com.more_recipes.even_more_recipes.workshop.meshes.MeshCoatings;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

/** A Kinetic Sifter mesh: repairable at the Trip Anvil with its material's part ({@link HardwareRepairs}). */
public class MeshItem extends Item {

    public MeshItem(Item.Properties properties) {
        super(properties);
    }

    @Override
    public boolean isValidRepairItem(ItemStack toRepair, ItemStack repair) {
        return HardwareRepairs.isRepairMaterial(toRepair, repair) || super.isValidRepairItem(toRepair, repair);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        super.appendHoverText(stack, context, lines, flag);
        if (MeshCoatings.isTempered(stack))
            lines.add(Component.translatable("createevenmorerecipes.mesh_coating.tempered").withStyle(ChatFormatting.RED));
        String coating = stack.get(MeshCoatings.COATING.get());
        if (coating != null)
            lines.add(Component.translatable("createevenmorerecipes.mesh_coating." + coating).withStyle(ChatFormatting.GOLD));
    }
}
