package com.more_recipes.even_more_recipes.fluids.scale;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

/** The machine positions carried by a Control Room item. */
@EventBusSubscriber(modid = CreateEvenMoreRecipes.MODID)
public final class ControlRoomLinks {

    public static final int MAX = 16;
    private static final String KEY = "Links";

    private ControlRoomLinks() {}

    public static List<BlockPos> read(ItemStack stack) {
        CompoundTag tag = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        return new ArrayList<>(Arrays.stream(tag.getLongArray(KEY)).mapToObj(BlockPos::of).toList());
    }

    private static void write(ItemStack stack, List<BlockPos> links) {
        CustomData.update(DataComponents.CUSTOM_DATA, stack,
            tag -> tag.putLongArray(KEY, links.stream().mapToLong(BlockPos::asLong).toArray()));
    }

    public static void clear(ItemStack stack) {
        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.remove(KEY));
    }

    /** Using the item on a machine links it (or unlinks it) instead of opening it or placing the room. */
    @SubscribeEvent
    public static void onUse(PlayerInteractEvent.RightClickBlock event) {
        ItemStack stack = event.getItemStack();
        Player player = event.getEntity();
        if (!stack.is(RefineryControl.CONTROL_ROOM.item().get()) || player.isShiftKeyDown()
            || LineStatus.of(event.getLevel().getBlockEntity(event.getPos())) == null)
            return;
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.sidedSuccess(event.getLevel().isClientSide));
        if (event.getLevel().isClientSide)
            return;
        List<BlockPos> links = read(stack);
        BlockPos pos = event.getPos().immutable();
        String key = "createevenmorerecipes.control_room.";
        if (links.remove(pos)) {
            player.displayClientMessage(Component.translatable(key + "unlinked", links.size()), true);
        } else if (links.size() >= MAX) {
            player.displayClientMessage(Component.translatable(key + "full", MAX), true);
            return;
        } else {
            links.add(pos);
            player.displayClientMessage(Component.translatable(key + "linked", links.size()), true);
        }
        write(stack, links);
    }
}
