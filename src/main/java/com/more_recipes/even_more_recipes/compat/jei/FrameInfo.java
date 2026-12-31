package com.more_recipes.even_more_recipes.compat.jei;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.industry3.frame.FrameMachine;
import com.more_recipes.even_more_recipes.industry3.frame.FrameTier;
import com.more_recipes.even_more_recipes.industry3.frame.Frames;

import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

/** JEI info pages of Industry III: one per multiblock (controller and its six segments), one for the Relief Hatch and Console. */
final class FrameInfo {

    static void register(IRecipeRegistration registration) {
        for (FrameMachine machine : FrameMachine.ALL) {
            List<ItemStack> stacks = new ArrayList<>();
            stacks.add(Frames.CONTROLLER_ITEMS.get(machine.id()).toStack());
            for (FrameTier tier : FrameTier.values()) {
                stacks.add(Frames.SEGMENT_ITEMS.get(machine.bodyId(tier)).toStack());
                stacks.add(Frames.SEGMENT_ITEMS.get(machine.specialId(tier)).toStack());
            }
            registration.addItemStackInfo(stacks, Component.translatable("createevenmorerecipes.info.frame." + machine.id()));
        }
        registration.addItemStackInfo(Frames.RELIEF_HATCH_ITEM.toStack(), Component.translatable("createevenmorerecipes.info.frame.relief_hatch"));
        registration.addItemStackInfo(List.of(Frames.INSULATED_CASING_ITEM.toStack(), Frames.GLASS_ROOF_ITEM.toStack()),
            Component.translatable("createevenmorerecipes.info.frame.casing"));
        registration.addItemStackInfo(Frames.CONTROL_CONSOLE_ITEM.toStack(), Component.translatable("createevenmorerecipes.info.frame.control_console"));
        registration.addItemStackInfo(Frames.STATUS_LAMP_ITEM.toStack(), Component.translatable("createevenmorerecipes.info.frame.status_lamp"));
    }

    private FrameInfo() {}
}
