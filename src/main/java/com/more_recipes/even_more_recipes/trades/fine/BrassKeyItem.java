package com.more_recipes.even_more_recipes.trades.fine;

import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.LevelReader;

/**
 * The Brass Key (Locksmith's Bench). A new key is unbound; right-click a Locked Gate that has no lock yet and it binds a fresh
 * lock number to both. The number lives in the stack's custom data ({@code Lock}, a non-zero long): no extra data component.
 */
public class BrassKeyItem extends Item {

    private static final String TAG = "Lock";

    public BrassKeyItem(Properties properties) {
        super(properties);
    }

    /** The lock number of the key, 0 when it is not bound. */
    public static long lockOf(ItemStack stack) {
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        return data == null ? 0L : data.copyTag().getLong(TAG);
    }

    public static ItemStack bound(long lock) {
        ItemStack key = new ItemStack(Finecraft.BRASS_KEY.get());
        CompoundTag tag = new CompoundTag();
        tag.putLong(TAG, lock);
        key.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
        return key;
    }

    /** A short number to show: the low 16 bits in hex. */
    public static String label(long lock) {
        return String.format("%04X", (int) (lock & 0xFFFFL));
    }

    /** Sneaking with the key on a Locked Gate reaches the gate (it removes the lock). */
    @Override
    public boolean doesSneakBypassUse(ItemStack stack, LevelReader level, BlockPos pos, Player player) {
        return level.getBlockState(pos).getBlock() instanceof LockedGateBlock;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        long lock = lockOf(stack);
        tooltip.add(lock == 0L ? Component.translatable("createevenmorerecipes.trades.key_unbound")
            : Component.translatable("createevenmorerecipes.trades.key_bound", label(lock)));
    }
}
