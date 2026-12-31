package com.more_recipes.even_more_recipes.components.gadgets;

import com.more_recipes.even_more_recipes.compat.sable.SableCompat;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * The Laser Rangefinder: right-click a block (or aim at one in the air, up to {@link #RANGE} blocks) for the distance from
 * your eyes. Sneak-click a block to mark it; later reads also give the distance from the mark and the offsets east, up and
 * south, and sneak-click in the air to clear the mark. Distances go through {@link SableCompat}, so a block on a Sable
 * sub-level reads as its world position; without Sable it is plain vanilla maths. The mark is a custom-data tag on the item.
 */
public class LaserRangefinderItem extends GadgetItem {

    static final String KEY = "createevenmorerecipes.rangefinder.";
    public static final double RANGE = 64;

    public LaserRangefinderItem(Properties properties) {
        super(properties);
    }

    @Override
    protected void readAir(ServerPlayer player, ServerLevel level) {
        ItemStack stack = player.getMainHandItem().getItem() == this ? player.getMainHandItem() : player.getOffhandItem();
        if (player.isShiftKeyDown()) {
            clearMark(stack);
            say(player, line(KEY + "cleared"));
            return;
        }
        HitResult hit = player.pick(RANGE, 0, false);
        if (hit.getType() != HitResult.Type.BLOCK) {
            say(player, line(KEY + "nothing", (int) RANGE));
            return;
        }
        report(player, level, stack, ((BlockHitResult) hit).getBlockPos());
    }

    @Override
    protected void readBlock(ServerPlayer player, ServerLevel level, BlockPos pos, Direction face, BlockState state) {
        ItemStack stack = player.getMainHandItem().getItem() == this ? player.getMainHandItem() : player.getOffhandItem();
        if (player.isShiftKeyDown()) {
            CompoundTag tag = new CompoundTag();
            tag.putLong("Pos", pos.asLong());
            tag.putString("Dim", level.dimension().location().toString());
            stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
            say(player, line(KEY + "marked", pos.getX(), pos.getY(), pos.getZ()));
            return;
        }
        report(player, level, stack, pos);
    }

    private void report(ServerPlayer player, ServerLevel level, ItemStack stack, BlockPos target) {
        double eye = Math.sqrt(SableCompat.distanceSqr(level, player.getEyePosition(), Vec3.atCenterOf(target)));
        say(player, Component.translatable(KEY + "eye", String.format("%.1f", eye)).withStyle(ChatFormatting.GOLD));
        BlockPos mark = mark(stack, level);
        if (mark == null)
            return;
        double fromMark = Math.sqrt(SableCompat.distanceSqr(level, mark, target));
        Vec3 a = SableCompat.toGlobal(level, mark, Vec3.atCenterOf(mark));
        Vec3 b = SableCompat.toGlobal(level, target, Vec3.atCenterOf(target));
        say(player, line(KEY + "mark", String.format("%.1f", fromMark), Math.round(b.x - a.x), Math.round(b.y - a.y), Math.round(b.z - a.z)));
    }

    private static BlockPos mark(ItemStack stack, ServerLevel level) {
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        if (data == null)
            return null;
        CompoundTag tag = data.copyTag();
        if (!tag.contains("Pos") || !tag.getString("Dim").equals(level.dimension().location().toString()))
            return null;
        return BlockPos.of(tag.getLong("Pos"));
    }

    private static void clearMark(ItemStack stack) {
        stack.remove(DataComponents.CUSTOM_DATA);
    }
}
