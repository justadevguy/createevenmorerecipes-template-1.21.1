package com.more_recipes.even_more_recipes.postal.gauge;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.postal.Postal;
import com.more_recipes.even_more_recipes.postal.PostalGauges;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBehaviour;

import net.minecraft.ChatFormatting;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.Level;

/**
 * Recipe Card: a gauge recipe on paper. Use it in the air to open the encode grid ({@link RecipeCardMenu}, the crafting table
 * screen with ghost items); the card keeps the 3x3 arrangement and what it crafts. Right-click a Factory Gauge panel to set its
 * recipe: the panel's item becomes the result, its batch ({@code recipeOutput}) the result count, its crafting arrangement the
 * grid (so Mechanical Crafters get the packages laid out), and, when the card has an address (its anvil name, else the one it
 * read), the recipe address. The target amount and the input connections stay as they are. Sneak-right-click a panel to read
 * its recipe into the card instead. Contents: {@code postal_recipe_card} ({@link ItemContainerContents}, slots 0-8 grid, 9
 * result); the read address: {@code postal_stamp_address}.
 */
public class RecipeCardItem extends Item {

    private static final String KEY = "createevenmorerecipes.postal.recipe_card.";

    public RecipeCardItem(Properties properties) {
        super(properties.stacksTo(1));
    }

    private static NonNullList<ItemStack> slots(ItemStack card) {
        NonNullList<ItemStack> list = NonNullList.withSize(10, ItemStack.EMPTY);
        ItemContainerContents contents = card.get(PostalGauges.RECIPE_CARD.get());
        if (contents != null)
            contents.copyInto(list);
        return list;
    }

    /** The 9 grid cells (empty stacks for blank cells). */
    public static List<ItemStack> grid(ItemStack card) {
        return new ArrayList<>(slots(card).subList(0, 9));
    }

    public static ItemStack result(ItemStack card) {
        return slots(card).get(9);
    }

    public static void write(ItemStack card, List<ItemStack> grid, ItemStack result) {
        NonNullList<ItemStack> list = NonNullList.withSize(10, ItemStack.EMPTY);
        boolean any = !result.isEmpty();
        for (int i = 0; i < 9 && i < grid.size(); i++) {
            list.set(i, grid.get(i).isEmpty() ? ItemStack.EMPTY : grid.get(i).copyWithCount(1));
            any |= !grid.get(i).isEmpty();
        }
        list.set(9, result.copy());
        if (any)
            card.set(PostalGauges.RECIPE_CARD.get(), ItemContainerContents.fromItems(list));
        else
            card.remove(PostalGauges.RECIPE_CARD.get());
    }

    /** The address the card gives a panel: its anvil name, else the one it read from a panel ("" = keep the panel's). */
    public static String address(ItemStack card) {
        Component name = card.get(DataComponents.CUSTOM_NAME);
        if (name != null)
            return name.getString();
        String read = card.get(Postal.STAMP_ADDRESS.get());
        return read == null ? "" : read;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide)
            player.openMenu(new SimpleMenuProvider((id, inventory, p) -> new RecipeCardMenu(id, inventory, hand),
                Component.translatable(getDescriptionId())));
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    /** Server side, a click on an active gauge panel the player may change (checked by {@link PostalTools}). */
    public static void onPanel(ItemStack card, FactoryPanelBehaviour panel, Player player) {
        if (player.isShiftKeyDown()) {
            read(card, panel, player);
            return;
        }
        ItemStack result = result(card);
        if (result.isEmpty()) {
            player.displayClientMessage(Component.translatable(KEY + "blank").withStyle(ChatFormatting.RED), true);
            return;
        }
        List<ItemStack> grid = grid(card);
        boolean crafting = grid.stream().anyMatch(s -> !s.isEmpty());
        panel.setFilter(result.copyWithCount(1));
        panel.recipeOutput = Math.max(1, result.getCount());
        panel.activeCraftingArrangement = crafting ? List.copyOf(grid) : List.of();
        String address = address(card);
        if (!address.isEmpty())
            panel.recipeAddress = address;
        panel.panelBE().redraw = true;
        panel.blockEntity.notifyUpdate();
        player.displayClientMessage(Component.translatable(crafting ? KEY + "set_crafting" : KEY + "set",
            panel.recipeOutput, result.getHoverName(), panel.recipeAddress), true);
    }

    private static void read(ItemStack card, FactoryPanelBehaviour panel, Player player) {
        ItemStack filter = panel.getFilter();
        if (filter.isEmpty()) {
            player.displayClientMessage(Component.translatable(KEY + "nothing").withStyle(ChatFormatting.RED), true);
            return;
        }
        List<ItemStack> grid = new ArrayList<>(panel.activeCraftingArrangement);
        while (grid.size() < 9)
            grid.add(ItemStack.EMPTY);
        write(card, grid, filter.copyWithCount(Math.max(1, Math.min(panel.recipeOutput, filter.getMaxStackSize()))));
        if (panel.recipeAddress.isBlank())
            card.remove(Postal.STAMP_ADDRESS.get());
        else
            card.set(Postal.STAMP_ADDRESS.get(), panel.recipeAddress);
        player.displayClientMessage(Component.translatable(KEY + "read", filter.getHoverName()), true);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);
        ItemStack result = result(stack);
        if (result.isEmpty()) {
            tooltip.add(Component.translatable(KEY + "tooltip.blank").withStyle(ChatFormatting.DARK_GRAY));
        } else {
            tooltip.add(Component.translatable(KEY + "tooltip.result", result.getCount(), result.getHoverName())
                .withStyle(ChatFormatting.AQUA));
            boolean crafting = grid(stack).stream().anyMatch(s -> !s.isEmpty());
            if (crafting)
                tooltip.add(Component.translatable(KEY + "tooltip.crafting").withStyle(ChatFormatting.GRAY));
        }
        String address = address(stack);
        if (!address.isEmpty())
            tooltip.add(Component.translatable(KEY + "tooltip.address", address).withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable(KEY + "tooltip.use").withStyle(ChatFormatting.DARK_GRAY));
    }
}
