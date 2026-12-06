package com.more_recipes.even_more_recipes.frontier.copper_tools;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.frontier.api.WeatherableItem;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/**
 * What the five Copper Tool classes share. Oxidation stage 0 to 3 (clean, Exposed, Weathered, Oxidized) scales the
 * mining speed by 1.0 / 0.9 / 0.8 / 0.65. Each successful use (a block mined, an entity hit), server side, has a
 * 1 in 120 chance to advance one stage unless the tool is waxed. Bulk Weathering advances a stage the same way
 * ({@link #weathered}), sandpaper or the Storm Collector take stages off ({@link #deoxidised}).
 */
public interface CopperTool extends WeatherableItem {

    int MAX_STAGE = 3;
    /** One in this many successful uses oxidises the tool one stage. */
    int OXIDATION_CHANCE = 120;
    float[] SPEED_FACTOR = {1.0F, 0.9F, 0.8F, 0.65F};
    String[] STAGE_NAMES = {"clean", "exposed", "weathered", "oxidized"};

    static int stage(ItemStack stack) {
        return stack.getOrDefault(CopperTools.OXIDATION.get(), 0);
    }

    static boolean isWaxed(ItemStack stack) {
        return stack.getOrDefault(CopperTools.WAXED.get(), false);
    }

    static float speedFactor(ItemStack stack) {
        return SPEED_FACTOR[stage(stack)];
    }

    /** A copy of the stack at the given stage (0 removes the component). */
    static ItemStack withStage(ItemStack stack, int stage) {
        ItemStack copy = stack.copy();
        if (stage <= 0)
            copy.remove(CopperTools.OXIDATION.get());
        else
            copy.set(CopperTools.OXIDATION.get(), Math.min(stage, MAX_STAGE));
        return copy;
    }

    /** A copy of the stack with the wax on. */
    static ItemStack waxed(ItemStack stack) {
        ItemStack copy = stack.copy();
        copy.set(CopperTools.WAXED.get(), true);
        return copy;
    }

    /** The 1 in 120 roll after a successful use; only on the server, never when waxed or fully oxidised. */
    static void rollOxidation(ItemStack stack, @Nullable LivingEntity user) {
        if (stack.isEmpty() || user == null || user.level().isClientSide || isWaxed(stack) || stage(stack) >= MAX_STAGE)
            return;
        if (user.getRandom().nextInt(OXIDATION_CHANCE) == 0)
            stack.set(CopperTools.OXIDATION.get(), stage(stack) + 1);
    }

    /** For {@code mineBlock}: blocks that cost no durability (grass, flowers) don't count as a use. */
    static void afterMine(ItemStack stack, Level level, BlockState state, BlockPos pos, LivingEntity miner) {
        if (state.getDestroySpeed(level, pos) != 0.0F)
            rollOxidation(stack, miner);
    }

    static void appendTooltip(ItemStack stack, List<Component> tooltip) {
        int stage = stage(stack);
        if (stage > 0)
            tooltip.add(Component.translatable("item.createevenmorerecipes.copper_tool.oxidation." + STAGE_NAMES[stage])
                .withStyle(stage == 1 ? ChatFormatting.GOLD : ChatFormatting.DARK_AQUA));
        if (isWaxed(stack))
            tooltip.add(Component.translatable("item.createevenmorerecipes.copper_tool.waxed").withStyle(ChatFormatting.YELLOW));
    }

    @Override
    default @Nullable ItemStack weathered(ItemStack stack) {
        int stage = stage(stack);
        if (isWaxed(stack) || stage >= MAX_STAGE)
            return null;
        return withStage(stack, stage + 1);
    }

    @Override
    default @Nullable ItemStack deoxidised(ItemStack stack) {
        return stage(stack) == 0 ? null : withStage(stack, 0);
    }
}
