package com.more_recipes.even_more_recipes.industry3.frame;

import java.util.List;

import net.minecraft.network.chat.Component;

/**
 * Own behaviour of a framework multiblock of tools/tables/frames_table.py (its "hook": a class of industry3/frame/hook/ with a
 * constructor without arguments). One instance serves every controller of the machine: keep state in the block entity, never here.
 * All calls are server side but {@link #addGoggles}.
 */
public interface FrameHook {

    FrameHook NONE = new FrameHook() {};

    /** Once a tick, before the recipe work. {@code be.isRunning()} is last tick's answer. */
    default void tick(FrameControllerBlockEntity be) {}

    /** An extra condition of its own (height, biome, weather, ...); false: the machine idles and keeps its progress. */
    default boolean canRun(FrameControllerBlockEntity be, FrameRecipe recipe) {
        return true;
    }

    /** Progress per tick, on top of the smokestack draft and the Control Console. */
    default float speed(FrameControllerBlockEntity be, FrameRecipe recipe) {
        return 1;
    }

    /** After {@code runs} runs of {@code recipe} went into the outputs. */
    default void completed(FrameControllerBlockEntity be, FrameRecipe recipe, int runs) {}

    /** Extra goggle lines (client). */
    default void addGoggles(FrameControllerBlockEntity be, List<Component> tooltip) {}
}
