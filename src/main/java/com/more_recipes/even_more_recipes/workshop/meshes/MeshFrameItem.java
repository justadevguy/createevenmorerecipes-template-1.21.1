package com.more_recipes.even_more_recipes.workshop.meshes;

import java.util.List;

import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

/** What a broken mesh leaves behind. It remembers its mesh; the Mesh Loom reweaves that mesh from it for fewer wires. */
public class MeshFrameItem extends Item {

    public MeshFrameItem(Properties properties) {
        super(properties);
    }

    /** The frame left by a broken mesh of this item. */
    public static ItemStack of(Item mesh) {
        ItemStack frame = new ItemStack(MeshUpkeep.FRAME.get());
        frame.set(MeshUpkeep.FRAME_OF.get(), BuiltInRegistries.ITEM.getKey(mesh).getPath().replace("_mesh", ""));
        return frame;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        super.appendHoverText(stack, context, lines, flag);
        String mesh = stack.get(MeshUpkeep.FRAME_OF.get());
        if (mesh != null)
            lines.add(Component.translatable("item.createevenmorerecipes." + mesh + "_mesh").withStyle(ChatFormatting.GOLD));
    }
}
