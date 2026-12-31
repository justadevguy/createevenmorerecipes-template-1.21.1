package com.more_recipes.even_more_recipes.logext;

import java.util.List;

import com.simibubi.create.content.equipment.clipboard.ClipboardCloneable;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;

import net.minecraft.ChatFormatting;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

/**
 * Extension Copier: copies the settings of one Logistics Extension (the ghost filter slots, through Create's own
 * {@link ClipboardCloneable} behaviours) and pastes them onto others. Right-click an extension with an empty Copier to copy it;
 * right-click another to paste; sneak-right-click an extension to copy again (replacing what is held) and sneak-right-click
 * in the air to clear. Filter items in Create's survival rules (a Filter used up) are handled by Create's own paste code.
 * The settings live in the item's custom data, so nothing needs registering.
 */
public class ExtensionCopierItem extends Item {

    private static final String SETTINGS = "Settings";
    private static final String SOURCE = "Source";

    public ExtensionCopierItem(Properties properties) {
        super(properties.stacksTo(1));
    }

    public static boolean holds(ItemStack stack) {
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        return data != null && data.contains(SETTINGS);
    }

    private static CompoundTag settings(ItemStack stack) {
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        return data == null ? new CompoundTag() : data.copyTag().getCompound(SETTINGS);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockEntity be = level.getBlockEntity(context.getClickedPos());
        Player player = context.getPlayer();
        if (!(be instanceof LogExtBlockEntity extension) || player == null)
            return InteractionResult.PASS;
        if (level.isClientSide)
            return InteractionResult.SUCCESS;
        ItemStack stack = context.getItemInHand();
        if (player.isShiftKeyDown() || !holds(stack))
            copy(stack, extension, player);
        else
            paste(stack, extension, player);
        return InteractionResult.SUCCESS;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.isShiftKeyDown() && holds(stack)) {
            if (!level.isClientSide) {
                stack.remove(DataComponents.CUSTOM_DATA);
                player.displayClientMessage(Component.translatable(LogExtBlockEntity.KEY + "copier.cleared"), true);
            }
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
        }
        return InteractionResultHolder.pass(stack);
    }

    private static Direction side(LogExtBlockEntity extension) {
        return extension.facing().getOpposite();
    }

    private static void copy(ItemStack stack, LogExtBlockEntity extension, Player player) {
        CompoundTag settings = new CompoundTag();
        var registries = extension.getLevel().registryAccess();
        for (BlockEntityBehaviour behaviour : extension.getAllBehaviours()) {
            if (!(behaviour instanceof ClipboardCloneable cloneable))
                continue;
            CompoundTag tag = new CompoundTag();
            if (cloneable.writeToClipboard(registries, tag, side(extension)))
                settings.put(cloneable.getClipboardKey(), tag);
        }
        if (settings.isEmpty()) {
            player.displayClientMessage(Component.translatable(LogExtBlockEntity.KEY + "copier.nothing",
                extension.getBlockState().getBlock().getName()).withStyle(ChatFormatting.RED), true);
            return;
        }
        CompoundTag root = new CompoundTag();
        root.put(SETTINGS, settings);
        root.putString(SOURCE, extension.getBlockState().getBlock().getDescriptionId());
        stack.set(DataComponents.CUSTOM_DATA, CustomData.of(root));
        player.displayClientMessage(Component.translatable(LogExtBlockEntity.KEY + "copier.copied",
            extension.getBlockState().getBlock().getName()), true);
    }

    private static void paste(ItemStack stack, LogExtBlockEntity extension, Player player) {
        CompoundTag settings = settings(stack);
        var registries = extension.getLevel().registryAccess();
        int applied = 0;
        for (BlockEntityBehaviour behaviour : extension.getAllBehaviours()) {
            if (!(behaviour instanceof ClipboardCloneable cloneable) || !settings.contains(cloneable.getClipboardKey()))
                continue;
            if (cloneable.readFromClipboard(registries, settings.getCompound(cloneable.getClipboardKey()), player,
                side(extension), false))
                applied++;
        }
        if (applied > 0) {
            extension.setChanged();
            extension.sendData();
        }
        player.displayClientMessage(Component.translatable(LogExtBlockEntity.KEY + (applied > 0 ? "copier.pasted" : "copier.no_match"),
            extension.getBlockState().getBlock().getName()).withStyle(applied > 0 ? ChatFormatting.WHITE : ChatFormatting.RED), true);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        if (data != null && data.contains(SETTINGS))
            tooltip.add(Component.translatable(LogExtBlockEntity.KEY + "copier.holds",
                Component.translatable(data.copyTag().getString(SOURCE))).withStyle(ChatFormatting.AQUA));
        else
            tooltip.add(Component.translatable(LogExtBlockEntity.KEY + "copier.empty").withStyle(ChatFormatting.DARK_GRAY));
    }
}
