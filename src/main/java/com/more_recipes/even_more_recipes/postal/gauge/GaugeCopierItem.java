package com.more_recipes.even_more_recipes.postal.gauge;

import java.util.ArrayList;
import java.util.List;

import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBehaviour;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBlock.PanelSlot;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelConnection;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelPosition;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;

/**
 * Gauge Copier: copies one Factory Gauge panel's whole setup and pastes it onto other panels, the gauge cousin of the
 * Extension Copier. Right-click a panel with an empty Copier (or sneak-right-click any time) to copy; right-click another panel
 * to paste; sneak-right-click in the air to clear. It copies the item, target amount and unit, recipe address, batch size,
 * crafting arrangement, promise timeout, and the input connections RELATIVE to the panel (so a copied factory cell pastes onto
 * the same layout one block over): a connection is made only where an active panel sits at the same offset, the target has
 * fewer than 9, it is within Create's 16-block reach and the target is not a restocker. The panel's network stays its own.
 * Create's gauge has no clipboard support ({@code readFromClipboard} returns false), so this writes the public fields directly.
 */
public class GaugeCopierItem extends Item {

    private static final String KEY = "createevenmorerecipes.postal.gauge_copier.";
    private static final String PANEL = "Panel";

    public GaugeCopierItem(Properties properties) {
        super(properties.stacksTo(1));
    }

    public static boolean holds(ItemStack stack) {
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        return data != null && data.contains(PANEL);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.isShiftKeyDown() && holds(stack)) {
            if (!level.isClientSide) {
                stack.remove(DataComponents.CUSTOM_DATA);
                player.displayClientMessage(Component.translatable(KEY + "cleared"), true);
            }
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
        }
        return InteractionResultHolder.pass(stack);
    }

    /** Server side, a click on an active gauge panel the player may change (checked by {@link PostalTools}). */
    public static void onPanel(ItemStack stack, FactoryPanelBehaviour panel, Player player) {
        if (player.isShiftKeyDown() || !holds(stack))
            copy(stack, panel, player);
        else
            paste(stack, panel, player);
    }

    private static void copy(ItemStack stack, FactoryPanelBehaviour panel, Player player) {
        ItemStack filter = panel.getFilter();
        if (filter.isEmpty()) {
            player.displayClientMessage(Component.translatable(KEY + "nothing").withStyle(ChatFormatting.RED), true);
            return;
        }
        HolderLookup.Provider registries = player.level().registryAccess();
        CompoundTag tag = new CompoundTag();
        tag.put("Filter", filter.saveOptional(registries));
        tag.putInt("Count", panel.count);
        tag.putBoolean("UpTo", panel.upTo);
        tag.putString("Address", panel.recipeAddress);
        tag.putInt("Output", panel.recipeOutput);
        tag.putInt("Interval", panel.promiseClearingInterval);
        ListTag craft = new ListTag();
        for (ItemStack cell : panel.activeCraftingArrangement)
            craft.add(cell.saveOptional(registries));
        tag.put("Craft", craft);
        BlockPos origin = panel.getPanelPosition().pos();
        ListTag links = new ListTag();
        for (FactoryPanelConnection connection : panel.targetedBy.values()) {
            CompoundTag link = new CompoundTag();
            BlockPos offset = connection.from.pos().subtract(origin);
            link.putInt("X", offset.getX());
            link.putInt("Y", offset.getY());
            link.putInt("Z", offset.getZ());
            link.putString("Slot", connection.from.slot().name());
            link.putInt("Amount", connection.amount);
            links.add(link);
        }
        tag.put("Inputs", links);
        CompoundTag root = new CompoundTag();
        root.put(PANEL, tag);
        stack.set(DataComponents.CUSTOM_DATA, CustomData.of(root));
        player.displayClientMessage(Component.translatable(KEY + "copied", filter.getHoverName(), links.size()), true);
    }

    private static void paste(ItemStack stack, FactoryPanelBehaviour panel, Player player) {
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        if (data == null)
            return;
        CompoundTag tag = data.copyTag().getCompound(PANEL);
        HolderLookup.Provider registries = player.level().registryAccess();
        ItemStack filter = ItemStack.parseOptional(registries, tag.getCompound("Filter"));
        if (filter.isEmpty())
            return;
        panel.setFilter(filter);
        panel.count = Math.max(0, tag.getInt("Count"));
        panel.upTo = tag.getBoolean("UpTo");
        panel.recipeAddress = tag.getString("Address");
        panel.recipeOutput = Math.max(1, tag.getInt("Output"));
        panel.promiseClearingInterval = tag.getInt("Interval");
        List<ItemStack> craft = new ArrayList<>();
        for (Tag cell : tag.getList("Craft", Tag.TAG_COMPOUND))
            craft.add(ItemStack.parseOptional(registries, (CompoundTag) cell));
        panel.activeCraftingArrangement = craft.size() == 9 ? List.copyOf(craft) : List.of();

        ListTag inputs = tag.getList("Inputs", Tag.TAG_COMPOUND);
        int connected = 0;
        FactoryPanelPosition self = panel.getPanelPosition();
        for (Tag entry : inputs) {
            CompoundTag link = (CompoundTag) entry;
            BlockPos offset = new BlockPos(link.getInt("X"), link.getInt("Y"), link.getInt("Z"));
            PanelSlot slot;
            try {
                slot = PanelSlot.valueOf(link.getString("Slot"));
            } catch (IllegalArgumentException e) {
                continue;
            }
            FactoryPanelPosition from = new FactoryPanelPosition(self.pos().offset(offset), slot);
            if (from.equals(self) || !offset.closerThan(BlockPos.ZERO, 16))
                continue;
            if (panel.targetedBy.containsKey(from)) {
                panel.targetedBy.get(from).amount = Math.max(1, link.getInt("Amount"));
                connected++;
                continue;
            }
            FactoryPanelBehaviour source = FactoryPanelBehaviour.at(player.level(), from);
            if (source == null || !source.isActive())
                continue;
            panel.addConnection(from);
            FactoryPanelConnection made = panel.targetedBy.get(from);
            if (made == null)
                continue;
            made.amount = Math.max(1, link.getInt("Amount"));
            source.blockEntity.notifyUpdate();
            connected++;
        }
        panel.panelBE().redraw = true;
        panel.blockEntity.notifyUpdate();
        player.displayClientMessage(Component.translatable(KEY + "pasted", filter.getHoverName(), connected, inputs.size()), true);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        if (data == null || !data.contains(PANEL) || context.registries() == null) {
            tooltip.add(Component.translatable(KEY + "empty").withStyle(ChatFormatting.DARK_GRAY));
            return;
        }
        CompoundTag tag = data.copyTag().getCompound(PANEL);
        ItemStack filter = ItemStack.parseOptional(context.registries(), tag.getCompound("Filter"));
        tooltip.add(Component.translatable(KEY + "holds", filter.getHoverName(), tag.getList("Inputs", Tag.TAG_COMPOUND).size())
            .withStyle(ChatFormatting.AQUA));
    }
}
