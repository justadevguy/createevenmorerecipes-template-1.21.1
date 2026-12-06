package com.more_recipes.even_more_recipes.infrastructure.water;

import java.util.List;

import com.more_recipes.even_more_recipes.compat.sable.SableCompat;
import com.simibubi.create.content.fluids.potion.PotionFluid;
import com.simibubi.create.foundation.utility.CreateLang;

import dev.ryanhcode.sable.companion.SableCompanion;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.fluids.FluidStack;

/**
 * Shared helpers of the Water Devices: which fluids they take, Sable-safe area queries around a block and goggle lines.
 * Blocks on a Sable sub-level sit in a far-away plot, so entity queries go out to the world through
 * {@link #entityBox} and each hit is tested in the block's own frame ({@link #toLocal}).
 */
final class WaterArea {

    private WaterArea() {}

    static boolean isWater(FluidStack stack) {
        return !stack.isEmpty() && stack.is(FluidTags.WATER);
    }

    static boolean isPotion(FluidStack stack) {
        return !stack.isEmpty() && stack.getFluid() instanceof PotionFluid;
    }

    /** What a sprinkler tank accepts: water or Create's potion fluid. */
    static boolean isSprinklerFluid(FluidStack stack) {
        return isWater(stack) || isPotion(stack);
    }

    static PotionContents potionOf(FluidStack stack) {
        PotionContents contents = stack.get(DataComponents.POTION_CONTENTS);
        return contents == null ? PotionContents.EMPTY : contents;
    }

    /** A box in the block's frame as a box to query the level's entities with (the world box on a sub-level). */
    static AABB entityBox(Level level, BlockPos pos, AABB local) {
        if (SableCompanion.INSTANCE.getContaining(level, pos) == null)
            return local;
        Vec3 centre = SableCompanion.INSTANCE.projectOutOfSubLevel(level, local.getCenter());
        return new AABB(centre, centre).inflate(Math.sqrt(local.getXsize() * local.getXsize() + local.getYsize() * local.getYsize()
            + local.getZsize() * local.getZsize()) / 2 + 1);
    }

    /** A world point in the frame of the block at {@code pos}. */
    static Vec3 toLocal(Level level, BlockPos pos, Vec3 global) {
        return SableCompat.toFrameOf(level, pos, global);
    }

    /** A direction in the block's frame as a world direction (rotated on a sub-level). */
    static Vec3 dirToGlobal(Level level, BlockPos pos, Vec3 local) {
        var subLevel = SableCompanion.INSTANCE.getContaining(level, pos);
        return subLevel == null ? local : subLevel.logicalPose().transformNormal(local);
    }

    /** Goggle lines: the fluid, then amount / capacity. */
    static void tankLines(List<Component> tooltip, FluidStack fluid, int capacity) {
        CreateLang.builder()
            .add(Component.translatable("createevenmorerecipes.water.fluid").withStyle(ChatFormatting.GRAY))
            .space()
            .add(fluid.isEmpty() ? Component.translatable("createevenmorerecipes.water.none").withStyle(ChatFormatting.DARK_GRAY)
                : fluid.getHoverName().copy().withStyle(ChatFormatting.GOLD))
            .forGoggles(tooltip, 1);
        CreateLang.builder()
            .add(CreateLang.number(fluid.getAmount()).add(CreateLang.translate("generic.unit.millibuckets")).style(ChatFormatting.GOLD))
            .text(ChatFormatting.GRAY, " / ")
            .add(CreateLang.number(capacity).add(CreateLang.translate("generic.unit.millibuckets")).style(ChatFormatting.DARK_GRAY))
            .forGoggles(tooltip, 1);
    }

    static void line(List<Component> tooltip, Component text) {
        CreateLang.builder().add(text).forGoggles(tooltip, 1);
    }
}
